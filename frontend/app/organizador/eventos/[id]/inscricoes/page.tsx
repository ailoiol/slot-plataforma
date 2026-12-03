"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { ArrowDown, ArrowUp, ChevronLeft, ChevronRight, Download, Search } from "lucide-react";
import type { Criterio, Evento, Inscrito, Pagina as PaginaApi } from "../../../../types";
import { api, baixar, mensagemDe } from "../../../../lib/api";
import { periodoCurto, plural } from "../../../../lib/formato";
import { tokenAtual } from "../../../../lib/sessao";
import { useExigirLogin } from "../../../../lib/useAreaDoOrganizador";
import MenuDoEvento from "../../../../components/MenuDoEvento";
import { Aviso, Botao, Carregando, estiloEntrada, estiloSelecaoCompacta, LinkVoltar, Pagina, Selo, TituloPagina, Vazio } from "../../../../components/ui";

type Ordem = "nome" | "cpf" | "criadoEm" | "status";
const POR_PAGINA = 50;

export default function InscritosPage() {
  const { id } = useParams<{ id: string }>();
  const eventoId = Number(id);
  useExigirLogin(`/organizador/eventos/${eventoId}/inscricoes`);

  const [evento, setEvento] = useState<Evento | null>(null);
  const [criterios, setCriterios] = useState<Criterio[]>([]);
  const [dados, setDados] = useState<PaginaApi<Inscrito> | null>(null);
  const [busca, setBusca] = useState("");
  const [buscaAplicada, setBuscaAplicada] = useState("");
  const [status, setStatus] = useState("");
  const [ordenar, setOrdenar] = useState<Ordem>("nome");
  const [direcao, setDirecao] = useState<"asc" | "desc">("asc");
  const [pagina, setPagina] = useState(0);
  const [carregadoPara, setCarregadoPara] = useState("");
  const [exportando, setExportando] = useState<"" | "csv" | "xlsx">("");
  const [erro, setErro] = useState("");

  useEffect(() => {
    if (!tokenAtual()) return;
    Promise.all([api<Evento>(`/eventos/${eventoId}`), api<Criterio[]>(`/eventos/${eventoId}/criterios`)])
      .then(([e, c]) => {
        setEvento(e);
        setCriterios(c);
      })
      .catch((e) => setErro(mensagemDe(e)));
  }, [eventoId]);

  // A busca só vai ao servidor depois que a pessoa para de digitar.
  useEffect(() => {
    const espera = setTimeout(() => {
      setBuscaAplicada(busca.trim());
      setPagina(0);
    }, 350);
    return () => clearTimeout(espera);
  }, [busca]);

  const filtros = new URLSearchParams({ ordenar, direcao, ...(buscaAplicada && { busca: buscaAplicada }), ...(status && { status }) });

  const consulta = new URLSearchParams({ ordenar, direcao, pagina: String(pagina), tamanho: String(POR_PAGINA) });
  if (buscaAplicada) consulta.set("busca", buscaAplicada);
  if (status) consulta.set("status", status);
  const chaveConsulta = consulta.toString();
  const carregando = carregadoPara !== chaveConsulta;

  useEffect(() => {
    if (!tokenAtual()) return;
    let ativo = true;
    api<PaginaApi<Inscrito>>(`/eventos/${eventoId}/inscricoes?${chaveConsulta}`)
      .then((d) => ativo && setDados(d))
      .catch((e) => ativo && setErro(mensagemDe(e)))
      .finally(() => ativo && setCarregadoPara(chaveConsulta));
    return () => {
      ativo = false;
    };
  }, [eventoId, chaveConsulta]);

  function ordenarPor(coluna: Ordem) {
    if (coluna === ordenar) setDirecao(direcao === "asc" ? "desc" : "asc");
    else {
      setOrdenar(coluna);
      setDirecao("asc");
    }
    setPagina(0);
  }

  async function exportar(formato: "csv" | "xlsx") {
    setErro("");
    setExportando(formato);
    try {
      await baixar(`/eventos/${eventoId}/inscricoes/exportar?formato=${formato}&${filtros}`, `inscritos.${formato}`);
    } catch (e) {
      setErro(mensagemDe(e));
    } finally {
      setExportando("");
    }
  }

  if (!evento && !erro) return <Carregando texto="Carregando inscritos..." />;
  if (!evento) {
    return (
      <Pagina>
        <Aviso titulo="Não foi possível abrir a lista">{erro}</Aviso>
        <div className="mt-4"><LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar></div>
      </Pagina>
    );
  }

  return (
    <Pagina>
      <LinkVoltar href="/organizador/eventos">Equipe</LinkVoltar>
      <div className="mt-3">
        <TituloPagina descricao={`${periodoCurto(evento)} · ${plural(evento.vagasOcupadas, "inscrição ativa", "inscrições ativas")} de ${plural(evento.vagasTotais, "vaga", "vagas")}`}>
          {evento.titulo}
        </TituloPagina>
      </div>
      <MenuDoEvento eventoId={eventoId} slug={evento.slug} />

      {erro && <div className="mb-4"><Aviso>{erro}</Aviso></div>}

      <div className="mb-4 flex flex-wrap items-end gap-3">
        <div className="relative w-full max-w-md">
          <Search aria-hidden className="pointer-events-none absolute left-3.5 top-1/2 size-5 -translate-y-1/2 text-tinta-3" />
          <input type="search" aria-label="Buscar inscrito" placeholder="Buscar por nome, CPF ou email" className={`${estiloEntrada} pl-11`}
            value={busca} onChange={(e) => setBusca(e.target.value)} />
        </div>
        <select aria-label="Situação" className={estiloSelecaoCompacta} value={status}
          onChange={(e) => { setStatus(e.target.value); setPagina(0); }}>
          <option value="">Todas as situações</option>
          <option value="ativa">Confirmadas</option>
          <option value="cancelada">Canceladas</option>
        </select>
        <div className="ml-auto flex gap-2">
          <Botao variante="secundario" carregando={exportando === "csv"} onClick={() => exportar("csv")}>
            <Download aria-hidden className="size-5" /> CSV
          </Botao>
          <Botao variante="secundario" carregando={exportando === "xlsx"} onClick={() => exportar("xlsx")}>
            <Download aria-hidden className="size-5" /> Excel
          </Botao>
        </div>
      </div>

      {dados && dados.total === 0 && !buscaAplicada && !status ? (
        <Vazio titulo="Nenhuma inscrição ainda">
          Compartilhe a página do evento: <Link href={`/eventos/${evento.slug}`} className="font-bold text-tinta">/eventos/{evento.slug}</Link>
        </Vazio>
      ) : (
        <>
          <p className="mb-2 text-[15px] text-tinta-2" aria-live="polite">
            {dados ? plural(dados.total, "inscrição encontrada", "inscrições encontradas") : " "}
            {" · a exportação usa os mesmos filtros"}
          </p>
          <div className={`overflow-x-auto rounded-cracha bg-cracha shadow-leve ${carregando ? "opacity-60" : ""}`} aria-busy={carregando}>
            <table className="w-full border-collapse text-left text-[16px]">
              <thead>
                <tr className="border-b border-linha text-[14px] text-tinta-2">
                  <Cabecalho coluna="nome" ordenar={ordenar} direcao={direcao} onOrdenar={ordenarPor}>Participante</Cabecalho>
                  <Cabecalho coluna="cpf" ordenar={ordenar} direcao={direcao} onOrdenar={ordenarPor}>CPF</Cabecalho>
                  <th scope="col" className="px-4 py-2 font-bold uppercase tracking-[0.05em]">Celular</th>
                  {criterios.map((c) => (
                    <th key={c.id} scope="col" className="px-4 py-2 font-bold uppercase tracking-[0.05em]">{c.campo}</th>
                  ))}
                  <th scope="col" className="px-4 py-2 font-bold uppercase tracking-[0.05em]">Responsável</th>
                  <Cabecalho coluna="status" ordenar={ordenar} direcao={direcao} onOrdenar={ordenarPor}>Situação</Cabecalho>
                  <Cabecalho coluna="criadoEm" ordenar={ordenar} direcao={direcao} onOrdenar={ordenarPor}>Inscrito em</Cabecalho>
                </tr>
              </thead>
              <tbody>
                {dados?.itens.map((i) => (
                  <tr key={i.id} className="border-b border-linha last:border-0 hover:bg-mesa/60">
                    <td className="px-4 py-3 font-bold">
                      <Link href={`/organizador/eventos/${eventoId}/inscricoes/${i.id}`} className="text-tinta">{i.nomeParticipante}</Link>
                    </td>
                    <td className="whitespace-nowrap px-4 py-3">{i.cpfParticipante}</td>
                    <td className="whitespace-nowrap px-4 py-3">{i.telefoneParticipante ?? "—"}</td>
                    {criterios.map((c) => <td key={c.id} className="px-4 py-3">{i.respostas[c.id] ?? "—"}</td>)}
                    <td className="px-4 py-3">
                      {i.responsavel.nome}
                      <span className="block text-[14px] text-tinta-2">{i.emailResponsavel}</span>
                    </td>
                    <td className="px-4 py-3">
                      {i.status === "ativa" ? <Selo tom="ok">Confirmada</Selo> : <Selo tom="neutro">Cancelada</Selo>}
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-tinta-2">{new Date(i.criadoEm).toLocaleDateString("pt-BR")}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {dados && dados.itens.length === 0 && <p className="p-6 text-tinta-2">Ninguém encontrado com esses filtros.</p>}
          </div>

          {dados && dados.totalPaginas > 1 && (
            <div className="mt-4 flex items-center justify-center gap-4">
              <button onClick={() => setPagina(pagina - 1)} disabled={pagina === 0} aria-label="Página anterior"
                className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40">
                <ChevronLeft aria-hidden className="size-5" />
              </button>
              <p className="font-bold text-tinta-2">Página {pagina + 1} de {dados.totalPaginas}</p>
              <button onClick={() => setPagina(pagina + 1)} disabled={pagina + 1 >= dados.totalPaginas} aria-label="Próxima página"
                className="grid size-11 place-items-center rounded-full bg-cracha shadow-leve disabled:opacity-40">
                <ChevronRight aria-hidden className="size-5" />
              </button>
            </div>
          )}
        </>
      )}
    </Pagina>
  );
}

function Cabecalho({ coluna, ordenar, direcao, onOrdenar, children }: {
  coluna: Ordem; ordenar: Ordem; direcao: "asc" | "desc"; onOrdenar: (c: Ordem) => void; children: string;
}) {
  const ativo = ordenar === coluna;
  const Seta = direcao === "asc" ? ArrowUp : ArrowDown;
  return (
    <th scope="col" aria-sort={ativo ? (direcao === "asc" ? "ascending" : "descending") : "none"} className="px-4 py-2">
      <button onClick={() => onOrdenar(coluna)} className="flex min-h-9 items-center gap-1 font-bold uppercase tracking-[0.05em] hover:text-tinta">
        {children}
        {ativo && <Seta aria-hidden className="size-4" />}
      </button>
    </th>
  );
}
