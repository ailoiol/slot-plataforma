"use client";

import { useId, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import type { Usuario } from "../types";
import { api, mensagemDe } from "../lib/api";
import { salvarSessao } from "../lib/sessao";
import { Aviso, Botao, Campo, estiloEntrada, Folha, Pagina } from "../components/ui";

type RespostaLogin = { token: string; expiraEm: string; usuario: Usuario };

/** Só aceita caminhos internos, para o parâmetro não virar redirecionamento para outro site. */
function destinoSeguro(): string {
  const voltar = new URLSearchParams(window.location.search).get("voltar");
  return voltar && voltar.startsWith("/") && !voltar.startsWith("//") ? voltar : "/eventos";
}

export default function LoginPage() {
  const router = useRouter();
  const id = useId();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function entrar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const sessao = await api<RespostaLogin>("/auth/login", { method: "POST", body: JSON.stringify({ email, senha }) });
      salvarSessao(sessao);
      router.push(destinoSeguro());
    } catch (erro) {
      setErro(mensagemDe(erro));
      setEnviando(false);
    }
  }

  return (
    <Pagina estreita className="max-w-md">
      <h1 className="text-[2rem] font-extrabold">Entrar</h1>
      <p className="mt-1 text-tinta-2">Para se inscrever e ver os crachás da sua família.</p>
      <Folha className="mt-6 p-5 sm:p-6">
        <form onSubmit={entrar} className="flex flex-col gap-5">
          <Campo htmlFor={`${id}-email`} rotulo="Email" obrigatorio>
            <input id={`${id}-email`} type="email" required autoComplete="email" className={estiloEntrada}
              value={email} onChange={(e) => setEmail(e.target.value)} />
          </Campo>
          <Campo htmlFor={`${id}-senha`} rotulo="Senha" obrigatorio>
            <input id={`${id}-senha`} type="password" required autoComplete="current-password" className={estiloEntrada}
              value={senha} onChange={(e) => setSenha(e.target.value)} />
          </Campo>
          {erro && <Aviso>{erro}</Aviso>}
          <Botao type="submit" largo carregando={enviando}>
            {enviando ? "Entrando..." : "Entrar"}
          </Botao>
        </form>
      </Folha>
      <p className="mt-6 text-center">
        Primeira vez aqui?{" "}
        <Link href="/cadastro" className="font-bold text-tinta">
          Criar conta
        </Link>
      </p>
    </Pagina>
  );
}
