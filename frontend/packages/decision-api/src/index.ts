export const KRUCIBLE_PANELS_PROTOCOL = 'krucible.decision-panels.v1' as const;
export const PRODUCT_PROXY_PREFIX = '/api/agents/chat/product/';

export type VerdictStatus = 'SUPPORTED' | 'REFUTED' | 'UNKNOWN';
export type ConflictStatus = 'OPEN' | 'RESOLVED' | 'DEFERRED';

export interface EvidenceCitation {
  source: string;
  location: string;
  excerpt: string;
  contradicts: boolean;
}

export interface ReasoningStep {
  step: number;
  rule: string;
  conclusion: string;
  citations: string[];
}

export interface ClaimVerdict {
  claimId: string;
  claim: string;
  status: VerdictStatus;
  confidence: number;
  summary: string;
  evidence: EvidenceCitation[];
  trace: ReasoningStep[];
  missingDataGaps: string[];
  evaluatedAt: string;
}

export interface FuzzyTypeMembership {
  entityId: string;
  entityName: string;
  crispType: string;
  fuzzyTypes: Record<string, number>;
  aliases: string[];
  sources: string[];
}

export interface ConflictRecord {
  conflictId: string;
  entityId: string;
  attribute: string;
  sourceValues: Record<string, string>;
  status: ConflictStatus;
  chosenValue?: string | null;
  resolutionNote?: string | null;
  detectedAt: string;
  resolvedAt?: string | null;
}

export interface DecisionCase {
  caseId: string;
  title: string;
  domain: string;
  factSheetName: string;
  status: string;
  sourceFiles: string[];
  verdicts: ClaimVerdict[];
  conflicts: ConflictRecord[];
  entities: FuzzyTypeMembership[];
}

export interface DecisionPackSummary {
  id: string;
  title: string;
  domain: string;
  description: string;
  sampleSources: string[];
  sampleQuestions: string[];
}

export interface DecisionDashboard {
  schema: string;
  activeCaseId?: string | null;
  caseCount: number;
  openConflictCount: number;
  verdictCount: number;
  availablePackCount: number;
  knowledgeWorkspace: {
    workspaceRoot: string;
    knowledgeBaseId: string;
    managedInputRoot: string;
    graphPath: string;
    graphExists: boolean;
    contextualIntelligenceUrl: string;
  };
  activeCase?: DecisionCase | null;
}

export interface PanelScope {
  caseId?: string;
  factSheet?: string;
}

export function normalizeProxyUrl(basePrefix: string, domainPath: string): string {
  const cleanPrefix = basePrefix.replace(/\/+$/, '');
  const cleanPath = domainPath.replace(/^\/+/, '');
  return `${cleanPrefix}/${cleanPath}`;
}

export function verdictBadgeLabel(status: VerdictStatus): string {
  switch (status) {
    case 'SUPPORTED':
      return 'SUPPORTED';
    case 'REFUTED':
      return 'REFUTED';
    default:
      return 'UNKNOWN';
  }
}

export class KruciblePanelClient {
  constructor(
    private readonly basePrefix: string = PRODUCT_PROXY_PREFIX,
    private readonly runtimeId?: string,
    private readonly fetchImpl: typeof fetch = fetch
  ) {}

  private headers(extra?: Record<string, string>): Record<string, string> {
    const h: Record<string, string> = { Accept: 'application/json', ...(extra || {}) };
    if (this.runtimeId) {
      h['X-Krucible-Runtime-Id'] = this.runtimeId;
    }
    return h;
  }

  async getDashboard(): Promise<DecisionDashboard> {
    const res = await this.fetchImpl(normalizeProxyUrl(this.basePrefix, 'api/krucible/dashboard'), {
      headers: this.headers()
    });
    if (!res.ok) throw new Error(`Dashboard request failed (${res.status})`);
    return res.json() as Promise<DecisionDashboard>;
  }

  async listPacks(): Promise<DecisionPackSummary[]> {
    const res = await this.fetchImpl(normalizeProxyUrl(this.basePrefix, 'api/krucible/packs'), {
      headers: this.headers()
    });
    if (!res.ok) throw new Error(`Packs request failed (${res.status})`);
    const body = (await res.json()) as { packs?: DecisionPackSummary[] };
    return body.packs ?? [];
  }

  async loadPack(packId: string): Promise<DecisionCase> {
    const res = await this.fetchImpl(
      normalizeProxyUrl(this.basePrefix, `api/krucible/packs/${encodeURIComponent(packId)}/load`),
      { method: 'POST', headers: this.headers() }
    );
    if (!res.ok) throw new Error(`Pack load failed (${res.status})`);
    return res.json() as Promise<DecisionCase>;
  }

  async resolveConflict(conflictId: string, chosenValue: string, resolutionNote: string): Promise<ConflictRecord> {
    const res = await this.fetchImpl(
      normalizeProxyUrl(this.basePrefix, `api/krucible/conflicts/${encodeURIComponent(conflictId)}/resolve`),
      {
        method: 'POST',
        headers: this.headers({ 'Content-Type': 'application/json' }),
        body: JSON.stringify({ chosenValue, resolutionNote })
      }
    );
    if (!res.ok) throw new Error(`Conflict resolve failed (${res.status})`);
    return res.json() as Promise<ConflictRecord>;
  }

  async listErpProfiles(): Promise<ErpProfile[]> {
    const res = await this.fetchImpl(normalizeProxyUrl(this.basePrefix, 'api/krucible/erp/profiles'), {
      headers: this.headers()
    });
    if (!res.ok) throw new Error(`ERP profiles request failed (${res.status})`);
    const body = (await res.json()) as { profiles?: ErpProfile[] };
    return body.profiles ?? [];
  }
}

export interface ErpProfile {
  sourceType: string;
  displayName: string;
  protocolSummary: string;
  authMode: 'BASIC_ONLY' | 'BEARER_ONLY' | 'BASIC_OR_BEARER';
  requiredRootHint: string;
  tenantRequired: boolean;
  tenantOptional: boolean;
  tenantHeaderDescription: string;
  selectRequired: boolean;
  keyFieldsRequired: boolean;
  filterSupported: boolean;
  orderBySupported: boolean;
  exampleEntitySets: string[];
  sampleServiceRoot: string;
}
