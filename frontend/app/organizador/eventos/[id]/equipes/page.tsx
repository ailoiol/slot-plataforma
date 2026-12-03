"use client";

import { useEffect, useId, useState } from "react";
import { useParams } from "next/navigation";
import { Lightbulb, ListChecks, Pencil, Plus, Trash2 } from "lucide-react";
import type { Equipe, Evento, Nota, TipoNota } from "../../../../types";
import { api, mensagemDe } from "../../../../lib/api";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import { useOrganizacaoDoEvento } from "../../../../lib/useSouAdmin";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { Aviso, Botao, Campo, Carregando, estiloEntrada, Folha, LinkVoltar, Pagina, TituloPagina, Vazio } from "../../../../components/ui";

const COLUNAS: { tipo: TipoNota; titulo: string; icone: typeof ListChecks; vazio: string; placeholder: string }[] = [
  { tipo: "TAREFA", titulo: "O que fazer", icone: ListChecks, vazio: "Nenhuma tarefa ainda.", placeholder: "Ex.: imprimir a lista de reserva" },
  { tipo: "IDEIA", titulo: "Ideias de conteúdo", icone: Lightbulb, vazio: "Nenhuma ideia ainda.", placeholder: "Ex.: vídeo de boas-vindas no telão" },
];

/** Equipes de trabalho do evento e o quadro interno de cada uma. */
export default function EquipesDoEventoPage() {
  const { id } = useParams<{ id: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/equipes`);
  const { membros, souAdmin, usuarioId } = useOrganizacaoDoEvento(eventoId);
  const campoId = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [equipes, setEquipes] = useState<Equipe[]>([]);
  const [selecionada, setSelecionada] = useState<number | null>(null);
  const [notas, setNotas] = useState<Nota[]>([]);
  const [rascunho, setRascunho] = useState<Record<TipoNota, string>>({ TAREFA: "", IDEIA: "" });
  const [formEquipe, setFormEquipe] = useState<{ nome: string; descricao: string } | null>(null);
  const [editandoEquipe, setEditandoEquipe] = useState(false);
  const [escolhidos, setEscolhidos] = useState<number[] | null>(null);
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([api<Evento>(`/eventos/${eventoId}`), api<Equipe[]>(`/eventos/${eventoId}/equipes`)])
      .then(([e, lista]) => {
        setEvento(e);
        setEquipes(lista);
        setSelecionada(lista[0]?.id ?? null);
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId]);

  useEffect(() => {
    if (selecionada == null) return;
    api<Nota[]>(`/eventos/${eventoId}/equipes/${selecionada}/notas`).then(setNotas).catch((e) => setErro(mensagemDe(e)));
  }, [eventoId, selecionada]);

  const equipe = equipes.find((e) => e.id === selecionada) ?? null;
  const podeEscrever = souAdmin || (!!equipe && equipe.membros.some((m) => m.id === usuarioId));
  const base = `/eventos/${eventoId}/equipes`;

  function trocarEquipe(id: number) {
    setNotas([]);
    setSelecionada(id);
    setEscolhidos(null);
    setFormEquipe(null);
    setErro("");
  }

  async function executar(acao: () => Promise<void>) {
    setErro("");
    setEnviando(true);
    try {
      await acao();
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setEnviando(false);
    }
  }

  const salvarEquipe = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!formEquipe) return;
    executar(async () => {
      const salva = await api<Equipe>(editandoEquipe ? `${base}/${selecionada}` : base, {
        method: editandoEquipe ? "PUT" : "POST",
        body: JSON.stringify(formEquipe),
      });
      setEquipes((lista) => [...lista.filter((x) => x.id !== salva.id), salva].sort((a, b) => a.nome.localeCompare(b.nome)));
      setFormEquipe(null);
      if (!editandoEquipe) trocarEquipe(salva.id);
    });
  };

  const removerEquipe = (eq: Equipe) => {
    if (!confirm(`Excluir a equipe "${eq.nome}" e todo o quadro dela?`)) return;
    executar(async () => {
      await api(`${base}/${eq.id}`, { method: "DELETE" });
      const resto = equipes.filter((x) => x.id !== eq.id);
      setEquipes(resto);
      setSelecionada(resto[0]?.id ?? null);
      setNotas([]);
    });
  };

  const salvarMembros = () =>
    executar(async () => {
      const salva = await api<Equipe>(`${base}/${selecionada}/membros`, { method: "PUT", body: JSON.stringify({ usuarioIds: escolhidos }) });
      setEquipes((lista) => lista.map((x) => (x.id === salva.id ? salva : x)));
      setEscolhidos(null);
    });

  const adicionarNota = (tipo: TipoNota) => (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    executar(async () => {
      const nota = await api<Nota>(`${base}/${selecionada}/notas`, { method: "POST", body: JSON.stringify({ tipo, texto: rascunho[tipo] }) });
      setNotas((lista) => [...lista, nota]);
      setRascunho((r) => ({ ...r, [tipo]: "" }));
    });
  };

  const alternarConcluida = (n: Nota) =>
    executar(async () => {
      const salva = await api<Nota>(`${base}/${selecionada}/notas/${n.id}`, {
        method: "PUT", body: JSON.stringify({ tipo: n.tipo, texto: n.texto, concluida: !n.concluida }),
      });
      setNotas((lista) => lista.map((x) => (x.id === salva.id ? salva : x)));
    });

  const removerNota = (n: Nota) => {
    if (!confirm("Excluir este item do quadro?")) return;
    executar(async () => {
      await api(`${base}/${selecionada}/notas/${n.id}`, { method: "DELETE" });
      setNotas((lista) => lista.filter((x) => x.id !== n.id));
    });
  };

  if (!evento && !erro) return <Carregando texto="Carregando equipes..." />;

  const f = (n: string) => `${campoId}-${n}`;

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-3">
        <TituloPagina
          descricao="Divida a organização em equipes e registre o que cada uma precisa fazer e as ideias de conteúdo. Só a organização do evento vê."
          acao={souAdmin && !formEquipe && (
            <Botao onClick={() => { setEditandoEquipe(false); setFormEquipe({ nome: "", descricao: "" }); }}>
              <Plus aria-hidden className="size-5" /> Nova equipe
            </Botao>
          )}>
          {evento?.titulo ?? "Equipes"}
        </TituloPagina>
      </div>
      {evento && <MenuDoEvento eventoId={eventoId} slug={evento.slug} />}

      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}

      {formEquipe && (
        <Folha className="mb-6 max-w-xl p-5 sm:p-6">
          <h2 className="mb-4 text-xl font-extrabold">{editandoEquipe ? "Editar equipe" : "Nova equipe"}</h2>
          <form onSubmit={salvarEquipe} className="flex flex-col gap-4">
            <Campo htmlFor={f("nome")} rotulo="Nome" obrigatorio>
              <input id={f("nome")} autoFocus required maxLength={80} className={estiloEntrada} placeholder="Ex.: Recepção"
                value={formEquipe.nome} onChange={(e) => setFormEquipe({ ...formEquipe, nome: e.target.value })} />
            </Campo>
            <Campo htmlFor={f("descricao")} rotulo="Do que a equipe cuida">
              <textarea id={f("descricao")} rows={2} maxLength={1000} className={`${estiloEntrada} py-3`}
                value={formEquipe.descricao} onChange={(e) => setFormEquipe({ ...formEquipe, descricao: e.target.value })} />
            </Campo>
            <div className="flex gap-2">
              <Botao type="submit" carregando={enviando}>{editandoEquipe ? "Salvar" : "Criar equipe"}</Botao>
              <Botao type="button" variante="discreto" onClick={() => setFormEquipe(null)}>Cancelar</Botao>
            </div>
          </form>
        </Folha>
      )}

      {equipes.length === 0 ? (
        !formEquipe && (
          <Vazio titulo="Nenhuma equipe ainda">
            {souAdmin ? "Crie equipes como Recepção, Mídia ou Louvor e escolha quem participa de cada uma." : "A administração do evento ainda não criou equipes."}
          </Vazio>
        )
      ) : (
        <div className="grid gap-6 lg:grid-cols-[240px_1fr]">
          <nav aria-label="Equipes" className="flex gap-1 overflow-x-auto lg:flex-col">
            {equipes.map((eq) => (
              <button key={eq.id} onClick={() => trocarEquipe(eq.id)} aria-current={eq.id === selecionada ? "true" : undefined}
                className="flex min-h-11 shrink-0 items-center justify-between gap-2 rounded-controle px-3 text-left font-bold text-tinta-2 hover:bg-cracha hover:text-tinta aria-[current=true]:bg-cracha aria-[current=true]:text-tinta aria-[current=true]:shadow-leve">
                <span className="truncate">{eq.nome}</span>
                <span className="text-[14px] font-normal text-tinta-3">{eq.membros.length}</span>
              </button>
            ))}
          </nav>

          {equipe && (
            <div className="flex min-w-0 flex-col gap-6">
              <Folha className="p-5 sm:p-6">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="min-w-0">
                    <h2 className="text-2xl font-extrabold">{equipe.nome}</h2>
                    {equipe.descricao && <p className="mt-1 max-w-[60ch] text-tinta-2">{equipe.descricao}</p>}
                  </div>
                  {souAdmin && (
                    <div className="flex gap-1">
                      <button onClick={() => { setEditandoEquipe(true); setFormEquipe({ nome: equipe.nome, descricao: equipe.descricao ?? "" }); }}
                        aria-label={`Editar ${equipe.nome}`} className="grid size-11 place-items-center rounded-controle text-tinta-2 hover:bg-mesa hover:text-tinta">
                        <Pencil aria-hidden className="size-5" />
                      </button>
                      <button onClick={() => removerEquipe(equipe)} aria-label={`Excluir ${equipe.nome}`}
                        className="grid size-11 place-items-center rounded-controle text-tinta-2 hover:bg-erro-fundo hover:text-erro">
                        <Trash2 aria-hidden className="size-5" />
                      </button>
                    </div>
                  )}
                </div>

                <h3 className="mt-5 font-bold">Membros</h3>
                {escolhidos ? (
                  <fieldset className="mt-2">
                    <legend className="sr-only">Quem faz parte de {equipe.nome}</legend>
                    <div className="grid gap-1 sm:grid-cols-2">
                      {membros.map((m) => (
                        <label key={m.usuarioId} className="flex min-h-11 cursor-pointer items-center gap-3 rounded-controle px-2 hover:bg-mesa">
                          <input type="checkbox" className="size-5 accent-[var(--evento)]" checked={escolhidos.includes(m.usuarioId)}
                            onChange={(e) => setEscolhidos(e.target.checked ? [...escolhidos, m.usuarioId] : escolhidos.filter((x) => x !== m.usuarioId))} />
                          <span>{m.nome}</span>
                        </label>
                      ))}
                    </div>
                    <p className="mt-2 text-[15px] text-tinta-2">Só aparece quem já está na organização do evento (aba Organização).</p>
                    <div className="mt-3 flex gap-2">
                      <Botao onClick={salvarMembros} carregando={enviando}>Salvar membros</Botao>
                      <Botao variante="discreto" onClick={() => setEscolhidos(null)}>Cancelar</Botao>
                    </div>
                  </fieldset>
                ) : (
                  <div className="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1">
                    <p className="text-tinta-2">{equipe.membros.length > 0 ? equipe.membros.map((m) => m.nome).join(", ") : "Ninguém ainda."}</p>
                    {souAdmin && (
                      <Botao variante="discreto" onClick={() => setEscolhidos(equipe.membros.map((m) => m.id))}>Escolher membros</Botao>
                    )}
                  </div>
                )}
              </Folha>

              <div className="grid gap-6 md:grid-cols-2">
                {COLUNAS.map(({ tipo, titulo, icone: Icone, vazio, placeholder }) => {
                  const itens = notas.filter((n) => n.tipo === tipo);
                  return (
                    <section key={tipo} aria-labelledby={f(tipo)} className="flex flex-col gap-3">
                      <h3 id={f(tipo)} className="flex items-center gap-2 text-xl font-extrabold">
                        <Icone aria-hidden className="size-5" /> {titulo}
                      </h3>
                      <ul className="flex flex-col divide-y divide-linha rounded-cracha bg-cracha shadow-leve">
                        {itens.length === 0 && <li className="p-4 text-tinta-2">{vazio}</li>}
                        {itens.map((n) => (
                          <li key={n.id} className="flex items-start gap-3 p-3">
                            {tipo === "TAREFA" && (
                              <input type="checkbox" aria-label={`Concluída: ${n.texto}`} className="mt-2.5 size-5 shrink-0 accent-[var(--evento)]"
                                checked={n.concluida} disabled={!podeEscrever} onChange={() => alternarConcluida(n)} />
                            )}
                            <div className="min-w-0 flex-1 py-1.5">
                              <p className={`whitespace-pre-line break-words ${n.concluida ? "text-tinta-3 line-through" : ""}`}>{n.texto}</p>
                              {n.autor && <p className="text-[14px] text-tinta-3">{n.autor.nome}</p>}
                            </div>
                            {podeEscrever && (
                              <button onClick={() => removerNota(n)} aria-label={`Excluir: ${n.texto}`}
                                className="grid size-11 shrink-0 place-items-center rounded-controle text-tinta-3 hover:bg-erro-fundo hover:text-erro">
                                <Trash2 aria-hidden className="size-4.5" />
                              </button>
                            )}
                          </li>
                        ))}
                      </ul>
                      {podeEscrever && (
                        <form onSubmit={adicionarNota(tipo)} className="flex gap-2">
                          <label htmlFor={f(`nova-${tipo}`)} className="sr-only">Adicionar em {titulo}</label>
                          <input id={f(`nova-${tipo}`)} required maxLength={2000} className={estiloEntrada} placeholder={placeholder}
                            value={rascunho[tipo]} onChange={(e) => setRascunho((r) => ({ ...r, [tipo]: e.target.value }))} />
                          <Botao type="submit" variante="secundario" aria-label={`Adicionar em ${titulo}`} disabled={enviando}>
                            <Plus aria-hidden className="size-5" />
                          </Botao>
                        </form>
                      )}
                    </section>
                  );
                })}
              </div>
              {!podeEscrever && (
                <p className="text-[15px] text-tinta-2">Só a administração do evento e os membros desta equipe escrevem neste quadro.</p>
              )}
            </div>
          )}
        </div>
      )}
    </Pagina>
  );
}
