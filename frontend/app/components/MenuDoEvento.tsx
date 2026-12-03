"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

/** Abas da área da equipe de um evento. */
export default function MenuDoEvento({ eventoId, slug }: { eventoId: number; slug?: string }) {
  const caminho = usePathname();
  const base = `/organizador/eventos/${eventoId}`;
  const itens = [
    { href: `${base}/inscricoes`, rotulo: "Inscritos" },
    { href: `${base}/programacao`, rotulo: "Programação" },
    { href: `${base}/programacao-interna`, rotulo: "Programação interna" },
    { href: `${base}/equipes`, rotulo: "Equipes" },
    { href: `${base}/equipe`, rotulo: "Organização" },
    { href: `${base}/editar`, rotulo: "Configurações" },
  ];
  return (
    <nav aria-label="Seções do evento" className="mb-6 flex flex-wrap gap-1 border-b border-linha">
      {itens.map((item) => {
        const ativo = caminho === item.href || caminho.startsWith(item.href + "/");
        return (
          <Link
            key={item.href}
            href={item.href}
            aria-current={ativo ? "page" : undefined}
            className="-mb-px flex min-h-11 items-center border-b-2 border-transparent px-3 font-bold text-tinta-2 no-underline hover:text-tinta aria-[current=page]:border-tinta aria-[current=page]:text-tinta"
          >
            {item.rotulo}
          </Link>
        );
      })}
      {slug && (
        <Link href={`/eventos/${slug}`} className="ml-auto flex min-h-11 items-center px-3 font-bold text-tinta-2">
          Página pública
        </Link>
      )}
    </nav>
  );
}
