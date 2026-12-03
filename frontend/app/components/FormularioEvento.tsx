"use client";

import { useId, useState } from "react";
import type { EventoForm } from "../types";
import { COR_PADRAO, estiloDoEvento } from "../lib/cor";
import { Botao, Campo, estiloEntrada, Folha } from "./ui";

export const EVENTO_VAZIO: EventoForm = {
  titulo: "",
  descricao: "",
  slug: "",
  dataInicio: "",
  dataFim: "",
  localNome: "",
  localEndereco: "",
  capaUrl: "",
  corDestaque: COR_PADRAO,
  inscricoesInicio: "",
  inscricoesFim: "",
  vagasTotais: "",
};

/** Converte o formulário no corpo que a API espera (vazio vira null). */
export function corpoDoEvento(form: EventoForm) {
  const ouNulo = (v: string) => (v.trim() === "" ? null : v.trim());
  return {
    titulo: form.titulo,
    descricao: ouNulo(form.descricao),
    slug: ouNulo(form.slug),
    dataInicio: form.dataInicio,
    dataFim: form.dataFim,
    localNome: ouNulo(form.localNome),
    localEndereco: ouNulo(form.localEndereco),
    capaUrl: ouNulo(form.capaUrl),
    corDestaque: ouNulo(form.corDestaque),
    inscricoesInicio: ouNulo(form.inscricoesInicio),
    inscricoesFim: ouNulo(form.inscricoesFim),
    vagasTotais: Number(form.vagasTotais),
  };
}

function Secao({ titulo, children }: { titulo: string; children: React.ReactNode }) {
  return (
    <Folha className="flex flex-col gap-5 p-5 sm:p-6">
      <h2 className="text-xl font-extrabold">{titulo}</h2>
      {children}
    </Folha>
  );
}

export default function FormularioEvento({
  inicial,
  vagasMinimas = 1,
  rotuloEnviar,
  onEnviar,
  children,
}: {
  inicial: EventoForm;
  vagasMinimas?: number;
  rotuloEnviar: string;
  onEnviar: (form: EventoForm) => Promise<void>;
  children?: React.ReactNode;
}) {
  const id = useId();
  const [form, setForm] = useState(inicial);
  const [enviando, setEnviando] = useState(false);

  function campo(nome: keyof EventoForm) {
    return {
      id: `${id}-${nome}`,
      value: form[nome],
      onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => setForm({ ...form, [nome]: e.target.value }),
    };
  }
  const f = (nome: keyof EventoForm) => `${id}-${nome}`;

  async function enviar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setEnviando(true);
    try {
      await onEnviar(form);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form onSubmit={enviar} className="flex flex-col gap-6">
      <Secao titulo="O evento">
        <Campo htmlFor={f("titulo")} rotulo="Nome do evento" obrigatorio>
          <input required maxLength={150} className={estiloEntrada} {...campo("titulo")} />
        </Campo>
        <Campo htmlFor={f("descricao")} rotulo="Descrição" dica="Aparece na página pública do evento.">
          <textarea rows={4} className={`${estiloEntrada} py-3`} {...campo("descricao")} />
        </Campo>
        <Campo htmlFor={f("slug")} rotulo="Endereço da página" dica="Ex.: encontro-2027. Em branco, é gerado a partir do nome.">
          <input className={estiloEntrada} pattern="[a-z0-9]+(-[a-z0-9]+)*" {...campo("slug")} />
        </Campo>
      </Secao>

      <Secao titulo="Datas e vagas">
        <div className="grid gap-5 sm:grid-cols-2">
          <Campo htmlFor={f("dataInicio")} rotulo="Começa em" obrigatorio>
            <input type="datetime-local" required className={estiloEntrada} {...campo("dataInicio")} />
          </Campo>
          <Campo htmlFor={f("dataFim")} rotulo="Termina em" obrigatorio>
            <input type="datetime-local" required className={estiloEntrada} {...campo("dataFim")} />
          </Campo>
          <Campo htmlFor={f("inscricoesInicio")} rotulo="Inscrições abrem" dica="Em branco: abertas desde já.">
            <input type="datetime-local" className={estiloEntrada} {...campo("inscricoesInicio")} />
          </Campo>
          <Campo htmlFor={f("inscricoesFim")} rotulo="Inscrições fecham" dica="Em branco: até o início do evento.">
            <input type="datetime-local" className={estiloEntrada} {...campo("inscricoesFim")} />
          </Campo>
        </div>
        <Campo htmlFor={f("vagasTotais")} rotulo="Total de vagas" obrigatorio>
          <input type="number" required min={vagasMinimas} className={`${estiloEntrada} max-w-48`} {...campo("vagasTotais")} />
        </Campo>
      </Secao>

      <Secao titulo="Local">
        <Campo htmlFor={f("localNome")} rotulo="Nome do local">
          <input className={estiloEntrada} placeholder="Ex.: Centro de Convenções" {...campo("localNome")} />
        </Campo>
        <Campo htmlFor={f("localEndereco")} rotulo="Endereço">
          <input className={estiloEntrada} {...campo("localEndereco")} />
        </Campo>
      </Secao>

      <Secao titulo="Aparência">
        <div className="grid gap-5 sm:grid-cols-[auto_1fr] sm:items-start">
          <Campo htmlFor={f("corDestaque")} rotulo="Cor do evento" dica="Cordão do crachá e botões.">
            <input type="color" className="h-12 w-24 cursor-pointer rounded-controle bg-cracha p-1 ring-1 ring-inset ring-linha" {...campo("corDestaque")} />
          </Campo>
          <div style={estiloDoEvento(form.corDestaque)} aria-hidden className="overflow-hidden rounded-controle ring-1 ring-linha sm:mt-8">
            <div className="bg-evento px-4 py-2.5 font-titulo text-[14px] font-extrabold uppercase tracking-[0.08em] text-sobre-evento">
              {form.titulo || "Nome do evento"}
            </div>
          </div>
        </div>
        <Campo htmlFor={f("capaUrl")} rotulo="Imagem de capa (link https)">
          <input type="url" className={estiloEntrada} placeholder="https://..." {...campo("capaUrl")} />
        </Campo>
      </Secao>

      {children}

      <Botao type="submit" carregando={enviando} className="self-start">
        {enviando ? "Salvando..." : rotuloEnviar}
      </Botao>
    </form>
  );
}
