import { Suspense } from "react";
import { notFound } from "next/navigation";
import type { Evento, Sessao } from "../../../types";
import { apiPublica } from "../../../lib/api";
import { estiloDoEvento } from "../../../lib/cor";
import { periodoCurto } from "../../../lib/formato";
import ProgramacaoPorDia from "../../../components/ProgramacaoPorDia";
import { Carregando, LinkVoltar, Pagina } from "../../../components/ui";

type Props = { params: Promise<{ slug: string }> };

/** Programação do evento para consulta rápida no celular durante o evento. */
export default function ProgramacaoPage({ params }: Props) {
  return (
    <Suspense fallback={<Carregando texto="Carregando programação..." />}>
      <Conteudo params={params} />
    </Suspense>
  );
}

async function Conteudo({ params }: Props) {
  const { slug } = await params;
  const evento = await apiPublica<Evento>(`/eventos/slug/${encodeURIComponent(slug)}`);
  if (!evento) notFound();
  const sessoes = (await apiPublica<Sessao[]>(`/eventos/${evento.id}/sessoes`)) ?? [];
  return (
    <Pagina estreita>
      <div style={estiloDoEvento(evento.corDestaque)}>
        <LinkVoltar href={`/eventos/${slug}`}>{evento.titulo}</LinkVoltar>
        <h1 className="mt-3 text-[2rem] font-extrabold leading-tight">Programação</h1>
        <p className="mb-6 mt-1 text-tinta-2">{periodoCurto(evento)}</p>
        <ProgramacaoPorDia sessoes={sessoes} />
      </div>
    </Pagina>
  );
}
