///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 17+
//DESCRIPTION Portable JBang entrypoint for Krucible Harness (any-platform JVM distribution)

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Krucible {
    private static final String GITHUB_REPO = System.getenv().getOrDefault("KRUCIBLE_GITHUB_REPO", "GetKompile/krucible-harness");

    public static void main(String[] args) throws Exception {
        List<String> argv = Arrays.asList(args);
        Path distRoot = resolveLocalDistRoot();
        if (distRoot == null) {
            distRoot = downloadAndVerifyDist();
        }
        int code = delegate(distRoot, argv);
        System.exit(code);
    }

    private static Path resolveLocalDistRoot() {
        String envDist = System.getenv("KRUCIBLE_DIST_HOME");
        if (envDist != null && !envDist.isBlank()) {
            Path p = Path.of(envDist);
            if (Files.isRegularFile(p.resolve("lib/krucible-mcp-server.jar"))) {
                return p;
            }
        }
        Path homeCurrent = Path.of(System.getProperty("user.home"), ".krucible", "components", "krucible", "current");
        if (Files.isRegularFile(homeCurrent.resolve("lib/krucible-mcp-server.jar"))) {
            return homeCurrent;
        }
        Path cwd = Path.of("").toAbsolutePath();
        if (Files.isRegularFile(cwd.resolve("lib/krucible-mcp-server.jar"))) {
            return cwd;
        }
        return null;
    }

    private static Path downloadAndVerifyDist() throws Exception {
        String version = System.getenv().getOrDefault("KRUCIBLE_VERSION", "latest").trim();
        Path cacheBase = Path.of(System.getProperty("user.home"), ".krucible", "jbang-cache");
        Files.createDirectories(cacheBase);

        String assetName = "latest".equals(version) ? "krucible-harness-any.zip" : "krucible-harness-" + version + "-any.zip";
        String baseUrl = System.getenv().getOrDefault("KRUCIBLE_BASE_URL",
                "latest".equals(version)
                        ? "https://github.com/" + GITHUB_REPO + "/releases/latest/download"
                        : "https://github.com/" + GITHUB_REPO + "/releases/download/v" + version);

        Path zipPath = cacheBase.resolve(assetName);
        Path shaPath = cacheBase.resolve(assetName + ".sha256");
        Path extractDir = cacheBase.resolve("unpacked-" + version);

        if (!Files.isRegularFile(extractDir.resolve("lib/krucible-mcp-server.jar"))) {
            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            download(client, baseUrl + "/" + assetName, zipPath);
            download(client, baseUrl + "/" + assetName + ".sha256", shaPath);
            verifySha256(zipPath, shaPath);
            unzip(zipPath, extractDir);
        }
        try (var stream = Files.list(extractDir)) {
            return stream.filter(Files::isDirectory)
                    .filter(d -> Files.isRegularFile(d.resolve("lib/krucible-mcp-server.jar")))
                    .findFirst()
                    .orElse(extractDir);
        }
    }

    private static void download(HttpClient client, String url, Path dest) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "krucible-jbang/1.0")
                .GET()
                .build();
        HttpResponse<InputStream> resp = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (resp.statusCode() >= 400) {
            throw new IOException("Failed to download " + url + " (HTTP " + resp.statusCode() + ")");
        }
        try (InputStream in = resp.body()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void verifySha256(Path file, Path shaFile) throws Exception {
        String expected = Files.readString(shaFile, StandardCharsets.UTF_8).trim().split("\\s+")[0].toLowerCase(Locale.ROOT);
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        String actual = HexFormat.of().formatHex(md.digest()).toLowerCase(Locale.ROOT);
        if (!actual.equals(expected)) {
            throw new IOException("SHA-256 mismatch for " + file.getFileName() + ": expected " + expected + ", got " + actual);
        }
    }

    private static void unzip(Path zipPath, Path destDir) throws IOException {
        Files.createDirectories(destDir);
        Path normDest = destDir.toAbsolutePath().normalize();
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path target = normDest.resolve(entry.getName()).normalize();
                if (!target.startsWith(normDest)) {
                    throw new IOException("Blocked zip slip entry: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(zis, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static int delegate(Path distRoot, List<String> argv) throws Exception {
        List<String> command = new ArrayList<>();
        if (isWindows()) {
            command.add("cmd.exe");
            command.add("/c");
            command.add(distRoot.resolve("bin/krucible-server.cmd").toString());
            command.addAll(argv);
        } else {
            Path bin = distRoot.resolve("bin/krucible");
            bin.toFile().setExecutable(true);
            command.add(bin.toString());
            command.addAll(argv);
        }
        ProcessBuilder pb = new ProcessBuilder(command).inheritIO();
        pb.environment().put("KRUCIBLE_DIST_HOME", distRoot.toString());
        return pb.start().waitFor();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}
