"use client";

import { useRouter } from "next/navigation";
import type { StatusEvento } from "../types";
import { ROTULO_STATUS } from "../lib/formato";
import { tokenAtual } from "../lib/sessao";
import { Botao } from "./ui";

export default function BotaoInscrever({ slug, aberto, status }: { slug: string; aberto: boolean; status: StatusEvento }) {
  const router = useRouter();

  function inscrever() {
    const destino = `/eventos/${slug}/inscricao`;
    router.push(tokenAtual() ? destino : `/login?voltar=${encodeURIComponent(destino)}`);
  }

  return (
    <Botao largo onClick={inscrever} disabled={!aberto} className="min-h-13 text-[18px]">
      {aberto ? "Fazer inscrição" : ROTULO_STATUS[status]}
    </Botao>
  );
}
