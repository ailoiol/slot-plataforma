"use client";

import { useRef, useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import type { Inscricao } from "../types";
import Cracha from "./Cracha";
import { Botao } from "./ui";

/**
 * Os crachás das pessoas inscritas pela conta num mesmo evento, como um leque na mão:
 * o próximo crachá aparece na beirada, deslizar ou as setas trocam de pessoa.
 */
export default function CarrosselDeCrachas({
  inscricoes,
  souEu,
  onCancelar,
}: {
  inscricoes: Inscricao[];
  souEu: string;
  onCancelar: (i: Inscricao) => Promise<void>;
}) {
  const trilho = useRef<HTMLDivElement>(null);
  const [atual, setAtual] = useState(0);
  const [confirmando, setConfirmando] = useState(false);
  const [cancelando, setCancelando] = useState(false);
  const varios = inscricoes.length > 1;
  const selecionada = inscricoes[Math.min(atual, inscricoes.length - 1)];

  function irPara(indice: number) {
    const el = trilho.current?.children[indice] as HTMLElement | undefined;
    el?.scrollIntoView({ behavior: "smooth", inline: "center", block: "nearest" });
  }

  function aoRolar() {
    const el = trilho.current;
    if (!el) return;
    const centro = el.scrollLeft + el.clientWidth / 2;
    let maisPerto = 0;
    let menorDistancia = Infinity;
    Array.from(el.children).forEach((filho, i) => {
      const f = filho as HTMLElement;
      const distancia = Math.abs(f.offsetLeft + f.offsetWidth / 2 - centro);
      if (distancia < menorDistancia) {
        menorDistancia = distancia;
        maisPerto = i;
      }
    });
    if (maisPerto !== atual) {
      setAtual(maisPerto);
      setConfirmando(false);
    }
  }

  async function cancelar() {
    if (!selecionada) return;
    setCancelando(true);
    try {
      await onCancelar(selecionada);
      setConfirmando(false);
      setAtual(0);
    } finally {
      setCancelando(false);
    }
  }

  return (
    <div>
      <div
        ref={trilho}
        onScroll={aoRolar}
        className={`flex snap-x snap-mandatory gap-3 overflow-x-auto overscroll-x-contain pb-3 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden ${
          varios ? "-mx-4 px-[7%] sm:mx-0 sm:px-0" : ""
        }`}
      >
        {inscricoes.map((i, indice) => (
          <div
            key={i.id}
            className={`shrink-0 snap-center ${varios ? "w-[86%] sm:w-[384px]" : "w-full"}`}
            aria-hidden={indice !== atual}
            inert={indice !== atual}
          >
            <div className={varios ? "" : "mx-auto max-w-sm"}>
              <Cracha
                evento={i.evento}
                nome={i.nomeParticipante}
                codigo={i.codigo}
                mostrarEvento={false}
                cordao={44}
                inscritoPor={i.nomeParticipante === souEu ? undefined : "você"}
              />
            </div>
          </div>
        ))}
      </div>

      {varios && (
        <div className="flex items-center justify-center gap-4">
          <button
            onClick={() => irPara(Math.max(0, atual - 1))}
            disabled={atual === 0}
            aria-label="Crachá anterior"
            className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40"
          >
            <ChevronLeft aria-hidden className="size-5" />
          </button>
          <p aria-live="polite" className="min-w-[12ch] text-center font-bold text-tinta-2">
            {selecionada?.nomeParticipante.split(" ")[0]} · {atual + 1} de {inscricoes.length}
          </p>
          <button
            onClick={() => irPara(Math.min(inscricoes.length - 1, atual + 1))}
            disabled={atual === inscricoes.length - 1}
            aria-label="Próximo crachá"
            className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40"
          >
            <ChevronRight aria-hidden className="size-5" />
          </button>
        </div>
      )}

      {selecionada?.podeCancelar && (
        <div className="mx-auto mt-4 max-w-sm text-center">
          {confirmando ? (
            <div className="flex flex-col gap-2 rounded-controle bg-cracha p-4 shadow-leve">
              <p className="text-[15px] text-tinta-2">
                Cancelar a inscrição de {selecionada.nomeParticipante.split(" ")[0]}? A vaga é liberada e o QR deixa de valer.
              </p>
              <Botao variante="perigo" carregando={cancelando} onClick={cancelar}>
                Confirmar cancelamento
              </Botao>
              <Botao variante="discreto" onClick={() => setConfirmando(false)}>
                Manter inscrição
              </Botao>
            </div>
          ) : (
            <Botao variante="discreto" onClick={() => setConfirmando(true)}>
              Cancelar a inscrição de {selecionada.nomeParticipante.split(" ")[0]}
            </Botao>
          )}
        </div>
      )}
    </div>
  );
}
