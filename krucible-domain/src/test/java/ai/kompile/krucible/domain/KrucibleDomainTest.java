package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KrucibleDomainTest {

    @Test
    void profilesMessyCsvWithDuplicateSkusAndCurrencyDrift() throws Exception {
        String csv = """
                sku_id,product_name,price,in_stock
                SKU-4410, Cab Sauv 750ml ,$24.50,true
                sku_4410,Cab Sauv 750ml,26.00,false
                SKU-8821,Artisan Crackers,N/A,true
                """;
        TabularProfile profile = TabularProfiler.profileText("catalog.csv", csv, "csv");
        assertEquals(3, profile.rowCount());
        assertEquals(4, profile.columnCount());
        assertFalse(profile.duplicateKeyCandidates().isEmpty(), "Should flag SKU alias formatting variants");
        ColumnProfile price = profile.columns().stream().filter(c -> c.name().equals("price")).findFirst().orElseThrow();
        assertEquals("currency", price.inferredType());
        assertTrue(price.anomalies().stream().anyMatch(a -> a.contains("Mixed currency")));
    }

    @Test
    void clustersVendorAliasesAndDetectsConflicts() {
        List<EntityReconciler.AliasCluster> clusters = EntityReconciler.clusterAliases(
                List.of("Apex Industrial Supply Inc", "APEX IND. SUPP. LLC", "Apex Industrial Supply", "NordicBakers Ltd"),
                0.70
        );
        assertTrue(clusters.stream().anyMatch(c -> c.aliases().contains("Apex Industrial Supply Inc")
                && c.aliases().contains("Apex Industrial Supply")));

        List<ConflictRecord> conflicts = EntityReconciler.detectConflicts(List.of(
                new EntityReconciler.SourceAssertion("storefront.csv", "SKU-4410", "shipping_class", "StandardShip"),
                new EntityReconciler.SourceAssertion("supplier.md", "SKU-4410", "shipping_class", "2-8C ColdChain")
        ));
        assertEquals(1, conflicts.size());
        assertEquals("SKU-4410", conflicts.get(0).entityId());
        assertEquals(ConflictStatus.OPEN, conflicts.get(0).status());
    }

    @Test
    void loadsPreDonePackResolvesConflictAndRunsCounterfactual(@TempDir Path tmp) throws Exception {
        KrucibleWorkspaceService svc = new KrucibleWorkspaceService(tmp.resolve("kompile-harness"));
        DecisionCase loaded = svc.loadDecisionPack("sku-cold-chain-fulfillment");

        assertEquals("case-sku-cold-chain-fulfillment", loaded.caseId());
        assertEquals(4, loaded.sourceFiles().size());
        assertTrue(loaded.sourceFiles().stream().allMatch(p -> Files.isRegularFile(Path.of(p))));
        assertEquals(1, loaded.conflicts().size());
        assertEquals(VerdictStatus.SUPPORTED, loaded.verdicts().get(0).status());

        ConflictRecord resolved = svc.resolveConflict(
                loaded.caseId(), "CONF-SKU4410-SHIPPING", "2-8C ColdChain", "Supplier Q4 bulletin supersedes 2024 feed");
        assertEquals(ConflictStatus.RESOLVED, resolved.status());
        assertEquals("2-8C ColdChain", resolved.chosenValue());

        CounterfactualResult cf = svc.simulateCounterfactual(
                loaded.caseId(), "Move SKU-4410 stock to WH-MW-04 (ColdChainReady)", "HolidayBox-12");
        assertTrue(cf.verdictChanged());
        assertEquals(VerdictStatus.REFUTED, cf.counterfactualStatus());
    }

    @Test
    void obsidianVaultImportAndDecisionBriefExportRoundTrip(@TempDir Path tmp) throws Exception {
        Path vault = tmp.resolve("vault");
        Files.createDirectories(vault.resolve("Ops"));
        Files.writeString(vault.resolve("Ops/SupplierNote.md"),
                "# Supplier Note\nLinks to [[SKU-4410]] and [[WH-NE-02|Northeast Warehouse]].\n",
                StandardCharsets.UTF_8);

        KrucibleWorkspaceService svc = new KrucibleWorkspaceService(tmp.resolve("workspace"));
        DecisionCase dc = svc.loadDecisionPack("ap-invoice-three-way-match");

        ObsidianVaultBridge.ImportReport report = ObsidianVaultBridge.importVaultFolder(vault, svc.managedInputRoot(), "ops");
        assertEquals(1, report.notesImported());
        assertTrue(report.discoveredWikilinks().contains("SKU-4410"));
        assertTrue(report.discoveredWikilinks().contains("WH-NE-02"));

        Path exported = ObsidianVaultBridge.exportDecisionBriefToVault(dc, vault, "Krucible Decisions");
        assertTrue(Files.isRegularFile(exported));
        String md = Files.readString(exported, StandardCharsets.UTF_8);
        assertTrue(md.contains("> [!failure] REFUTED"));
        assertTrue(md.contains("krucible_case_id: case-ap-invoice-three-way-match"));
    }
}
