import { encerrarSessao, tokenAtual } from "./sessao";

export const API_URL = process.env.NEXT_PUBLIC_API_URL;

/** Erro vindo da API, com a mensagem pronta para mostrar na tela. */
export class ErroApi extends Error {
  constructor(
    public status: number,
    mensagem: string,
  ) {
    super(mensagem);
  }
}

/**
 * Chamada à API com o token da sessão. Lança ErroApi com a mensagem do backend.
 * Em 401 a sessão local é descartada (token expirado ou inválido).
 */
export async function api<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const headers = new Headers(opcoes.headers);
  const token = tokenAtual();
  if (token) headers.set("Authorization", `Bearer ${token}`);
  if (opcoes.body && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  let resposta: Response;
  try {
    resposta = await fetch(`${API_URL}${caminho}`, { ...opcoes, headers });
  } catch {
    throw new ErroApi(0, "Sem conexão com o servidor. Verifique sua internet e tente de novo.");
  }

  if (resposta.status === 401 && token) {
    encerrarSessao();
  }
  if (!resposta.ok) {
    let mensagem = "Algo deu errado. Tente de novo.";
    try {
      const corpo = await resposta.json();
      if (corpo?.erro) mensagem = corpo.erro;
    } catch {
      // corpo vazio ou não-JSON
    }
    throw new ErroApi(resposta.status, mensagem);
  }
  if (resposta.status === 204) return undefined as T;
  return resposta.json();
}

/** Mensagem amigável para qualquer erro capturado. */
export function mensagemDe(erro: unknown): string {
  return erro instanceof Error ? erro.message : "Algo deu errado. Tente de novo.";
}

/** Leitura pública feita no servidor (Server Components), sem token. */
export async function apiPublica<T>(caminho: string): Promise<T | null> {
  const resposta = await fetch(`${API_URL}${caminho}`, { cache: "no-store" });
  if (resposta.status === 404) return null;
  if (!resposta.ok) throw new Error(`API respondeu ${resposta.status} em ${caminho}`);
  return resposta.json();
}

/** Baixa um arquivo de uma rota autenticada (ex.: exportação) e o entrega ao navegador. */
export async function baixar(caminho: string, nomePadrao: string) {
  const token = tokenAtual();
  const resposta = await fetch(`${API_URL}${caminho}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (!resposta.ok) {
    let mensagem = "Não foi possível gerar o arquivo.";
    try {
      mensagem = (await resposta.json()).erro ?? mensagem;
    } catch {
      // sem corpo JSON
    }
    throw new ErroApi(resposta.status, mensagem);
  }
  const disposicao = resposta.headers.get("Content-Disposition") ?? "";
  const nome = /filename="?([^";]+)"?/.exec(disposicao)?.[1] ?? nomePadrao;
  const url = URL.createObjectURL(await resposta.blob());
  const link = document.createElement("a");
  link.href = url;
  link.download = nome;
  link.click();
  URL.revokeObjectURL(url);
}
