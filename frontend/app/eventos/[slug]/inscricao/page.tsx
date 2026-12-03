"use client";

import { useEffect, useId, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { UserRound, UsersRound } from "lucide-react";
import type { Criterio, Evento, Inscricao, Usuario } from "../../../types";
import { api, mensagemDe } from "../../../lib/api";
import { estiloDoEvento } from "../../../lib/cor";
import { periodoCurto } from "../../../lib/formato";
import { mascararCpf, mascararTelefone } from "../../../lib/mascara";
import { tokenAtual } from "../../../lib/sessao";
import Cracha from "../../../components/Cracha";
import { Aviso, Botao, Campo, Carregando, estiloEntrada, Folha, LinkBotao, LinkVoltar, Pagina } from "../../../components/ui";

type Para = "mim" | "outra";
const VAZIO = { nome: "", cpf: "", telefone: "" };

export default function InscricaoPage() {
  const router = useRouter();
  const { slug } = useParams<{ slug: string }>();
  const id = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [eu, setEu] = useState<Usuario | null>(null);
  const [criterios, setCriterios] = useState<Criterio[]>([]);
  const [para, setPara] = useState<Para>("mim");
  const [dados, setDados] = useState(VAZIO);
  const [respostas, setRespostas] = useState<Record<number, string>>({});
  const [erro, setErro] = useState("");
  const [erroCarga, setErroCarga] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [feita, setFeita] = useState<Inscricao | null>(null);

  useEffect(() => {
    if (!tokenAtual()) {
      router.replace(`/login?voltar=${encodeURIComponent(`/eventos/${slug}/inscricao`)}`);
      return;
    }
    (async () => {
      try {
        const e = await api<Evento>(`/eventos/slug/${encodeURIComponent(slug)}`);
        const [c, u] = await Promise.all([api<Criterio[]>(`/eventos/${e.id}/criterios`), api<Usuario>("/auth/eu")]);
        setEvento(e);
        setCriterios(c);
        setEu(u);
        setDados({ nome: u.nome, cpf: u.cpf, telefone: u.telefone });
      } catch (e) {
        setErroCarga(mensagemDe(e));
      }
    })();
  }, [slug, router]);

  function escolher(opcao: Para) {
    setPara(opcao);
    setErro("");
    setDados(opcao === "mim" && eu ? { nome: eu.nome, cpf: eu.cpf, telefone: eu.telefone } : VAZIO);
  }

  async function enviar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!evento) return;
    setErro("");
    setEnviando(true);
    try {
      const inscricao = await api<Inscricao>(`/eventos/${evento.id}/inscricoes`, {
        method: "POST",
        body: JSON.stringify({
          nomeParticipante: dados.nome,
          cpfParticipante: dados.cpf,
          telefoneParticipante: dados.telefone,
          respostas: criterios.map((c) => ({ criterioId: c.id, valor: respostas[c.id] ?? "" })),
        }),
      });
      setFeita(inscricao);
      window.scrollTo({ top: 0 });
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setEnviando(false);
    }
  }

  function novaInscricao() {
    setFeita(null);
    setRespostas({});
    escolher("outra");
  }

  if (erroCarga) {
    return (
      <Pagina estreita>
        <Aviso titulo="Não foi possível abrir a inscrição">{erroCarga}</Aviso>
        <Link href={`/eventos/${slug}`} className="mt-4 inline-block font-bold text-tinta">
          Voltar ao evento
        </Link>
      </Pagina>
    );
  }
  if (!evento || !eu) return <Carregando texto="Preparando a inscrição..." />;

  if (feita) {
    return (
      <Pagina estreita>
        <div style={estiloDoEvento(evento.corDestaque)}>
          <h1 className="text-center text-[2rem] font-extrabold leading-tight">Inscrição confirmada</h1>
          <p className="mx-auto mt-2 max-w-[40ch] text-center text-tinta-2">
            Este é o crachá de {feita.nomeParticipante.split(" ")[0]}. Na entrada, mostre o QR Code; ele também fica em Minhas inscrições.
          </p>
          <div className="mx-auto mt-6 max-w-sm">
            <Cracha evento={feita.evento} nome={feita.nomeParticipante} codigo={feita.codigo} />
          </div>
          <div className="mx-auto mt-8 flex max-w-sm flex-col gap-3">
            <Botao variante="secundario" onClick={novaInscricao}>
              Inscrever outra pessoa
            </Botao>
            <LinkBotao href="/minhas-inscricoes">Ver minhas inscrições</LinkBotao>
          </div>
        </div>
      </Pagina>
    );
  }

  const ids = { nome: `${id}-nome`, cpf: `${id}-cpf`, tel: `${id}-tel` };

  return (
    <Pagina estreita>
      <div style={estiloDoEvento(evento.corDestaque)}>
        <LinkVoltar href={`/eventos/${slug}`}>{evento.titulo}</LinkVoltar>
        <h1 className="mt-4 text-[2rem] font-extrabold leading-tight">Inscrição</h1>
        <p className="mt-1 text-tinta-2">
          {periodoCurto(evento)}
          {evento.localNome && ` · ${evento.localNome}`}
        </p>

        <form onSubmit={enviar} className="mt-8 flex flex-col gap-6" noValidate={false}>
          <fieldset>
            <legend className="mb-3 font-bold">Quem vai participar?</legend>
            <div role="radiogroup" aria-label="Quem vai participar" className="grid grid-cols-2 gap-3">
              <OpcaoPara ativa={para === "mim"} onClick={() => escolher("mim")} icone={UserRound} titulo="Eu mesmo" detalhe={eu.nome.split(" ")[0]} />
              <OpcaoPara ativa={para === "outra"} onClick={() => escolher("outra")} icone={UsersRound} titulo="Outra pessoa" detalhe="Filho, familiar..." />
            </div>
          </fieldset>

          <Folha className="flex flex-col gap-5 p-5 sm:p-6">
            <Campo htmlFor={ids.nome} rotulo="Nome completo" obrigatorio>
              <input id={ids.nome} required autoComplete={para === "mim" ? "name" : "off"} className={estiloEntrada}
                value={dados.nome} onChange={(e) => setDados({ ...dados, nome: e.target.value })} />
            </Campo>
            <Campo htmlFor={ids.cpf} rotulo="CPF" obrigatorio dica={para === "outra" ? "O CPF da pessoa que vai participar, não o seu." : undefined}>
              <input id={ids.cpf} required inputMode="numeric" placeholder="000.000.000-00" className={estiloEntrada}
                value={dados.cpf} onChange={(e) => setDados({ ...dados, cpf: mascararCpf(e.target.value) })} />
            </Campo>
            <Campo htmlFor={ids.tel} rotulo="Celular com DDD">
              <input id={ids.tel} type="tel" inputMode="tel" placeholder="(61) 90000-0000" className={estiloEntrada}
                value={dados.telefone} onChange={(e) => setDados({ ...dados, telefone: mascararTelefone(e.target.value) })} />
            </Campo>
          </Folha>

          {criterios.length > 0 && (
            <Folha className="flex flex-col gap-5 p-5 sm:p-6">
              <h2 className="text-xl font-extrabold">Perguntas da organização</h2>
              {criterios.map((c) => (
                <Campo key={c.id} htmlFor={`${id}-c${c.id}`} rotulo={c.campo} obrigatorio={c.obrigatorio}>
                  <input id={`${id}-c${c.id}`} required={c.obrigatorio} maxLength={255} className={estiloEntrada}
                    value={respostas[c.id] ?? ""} onChange={(e) => setRespostas({ ...respostas, [c.id]: e.target.value })} />
                </Campo>
              ))}
            </Folha>
          )}

          <p className="text-[15px] text-tinta-2">
            Os dados são usados só pela organização deste evento, para a inscrição e a entrada.
          </p>

          {erro && <Aviso>{erro}</Aviso>}

          <Botao type="submit" largo carregando={enviando} disabled={!evento.inscricoesAbertas} className="min-h-13 text-[18px]">
            {enviando ? "Confirmando..." : "Confirmar inscrição"}
          </Botao>
        </form>
      </div>
    </Pagina>
  );
}

function OpcaoPara({ ativa, onClick, icone: Icone, titulo, detalhe }: {
  ativa: boolean; onClick: () => void; icone: typeof UserRound; titulo: string; detalhe: string;
}) {
  return (
    <button
      type="button"
      role="radio"
      aria-checked={ativa}
      onClick={onClick}
      className="flex min-h-20 flex-col items-start gap-1 rounded-cracha bg-cracha p-4 text-left shadow-leve ring-inset transition-shadow aria-checked:ring-[3px] aria-checked:ring-evento"
    >
      <Icone aria-hidden className="size-6 text-tinta" />
      <span className="font-bold">{titulo}</span>
      <span className="text-[15px] text-tinta-2">{detalhe}</span>
    </button>
  );
}
