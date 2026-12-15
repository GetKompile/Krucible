# Pairing Krucible with Contextual Intelligence (`:8083`)

Krucible is designed around a single folder-scoped workspace (`~/.krucible/kompile-harness`) whose knowledge graph lives at:

```text
~/.krucible/kompile-harness/data/crawls/kompile-harness-knowledge/graph.kgraph
```

Launch **Contextual Intelligence (`:8083`)** directly against that workspace with one command:

```bash
krucible ci
```

*(If Contextual Intelligence is not yet installed in your Kompile runtime, run `kompile install local-runtime` and `kompile install contextual-intelligence` once.)*

## What Contextual Intelligence (`:8083`) Adds Visually

- **Fact Sheets & Live Connectors (`/#/fact-sheets`):** Upload PDFs/scans/spreadsheets, paste notes, or connect Slack, Drive, Email, Jira, Confluence, and 11 ERPs with built-in connection tests.
- **`.kgraph` & Fuzzy Types (`/#/kgraph`):** Inspect Visual, Ontology, Logic, and Artifacts tabs, filter for **Fuzzy / Multi-Type** or **Conflicted** entities, and switch active `.kgraph` archives across all pages.
- **Graph Explorer (`/#/explore`) & GraphRAG QA (`/#/ask`):** Visually trace multi-hop edges back to exact source excerpts.
- **Ontologies (`/#/ontology`), Reasoning (`/#/reasoning`) & Audit (`/#/audit`):** Merge duplicate entities, check OWL conformance, inspect entailment traces, and assert operational rules directly in tables.

See the upstream **[Contextual Intelligence Walkthrough ↗](https://getkompile.github.io/kompile/getting-started/contextual-intelligence-walkthrough)** for a full visual tour.
