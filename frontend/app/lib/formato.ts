import type { Evento, StatusEvento } from "../types";

const dataHora = new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" });
const dia = new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "2-digit", year: "numeric" });

export function formatarDataHora(iso: string) {
  return dataHora.format(new Date(iso));
}

/** "05/02/2027 – 09/02/2027" ou só a data com hora, se for no mesmo dia. */
export function formatarPeriodo(evento: Pick<Evento, "dataInicio" | "dataFim">) {
  const inicio = new Date(evento.dataInicio);
  const fim = new Date(evento.dataFim);
  if (inicio.toDateString() === fim.toDateString()) return dataHora.format(inicio);
  return `${dia.format(inicio)} – ${dia.format(fim)}`;
}

export const ROTULO_STATUS: Record<StatusEvento, string> = {
  INSCRICOES_EM_BREVE: "Inscrições em breve",
  ABERTO: "Inscrições abertas",
  ESGOTADO: "Esgotado",
  INSCRICOES_ENCERRADAS: "Inscrições encerradas",
  EM_ANDAMENTO: "Em andamento",
  ENCERRADO: "Encerrado",
  CANCELADO: "Cancelado",
};

/** Converte "2027-02-05T08:00:00" para o valor de <input type="datetime-local">. */
export function paraInputData(iso: string | null) {
  return iso ? iso.slice(0, 16) : "";
}

const diaSemana = new Intl.DateTimeFormat("pt-BR", { weekday: "short" });

/** Um item por dia do evento, para a tira de presença do crachá. */
export function diasDoEvento(evento: Pick<Evento, "dataInicio" | "dataFim">) {
  const dias: { chave: string; rotulo: string; numero: number }[] = [];
  const atual = new Date(evento.dataInicio);
  atual.setHours(0, 0, 0, 0);
  const fim = new Date(evento.dataFim);
  while (atual <= fim && dias.length < 31) {
    dias.push({
      chave: atual.toISOString().slice(0, 10),
      rotulo: diaSemana.format(atual).replace(".", ""),
      numero: atual.getDate(),
    });
    atual.setDate(atual.getDate() + 1);
  }
  return dias;
}

const diaMes = new Intl.DateTimeFormat("pt-BR", { day: "numeric", month: "short" });

/** "5 a 9 de fev." ou "15 de dez." */
export function periodoCurto(evento: Pick<Evento, "dataInicio" | "dataFim">) {
  const inicio = new Date(evento.dataInicio);
  const fim = new Date(evento.dataFim);
  if (inicio.toDateString() === fim.toDateString()) return diaMes.format(inicio);
  if (inicio.getMonth() === fim.getMonth()) return `${inicio.getDate()} a ${diaMes.format(fim)}`;
  return `${diaMes.format(inicio)} a ${diaMes.format(fim)}`;
}

const hora = new Intl.DateTimeFormat("pt-BR", { hour: "2-digit", minute: "2-digit" });
export function formatarHora(iso: string) {
  return hora.format(new Date(iso));
}

export type Tom = "ok" | "atencao" | "erro" | "neutro";

export const TOM_STATUS: Record<StatusEvento, Tom> = {
  INSCRICOES_EM_BREVE: "neutro",
  ABERTO: "ok",
  ESGOTADO: "atencao",
  INSCRICOES_ENCERRADAS: "neutro",
  EM_ANDAMENTO: "ok",
  ENCERRADO: "neutro",
  CANCELADO: "erro",
};

export function rotuloVagas(evento: Pick<Evento, "vagasDisponiveis" | "vagasTotais">) {
  if (evento.vagasDisponiveis === 0) return "Sem vagas";
  if (evento.vagasDisponiveis === 1) return "1 vaga disponível";
  return `${evento.vagasDisponiveis.toLocaleString("pt-BR")} vagas disponíveis`;
}

export function plural(n: number, singular: string, pluralForma: string) {
  return `${n.toLocaleString("pt-BR")} ${n === 1 ? singular : pluralForma}`;
}

const diaLongo = new Intl.DateTimeFormat("pt-BR", { weekday: "long", day: "numeric", month: "long" });
export function formatarDiaLongo(iso: string) {
  return diaLongo.format(new Date(iso));
}

/** Agrupa itens com data ISO pelo dia (AAAA-MM-DD), na ordem em que vierem. */
export function agruparPorDia<T>(itens: T[], data: (item: T) => string) {
  const grupos = new Map<string, T[]>();
  for (const item of itens) {
    const chave = data(item).slice(0, 10);
    grupos.set(chave, [...(grupos.get(chave) ?? []), item]);
  }
  return grupos;
}
