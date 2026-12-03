import { Suspense } from "react";
import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { CalendarDays, Clock, MapPin, Users } from "lucide-react";
import type { Evento, Sessao } from "../../types";
import ProgramacaoPorDia from "../../components/ProgramacaoPorDia";
import BotaoInscrever from "../../components/BotaoInscrever";
import { apiPublica } from "../../lib/api";
import { estiloDoEvento } from "../../lib/cor";
import { formatarHora, periodoCurto, ROTULO_STATUS, rotuloVagas, TOM_STATUS } from "../../lib/formato";
import { Carregando, Selo } from "../../components/ui";

type Props = { params: Promise<{ slug: string }> };

async function buscar(slug: string) {
  return apiPublica<Evento>(`/eventos/slug/${encodeURIComponent(slug)}`);
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const evento = await buscar((await params).slug);
  return evento ? { title: evento.titulo, description: evento.descricao ?? undefined } : {};
}

export default function EventoPage({ params }: Props) {
  return (
    <Suspense fallback={<Carregando texto="Carregando evento..." />}>
      <PaginaDoEvento params={params} />
    </Suspense>
  );
}

function linkDoMapa(evento: Evento) {
  const busca = [evento.localNome, evento.localEndereco].filter(Boolean).join(", ");
  return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(busca)}`;
}

async function PaginaDoEvento({ params }: Props) {
  const evento = await buscar((await params).slug);
  if (!evento) notFound();
  const sessoes = (await apiPublica<Sessao[]>(`/eventos/${evento.id}/sessoes`)) ?? [];

  const inicio = new Date(evento.dataInicio);
  const fim = new Date(evento.dataFim);
  const variosDias = inicio.toDateString() !== fim.toDateString();

  return (
    <main style={estiloDoEvento(evento.corDestaque)} className="flex-1">
      {/* Cabeça do evento: a faixa do crachá em tamanho de página */}
      <section className={`relative overflow-hidden bg-evento ${evento.capaUrl ? "text-white" : "text-sobre-evento"}`}>
        {evento.capaUrl && (
          <>
            {/* eslint-disable-next-line @next/next/no-img-element -- capa vem de URL externa definida pelo organizador */}
            <img src={evento.capaUrl} alt="" className="absolute inset-0 h-full w-full object-cover" />
            <div aria-hidden className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/35 to-black/10" />
          </>
        )}
        <div className="relative mx-auto max-w-6xl px-4 pb-24 pt-10 sm:px-6 sm:pb-28 sm:pt-16">
          <h1 className="max-w-[18ch] text-[2.6rem] font-extrabold leading-[1.02] tracking-[-0.03em] sm:text-[4.25rem]">
            {evento.titulo}
          </h1>
          <p className="mt-4 font-titulo text-[19px] font-semibold opacity-95">
            {periodoCurto(evento)}
            {evento.localNome && <span className="max-lg:hidden"> · {evento.localNome}</span>}
          </p>
        </div>
      </section>

      <div className="mx-auto grid max-w-6xl gap-8 px-4 pb-28 sm:px-6 lg:grid-cols-[1fr_380px]">
        {/* Crachá de inscrição: sobe sobre a faixa */}
        <aside className="relative z-10 -mt-16 lg:order-2">
          <div className="rounded-cracha bg-cracha p-6 shadow-cracha lg:sticky lg:top-24">
            <div aria-hidden className="mx-auto -mt-2 mb-5 h-2.5 w-14 rounded-full bg-mesa shadow-[inset_0_1px_2px_rgb(0_0_0/0.18)]" />
            <Selo tom={TOM_STATUS[evento.status]}>{ROTULO_STATUS[evento.status]}</Selo>
            <div className="mt-5 max-lg:hidden">
              <BotaoInscrever slug={evento.slug} aberto={evento.inscricoesAbertas} status={evento.status} />
            </div>
            <dl className="mt-6 flex flex-col gap-4">
              <Dado icone={CalendarDays} rotulo="Quando">
                {variosDias ? `${periodoCurto(evento)} (${diasEntre(inicio, fim)} dias)` : periodoCurto(evento)}
              </Dado>
              <Dado icone={Clock} rotulo="Horário">
                Começa às {formatarHora(evento.dataInicio)}
                {variosDias ? ` do primeiro dia` : ` · termina às ${formatarHora(evento.dataFim)}`}
              </Dado>
              {evento.localNome && (
                <Dado icone={MapPin} rotulo="Onde">
                  {evento.localNome}
                  {evento.localEndereco && <span className="block text-tinta-2">{evento.localEndereco}</span>}
                  <a href={linkDoMapa(evento)} target="_blank" rel="noopener noreferrer" className="mt-1 block w-fit font-bold text-tinta">
                    Abrir no mapa
                  </a>
                </Dado>
              )}
              <Dado icone={Users} rotulo="Vagas">
                {rotuloVagas(evento)}
              </Dado>
            </dl>
          </div>
        </aside>

        <article className="lg:order-1 lg:pt-12">
          <h2 className="text-[1.6rem] font-extrabold">Sobre o evento</h2>
          {evento.descricao ? (
            <p className="mt-3 max-w-[65ch] whitespace-pre-line text-[18px] leading-relaxed text-tinta-2">{evento.descricao}</p>
          ) : (
            <p className="mt-3 text-tinta-2">A organização ainda não publicou a descrição.</p>
          )}
          {sessoes.length > 0 && (
            <section className="mt-10" aria-labelledby="programacao">
              <h2 id="programacao" className="mb-4 text-[1.6rem] font-extrabold">Programação</h2>
              <ProgramacaoPorDia sessoes={sessoes} />
            </section>
          )}
          <h2 className="mt-10 text-[1.6rem] font-extrabold">Organização</h2>
          <p className="mt-3 text-tinta-2">{evento.organizador.nome}</p>
        </article>
      </div>

      {/* No celular, a ação fica sempre à mão */}
      <div className="fixed inset-x-0 bottom-0 z-10 border-t border-linha bg-cracha/95 p-3 backdrop-blur-md lg:hidden">
        <BotaoInscrever slug={evento.slug} aberto={evento.inscricoesAbertas} status={evento.status} />
      </div>
    </main>
  );
}

function diasEntre(inicio: Date, fim: Date) {
  const a = new Date(inicio.toDateString()).getTime();
  const b = new Date(fim.toDateString()).getTime();
  return Math.round((b - a) / 86_400_000) + 1;
}

function Dado({ icone: Icone, rotulo, children }: { icone: typeof MapPin; rotulo: string; children: React.ReactNode }) {
  return (
    <div className="flex gap-3">
      <Icone aria-hidden className="mt-0.5 size-5 shrink-0 text-tinta-2" />
      <div>
        <dt className="text-[14px] font-bold uppercase tracking-[0.06em] text-tinta-3">{rotulo}</dt>
        <dd>{children}</dd>
      </div>
    </div>
  );
}
