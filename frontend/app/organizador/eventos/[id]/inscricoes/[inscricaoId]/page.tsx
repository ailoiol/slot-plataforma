"use client";

import { useEffect, useId, useState } from "react";
import { useParams } from "next/navigation";
import type { Criterio, Evento, Inscricao } from "../../../../../types";
import { api, mensagemDe } from "../../../../../lib/api";
import { formatarDataHora } from "../../../../../lib/formato";
import { mascararCpf, mascararTelefone } from "../../../../../lib/mascara";
import { tokenAtual } from "../../../../../lib/sessao";
import { useExigirLogin } from "../../../../../lib/useAreaDoOrganizador";
import { Aviso, Botao, Campo, Carregando, estiloEntrada, Folha, LinkVoltar, Pagina, Selo, TituloPagina } from "../../../../../components/ui";

type Resposta = { criterioId: number; pergunta: string; valor: string };

/** Detalhe de um inscrito para a equipe; a administração do evento pode corrigir os dados. */
export default function DetalheDoInscritoPage() {
  const { id, inscricaoId } = useParams<{ id: string; inscricaoId: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/inscricoes/${inscricaoId}`);
  const campoId = useId();

  const [evento, setEvento] = useState<Evento | null>(null);
  const [inscricao, setInscricao] = useState<Inscricao | null>(null);
  const [criterios, setCriterios] = useState<Criterio[]>([]);
  const [form, setForm] = useState({ nome: "", cpf: "", telefone: "" });
  const [respostas, setRespostas] = useState<Record<number, string>>({});
  const [erro, setErro] = useState("");
  const [salvo, setSalvo] = useState(false);
  const [salvando, setSalvando] = useState(false);

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([
      api<Evento>(`/eventos/${eventoId}`),
      api<Inscricao>(`/inscricoes/${inscricaoId}`),
      api<Criterio[]>(`/eventos/${eventoId}/criterios`),
      api<Resposta[]>(`/inscricoes/${inscricaoId}/respostas`),
    ])
      .then(([e, i, c, r]) => {
        setEvento(e);
        setInscricao(i);
        setCriterios(c);
        setForm({ nome: i.nomeParticipante, cpf: i.cpfParticipante, telefone: i.telefoneParticipante ?? "" });
        setRespostas(Object.fromEntries(r.map((x) => [x.criterioId, x.valor])));
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId, inscricaoId]);

  async function salvar(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro("");
    setSalvo(false);
    setSalvando(true);
    try {
      await api(`/eventos/${eventoId}/inscricoes/${inscricaoId}`, {
        method: "PUT",
        body: JSON.stringify({
          nomeParticipante: form.nome,
          cpfParticipante: form.cpf,
          telefoneParticipante: form.telefone,
          respostas: criterios.map((c) => ({ criterioId: c.id, valor: respostas[c.id] ?? "" })),
        }),
      });
      setSalvo(true);
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setSalvando(false);
    }
  }

  if (!inscricao && !erro) return <Carregando />;

  const f = (n: string) => `${campoId}-${n}`;

  return (
    <Pagina estreita className="max-w-2xl">
      <LinkVoltar href={`/organizador/eventos/${eventoId}/inscricoes`}>Inscritos</LinkVoltar>
      {inscricao && evento && (
        <>
          <div className="mt-3">
            <TituloPagina descricao={`Inscrição feita em ${formatarDataHora(inscricao.criadoEm)} · código ${inscricao.codigo.slice(0, 8)}`}>
              {inscricao.nomeParticipante}
            </TituloPagina>
          </div>
          <div className="mb-6">
            {inscricao.status === "ativa" ? <Selo tom="ok">Confirmada</Selo> : <Selo tom="neutro">Cancelada</Selo>}
          </div>
        </>
      )}
      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}
      {salvo && <div className="mb-4"><Aviso tom="ok">Dados atualizados.</Aviso></div>}

      {inscricao && (
        <Folha className="p-5 sm:p-6">
          <form onSubmit={salvar} className="flex flex-col gap-5">
            <Campo htmlFor={f("nome")} rotulo="Nome do participante" obrigatorio>
              <input id={f("nome")} required className={estiloEntrada} value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
            </Campo>
            <Campo htmlFor={f("cpf")} rotulo="CPF" obrigatorio>
              <input id={f("cpf")} required inputMode="numeric" className={estiloEntrada} value={form.cpf}
                onChange={(e) => setForm({ ...form, cpf: mascararCpf(e.target.value) })} />
            </Campo>
            <Campo htmlFor={f("tel")} rotulo="Celular">
              <input id={f("tel")} type="tel" className={estiloEntrada} value={form.telefone}
                onChange={(e) => setForm({ ...form, telefone: mascararTelefone(e.target.value) })} />
            </Campo>
            {criterios.map((c) => (
              <Campo key={c.id} htmlFor={f(`c${c.id}`)} rotulo={c.campo} obrigatorio={c.obrigatorio}>
                <input id={f(`c${c.id}`)} required={c.obrigatorio} maxLength={255} className={estiloEntrada}
                  value={respostas[c.id] ?? ""} onChange={(e) => setRespostas({ ...respostas, [c.id]: e.target.value })} />
              </Campo>
            ))}
            <p className="text-[15px] text-tinta-2">Só administradores do evento podem salvar alterações.</p>
            <Botao type="submit" carregando={salvando} className="self-start">Salvar alterações</Botao>
          </form>
        </Folha>
      )}
    </Pagina>
  );
}
