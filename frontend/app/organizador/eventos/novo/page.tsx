"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { Plus, X } from "lucide-react";
import type { Evento, EventoForm } from "../../../types";
import FormularioEvento, { corpoDoEvento, EVENTO_VAZIO } from "../../../components/FormularioEvento";
import { api, mensagemDe } from "../../../lib/api";
import { useExigirLogin } from "../../../lib/useAreaDoOrganizador";
import { Aviso, Botao, estiloEntrada, Folha, LinkVoltar, Pagina, TituloPagina } from "../../../components/ui";

type CriterioNovo = { campo: string; obrigatorio: boolean };

export default function NovoEventoPage() {
  useExigirLogin("/organizador/eventos/novo");
  const router = useRouter();
  const [criterios, setCriterios] = useState<CriterioNovo[]>([]);
  const [erro, setErro] = useState("");

  function atualizar(indice: number, mudancas: Partial<CriterioNovo>) {
    setCriterios(criterios.map((c, i) => (i === indice ? { ...c, ...mudancas } : c)));
  }

  async function criar(form: EventoForm) {
    setErro("");
    let evento: Evento;
    try {
      evento = await api<Evento>("/eventos", { method: "POST", body: JSON.stringify(corpoDoEvento(form)) });
    } catch (e) {
      setErro(mensagemDe(e));
      return;
    }
    for (const criterio of criterios.filter((c) => c.campo.trim())) {
      try {
        await api(`/eventos/${evento.id}/criterios`, { method: "POST", body: JSON.stringify(criterio) });
      } catch (e) {
        setErro(`O evento foi criado, mas a pergunta "${criterio.campo}" não foi salva: ${mensagemDe(e)}`);
        return;
      }
    }
    router.push("/organizador/eventos");
  }

  return (
    <Pagina estreita className="max-w-2xl">
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-4">
        <TituloPagina>Criar evento</TituloPagina>
      </div>
      {erro && <div className="mb-6"><Aviso>{erro}</Aviso></div>}
      <FormularioEvento inicial={EVENTO_VAZIO} rotuloEnviar="Criar evento" onEnviar={criar}>
        <Folha className="flex flex-col gap-4 p-5 sm:p-6">
          <div>
            <h2 className="text-xl font-extrabold">Perguntas da inscrição</h2>
            <p className="mt-1 text-tinta-2">Além de nome, CPF e celular. Ex.: tamanho da camiseta, restrição alimentar.</p>
          </div>
          {criterios.map((criterio, indice) => (
            <div key={indice} className="flex flex-col gap-2 rounded-controle bg-mesa p-3 sm:flex-row sm:items-center">
              <input aria-label={`Pergunta ${indice + 1}`} maxLength={100} placeholder="Escreva a pergunta" className={estiloEntrada}
                value={criterio.campo} onChange={(e) => atualizar(indice, { campo: e.target.value })} />
              <label className="flex min-h-11 shrink-0 items-center gap-2 px-1">
                <input type="checkbox" className="size-5" checked={criterio.obrigatorio}
                  onChange={(e) => atualizar(indice, { obrigatorio: e.target.checked })} />
                Obrigatória
              </label>
              <button type="button" aria-label="Remover pergunta" onClick={() => setCriterios(criterios.filter((_, i) => i !== indice))}
                className="grid size-11 shrink-0 place-items-center rounded-controle text-tinta-2 hover:bg-cracha hover:text-erro">
                <X aria-hidden className="size-5" />
              </button>
            </div>
          ))}
          <Botao type="button" variante="secundario" className="self-start"
            onClick={() => setCriterios([...criterios, { campo: "", obrigatorio: false }])}>
            <Plus aria-hidden className="size-5" /> Adicionar pergunta
          </Botao>
        </Folha>
      </FormularioEvento>
    </Pagina>
  );
}
