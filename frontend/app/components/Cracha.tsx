import type { ReactNode } from "react";
import type { Evento } from "../types";
import { estiloDoEvento } from "../lib/cor";
import { diasDoEvento, periodoCurto } from "../lib/formato";
import QrCode from "./QrCode";

/**
 * O crachá do participante: furo de prender, faixa na cor do evento, nome, QR e a
 * tira com os dias do evento (o dia de hoje fica na cor do evento e escrito "hoje"). Cancelado, perde a cor e o QR.
 * `cordao` controla o comprimento do cordão acima do crachá, em px.
 */
export default function Cracha({
  evento,
  nome,
  codigo,
  inscritoPor,
  cancelada,
  mostrarEvento = true,
  cordao = 32,
  rodape,
}: {
  evento: Pick<Evento, "titulo" | "dataInicio" | "dataFim" | "corDestaque">;
  nome: string;
  codigo: string;
  inscritoPor?: string;
  cancelada?: boolean;
  mostrarEvento?: boolean;
  cordao?: number;
  rodape?: ReactNode;
}) {
  const dias = diasDoEvento(evento);
  const hoje = new Date().toISOString().slice(0, 10);
  return (
    <article
      style={estiloDoEvento(cancelada ? "#6b6d75" : evento.corDestaque)}
      aria-label={`Crachá de ${nome}`}
      className="flex w-full flex-col items-center"
    >
      <div
        aria-hidden
        style={{ height: cordao }}
        className="w-14 bg-[repeating-linear-gradient(90deg,var(--evento)_0_8px,color-mix(in_srgb,var(--evento)_82%,white)_8px_16px)]"
      />
      <div className="-mt-2 w-full overflow-hidden rounded-cracha bg-cracha shadow-cracha">
        <div aria-hidden className="mx-auto mt-3.5 h-2.5 w-14 rounded-full bg-mesa shadow-[inset_0_1px_2px_rgb(0_0_0/0.18)]" />
        <div className="mt-3.5 bg-evento px-5 py-2.5 font-titulo text-[14px] font-extrabold uppercase tracking-[0.08em] text-sobre-evento">
          {cancelada ? "Inscrição cancelada" : `Participante · ${periodoCurto(evento)}`}
        </div>
        <div className="flex flex-col items-center px-4 pb-5 pt-4 text-center sm:px-5 sm:pb-6 sm:pt-5">
          <p className="font-titulo text-[1.75rem] font-extrabold leading-[1.05] tracking-[-0.02em] [overflow-wrap:anywhere] sm:text-[2rem]">{nome}</p>
          {mostrarEvento && <p className="mt-1 text-tinta-2">{evento.titulo}</p>}
          {inscritoPor && <p className="text-[15px] text-tinta-3">Inscrição feita por {inscritoPor}</p>}

          {cancelada ? (
            <p className="mt-6 max-w-[30ch] text-tinta-2">Este crachá não dá mais acesso ao evento.</p>
          ) : (
            <div className="mt-4 rounded-controle bg-white p-3 ring-1 ring-linha sm:mt-5">
              <QrCode valor={codigo} rotulo={`QR Code de entrada de ${nome}`} tamanho={196} />
            </div>
          )}

          {!cancelada && dias.length > 1 && (
            <ul aria-label="Dias do evento" className="mt-4 flex flex-wrap justify-center gap-1">
              {dias.map((d) => {
                const ehHoje = d.chave === hoje;
                return (
                  <li
                    key={d.chave}
                    aria-current={ehHoje ? "date" : undefined}
                    className="flex w-11 flex-col items-center rounded-controle bg-mesa py-1 font-titulo text-[14px] font-semibold uppercase leading-tight text-tinta-2 aria-[current=date]:bg-evento aria-[current=date]:text-sobre-evento"
                  >
                    {ehHoje ? "hoje" : d.rotulo}
                    <span className="text-[16px] font-extrabold">{d.numero}</span>
                  </li>
                );
              })}
            </ul>
          )}
          {rodape}
        </div>
      </div>
    </article>
  );
}
