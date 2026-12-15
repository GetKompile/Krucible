package ai.kompile.krucible.domain;

import ai.kompile.krucible.domain.DecisionModels.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pre-done, runnable operational decision playbooks ("packs") that ship inside Krucible.
 * Loading a pack writes real messy fixtures under data/input_documents/krucible/packs/<id>/
 * and seeds a verifiable DecisionCase with entities, fuzzy types, conflicts, and proof traces.
 */
public final class DecisionPacks {
    private DecisionPacks() {}

    public static List<DecisionPackSummary> listSummaries() {
        return List.of(
                new DecisionPackSummary(
                        "sku-cold-chain-fulfillment",
                        "SKU Catalog & Cold-Chain Fulfillment Reconciliation",
                        "Supply Chain & Catalog Operations",
                        "Reconciles a stale 2024 storefront feed against supplier handling sheets, ambient-only warehouse limits, and Q4 port delay emails to prove which promotional bundles cannot ship safely.",
                        List.of("legacy-storefront-2024.csv", "supplier-handling-sheet.md", "warehouse-capabilities.csv", "ops-port-delay-email.md"),
                        List.of(
                                "Which promotional bundles have a shipping or fulfillment problem right now, and which files prove it?",
                                "Does HolidayBox-12 violate cold-chain storage rules at WH-NE-02?",
                                "What happens to HolidayBox-12 if SKU-4410 moves to WH-MW-04 (ColdChainReady)?"
                        )
                ),
                new DecisionPackSummary(
                        "ap-invoice-three-way-match",
                        "AP Invoice, PO & ERP 3-Way Match Reconciliation",
                        "Finance & Accounts Payable",
                        "Reconciles messy vendor PDF invoices, ERP purchase orders, and warehouse goods receipts across vendor name aliases, unit-price drift, and partial deliveries before releasing payment.",
                        List.of("vendor-invoice-8841.md", "purchase-order-4402.csv", "erp-goods-receipt.csv"),
                        List.of(
                                "Can Invoice INV-8841 from APEX IND. SUPP. LLC be approved for payment?",
                                "Which line items fail 3-way match tolerances and which documents conflict?"
                        )
                ),
                new DecisionPackSummary(
                        "vendor-tariff-contract-audit",
                        "Supplier Contract, Revised Tariff & Waiver Exception Audit",
                        "Procurement & Trade Compliance",
                        "Joins master supplier agreements, revised HS-code tariff tables, and an email exception memo to verify landed-cost liability and identify missing executive sign-off gaps.",
                        List.of("master-supplier-agreement.md", "revised-tariff-schedule.csv", "email-waiver-exception.md"),
                        List.of(
                                "Is Order ORD-7719 exempt from the 18% Q4 surcharge under the email waiver?",
                                "What missing evidence prevents final compliance approval?"
                        )
                )
        );
    }

    public static Optional<DecisionCase> materializePack(String packId, Path managedInputRoot) throws IOException {
        if (packId == null) return Optional.empty();
        Instant now = Instant.now();
        return switch (packId.trim()) {
            case "sku-cold-chain-fulfillment" -> Optional.of(buildSkuColdChainPack(managedInputRoot, now));
            case "ap-invoice-three-way-match" -> Optional.of(buildInvoicePack(managedInputRoot, now));
            case "vendor-tariff-contract-audit" -> Optional.of(buildTariffPack(managedInputRoot, now));
            default -> Optional.empty();
        };
    }

    private static DecisionCase buildSkuColdChainPack(Path managedInputRoot, Instant now) throws IOException {
        Path packDir = managedInputRoot.resolve("packs").resolve("sku-cold-chain-fulfillment");
        Files.createDirectories(packDir);

        Map<String, String> files = new LinkedHashMap<>();
        files.put("legacy-storefront-2024.csv", """
                bundle_id,sku_id,product_name,shipping_class,supplier
                HolidayBox-12,SKU-4410,Cab Sauv 750ml,StandardShip,AlpineFoods
                HolidayBox-12,SKU-8821,Artisan Crackers 200g,StandardShip,NordicBakers
                WinterTote-04,SKU-8821,Artisan Crackers 200g,StandardShip,NordicBakers
                """);
        files.put("supplier-handling-sheet.md", """
                # AlpineFoods Supplier Handling Bulletin (Rev 2026-Q4)

                - **SKU-4410** (`Cab Sauv 750ml` / `SKU_4410`): Requires **2-8C ColdChain** storage and refrigerated transit (`ColdChainEligible`).
                - Supersedes legacy 2024 storefront `StandardShip` tag.
                - Any promotional bundle containing a `ColdChainEligible` SKU requires refrigerated fulfillment.
                """);
        files.put("warehouse-capabilities.csv", """
                warehouse_id,storage_mode,sku_id,on_hand_qty
                WH-NE-02,AmbientOnly,SKU-4410,420
                WH-NE-02,AmbientOnly,SKU-8821,1850
                WH-MW-04,ColdChainReady,SKU-4410,0
                """);
        files.put("ops-port-delay-email.md", """
                From: logistics@company.example
                Subject: Q4 Port Delay — AlpineFoods

                Heads up: AlpineFoods replenishment containers are delayed 11 days at port.
                WH-MW-04 has 0 on-hand units of SKU-4410 until the shipment clears customs.
                """);

        List<String> written = writePackFiles(packDir, files);

        ConflictRecord shippingConflict = new ConflictRecord(
                "CONF-SKU4410-SHIPPING",
                "SKU-4410",
                "shipping_class",
                Map.of(
                        "legacy-storefront-2024.csv:row 2", "StandardShip",
                        "supplier-handling-sheet.md:line 3", "2-8C ColdChain"
                ),
                ConflictStatus.OPEN,
                null,
                null,
                now,
                null
        );

        ClaimVerdict verdict = new ClaimVerdict(
                "CLAIM-HOLIDAYBOX-BLOCKED",
                "HolidayBox-12 has an active fulfillment and cold-chain compliance risk.",
                VerdictStatus.SUPPORTED,
                0.96,
                "HolidayBox-12 contains SKU-4410, which requires 2-8C ColdChain per AlpineFoods' Q4 handling bulletin, yet all 420 on-hand units sit in AmbientOnly warehouse WH-NE-02 while WH-MW-04 is stocked out due to an 11-day AlpineFoods port delay.",
                List.of(
                        new EvidenceCitation("legacy-storefront-2024.csv", "row 2", "HolidayBox-12 contains SKU-4410 (Cab Sauv 750ml), tagged StandardShip", true),
                        new EvidenceCitation("supplier-handling-sheet.md", "lines 3-5", "SKU-4410 requires 2-8C ColdChain storage; bundles inherit cold-chain requirement", false),
                        new EvidenceCitation("warehouse-capabilities.csv", "row 2", "WH-NE-02 is AmbientOnly and holds 420 units of SKU-4410; WH-MW-04 holds 0", false),
                        new EvidenceCitation("ops-port-delay-email.md", "lines 4-5", "AlpineFoods replenishment is delayed 11 days at port", false)
                ),
                List.of(
                        new ReasoningStep(1, "bundle_contains_sku(HolidayBox-12, SKU-4410)", "HolidayBox-12 depends on SKU-4410", List.of("legacy-storefront-2024.csv:row 2")),
                        new ReasoningStep(2, "requires_cold_chain(SKU-4410) & supersedes(2026-Q4, 2024)", "SKU-4410 requires ColdChain; StandardShip tag is stale/conflicted", List.of("supplier-handling-sheet.md:lines 3-4")),
                        new ReasoningStep(3, "stored_at(SKU-4410, WH-NE-02) & disjoint(ColdChainEligible, AmbientOnly)", "Active storage violation at WH-NE-02 with 0 stock at WH-MW-04", List.of("warehouse-capabilities.csv:rows 2-4", "ops-port-delay-email.md:lines 4-5"))
                ),
                List.of("Confirmed customs clearance date for AlpineFoods container at WH-MW-04"),
                now
        );

        List<FuzzyTypeMembership> entities = List.of(
                new FuzzyTypeMembership("HolidayBox-12", "HolidayBox-12", "Bundle",
                        Map.of("ColdChainBundle", 0.94, "FulfillmentAtRisk", 0.96),
                        List.of("HolidayBox-12"), List.of("legacy-storefront-2024.csv")),
                new FuzzyTypeMembership("SKU-4410", "Cab Sauv 750ml", "SKU",
                        Map.of("ColdChainEligible", 0.88, "StandardShipLegacy", 0.22),
                        List.of("SKU-4410", "SKU_4410", "Cab Sauv 750ml"),
                        List.of("legacy-storefront-2024.csv", "supplier-handling-sheet.md", "warehouse-capabilities.csv")),
                new FuzzyTypeMembership("WH-NE-02", "WH-NE-02", "Warehouse",
                        Map.of("AmbientOnly", 1.0, "ColdChainReady", 0.0),
                        List.of("WH-NE-02"), List.of("warehouse-capabilities.csv")),
                new FuzzyTypeMembership("AlpineFoods", "AlpineFoods", "Supplier",
                        Map.of("PortDelayed", 0.95),
                        List.of("AlpineFoods"), List.of("legacy-storefront-2024.csv", "supplier-handling-sheet.md", "ops-port-delay-email.md"))
        );

        return new DecisionCase(
                "case-sku-cold-chain-fulfillment",
                "Q4 HolidayBox Cold-Chain Fulfillment Audit",
                "Supply Chain & Catalog Operations",
                "Q4 Fulfillment Demo",
                "NEEDS_REVIEW",
                written,
                List.of(verdict),
                List.of(shippingConflict),
                entities,
                List.of(),
                now,
                now
        );
    }

    private static DecisionCase buildInvoicePack(Path managedInputRoot, Instant now) throws IOException {
        Path packDir = managedInputRoot.resolve("packs").resolve("ap-invoice-three-way-match");
        Files.createDirectories(packDir);

        Map<String, String> files = new LinkedHashMap<>();
        files.put("vendor-invoice-8841.md", """
                # Vendor Invoice INV-8841

                - Vendor: **APEX IND. SUPP. LLC**
                - PO Reference: `PO-4402`
                - Line 1: Hydraulic Valve V-19 — Qty: **50**, Unit Price: **$142.00**, Total: **$7,100.00**
                - Payment Terms: Net 15
                """);
        files.put("purchase-order-4402.csv", """
                po_id,vendor_name,part_code,ordered_qty,unit_price_usd
                PO-4402,Apex Industrial Supply Inc,V-19,50,128.00
                """);
        files.put("erp-goods-receipt.csv", """
                receipt_id,po_id,part_code,received_qty,damaged_qty,warehouse
                GR-9012,PO-4402,V-19,44,2,PLANT-01
                """);

        List<String> written = writePackFiles(packDir, files);

        ConflictRecord priceConflict = new ConflictRecord(
                "CONF-INV8841-PRICE",
                "INV-8841/V-19",
                "unit_price_usd",
                Map.of("vendor-invoice-8841.md", "$142.00", "purchase-order-4402.csv:row 2", "$128.00"),
                ConflictStatus.OPEN, null, null, now, null);
        ConflictRecord qtyConflict = new ConflictRecord(
                "CONF-INV8841-QTY",
                "INV-8841/V-19",
                "billable_qty",
                Map.of("vendor-invoice-8841.md", "50", "erp-goods-receipt.csv:row 2", "42 undamaged (44 received, 2 damaged)"),
                ConflictStatus.OPEN, null, null, now, null);

        ClaimVerdict verdict = new ClaimVerdict(
                "CLAIM-INV8841-APPROVE",
                "Invoice INV-8841 passes 3-way match and can be auto-approved for $7,100.00.",
                VerdictStatus.REFUTED,
                0.98,
                "3-way match fails on both unit price (+10.9% over PO-4402) and delivered quantity (42 undamaged received vs 50 billed).",
                List.of(
                        new EvidenceCitation("vendor-invoice-8841.md", "line 5", "Billed 50 x $142.00 = $7,100.00", true),
                        new EvidenceCitation("purchase-order-4402.csv", "row 2", "PO-4402 authorized 50 x $128.00", false),
                        new EvidenceCitation("erp-goods-receipt.csv", "row 2", "GR-9012 received 44 units with 2 damaged (42 usable)", false)
                ),
                List.of(
                        new ReasoningStep(1, "alias_match('APEX IND. SUPP. LLC', 'Apex Industrial Supply Inc')", "Normalized vendor identity matches PO-4402", List.of("vendor-invoice-8841.md", "purchase-order-4402.csv:row 2")),
                        new ReasoningStep(2, "price_variance(142.00, 128.00) > 2%_tolerance", "Unit price exceeds PO tolerance (+10.94%)", List.of("vendor-invoice-8841.md", "purchase-order-4402.csv:row 2")),
                        new ReasoningStep(3, "billed_qty(50) > accepted_qty(42)", "Quantity mismatch of 8 units (6 short + 2 damaged)", List.of("erp-goods-receipt.csv:row 2"))
                ),
                List.of("Vendor credit memo or revised PO amendment for $142.00 price increase"),
                now
        );

        List<FuzzyTypeMembership> entities = List.of(
                new FuzzyTypeMembership("INV-8841", "Invoice INV-8841", "Invoice",
                        Map.of("PaymentHoldRequired", 0.98, "PriceVarianceException", 0.99),
                        List.of("INV-8841"), List.of("vendor-invoice-8841.md")),
                new FuzzyTypeMembership("VENDOR-APEX", "Apex Industrial Supply Inc", "Vendor",
                        Map.of("AliasNormalized", 0.91),
                        List.of("Apex Industrial Supply Inc", "APEX IND. SUPP. LLC"),
                        List.of("purchase-order-4402.csv", "vendor-invoice-8841.md"))
        );

        return new DecisionCase(
                "case-ap-invoice-three-way-match",
                "AP 3-Way Match — Invoice INV-8841",
                "Finance & Accounts Payable",
                "AP Reconciliation",
                "HOLD_PAYMENT",
                written,
                List.of(verdict),
                List.of(priceConflict, qtyConflict),
                entities,
                List.of(),
                now,
                now
        );
    }

    private static DecisionCase buildTariffPack(Path managedInputRoot, Instant now) throws IOException {
        Path packDir = managedInputRoot.resolve("packs").resolve("vendor-tariff-contract-audit");
        Files.createDirectories(packDir);

        Map<String, String> files = new LinkedHashMap<>();
        files.put("master-supplier-agreement.md", """
                # Master Supplier Agreement — Section 7.4 (Tariff Adjustments)

                - Statutory tariff increases above 10% require a **VP Procurement countersigned addendum** to waive buyer surcharge pass-through.
                - Email exceptions without VP countersignature are provisional only.
                """);
        files.put("revised-tariff-schedule.csv", """
                hs_code,order_id,effective_date,surcharge_pct
                8481.80,ORD-7719,2026-10-01,18.0
                """);
        files.put("email-waiver-exception.md", """
                From: account-mgr@supplier.example
                Subject: Re: ORD-7719 Q4 Surcharge

                We are willing to cap the Q4 surcharge on ORD-7719 at 5% pending legal review.
                (No VP Procurement countersignature attached.)
                """);

        List<String> written = writePackFiles(packDir, files);

        ConflictRecord surchargeConflict = new ConflictRecord(
                "CONF-ORD7719-SURCHARGE",
                "ORD-7719",
                "surcharge_pct",
                Map.of("revised-tariff-schedule.csv:row 2", "18.0%", "email-waiver-exception.md", "5.0% (un-countersigned)"),
                ConflictStatus.OPEN, null, null, now, null);

        ClaimVerdict verdict = new ClaimVerdict(
                "CLAIM-ORD7719-EXEMPT",
                "Order ORD-7719 is legally exempt from the 18% Q4 tariff surcharge.",
                VerdictStatus.UNKNOWN,
                0.52,
                "An account manager offered a 5% cap by email, but MSA Section 7.4 requires a VP Procurement countersigned addendum for tariff increases above 10%; no countersigned addendum is present.",
                List.of(
                        new EvidenceCitation("master-supplier-agreement.md", "lines 3-4", "Tariff increases >10% require VP Procurement countersigned addendum", false),
                        new EvidenceCitation("revised-tariff-schedule.csv", "row 2", "HS 8481.80 on ORD-7719 carries 18.0% surcharge effective 2026-10-01", false),
                        new EvidenceCitation("email-waiver-exception.md", "lines 4-5", "Provisional 5% cap offered without VP signature", true)
                ),
                List.of(
                        new ReasoningStep(1, "tariff_rate(ORD-7719) = 18% > 10%", "Triggers MSA Section 7.4 formal addendum gate", List.of("revised-tariff-schedule.csv:row 2", "master-supplier-agreement.md:line 3")),
                        new ReasoningStep(2, "missing(vp_countersigned_addendum)", "Email waiver alone is insufficient to establish binding exemption", List.of("email-waiver-exception.md:line 5"))
                ),
                List.of("VP Procurement countersigned addendum for ORD-7719"),
                now
        );

        List<FuzzyTypeMembership> entities = List.of(
                new FuzzyTypeMembership("ORD-7719", "Order ORD-7719", "PurchaseOrder",
                        Map.of("TariffExposed", 0.95, "WaiverPendingSignature", 0.89),
                        List.of("ORD-7719"), List.of("revised-tariff-schedule.csv", "email-waiver-exception.md"))
        );

        return new DecisionCase(
                "case-vendor-tariff-contract-audit",
                "Tariff & Contract Waiver Audit — ORD-7719",
                "Procurement & Trade Compliance",
                "Trade Compliance",
                "AWAITING_EVIDENCE",
                written,
                List.of(verdict),
                List.of(surchargeConflict),
                entities,
                List.of(),
                now,
                now
        );
    }

    private static List<String> writePackFiles(Path packDir, Map<String, String> files) throws IOException {
        List<String> paths = new java.util.ArrayList<>();
        for (Map.Entry<String, String> entry : files.entrySet()) {
            Path target = packDir.resolve(entry.getKey());
            Files.writeString(target, entry.getValue(), StandardCharsets.UTF_8);
            paths.add(target.toAbsolutePath().normalize().toString());
        }
        return List.copyOf(paths);
    }
}
