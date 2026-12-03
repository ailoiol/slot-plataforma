"use client";

import { useCallback, useEffect, useState } from "react";
import { useParams } from "next/navigation";
import { AlertTriangle, Loader2, Plus, Trash2 } from "lucide-react";
import type { Evento, Sessao } from "../../../../types";
import { api, mensagemDe } from "../../../../lib/api";
import { formatarDiaLongo } from "../../../../lib/formato";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import { useOrganizacaoDoEvento } from "../../../../lib/useSouAdmin";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { Aviso, Carregando, LinkVoltar, Pagina, TituloPagina, Vazio } from "../../../../components/ui";

/** Uma linha da planilha. Início e fim no mesmo dia. */
type Linha = { dia: string; inicio: string; fim: string; titulo: string; local: string; responsavel: string; observacoes: string };

const COLUNAS: { chave: keyof Linha; rotulo: string; tipo?: string; largura: string }[] = [
  { chave: "dia", rotulo: "Dia", tipo: "date", largura: "w-40" },
  { chave: "inicio", rotulo: "Início", tipo: "time", largura: "w-28" },
  { chave: "fim", rotulo: "Fim", tipo: "time", largura: "w-28" },
  { chave: "titulo", rotulo: "Atividade", largura: "min-w-56" },
  { chave: "local", rotulo: "Local", largura: "min-w-36" },
  { chave: "responsavel", rotulo: "Responsável", largura: "min-w-40" },
  { chave: "observacoes", rotulo: "Observações", largura: "min-w-64" },
];

function paraLinha(s: Sessao): Linha {
  return {
    dia: s.inicio.slice(0, 10), inicio: s.inicio.slice(11, 16), fim: s.fim.slice(11, 16),
    titulo: s.titulo, local: s.local ?? "", responsavel: s.responsavel ?? "", observacoes: s.observacoesInternas ?? "",
  };
}

// shortcut: fim sempre no mesmo dia do início; se a equipe precisar de turnos que viram a noite, separar data de fim.
function paraPedido(l: Linha, base?: Sessao) {
  return {
    titulo: l.titulo, inicio: `${l.dia}T${l.inicio}:00`, fim: `${l.dia}T${l.fim}:00`,
    local: l.local, responsavel: l.responsavel, observacoesInternas: l.observacoes,
    descricao: base?.descricao ?? "", categoria: base?.categoria ?? "", palestrantes: base?.palestrantes ?? "",
    interna: true,
  };
}

const iguais = (a: Linha, b: Linha) => COLUNAS.every((c) => a[c.chave] === b[c.chave]);

const estiloCelula =
  "block w-full min-h-11 bg-transparent px-2.5 text-[15px] text-tinta tabular-nums focus:bg-cracha focus:outline-none focus:ring-2 focus:ring-inset focus:ring-evento";

/** Programação interna da equipe em planilha: todos da organização veem, só a administração edita. */
export default function ProgramacaoInternaPage() {
  const { id } = useParams<{ id: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/programacao-interna`);
  const { souAdmin } = useOrganizacaoDoEvento(eventoId);

  const [evento, setEvento] = useState<Evento | null>(null);
  const [sessoes, setSessoes] = useState<Sessao[]>([]);
  const [linhas, setLinhas] = useState<Record<number, Linha>>({});
  const [nova, setNova] = useState<Linha | null>(null);
  const [salvando, setSalvando] = useState<number | "nova" | null>(null);
  const [comErro, setComErro] = useState<number | null>(null);
  const [erro, setErro] = useState("");

  /** Recarrega do servidor sem perder o que ainda está sendo digitado em outras linhas. */
  const carregar = useCallback(async (manterEdicao: Record<number, Linha> = {}) => {
    const lista = await api<Sessao[]>(`/eventos/${eventoId}/sessoes/internas`);
    setSessoes(lista);
    setLinhas(Object.fromEntries(lista.map((s) => [s.id, manterEdicao[s.id] ?? paraLinha(s)])));
  }, [eventoId]);

  useEffect(() => {
    if (!tokenAtual()) return;
    api<Evento>(`/eventos/${eventoId}`)
      .then((e) => {
        setEvento(e);
        setNova({ dia: e.dataInicio.slice(0, 10), inicio: "08:00", fim: "09:00", titulo: "", local: "", responsavel: "", observacoes: "" });
        return carregar();
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId, carregar]);

  async function salvarLinha(s: Sessao) {
    const linha = linhas[s.id];
    if (!linha || iguais(linha, paraLinha(s))) return;
    setErro("");
    setSalvando(s.id);
    try {
      await api(`/eventos/${eventoId}/sessoes/${s.id}`, { method: "PUT", body: JSON.stringify(paraPedido(linha, s)) });
      setComErro(null);
      const pendentes = Object.fromEntries(
        sessoes.filter((x) => x.id !== s.id && linhas[x.id] && !iguais(linhas[x.id], paraLinha(x))).map((x) => [x.id, linhas[x.id]]),
      );
      await carregar(pendentes);
    } catch (e) {
      setComErro(s.id);
      setErro(`"${linha.titulo || s.titulo}" não foi salva: ${mensagemDe(e)}`);
    } finally {
      setSalvando(null);
    }
  }

  async function adicionar() {
    if (!nova) return;
    setErro("");
    setSalvando("nova");
    try {
      await api(`/eventos/${eventoId}/sessoes`, { method: "POST", body: JSON.stringify(paraPedido(nova)) });
      setNova({ ...nova, titulo: "", local: "", responsavel: "", observacoes: "" });
      await carregar();
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setSalvando(null);
    }
  }

  async function remover(s: Sessao) {
    if (!confirm(`Excluir "${s.titulo}" da programação interna?`)) return;
    setErro("");
    try {
      await api(`/eventos/${eventoId}/sessoes/${s.id}`, { method: "DELETE" });
      await carregar();
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  if (!evento && !erro) return <Carregando texto="Carregando programação interna..." />;

  const editar = (sessaoId: number, chave: keyof Linha, valor: string) =>
    setLinhas((atual) => ({ ...atual, [sessaoId]: { ...atual[sessaoId], [chave]: valor } }));

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-3">
        <TituloPagina descricao={souAdmin
          ? "Montagem, ensaios, reuniões e turnos. Só a organização vê. Edite direto nas células: cada linha é salva quando você sai dela."
          : "Montagem, ensaios, reuniões e turnos. Só a organização vê; a administração do evento edita."}>
          {evento?.titulo ?? "Programação interna"}
        </TituloPagina>
      </div>
      <MenuDoEvento eventoId={eventoId} slug={evento?.slug} />

      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}

      {sessoes.length === 0 && !souAdmin ? (
        <Vazio titulo="Programação interna vazia">A administração do evento ainda não registrou atividades internas.</Vazio>
      ) : (
        <div className="overflow-x-auto rounded-cracha bg-cracha shadow-leve">
          <table className="w-full min-w-[1040px] border-collapse text-left">
            <thead className="bg-mesa text-[14px] uppercase tracking-wide text-tinta-2">
              <tr>
                {COLUNAS.map((c) => (
                  <th key={c.chave} scope="col" className={`border-b border-linha px-2.5 py-2 font-bold ${c.largura}`}>{c.rotulo}</th>
                ))}
                {souAdmin && <th scope="col" className="w-12 border-b border-linha"><span className="sr-only">Ações</span></th>}
              </tr>
            </thead>
            <tbody>
              {sessoes.map((s) => {
                const linha = linhas[s.id] ?? paraLinha(s);
                const sujo = !iguais(linha, paraLinha(s));
                return (
                  <tr key={s.id}
                    aria-invalid={comErro === s.id || undefined}
                    className="border-b border-linha align-top last:border-b-0 aria-[invalid=true]:bg-erro-fundo"
                    onBlur={(e) => { if (!e.currentTarget.contains(e.relatedTarget as Node | null)) salvarLinha(s); }}>
                    {COLUNAS.map((c) => (
                      <td key={c.chave} className="border-r border-linha p-0 last:border-r-0">
                        {souAdmin ? (
                          <input aria-label={`${c.rotulo} de ${s.titulo}`} type={c.tipo ?? "text"} className={estiloCelula}
                            value={linha[c.chave]} onChange={(e) => editar(s.id, c.chave, e.target.value)} />
                        ) : (
                          <p className="min-h-11 px-2.5 py-2.5 text-[15px] tabular-nums">
                            {c.chave === "dia" ? formatarDiaLongo(`${linha.dia}T12:00:00`) : linha[c.chave]}
                          </p>
                        )}
                        {c.chave === "titulo" && s.conflitos.length > 0 && (
                          <p className="flex items-center gap-1 px-2.5 pb-2 text-[13px] font-bold text-atencao-tinta">
                            <AlertTriangle aria-hidden className="size-3.5 shrink-0" /> Mesma sala no mesmo horário
                          </p>
                        )}
                      </td>
                    ))}
                    {souAdmin && (
                      <td className="p-0 text-center">
                        {salvando === s.id || sujo ? (
                          <span className="grid size-11 place-items-center text-tinta-3" title={sujo ? "Alterações não salvas" : "Salvando"}>
                            {salvando === s.id ? <Loader2 aria-label="Salvando" className="size-4 animate-spin" /> : <span aria-label="Não salvo" className="size-2 rounded-full bg-atencao-tinta" />}
                          </span>
                        ) : (
                          <button onClick={() => remover(s)} aria-label={`Excluir ${s.titulo}`}
                            className="grid size-11 place-items-center text-tinta-2 hover:bg-erro-fundo hover:text-erro">
                            <Trash2 aria-hidden className="size-4.5" />
                          </button>
                        )}
                      </td>
                    )}
                  </tr>
                );
              })}
            </tbody>
            {souAdmin && nova && (
              <tfoot className="border-t-2 border-linha bg-mesa/50">
                <tr className="align-top">
                  {COLUNAS.map((c) => (
                    <td key={c.chave} className="border-r border-linha p-0 last:border-r-0">
                      <input aria-label={`${c.rotulo} da nova atividade`} type={c.tipo ?? "text"} className={estiloCelula}
                        placeholder={c.chave === "titulo" ? "Nova atividade..." : ""}
                        value={nova[c.chave]} onChange={(e) => setNova({ ...nova, [c.chave]: e.target.value })}
                        onKeyDown={(e) => { if (e.key === "Enter") adicionar(); }} />
                    </td>
                  ))}
                  <td className="p-0 text-center">
                    <button onClick={adicionar} disabled={salvando === "nova" || !nova.titulo.trim()} aria-label="Adicionar atividade"
                      className="grid size-11 place-items-center text-evento hover:bg-mesa disabled:text-tinta-3">
                      {salvando === "nova" ? <Loader2 aria-hidden className="size-4.5 animate-spin" /> : <Plus aria-hidden className="size-5" />}
                    </button>
                  </td>
                </tr>
              </tfoot>
            )}
          </table>
        </div>
      )}
      {souAdmin && (
        <p className="mt-3 text-[15px] text-tinta-2">Preencha a última linha e tecle Enter para adicionar. Pode cair antes ou depois dos dias do evento (montagem, desmontagem).</p>
      )}
    </Pagina>
  );
}
