import { Suspense } from "react";
import Link from "next/link";
import { ArrowRight, MapPin, Users } from "lucide-react";
import type { Evento } from "../types";
import { apiPublica } from "../lib/api";
import { estiloDoEvento } from "../lib/cor";
import { periodoCurto, ROTULO_STATUS, rotuloVagas, TOM_STATUS } from "../lib/formato";
import { Carregando, Pagina, Selo, TituloPagina, Vazio } from "../components/ui";

export default function EventosPage() {
  return (
    <Suspense fallback={<Carregando texto="Carregando eventos..." />}>
      <Mural />
    </Suspense>
  );
}

async function Mural() {
  const eventos = (await apiPublica<Evento[]>("/eventos")) ?? [];
  const visiveis = eventos.filter((e) => e.status !== "ENCERRADO");

  return (
    <Pagina>
      <TituloPagina descricao="Escolha um evento para ver a programação e fazer a inscrição.">Eventos</TituloPagina>
      {visiveis.length === 0 ? (
        <Vazio titulo="Nenhum evento por aqui ainda">Quando um evento abrir inscrições, ele aparece nesta página.</Vazio>
      ) : (
        <ul className="grid gap-6 md:grid-cols-2">
          {visiveis.map((evento) => (
            <li key={evento.id} style={estiloDoEvento(evento.corDestaque)}>
              <Link
                href={`/eventos/${evento.slug}`}
                className="group flex h-full flex-col overflow-hidden rounded-cracha bg-cracha text-tinta no-underline shadow-leve transition-shadow duration-200 hover:shadow-cracha"
              >
                <div className="flex items-center justify-between gap-3 bg-evento px-5 py-3 font-titulo text-[14px] font-extrabold uppercase tracking-[0.08em] text-sobre-evento">
                  <span>{periodoCurto(evento)}</span>
                  <ArrowRight aria-hidden className="size-5 transition-transform duration-200 group-hover:translate-x-1" />
                </div>
                <div className="flex flex-1 flex-col gap-3 p-5">
                  <h2 className="text-[1.6rem] font-extrabold leading-tight">{evento.titulo}</h2>
                  {evento.descricao && <p className="line-clamp-2 text-tinta-2">{evento.descricao}</p>}
                  <div className="mt-auto flex flex-col gap-1.5 pt-2 text-tinta-2">
                    {evento.localNome && (
                      <span className="flex items-center gap-2">
                        <MapPin aria-hidden className="size-4.5 shrink-0" /> {evento.localNome}
                      </span>
                    )}
                    <span className="flex items-center gap-2">
                      <Users aria-hidden className="size-4.5 shrink-0" /> {rotuloVagas(evento)}
                    </span>
                  </div>
                  <div className="pt-1">
                    <Selo tom={TOM_STATUS[evento.status]}>{ROTULO_STATUS[evento.status]}</Selo>
                  </div>
                </div>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </Pagina>
  );
}
