"use client";

import { useCallback, useEffect, useId, useState } from "react";
import { useParams } from "next/navigation";
import { AlertTriangle, Pencil, Plus, Trash2 } from "lucide-react";
import type { Evento, Sessao } from "../../../../types";
import { api, mensagemDe } from "../../../../lib/api";
import { agruparPorDia, formatarDiaLongo, formatarHora, paraInputData } from "../../../../lib/formato";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { Aviso, Botao, Campo, Carregando, estiloEntrada, Folha, LinkVoltar, Pagina, TituloPagina, Vazio } from "../../../../components/ui";

type Form = {
  titulo: string; descricao: string; inicio: string; fim: string; local: string;
  categoria: string; responsavel: string; palestrantes: string; observacoesInternas: string;
};
const VAZIO: Form = { titulo: "", descricao: "", inicio: "", fim: "", local: "", categoria: "", responsavel: "", palestrantes: "", observacoesInternas: "" };

function paraForm(s: Sessao): Form {
  return {
    titulo: s.titulo, descricao: s.descricao ?? "", inicio: paraInputData(s.inicio), fim: paraInputData(s.fim),
    local: s.local ?? "", categoria: s.categoria ?? "", responsavel: s.responsavel ?? "",
    palestrantes: s.palestrantes ?? "", observacoesInternas: s.observacoesInternas ?? "",
  };
}

export default function ProgramacaoDaEquipePage() {
  const { id } = useParams<{ id: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/programacao`);
  const idCampo = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [sessoes, setSessoes] = useState<Sessao[]>([]);
  const [form, setForm] = useState<Form>(VAZIO);
  const [editando, setEditando] = useState<number | null>(null);
  const [aberto, setAberto] = useState(false);
  const [erro, setErro] = useState("");
  const [salvando, setSalvando] = useState(false);
  const [aviso, setAviso] = useState("");

  const carregar = useCallback(async () => {
    const [e, s] = await Promise.all([
      api<Evento>(`/eventos/${eventoId}`),
      api<Sessao[]>(`/eventos/${eventoId}/sessoes/equipe`),
    ]);
    setEvento(e);
    setSessoes(s);
  }, [eventoId]);

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([api<Evento>(`/eventos/${eventoId}`), api<Sessao[]>(`/eventos/${eventoId}/sessoes/equipe`)])
      .then(([e, s]) => {
        setEvento(e);
        setSessoes(s);
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId]);

  function novo() {
    setEditando(null);
    setForm(evento ? { ...VAZIO, inicio: paraInputData(evento.dataInicio), fim: paraInputData(evento.dataInicio) } : VAZIO);
    setAberto(true);
    setAviso("");
  }

  function editar(s: Sessao) {
    setEditando(s.id);
    setForm(paraForm(s));
    setAberto(true);
    setAviso("");
  }

  async function salvar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro("");
    setSalvando(true);
    try {
      const salva = await api<Sessao>(
        editando ? `/eventos/${eventoId}/sessoes/${editando}` : `/eventos/${eventoId}/sessoes`,
        { method: editando ? "PUT" : "POST", body: JSON.stringify(form) },
      );
      await carregar();
      setAberto(false);
      setAviso(salva.conflitos.length > 0
        ? `"${salva.titulo}" foi salva, mas usa a mesma sala que outra atividade no mesmo horário.`
        : `"${salva.titulo}" foi salva.`);
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setSalvando(false);
    }
  }

  async function remover(s: Sessao) {
    if (!confirm(`Excluir "${s.titulo}" da programação?`)) return;
    setErro("");
    try {
      await api(`/eventos/${eventoId}/sessoes/${s.id}`, { method: "DELETE" });
      await carregar();
      setAviso(`"${s.titulo}" foi excluída.`);
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  if (!evento && !erro) return <Carregando texto="Carregando programação..." />;

  const grupos = agruparPorDia(sessoes, (s) => s.inicio);
  const campo = (nome: keyof Form) => ({
    id: `${idCampo}-${nome}`,
    value: form[nome],
    onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => setForm({ ...form, [nome]: e.target.value }),
  });
  const f = (nome: keyof Form) => `${idCampo}-${nome}`;

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-3">
        <TituloPagina acao={!aberto && <Botao onClick={novo}><Plus aria-hidden className="size-5" /> Nova atividade</Botao>}>
          {evento?.titulo ?? "Programação"}
        </TituloPagina>
      </div>
      <MenuDoEvento eventoId={eventoId} slug={evento?.slug} />

      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}
      {aviso && !erro && <div className="mb-4"><Aviso tom={aviso.includes("mesma sala") ? "atencao" : "ok"}>{aviso}</Aviso></div>}

      {aberto && (
        <Folha className="mb-8 p-5 sm:p-6">
          <h2 className="mb-4 text-xl font-extrabold">{editando ? "Editar atividade" : "Nova atividade"}</h2>
          <form onSubmit={salvar} className="grid gap-5 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <Campo htmlFor={f("titulo")} rotulo="Nome da atividade" obrigatorio>
                <input required maxLength={150} className={estiloEntrada} {...campo("titulo")} />
              </Campo>
            </div>
            <Campo htmlFor={f("inicio")} rotulo="Começa" obrigatorio>
              <input type="datetime-local" required className={estiloEntrada} {...campo("inicio")} />
            </Campo>
            <Campo htmlFor={f("fim")} rotulo="Termina" obrigatorio>
              <input type="datetime-local" required className={estiloEntrada} {...campo("fim")} />
            </Campo>
            <Campo htmlFor={f("local")} rotulo="Sala ou local">
              <input maxLength={120} className={estiloEntrada} {...campo("local")} />
            </Campo>
            <Campo htmlFor={f("categoria")} rotulo="Tipo de atividade" dica="Ex.: palestra, oficina, louvor, refeição.">
              <input maxLength={60} className={estiloEntrada} {...campo("categoria")} />
            </Campo>
            <Campo htmlFor={f("palestrantes")} rotulo="Palestrantes ou convidados" dica="Aparece para os participantes.">
              <input maxLength={500} className={estiloEntrada} {...campo("palestrantes")} />
            </Campo>
            <Campo htmlFor={f("responsavel")} rotulo="Responsável pela atividade">
              <input maxLength={150} className={estiloEntrada} {...campo("responsavel")} />
            </Campo>
            <div className="sm:col-span-2">
              <Campo htmlFor={f("descricao")} rotulo="Descrição">
                <textarea rows={3} className={`${estiloEntrada} py-3`} {...campo("descricao")} />
              </Campo>
            </div>
            <div className="sm:col-span-2">
              <Campo htmlFor={f("observacoesInternas")} rotulo="Observações internas" dica="Só a equipe vê. Nunca aparece para participantes.">
                <textarea rows={2} className={`${estiloEntrada} py-3`} {...campo("observacoesInternas")} />
              </Campo>
            </div>
            <div className="flex gap-2 sm:col-span-2">
              <Botao type="submit" carregando={salvando}>{editando ? "Salvar alterações" : "Adicionar à programação"}</Botao>
              <Botao type="button" variante="discreto" onClick={() => setAberto(false)}>Cancelar</Botao>
            </div>
          </form>
        </Folha>
      )}

      {sessoes.length === 0 ? (
        <Vazio titulo="Programação vazia">Adicione as atividades do evento. Elas aparecem na página pública e na área do participante.</Vazio>
      ) : (
        <div className="flex flex-col gap-8">
          {[...grupos.entries()].map(([dia, lista]) => (
            <section key={dia}>
              <h2 className="mb-3 text-xl font-extrabold first-letter:uppercase">{formatarDiaLongo(`${dia}T12:00:00`)}</h2>
              <ul className="flex flex-col divide-y divide-linha rounded-cracha bg-cracha shadow-leve">
                {lista.map((s) => (
                  <li key={s.id} className="grid gap-2 p-4 sm:grid-cols-[8rem_1fr_auto] sm:items-start">
                    <p className="font-titulo font-extrabold tabular-nums">
                      {formatarHora(s.inicio)}–{formatarHora(s.fim)}
                    </p>
                    <div>
                      <p className="font-bold">{s.titulo}</p>
                      <p className="text-[15px] text-tinta-2">
                        {[s.local, s.categoria, s.palestrantes && `com ${s.palestrantes}`, s.responsavel && `resp. ${s.responsavel}`]
                          .filter(Boolean).join(" · ") || "Sem sala definida"}
                      </p>
                      {s.observacoesInternas && <p className="mt-1 text-[15px] text-tinta-3">Interno: {s.observacoesInternas}</p>}
                      {s.conflitos.length > 0 && (
                        <p className="mt-2 flex items-center gap-1.5 text-[15px] font-bold text-atencao-tinta">
                          <AlertTriangle aria-hidden className="size-4" />
                          Mesma sala de: {s.conflitos.map((c) => sessoes.find((x) => x.id === c)?.titulo).join(", ")}
                        </p>
                      )}
                    </div>
                    <div className="flex gap-1">
                      <button onClick={() => editar(s)} aria-label={`Editar ${s.titulo}`} className="grid size-11 place-items-center rounded-controle text-tinta-2 hover:bg-mesa hover:text-tinta">
                        <Pencil aria-hidden className="size-5" />
                      </button>
                      <button onClick={() => remover(s)} aria-label={`Excluir ${s.titulo}`} className="grid size-11 place-items-center rounded-controle text-tinta-2 hover:bg-erro-fundo hover:text-erro">
                        <Trash2 aria-hidden className="size-5" />
                      </button>
                    </div>
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
      )}
    </Pagina>
  );
}
