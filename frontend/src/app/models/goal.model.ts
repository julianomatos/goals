export enum CategoriaMeta {
  VIAGEM = 'VIAGEM',
  RESERVA_EMERGENCIA = 'RESERVA_EMERGENCIA',
  COMPRA = 'COMPRA',
  INVESTIMENTO = 'INVESTIMENTO',
  OUTRO = 'OUTRO',
}

export enum StatusMeta {
  EM_ANDAMENTO = 'EM_ANDAMENTO',
  CONCLUIDA = 'CONCLUIDA',
  ATRASADA = 'ATRASADA',
}

export interface Goal {
  id: number;
  titulo: string;
  valorAlvo: number;
  valorAtual: number;
  dataAlvo: string; // ISO date
  categoria: CategoriaMeta;
  status: StatusMeta;
  progresso: number; // Percentual calculado pelo backend
}

export interface GoalCreateRequest {
  titulo: string;
  valorAlvo: number;
  dataAlvo: string;
  categoria: CategoriaMeta;
}

export interface GoalUpdateRequest {
  titulo: string;
  valorAlvo: number;
  dataAlvo: string;
  categoria: CategoriaMeta;
}
