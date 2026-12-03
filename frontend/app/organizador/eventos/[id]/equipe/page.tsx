"use client";

import { useEffect, useId, useState } from "react";
import { useParams } from "next/navigation";
import { Trash2, UserPlus } from "lucide-react";
import type { Evento, Membro, PapelMembro } from "../../../../types";
import { api, mensagemDe } from "../../../../lib/api";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import { useSessao } from "../../../../lib/useSessao";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { Aviso, Botao, Campo, Carregando, estiloEntrada, estiloSelecaoCompacta, Folha, LinkVoltar, Pagina, TituloPagina } from "../../../../components/ui";

const ROTULO: Record<PapelMembro, string> = { ADMIN: "Administração", EQUIPE: "Equipe" };

/** Quem organiza o evento. Administração altera tudo; equipe opera (inscritos e, depois, check-in). */
export default function EquipeDoEventoPage() {
  const { id } = useParams<{ id: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/equipe`);
  const { usuario } = useSessao();
  const campoId = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [membros, setMembros] = useState<Membro[]>([]);
  const [email, setEmail] = useState("");
  const [papel, setPapel] = useState<PapelMembro>("EQUIPE");
  const [erro, setErro] = useState("");
  const [aviso, setAviso] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([api<Evento>(`/eventos/${eventoId}`), api<Membro[]>(`/eventos/${eventoId}/membros`)])
      .then(([e, m]) => {
        setEvento(e);
        setMembros(m);
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId]);

  const souAdmin = usuario?.papel === "ADMIN" || membros.some((m) => m.usuarioId === usuario?.id && m.papel === "ADMIN");

  async function salvarMembro(emailAlvo: string, papelAlvo: PapelMembro) {
    setErro("");
    setAviso("");
    const salvo = await api<Membro>(`/eventos/${eventoId}/membros`, {
      method: "POST",
      body: JSON.stringify({ email: emailAlvo, papel: papelAlvo }),
    });
    setMembros((lista) => [...lista.filter((m) => m.usuarioId !== salvo.usuarioId), salvo].sort((a, b) => a.nome.localeCompare(b.nome)));
    return salvo;
  }

  async function adicionar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setEnviando(true);
    try {
      const salvo = await salvarMembro(email, papel);
      setAviso(`${salvo.nome} agora faz parte da ${ROTULO[salvo.papel].toLowerCase()}.`);
      setEmail("");
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setEnviando(false);
    }
  }

  async function trocarPapel(m: Membro, novo: PapelMembro) {
    try {
      await salvarMembro(m.email, novo);
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  async function remover(m: Membro) {
    if (!confirm(`Remover ${m.nome} da organização deste evento?`)) return;
    setErro("");
    try {
      await api(`/eventos/${eventoId}/membros/${m.usuarioId}`, { method: "DELETE" });
      setMembros((lista) => lista.filter((x) => x.usuarioId !== m.usuarioId));
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  if (!evento && !erro) return <Carregando texto="Carregando equipe..." />;

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-3">
        <TituloPagina descricao="Administração altera o evento, a programação e a equipe. Equipe vê os inscritos e, no evento, faz o check-in.">
          {evento?.titulo ?? "Equipe do evento"}
        </TituloPagina>
      </div>
      {evento && <MenuDoEvento eventoId={eventoId} slug={evento.slug} />}

      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}
      {aviso && <div className="mb-4"><Aviso tom="ok">{aviso}</Aviso></div>}

      <div className="grid gap-8 lg:grid-cols-[1fr_360px]">
        <ul className="flex flex-col divide-y divide-linha self-start rounded-cracha bg-cracha shadow-leve">
          {membros.map((m) => (
            <li key={m.usuarioId} className="flex flex-wrap items-center gap-3 p-4">
              <div className="min-w-0 flex-1">
                <p className="font-bold">{m.nome}{m.usuarioId === usuario?.id && <span className="font-normal text-tinta-2"> (você)</span>}</p>
                <p className="truncate text-[15px] text-tinta-2">{m.email}</p>
              </div>
              {souAdmin ? (
                <>
                  <select aria-label={`Papel de ${m.nome}`} className={estiloSelecaoCompacta} value={m.papel}
                    onChange={(e) => trocarPapel(m, e.target.value as PapelMembro)}>
                    <option value="ADMIN">Administração</option>
                    <option value="EQUIPE">Equipe</option>
                  </select>
                  <button onClick={() => remover(m)} aria-label={`Remover ${m.nome}`}
                    className="grid size-11 place-items-center rounded-controle text-tinta-2 hover:bg-erro-fundo hover:text-erro">
                    <Trash2 aria-hidden className="size-5" />
                  </button>
                </>
              ) : (
                <span className="font-bold text-tinta-2">{ROTULO[m.papel]}</span>
              )}
            </li>
          ))}
        </ul>

        {souAdmin && (
          <Folha className="self-start p-5 sm:p-6">
            <h2 className="mb-4 text-xl font-extrabold">Adicionar pessoa</h2>
            <form onSubmit={adicionar} className="flex flex-col gap-4">
              <Campo htmlFor={`${campoId}-email`} rotulo="Email da conta" obrigatorio dica="A pessoa precisa ter criado uma conta no SLOT.">
                <input id={`${campoId}-email`} type="email" required className={estiloEntrada} value={email} onChange={(e) => setEmail(e.target.value)} />
              </Campo>
              <Campo htmlFor={`${campoId}-papel`} rotulo="Papel" obrigatorio>
                <select id={`${campoId}-papel`} className={estiloEntrada} value={papel} onChange={(e) => setPapel(e.target.value as PapelMembro)}>
                  <option value="EQUIPE">Equipe</option>
                  <option value="ADMIN">Administração</option>
                </select>
              </Campo>
              <Botao type="submit" carregando={enviando}>
                <UserPlus aria-hidden className="size-5" /> Adicionar
              </Botao>
            </form>
          </Folha>
        )}
      </div>
    </Pagina>
  );
}
