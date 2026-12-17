package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.SpinProfileCatalog.ComponentToggle;
import ai.kompile.krucible.domain.SpinProfileCatalog.CrawlPreset;
import ai.kompile.krucible.domain.SpinProfileCatalog.SpinProfileSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SpinProfileCatalogTest {

    @Test
    void defaultsPreEnableMessyDataLoadersAndDisableCodingExtension(@TempDir Path tmp) throws Exception {
        SpinProfileSnapshot snap = SpinProfileCatalog.loadProfile(tmp);
        assertEquals("spreadsheets-and-erp", snap.defaultCrawlPreset());
        assertEquals("table-aware", snap.chunkerName());
        assertEquals("AUTO", snap.pdfRoutingMode());
        assertEquals("ENTITIES_THEN_RELATIONS", snap.graphPassStrategy());

        assertTrue(isEnabled(snap, "excel-formula-graph"));
        assertTrue(isEnabled(snap, "pdf-tables-tabula"));
        assertTrue(isEnabled(snap, "erp-11-connectors"));
        assertTrue(isEnabled(snap, "builtin.graph"));
        assertFalse(isEnabled(snap, "builtin.code"));
        assertFalse(isEnabled(snap, "step.LEARNING"));
        assertFalse(isEnabled(snap, "companion.coding-tools"));
    }

    @Test
    void persistsComponentToggleAtomicallyAcrossLoads(@TempDir Path tmp) throws Exception {
        ComponentToggle updated = SpinProfileCatalog.setComponentEnabled(tmp, "step.LEARNING", true);
        assertTrue(updated.enabled());

        SpinProfileSnapshot reloaded = SpinProfileCatalog.loadProfile(tmp);
        assertTrue(isEnabled(reloaded, "step.LEARNING"));
        assertFalse(isEnabled(reloaded, "builtin.code"));

        assertThrows(IllegalArgumentException.class, () ->
                SpinProfileCatalog.setComponentEnabled(tmp, "nonexistent.component", true));
    }

    @Test
    void exposesThreeMessyDataCrawlPresetsAndFiveDynamicModelSlots(@TempDir Path tmp) throws Exception {
        assertEquals(3, SpinProfileCatalog.listCrawlPresets().size());
        assertEquals(5, SpinProfileCatalog.listModelPresets().size());
        assertTrue(SpinProfileCatalog.listModelPresets().stream().allMatch(m -> m.dimensions() == null),
                "Model dimensions must be derived dynamically from model metadata, not hardcoded");

        var updated = SpinProfileCatalog.selectModelSlot(tmp, "embeddingEnglish", "BAAI/bge-small-en-v1.5");
        assertEquals("BAAI/bge-small-en-v1.5", updated.get("embeddingEnglish"));
        assertTrue(java.nio.file.Files.isRegularFile(tmp.resolve("config/model-selections.json")));

        CrawlPreset def = SpinProfileCatalog.findCrawlPreset(null).orElseThrow();
        assertEquals("spreadsheets-and-erp", def.id());
        assertEquals("table-aware", def.pipelineId());
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> opts = (java.util.Map<String, Object>) def.chunking().get("options");
        assertEquals(Boolean.TRUE, opts.get("preserveHeadings"));
        assertEquals(Boolean.TRUE, opts.get("preserveTableHeaders"));
        assertEquals(Boolean.TRUE, opts.get("newlineAlignedOverlap"));
        assertEquals(Boolean.TRUE, opts.get("preserveRawTextForTables"));
        assertEquals(Boolean.TRUE, opts.get("deterministicTableGraphExtraction"));

        CrawlPreset deep = SpinProfileCatalog.findCrawlPreset("deep-reconciliation-audit").orElseThrow();
        assertTrue(deep.steps().contains("LEARNING"));
        assertTrue(deep.steps().contains("ENRICHMENT"));
    }

    private static boolean isEnabled(SpinProfileSnapshot snap, String id) {
        return snap.components().stream()
                .filter(c -> c.id().equals(id))
                .findFirst()
                .orElseThrow()
                .enabled();
    }
}
