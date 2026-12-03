"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { ExternalLink, Pencil, Plus, Users } from "lucide-react";
import type { EventoDoMembro } from "../../types";
import { api, mensagemDe } from "../../lib/api";
import { estiloDoEvento } from "../../lib/cor";
import { periodoCurto, ROTULO_STATUS, TOM_STATUS } from "../../lib/formato";
import { podeGerenciarEventos, tokenAtual } from "../../lib/sessao";
import { useExigirLogin } from "../../lib/useAreaDoOrganizador";
import { useSessao } from "../../lib/useSessao";
import { Aviso, Carregando, LinkBotao, Pagina, Selo, TituloPagina, Vazio } from "../../components/ui";

export default function EventosDaEquipePage() {
  useExigirLogin("/organizador/eventos");
  const { usuario } = useSessao();
  const [eventos, setEventos] = useState<EventoDoMembro[] | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    if (!tokenAtual()) return;
    api<EventoDoMembro[]>("/eventos/meus").then(setEventos).catch((e) => setErro(mensagemDe(e)));
  }, []);

  if (!eventos && !erro) return <Carregando texto="Carregando seus eventos..." />;

  const criar = podeGerenciarEventos(usuario) && (
    <LinkBotao href="/organizador/eventos/novo">
      <Plus aria-hidden className="size-5" /> Criar evento
    </LinkBotao>
  );

  return (
    <Pagina>
      <TituloPagina descricao="Eventos em que você faz parte da organização." acao={criar}>
        Equipe
      </TituloPagina>
      {erro && <Aviso>{erro}</Aviso>}
      {eventos && eventos.length === 0 && (
        <Vazio titulo="Nenhum evento ainda">Quando você criar um evento ou entrar na equipe de um, ele aparece aqui.</Vazio>
      )}
      {eventos && eventos.length > 0 && (
        <ul className="flex flex-col gap-4">
          {eventos.map(({ evento, meuPapel }) => {
            const ocupacao = Math.round((evento.vagasOcupadas / evento.vagasTotais) * 100);
            return (
              <li key={evento.id} style={estiloDoEvento(evento.corDestaque)} className="overflow-hidden rounded-cracha bg-cracha shadow-leve">
                <div className="h-2 bg-evento" aria-hidden />
                <div className="grid gap-4 p-5 sm:grid-cols-[1fr_auto] sm:items-center sm:p-6">
                  <div>
                    <div className="flex flex-wrap items-center gap-3">
                      <h2 className="text-[1.4rem] font-extrabold leading-tight">{evento.titulo}</h2>
                      <Selo tom={TOM_STATUS[evento.status]}>{ROTULO_STATUS[evento.status]}</Selo>
                    </div>
                    <p className="mt-1 text-tinta-2">
                      {periodoCurto(evento)} · {meuPapel === "ADMIN" ? "Você administra" : "Você é da equipe"}
                    </p>
                    <div className="mt-4 max-w-md">
                      <div className="flex justify-between text-[15px]">
                        <span className="font-bold">
                          {evento.vagasOcupadas.toLocaleString("pt-BR")} inscritos
                        </span>
                        <span className="text-tinta-2">de {evento.vagasTotais.toLocaleString("pt-BR")} vagas</span>
                      </div>
                      <div className="mt-1.5 h-2.5 overflow-hidden rounded-full bg-mesa" role="presentation">
                        <div className="h-full rounded-full bg-evento" style={{ width: `${Math.min(100, ocupacao)}%` }} />
                      </div>
                    </div>
                  </div>
                  <div className="flex flex-wrap gap-2 sm:flex-col sm:items-stretch">
                    <LinkBotao href={`/organizador/eventos/${evento.id}/inscricoes`}>
                      <Users aria-hidden className="size-5" /> Inscritos
                    </LinkBotao>
                    {meuPapel === "ADMIN" && evento.status !== "CANCELADO" && (
                      <LinkBotao href={`/organizador/eventos/${evento.id}/editar`} variante="secundario">
                        <Pencil aria-hidden className="size-4.5" /> Editar
                      </LinkBotao>
                    )}
                    <LinkBotao href={`/organizador/eventos/${evento.id}/programacao`} variante="secundario">
                      Programação
                    </LinkBotao>
                    <Link href={`/eventos/${evento.slug}`} className="flex min-h-11 items-center justify-center gap-2 font-bold text-tinta-2">
                      Página pública <ExternalLink aria-hidden className="size-4" />
                    </Link>
                  </div>
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </Pagina>
  );
}
