export type PerfilUsuario =
  | "GERENTE"
  | "ATENDENTE_LAVADOR"
  | "CLIENTE";

export interface LoginResponse {
  token: string;
  perfil: PerfilUsuario;
  nome: string;
  id: number;
}

export interface TipoServico {
  id: number;
  descricao: string;
  precoBase: number;
  duracaoMin: number;
  categoria?: string;
  ativo?: boolean;
}

export interface Agendamento {
  id: number;
  dataHora: string;
  status: "AGENDADO" | "CONFIRMADO" | "CANCELADO" | "FINALIZADO";
  ordemServicoId: number | null;
  lavadorAtendenteId: number | null;
  clienteId: number | null;
  clienteNome: string | null;
  veiculoId: number | null;
  veiculoDescricao: string | null;
  servicos: string[];
}

export type StatusOS =
  | "AGUARDANDO"
  | "EM_LAVAGEM"
  | "PRONTO"
  | "FINALIZADO"
  | "CANCELADO";

export interface OrdemServico {
  id: number;
  dataHora: string;
  status: StatusOS;
  valorTotal: number;
  desconto: number;
  duracaoMin: number;
  clienteId: number;
  veiculoId: number;
  lavadorAtendenteId: number | null;
  clienteNome: string;
  veiculoDescricao: string;
  servicos: string[];
}
