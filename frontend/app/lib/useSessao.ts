"use client";

import { useSyncExternalStore } from "react";
import type { Usuario } from "../types";
import { usuarioAtual } from "./sessao";

let cache: { bruto: string | null; usuario: Usuario | null } = { bruto: null, usuario: null };

function assinar(aoMudar: () => void) {
  window.addEventListener("sessao", aoMudar);
  window.addEventListener("storage", aoMudar);
  return () => {
    window.removeEventListener("sessao", aoMudar);
    window.removeEventListener("storage", aoMudar);
  };
}

function lerUsuario(): Usuario | null {
  const bruto = localStorage.getItem("sessao");
  if (bruto !== cache.bruto) cache = { bruto, usuario: usuarioAtual() };
  return cache.usuario;
}

/**
 * Usuário logado, atualizado quando a sessão muda (login, logout, outra aba).
 * `pronto` é false durante a renderização no servidor, quando não dá para ler o navegador.
 */
export function useSessao(): { usuario: Usuario | null; pronto: boolean } {
  const usuario = useSyncExternalStore(assinar, lerUsuario, () => null);
  const pronto = useSyncExternalStore(assinar, () => true, () => false);
  return { usuario, pronto };
}
