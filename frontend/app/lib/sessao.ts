import type { Usuario } from "../types";

/**
 * Sessão no navegador: o token JWT e um retrato da conta para a interface.
 * Quem decide permissões é a API; isto só controla o que aparece na tela.
 */
const CHAVE = "sessao";

type Sessao = { token: string; expiraEm: string; usuario: Usuario };

function ler(): Sessao | null {
  if (typeof window === "undefined") return null;
  try {
    const bruto = localStorage.getItem(CHAVE);
    if (!bruto) return null;
    const sessao: Sessao = JSON.parse(bruto);
    if (new Date(sessao.expiraEm).getTime() <= Date.now()) {
      localStorage.removeItem(CHAVE);
      return null;
    }
    return sessao;
  } catch {
    return null;
  }
}

export function salvarSessao(sessao: Sessao) {
  localStorage.setItem(CHAVE, JSON.stringify(sessao));
  localStorage.removeItem("usuario"); // formato antigo, sem token
  window.dispatchEvent(new Event("sessao"));
}

export function encerrarSessao() {
  localStorage.removeItem(CHAVE);
  window.dispatchEvent(new Event("sessao"));
}

export function tokenAtual(): string | null {
  return ler()?.token ?? null;
}

export function usuarioAtual(): Usuario | null {
  return ler()?.usuario ?? null;
}

/** ADMIN e ORGANIZADOR podem criar eventos. */
export function podeGerenciarEventos(usuario: Usuario | null): boolean {
  return usuario?.papel === "ADMIN" || usuario?.papel === "ORGANIZADOR";
}
