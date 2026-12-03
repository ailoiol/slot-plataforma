"use client";

import { useEffect, useId, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { Plus, Trash2 } from "lucide-react";
import type { Criterio, Evento, EventoForm } from "../../../../types";
import FormularioEvento, { corpoDoEvento } from "../../../../components/FormularioEvento";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { api, mensagemDe } from "../../../../lib/api";
import { COR_PADRAO } from "../../../../lib/cor";
import { paraInputData } from "../../../../lib/formato";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import { Aviso, Botao, Carregando, estiloEntrada, Folha, LinkVoltar, Pagina, TituloPagina } from "../../../../components/ui";

function paraFormulario(e: Evento): EventoForm {
  return {
    titulo: e.titulo,
    descricao: e.descricao ?? "",
    slug: e.slug,
    dataInicio: paraInputData(e.dataInicio),
    dataFim: paraInputData(e.dataFim),
    localNome: e.localNome ?? "",
    localEndereco: e.localEndereco ?? "",
    capaUrl: e.capaUrl ?? "",
    corDestaque: e.corDestaque ?? COR_PADRAO,
    inscricoesInicio: paraInputData(e.inscricoesInicio),
    inscricoesFim: paraInputData(e.inscricoesFim),
    vagasTotais: String(e.vagasTotais),
  };
}

export default function EditarEventoPage() {
  const params = useParams<{ id: string }>();
  const eventoId = Number(params.id);
  useExigirLogin(`/organizador/eventos/${eventoId}/editar`);
  const router = useRouter();
  const idCampo = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [criterios, setCriterios] = useState<Criterio[]>([]);
  const [nova, setNova] = useState({ campo: "", obrigatorio: false });
  const [erro, setErro] = useState("");
  const [confirmarCancelamento, setConfirmarCancelamento] = useState(false);
  const [cancelando, setCancelando] = useState(false);

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([api<Evento>(`/eventos/${eventoId}`), api<Criterio[]>(`/eventos/${eventoId}/criterios`)])
      .then(([e, c]) => {
        setEvento(e);
        setCriterios(c);
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId]);

  async function salvar(form: EventoForm) {
    setErro("");
    try {
      await api(`/eventos/${eventoId}`, { method: "PUT", body: JSON.stringify(corpoDoEvento(form)) });
      router.push("/organizador/eventos");
    } catch (e) {
      setErro(mensagemDe(e));
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }

  async function adicionarPergunta() {
    if (!nova.campo.trim()) return;
    setErro("");
    try {
      const criada = await api<Criterio>(`/eventos/${eventoId}/criterios`, { method: "POST", body: JSON.stringify(nova) });
      setCriterios([...criterios, criada]);
      setNova({ campo: "", obrigatorio: false });
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  async function removerPergunta(id: number) {
    setErro("");
    try {
      await api(`/eventos/${eventoId}/criterios/${id}`, { method: "DELETE" });
      setCriterios(criterios.filter((c) => c.id !== id));
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  async function cancelarEvento() {
    setErro("");
    setCancelando(true);
    try {
      await api(`/eventos/${eventoId}/cancelar`, { method: "POST" });
      router.push("/organizador/eventos");
    } catch (e) {
      setErro(mensagemDe(e));
      setCancelando(false);
    }
  }

  if (!evento && !erro) return <Carregando />;

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-4">
        <TituloPagina>{evento?.titulo ?? "Editar evento"}</TituloPagina>
      </div>
      <MenuDoEvento eventoId={eventoId} slug={evento?.slug} />
      {erro && <div className="mb-6"><Aviso>{erro}</Aviso></div>}

      {evento && (
        <div className="max-w-2xl">
          <FormularioEvento inicial={paraFormulario(evento)} vagasMinimas={Math.max(1, evento.vagasOcupadas)}
            rotuloEnviar="Salvar alterações" onEnviar={salvar} />

          <Folha className="mt-10 flex flex-col gap-4 p-5 sm:p-6">
            <h2 className="text-xl font-extrabold">Perguntas da inscrição</h2>
            {criterios.length === 0 && <p className="text-tinta-2">Nenhuma pergunta extra.</p>}
            <ul className="flex flex-col divide-y divide-linha">
              {criterios.map((c) => (
                <li key={c.id} className="flex items-center justify-between gap-3 py-2">
                  <span>
                    {c.campo} <span className="text-tinta-3">{c.obrigatorio ? "· obrigatória" : "· opcional"}</span>
                  </span>
                  <button aria-label={`Remover a pergunta ${c.campo}`} onClick={() => removerPergunta(c.id)}
                    className="grid size-11 shrink-0 place-items-center rounded-controle text-tinta-2 hover:bg-erro-fundo hover:text-erro">
                    <Trash2 aria-hidden className="size-5" />
                  </button>
                </li>
              ))}
            </ul>
            <div className="flex flex-col gap-2 rounded-controle bg-mesa p-3 sm:flex-row sm:items-center">
              <input id={`${idCampo}-nova`} aria-label="Nova pergunta" maxLength={100} placeholder="Nova pergunta" className={estiloEntrada}
                value={nova.campo} onChange={(e) => setNova({ ...nova, campo: e.target.value })} />
              <label className="flex min-h-11 shrink-0 items-center gap-2 px-1">
                <input type="checkbox" className="size-5" checked={nova.obrigatorio}
                  onChange={(e) => setNova({ ...nova, obrigatorio: e.target.checked })} />
                Obrigatória
              </label>
              <Botao type="button" variante="secundario" onClick={adicionarPergunta} className="shrink-0">
                <Plus aria-hidden className="size-5" /> Adicionar
              </Botao>
            </div>
          </Folha>

          <Folha className="mt-10 flex flex-col gap-3 p-5 ring-1 ring-erro/30 sm:p-6">
            <h2 className="text-xl font-extrabold">Cancelar evento</h2>
            <p className="text-tinta-2">
              Todas as {evento.vagasOcupadas} inscrições ativas serão canceladas e os crachás deixam de valer. Não dá para desfazer.
            </p>
            {confirmarCancelamento ? (
              <div className="flex flex-wrap gap-2">
                <Botao variante="perigo" carregando={cancelando} onClick={cancelarEvento}>Sim, cancelar o evento</Botao>
                <Botao variante="discreto" onClick={() => setConfirmarCancelamento(false)}>Voltar</Botao>
              </div>
            ) : (
              <Botao variante="perigo" className="self-start" onClick={() => setConfirmarCancelamento(true)}>
                Cancelar evento
              </Botao>
            )}
          </Folha>
        </div>
      )}
    </Pagina>
  );
}
