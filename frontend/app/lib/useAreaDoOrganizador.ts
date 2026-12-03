"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { tokenAtual } from "./sessao";

/** Redireciona para o login quem não tem sessão. A permissão real é checada pela API. */
export function useExigirLogin(voltar: string) {
  const router = useRouter();
  useEffect(() => {
    if (!tokenAtual()) router.push(`/login?voltar=${encodeURIComponent(voltar)}`);
  }, [router, voltar]);
}
