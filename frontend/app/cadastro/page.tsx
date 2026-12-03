"use client";

import { useId, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { api, mensagemDe } from "../lib/api";
import { mascararCpf, mascararTelefone } from "../lib/mascara";
import { Aviso, Botao, Campo, estiloEntrada, Folha, Pagina } from "../components/ui";

export default function CadastroPage() {
  const router = useRouter();
  const id = useId();
  const [form, setForm] = useState({ nome: "", cpf: "", telefone: "", email: "", senha: "" });
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function criar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await api("/usuarios", { method: "POST", body: JSON.stringify(form) });
      router.push("/login" + window.location.search);
    } catch (erro) {
      setErro(mensagemDe(erro));
      setEnviando(false);
    }
  }

  const f = (nome: string) => `${id}-${nome}`;

  return (
    <Pagina estreita className="max-w-md">
      <h1 className="text-[2rem] font-extrabold">Criar conta</h1>
      <p className="mt-1 text-tinta-2">Com uma conta você inscreve a si mesmo e quem mais precisar, como filhos e familiares.</p>
      <Folha className="mt-6 p-5 sm:p-6">
        <form onSubmit={criar} className="flex flex-col gap-5">
          <Campo htmlFor={f("nome")} rotulo="Nome completo" obrigatorio>
            <input id={f("nome")} required autoComplete="name" className={estiloEntrada}
              value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
          </Campo>
          <Campo htmlFor={f("cpf")} rotulo="CPF" obrigatorio>
            <input id={f("cpf")} required inputMode="numeric" placeholder="000.000.000-00" className={estiloEntrada}
              value={form.cpf} onChange={(e) => setForm({ ...form, cpf: mascararCpf(e.target.value) })} />
          </Campo>
          <Campo htmlFor={f("tel")} rotulo="Celular com DDD" obrigatorio>
            <input id={f("tel")} type="tel" required autoComplete="tel" placeholder="(61) 90000-0000" className={estiloEntrada}
              value={form.telefone} onChange={(e) => setForm({ ...form, telefone: mascararTelefone(e.target.value) })} />
          </Campo>
          <Campo htmlFor={f("email")} rotulo="Email" obrigatorio>
            <input id={f("email")} type="email" required autoComplete="email" className={estiloEntrada}
              value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          </Campo>
          <Campo htmlFor={f("senha")} rotulo="Senha" obrigatorio dica="Pelo menos 8 caracteres.">
            <input id={f("senha")} type="password" required minLength={8} autoComplete="new-password" className={estiloEntrada}
              value={form.senha} onChange={(e) => setForm({ ...form, senha: e.target.value })} />
          </Campo>
          {erro && <Aviso>{erro}</Aviso>}
          <Botao type="submit" largo carregando={enviando}>
            {enviando ? "Criando conta..." : "Criar conta"}
          </Botao>
        </form>
      </Folha>
      <p className="mt-6 text-center">
        Já tem conta?{" "}
        <Link href="/login" className="font-bold text-tinta">
          Entrar
        </Link>
      </p>
    </Pagina>
  );
}
