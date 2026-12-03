"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Sun } from "lucide-react";
import type { Evento, Inscricao } from "../types";
import { api, mensagemDe } from "../lib/api";
import { estiloDoEvento } from "../lib/cor";
import { periodoCurto } from "../lib/formato";
import { tokenAtual } from "../lib/sessao";
import { useSessao } from "../lib/useSessao";
import CarrosselDeCrachas from "../components/CarrosselDeCrachas";
import { Aviso, Carregando, LinkBotao, Pagina, TituloPagina, Vazio } from "../components/ui";

type Grupo = { evento: Evento; ativas: Inscricao[]; canceladas: Inscricao[] };

export default function MinhasInscricoesPage() {
  const router = useRouter();
  const { usuario } = useSessao();
  const [inscricoes, setInscricoes] = useState<Inscricao[] | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    if (!tokenAtual()) {
      router.replace("/login?voltar=/minhas-inscricoes");
      return;
    }
    api<Inscricao[]>("/inscricoes/minhas")
      .then(setInscricoes)
      .catch((e) => setErro(mensagemDe(e)));
  }, [router]);

  const grupos = useMemo(() => {
    const porEvento = new Map<number, Grupo>();
    for (const i of inscricoes ?? []) {
      const g = porEvento.get(i.evento.id) ?? { evento: i.evento, ativas: [], canceladas: [] };
      (i.status === "ativa" ? g.ativas : g.canceladas).push(i);
      porEvento.set(i.evento.id, g);
    }
    return [...porEvento.values()].sort(
      (a, b) => new Date(a.evento.dataInicio).getTime() - new Date(b.evento.dataInicio).getTime(),
    );
  }, [inscricoes]);

  async function cancelar(alvo: Inscricao) {
    setErro("");
    try {
      const atualizada = await api<Inscricao>(`/inscricoes/${alvo.id}/cancelar`, { method: "POST" });
      setInscricoes((lista) => lista?.map((i) => (i.id === atualizada.id ? atualizada : i)) ?? null);
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  if (!inscricoes && !erro) return <Carregando texto="Carregando seus crachás..." />;

  return (
    <Pagina className="max-sm:pt-3">
      <div className="max-sm:sr-only">
        <TituloPagina descricao="Um crachá para cada pessoa que você inscreveu. Na entrada, mostre o QR Code.">
          Minhas inscrições
        </TituloPagina>
      </div>

      {erro && (
        <div className="mb-6">
          <Aviso>{erro}</Aviso>
        </div>
      )}

      {inscricoes && grupos.length === 0 && (
        <Vazio titulo="Você ainda não tem inscrições" acao={<LinkBotao href="/eventos">Ver eventos</LinkBotao>}>
          Escolha um evento e inscreva você e sua família. Cada pessoa recebe o próprio crachá.
        </Vazio>
      )}

      <div className="flex flex-col gap-12 sm:gap-14">
        {grupos.map((g) => (
          <section key={g.evento.id} style={estiloDoEvento(g.evento.corDestaque)} aria-labelledby={`ev-${g.evento.id}`}>
            <div className="flex items-baseline justify-between gap-3 rounded-controle bg-cracha px-4 py-2.5 shadow-leve sm:mb-2">
              <h2 id={`ev-${g.evento.id}`} className="min-w-0 truncate text-[17px] font-extrabold sm:text-[1.25rem]">
                <Link href={`/eventos/${g.evento.slug}`} className="text-tinta no-underline hover:underline">
                  {g.evento.titulo}
                </Link>
              </h2>
              <p className="shrink-0 text-[15px] text-tinta-2">{periodoCurto(g.evento)}</p>
            </div>

            {g.ativas.length > 0 ? (
              <>
                <CarrosselDeCrachas inscricoes={g.ativas} souEu={usuario?.nome ?? ""} onCancelar={cancelar} />
                <p className="mx-auto mt-5 flex max-w-sm items-center justify-center gap-2 text-center text-[15px] text-tinta-2">
                  <Sun aria-hidden className="size-4 shrink-0" /> Na entrada, aumente o brilho da tela.
                </p>
                <div className="mx-auto mt-4 max-w-sm">
                  <LinkBotao href={`/eventos/${g.evento.slug}/programacao`} largo>
                    Ver programação
                  </LinkBotao>
                </div>
                {g.evento.inscricoesAbertas && (
                  <div className="mx-auto mt-3 max-w-sm">
                    <LinkBotao href={`/eventos/${g.evento.slug}/inscricao`} variante="secundario" largo>
                      Inscrever outra pessoa
                    </LinkBotao>
                  </div>
                )}
              </>
            ) : (
              <p className="text-tinta-2">Nenhuma inscrição ativa neste evento.</p>
            )}

            {g.canceladas.length > 0 && (
              <details className="mx-auto mt-6 max-w-sm">
                <summary className="min-h-11 cursor-pointer py-2 font-bold text-tinta-2">
                  Canceladas ({g.canceladas.length})
                </summary>
                <ul className="mt-2 flex flex-col divide-y divide-linha rounded-controle bg-cracha px-4">
                  {g.canceladas.map((i) => (
                    <li key={i.id} className="py-3 text-tinta-2">
                      <span className="text-tinta line-through decoration-tinta-3">{i.nomeParticipante}</span>
                      {i.motivoCancelamento && (
                        <span className="mt-0.5 block text-[15px]">Cancelada pela organização: {i.motivoCancelamento}</span>
                      )}
                    </li>
                  ))}
                </ul>
              </details>
            )}
          </section>
        ))}
      </div>
    </Pagina>
  );
}
