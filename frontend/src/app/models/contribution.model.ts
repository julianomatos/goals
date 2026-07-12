export interface Contribution {
  id: number;
  goalId: number;
  valor: number;
  data: string; // ISO date
  observacao?: string;
}

export interface ContributionCreateRequest {
  valor: number;
  data: string;
  observacao?: string;
}
