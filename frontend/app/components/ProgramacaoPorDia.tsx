"use client";

import { useState } from "react";
import { Clock, MapPin, UserRound } from "lucide-react";
import type { Sessao } from "../types";
import { agruparPorDia, formatarDiaLongo, formatarHora } from "../lib/formato";

/**
 * Programação pública em abas por dia. Abre no dia de hoje quando o evento está
 * acontecendo; senão, no primeiro dia.
 */
export default function ProgramacaoPorDia({ sessoes }: { sessoes: Sessao[] }) {
  const grupos = agruparPorDia(sessoes, (s) => s.inicio);
  const dias = [...grupos.keys()];
  const hoje = new Date().toISOString().slice(0, 10);
  const [dia, setDia] = useState(dias.includes(hoje) ? hoje : dias[0]);

  if (dias.length === 0) {
    return <p className="text-tinta-2">A programação ainda não foi publicada.</p>;
  }

  const doDia = grupos.get(dia) ?? [];

  return (
    <div>
      {dias.length > 1 && (
        <div role="tablist" aria-label="Dias do evento" className="mb-4 flex gap-2 overflow-x-auto pb-1">
          {dias.map((d) => (
            <button
              key={d}
              role="tab"
              aria-selected={d === dia}
              onClick={() => setDia(d)}
              className="min-h-11 shrink-0 rounded-controle bg-cracha px-4 font-bold text-tinta-2 shadow-leve aria-selected:bg-tinta aria-selected:text-white"
            >
              {d === hoje ? "Hoje" : formatarDiaLongo(`${d}T12:00:00`).split(",")[0]}{" "}
              <span className="font-normal">{Number(d.slice(8, 10))}</span>
            </button>
          ))}
        </div>
      )}
      <h3 className="mb-3 text-lg font-extrabold first-letter:uppercase">{formatarDiaLongo(`${dia}T12:00:00`)}</h3>
      <ol className="flex flex-col divide-y divide-linha rounded-cracha bg-cracha shadow-leve">
        {doDia.map((s) => (
          <li key={s.id} className="grid grid-cols-[4.5rem_1fr] gap-3 p-4">
            <time dateTime={s.inicio} className="font-titulo text-lg font-extrabold tabular-nums">
              {formatarHora(s.inicio)}
            </time>
            <div>
              <p className="font-bold">{s.titulo}</p>
              {s.descricao && <p className="mt-1 text-tinta-2">{s.descricao}</p>}
              <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-[15px] text-tinta-2">
                <span className="flex items-center gap-1.5">
                  <Clock aria-hidden className="size-4" /> até {formatarHora(s.fim)}
                </span>
                {s.local && (
                  <span className="flex items-center gap-1.5">
                    <MapPin aria-hidden className="size-4" /> {s.local}
                  </span>
                )}
                {(s.palestrantes || s.responsavel) && (
                  <span className="flex items-center gap-1.5">
                    <UserRound aria-hidden className="size-4" /> {s.palestrantes ?? s.responsavel}
                  </span>
                )}
              </div>
            </div>
          </li>
        ))}
      </ol>
    </div>
  );
}
