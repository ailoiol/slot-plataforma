export type PapelUsuario = "ADMIN" | "ORGANIZADOR" | "PARTICIPANTE";
export type PapelMembro = "ADMIN" | "EQUIPE";

export type StatusEvento =
  | "INSCRICOES_EM_BREVE"
  | "ABERTO"
  | "ESGOTADO"
  | "INSCRICOES_ENCERRADAS"
  | "EM_ANDAMENTO"
  | "ENCERRADO"
  | "CANCELADO";

export type Usuario = {
  id: number;
  nome: string;
  email: string;
  cpf: string;
  telefone: string;
  papel: PapelUsuario;
  criadoEm: string;
  /** Faz parte da equipe de algum evento (vem do login; ausente em sessões antigas). */
  membroDeEquipe?: boolean;
};

export type PessoaResumo = { id: number; nome: string };

export type Evento = {
  id: number;
  slug: string;
  titulo: string;
  descricao: string | null;
  dataInicio: string;
  dataFim: string;
  localNome: string | null;
  localEndereco: string | null;
  capaUrl: string | null;
  corDestaque: string | null;
  inscricoesInicio: string | null;
  inscricoesFim: string | null;
  vagasTotais: number;
  vagasOcupadas: number;
  vagasDisponiveis: number;
  status: StatusEvento;
  inscricoesAbertas: boolean;
  organizador: PessoaResumo;
};

export type EventoDoMembro = { evento: Evento; meuPapel: PapelMembro };

export type Membro = {
  usuarioId: number;
  nome: string;
  email: string;
  papel: PapelMembro;
};

export type Criterio = {
  id: number;
  eventoId: number;
  campo: string;
  obrigatorio: boolean;
};

export type Inscricao = {
  id: number;
  codigo: string;
  status: "ativa" | "cancelada";
  criadoEm: string;
  nomeParticipante: string;
  cpfParticipante: string;
  telefoneParticipante: string | null;
  podeCancelar: boolean;
  evento: Evento;
  /** Preenchido quando a organização do evento cancelou a inscrição. */
  motivoCancelamento: string | null;
};

/** Linha da lista de inscritos (visão da equipe). respostas: criterioId -> valor */
export type Inscrito = {
  id: number;
  status: "ativa" | "cancelada";
  criadoEm: string;
  nomeParticipante: string;
  cpfParticipante: string;
  telefoneParticipante: string | null;
  responsavel: PessoaResumo;
  emailResponsavel: string;
  respostas: Record<string, string>;
  motivoCancelamento: string | null;
};

/** Corpo do POST/PUT de evento. */
export type EventoForm = {
  titulo: string;
  descricao: string;
  slug: string;
  dataInicio: string;
  dataFim: string;
  localNome: string;
  localEndereco: string;
  capaUrl: string;
  corDestaque: string;
  inscricoesInicio: string;
  inscricoesFim: string;
  vagasTotais: string;
};

export type Sessao = {
  id: number;
  eventoId: number;
  titulo: string;
  descricao: string | null;
  inicio: string;
  fim: string;
  local: string | null;
  categoria: string | null;
  responsavel: string | null;
  palestrantes: string | null;
  /** Só vem preenchido na visão da equipe. */
  observacoesInternas: string | null;
  /** Ids das sessões na mesma sala em horário sobreposto (visão da equipe). */
  conflitos: number[];
  /** true: programação interna da equipe (nunca aparece na página pública). */
  interna: boolean;
};

/** Equipe de trabalho dentro do evento (Recepção, Mídia...). */
export type Equipe = {
  id: number;
  nome: string;
  descricao: string | null;
  membros: PessoaResumo[];
};

export type TipoNota = "TAREFA" | "IDEIA";

/** Item do quadro interno de uma equipe. */
export type Nota = {
  id: number;
  tipo: TipoNota;
  texto: string;
  concluida: boolean;
  autor: PessoaResumo | null;
  criadoEm: string;
  atualizadoEm: string;
};

export type Pagina<T> = {
  itens: T[];
  total: number;
  pagina: number;
  tamanho: number;
  totalPaginas: number;
};
