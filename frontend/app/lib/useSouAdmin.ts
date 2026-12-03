"use client";

import { useEffect, useState } from "react";
import type { Membro } from "../types";
import { api } from "./api";
import { tokenAtual } from "./sessao";
import { useSessao } from "./useSessao";

/**
 * Pessoas da organização do evento e se a conta logada administra o evento.
 * Só decide o que aparece na tela; quem barra de verdade é a API.
 */
export function useOrganizacaoDoEvento(eventoId: number) {
  const { usuario } = useSessao();
  const [membros, setMembros] = useState<Membro[]>([]);

  useEffect(() => {
    if (!tokenAtual()) return;
    api<Membro[]>(`/eventos/${eventoId}/membros`).then(setMembros).catch(() => setMembros([]));
  }, [eventoId]);

  const souAdmin = usuario?.papel === "ADMIN" || membros.some((m) => m.usuarioId === usuario?.id && m.papel === "ADMIN");
  return { membros, souAdmin, usuarioId: usuario?.id };
}
