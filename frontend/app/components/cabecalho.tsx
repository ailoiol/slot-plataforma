"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { CalendarDays, LogOut, ShieldCheck, Ticket, Users } from "lucide-react";
import { encerrarSessao, podeGerenciarEventos } from "../lib/sessao";
import { LinkBotao } from "./ui";
import { useSessao } from "../lib/useSessao";

function ItemMenu({ href, icone: Icone, children, curto }: { href: string; icone: typeof Ticket; children: string; curto?: string }) {
  const caminho = usePathname();
  const ativo = caminho === href || caminho.startsWith(href + "/");
  return (
    <Link
      href={href}
      aria-current={ativo ? "page" : undefined}
      className="flex min-h-11 items-center gap-1.5 rounded-controle px-2.5 text-[15px] font-bold text-tinta-2 no-underline sm:gap-2 sm:px-3 sm:text-[17px] hover:bg-cracha hover:text-tinta aria-[current=page]:bg-cracha aria-[current=page]:text-tinta aria-[current=page]:shadow-leve"
    >
      <Icone aria-hidden className="size-5 shrink-0" />
      {curto ? (
        <>
          <span className="sm:hidden">{curto}</span>
          <span className="max-sm:hidden">{children}</span>
        </>
      ) : (
        <span>{children}</span>
      )}
    </Link>
  );
}

export default function Cabecalho() {
  const router = useRouter();
  const { usuario, pronto } = useSessao();
  const caminho = usePathname();
  const naTelaDeEntrada = caminho === "/login" || caminho === "/cadastro";

  function sair() {
    encerrarSessao();
    router.push("/login");
  }

  return (
    <header className="sticky top-0 z-20 border-b border-linha bg-mesa/90 backdrop-blur-md">
      <nav aria-label="Principal" className="mx-auto flex max-w-6xl items-center gap-0.5 px-2 py-2 sm:gap-1 sm:px-6">
        <ItemMenu href="/eventos" icone={CalendarDays}>
          Eventos
        </ItemMenu>
        {usuario && (
          <ItemMenu href="/minhas-inscricoes" icone={Ticket} curto="Inscrições">
            Minhas inscrições
          </ItemMenu>
        )}
        {(podeGerenciarEventos(usuario) || usuario?.membroDeEquipe) && (
          <ItemMenu href="/organizador/eventos" icone={Users}>
            Equipe
          </ItemMenu>
        )}
        {usuario?.papel === "ADMIN" && (
          <ItemMenu href="/admin" icone={ShieldCheck} curto="Admin">
            Administração
          </ItemMenu>
        )}
        <div className="ml-auto flex items-center gap-2">
          {!pronto ? null : usuario ? (
            <>
              <span className="hidden text-tinta-2 md:inline">{usuario.nome.split(" ")[0]}</span>
              <button
                onClick={sair}
                className="flex min-h-11 items-center gap-1.5 rounded-controle px-2.5 text-[15px] font-bold text-tinta-2 hover:bg-cracha hover:text-tinta sm:text-[17px]"
              >
                <LogOut aria-hidden className="size-5" />
                <span>Sair</span>
              </button>
            </>
          ) : naTelaDeEntrada ? null : (
            <LinkBotao href="/login" className="px-4">
              Entrar
            </LinkBotao>
          )}
        </div>
      </nav>
    </header>
  );
}
