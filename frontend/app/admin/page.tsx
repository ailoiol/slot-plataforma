"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { ChevronLeft, ChevronRight, Search } from "lucide-react";
import type { Evento, Pagina as PaginaApi, PapelUsuario, Usuario } from "../types";
import { api, mensagemDe } from "../lib/api";
import { periodoCurto, plural, ROTULO_STATUS, TOM_STATUS } from "../lib/formato";
import { tokenAtual } from "../lib/sessao";
import { useExigirLogin } from "../lib/useAreaDoOrganizador";
import { useSessao } from "../lib/useSessao";
import { Aviso, Carregando, estiloEntrada, estiloSelecaoCompacta, Folha, Pagina, Selo, TituloPagina } from "../components/ui";

type Resumo = {
  contas: number;
  administradores: number;
  organizadores: number;
  participantes: number;
  eventosAtivos: number;
  eventosCancelados: number;
  inscricoesAtivas: number;
  proximosEventos: Evento[];
};

const ROTULO_PAPEL: Record<PapelUsuario, string> = {
  ADMIN: "Administração da plataforma",
  ORGANIZADOR: "Organizador",
  PARTICIPANTE: "Participante",
};
const POR_PAGINA = 25;

/** Administração da plataforma: números gerais, eventos e contas com seus papéis. */
export default function AdminPage() {
  useExigirLogin("/admin");
  const { usuario } = useSessao();
  const [resumo, setResumo] = useState<Resumo | null>(null);
  const [contas, setContas] = useState<PaginaApi<Usuario> | null>(null);
  const [busca, setBusca] = useState("");
  const [buscaAplicada, setBuscaAplicada] = useState("");
  const [papel, setPapel] = useState<"" | PapelUsuario>("");
  const [pagina, setPagina] = useState(0);
  const [versao, setVersao] = useState(0);
  const [erro, setErro] = useState("");
  const [aviso, setAviso] = useState("");

  useEffect(() => {
    if (!tokenAtual()) return;
    api<Resumo>("/admin/resumo").then(setResumo).catch((e) => setErro(mensagemDe(e)));
  }, [versao]);

  useEffect(() => {
    const espera = setTimeout(() => {
      setBuscaAplicada(busca.trim());
      setPagina(0);
    }, 350);
    return () => clearTimeout(espera);
  }, [busca]);

  useEffect(() => {
    if (!tokenAtual()) return;
    let ativo = true;
    const consulta = new URLSearchParams({ pagina: String(pagina), tamanho: String(POR_PAGINA) });
    if (buscaAplicada) consulta.set("busca", buscaAplicada);
    if (papel) consulta.set("papel", papel);
    api<PaginaApi<Usuario>>(`/usuarios?${consulta}`)
      .then((d) => ativo && setContas(d))
      .catch((e) => ativo && setErro(mensagemDe(e)));
    return () => {
      ativo = false;
    };
  }, [buscaAplicada, papel, pagina, versao]);

  async function mudarPapel(conta: Usuario, novo: PapelUsuario) {
    if (novo === conta.papel) return;
    const aviso =
      novo === "ADMIN"
        ? `${conta.nome} vai poder ver e alterar todos os eventos, inscritos e contas da plataforma. Continuar?`
        : `Mudar ${conta.nome} para ${ROTULO_PAPEL[novo]}?`;
    if (!confirm(aviso)) return;
    setErro("");
    setAviso("");
    try {
      const atualizada = await api<Usuario>(`/usuarios/${conta.id}/papel`, {
        method: "PUT",
        body: JSON.stringify({ papel: novo }),
      });
      setAviso(`${atualizada.nome} agora é ${ROTULO_PAPEL[atualizada.papel]}.`);
      setVersao((v) => v + 1);
    } catch (e) {
      setErro(mensagemDe(e));
    }
  }

  if (!resumo && !erro) return <Carregando texto="Carregando a administração..." />;

  return (
    <Pagina>
      <TituloPagina descricao="Contas, papéis e visão geral de todos os eventos.">Administração da plataforma</TituloPagina>

      {erro && <div className="mb-6"><Aviso>{erro}</Aviso></div>}
      {aviso && <div className="mb-6"><Aviso tom="ok">{aviso}</Aviso></div>}

      {resumo && (
        <div className="mb-10 grid gap-6 lg:grid-cols-[1fr_1fr]">
          <Folha className="p-5 sm:p-6">
            <h2 className="mb-4 text-xl font-extrabold">Números</h2>
            <dl className="grid grid-cols-2 gap-x-6 gap-y-3">
              {[
                ["Contas", resumo.contas],
                ["Inscrições ativas", resumo.inscricoesAtivas],
                ["Eventos ativos", resumo.eventosAtivos],
                ["Eventos cancelados", resumo.eventosCancelados],
                ["Organizadores", resumo.organizadores],
                ["Administração", resumo.administradores],
              ].map(([rotulo, valor]) => (
                <div key={rotulo} className="flex items-baseline justify-between gap-3 border-b border-linha pb-2">
                  <dt className="text-tinta-2">{rotulo}</dt>
                  <dd className="font-titulo text-xl font-extrabold tabular-nums">{Number(valor).toLocaleString("pt-BR")}</dd>
                </div>
              ))}
            </dl>
          </Folha>
          <Folha className="p-5 sm:p-6">
            <h2 className="mb-4 text-xl font-extrabold">Próximos eventos</h2>
            {resumo.proximosEventos.length === 0 ? (
              <p className="text-tinta-2">Nenhum evento por vir.</p>
            ) : (
              <ul className="flex flex-col divide-y divide-linha">
                {resumo.proximosEventos.map((e) => (
                  <li key={e.id} className="flex flex-wrap items-center justify-between gap-2 py-2.5">
                    <div>
                      <Link href={`/organizador/eventos/${e.id}/inscricoes`} className="font-bold text-tinta">{e.titulo}</Link>
                      <p className="text-[15px] text-tinta-2">
                        {periodoCurto(e)} · {plural(e.vagasOcupadas, "inscrição", "inscrições")} de {e.vagasTotais.toLocaleString("pt-BR")}
                      </p>
                    </div>
                    <Selo tom={TOM_STATUS[e.status]}>{ROTULO_STATUS[e.status]}</Selo>
                  </li>
                ))}
              </ul>
            )}
            <Link href="/organizador/eventos" className="mt-4 inline-block font-bold text-tinta">Ver todos os eventos</Link>
          </Folha>
        </div>
      )}

      <h2 className="mb-4 text-[1.6rem] font-extrabold">Contas</h2>
      <div className="mb-4 flex flex-wrap gap-3">
        <div className="relative w-full max-w-md">
          <Search aria-hidden className="pointer-events-none absolute left-3.5 top-1/2 size-5 -translate-y-1/2 text-tinta-3" />
          <input type="search" aria-label="Buscar conta" placeholder="Buscar por nome, email ou CPF" className={`${estiloEntrada} pl-11`}
            value={busca} onChange={(e) => setBusca(e.target.value)} />
        </div>
        <select aria-label="Filtrar por papel" className={estiloSelecaoCompacta} value={papel}
          onChange={(e) => { setPapel(e.target.value as "" | PapelUsuario); setPagina(0); }}>
          <option value="">Todos os papéis</option>
          <option value="ADMIN">Administração da plataforma</option>
          <option value="ORGANIZADOR">Organizadores</option>
          <option value="PARTICIPANTE">Participantes</option>
        </select>
      </div>
      <p className="mb-2 text-[15px] text-tinta-2" aria-live="polite">
        {contas ? plural(contas.total, "conta encontrada", "contas encontradas") : " "}
      </p>
      <div className="overflow-x-auto rounded-cracha bg-cracha shadow-leve">
        <table className="w-full border-collapse text-left text-[16px]">
          <thead>
            <tr className="border-b border-linha text-[14px] uppercase tracking-[0.05em] text-tinta-2">
              <th scope="col" className="px-4 py-3 font-bold">Nome</th>
              <th scope="col" className="px-4 py-3 font-bold">Email</th>
              <th scope="col" className="px-4 py-3 font-bold">CPF</th>
              <th scope="col" className="px-4 py-3 font-bold">Desde</th>
              <th scope="col" className="px-4 py-3 font-bold">Papel</th>
            </tr>
          </thead>
          <tbody>
            {contas?.itens.map((c) => {
              const souEu = c.id === usuario?.id;
              return (
                <tr key={c.id} className="border-b border-linha last:border-0">
                  <td className="px-4 py-3 font-bold">{c.nome}{souEu && <span className="font-normal text-tinta-2"> (você)</span>}</td>
                  <td className="px-4 py-3">{c.email}</td>
                  <td className="whitespace-nowrap px-4 py-3">{c.cpf}</td>
                  <td className="whitespace-nowrap px-4 py-3 text-tinta-2">{new Date(c.criadoEm).toLocaleDateString("pt-BR")}</td>
                  <td className="px-4 py-2">
                    <select aria-label={`Papel de ${c.nome}`} className={estiloSelecaoCompacta} value={c.papel} disabled={souEu}
                      title={souEu ? "Você não pode mudar o seu próprio papel" : undefined}
                      onChange={(e) => mudarPapel(c, e.target.value as PapelUsuario)}>
                      <option value="PARTICIPANTE">Participante</option>
                      <option value="ORGANIZADOR">Organizador</option>
                      <option value="ADMIN">Administração da plataforma</option>
                    </select>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
        {contas && contas.itens.length === 0 && <p className="p-6 text-tinta-2">Nenhuma conta encontrada.</p>}
      </div>
      {contas && contas.totalPaginas > 1 && (
        <div className="mt-4 flex items-center justify-center gap-4">
          <button onClick={() => setPagina(pagina - 1)} disabled={pagina === 0} aria-label="Página anterior"
            className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40">
            <ChevronLeft aria-hidden className="size-5" />
          </button>
          <p className="font-bold text-tinta-2">Página {pagina + 1} de {contas.totalPaginas}</p>
          <button onClick={() => setPagina(pagina + 1)} disabled={pagina + 1 >= contas.totalPaginas} aria-label="Próxima página"
            className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40">
            <ChevronRight aria-hidden className="size-5" />
          </button>
        </div>
      )}
      <p className="mt-4 text-[15px] text-tinta-2">
        Organizadores podem criar eventos. A administração da plataforma vê e altera tudo. A mudança vale na hora.
      </p>
    </Pagina>
  );
}
