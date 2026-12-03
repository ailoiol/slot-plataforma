import Link from "next/link";
import type { ComponentProps, ReactNode } from "react";
import { AlertTriangle, ArrowLeft, CheckCircle2, Info, Loader2, XCircle } from "lucide-react";
import type { Tom } from "../lib/formato";

function cx(...classes: (string | false | null | undefined)[]) {
  return classes.filter(Boolean).join(" ");
}

/* ---------- Botões ---------- */

type Variante = "primario" | "secundario" | "perigo" | "discreto";

const VARIANTES: Record<Variante, string> = {
  primario:
    "bg-evento text-sobre-evento shadow-leve hover:brightness-110 active:brightness-95 disabled:shadow-none",
  secundario: "bg-cracha text-tinta ring-1 ring-inset ring-linha hover:bg-mesa active:bg-mesa-funda",
  perigo: "bg-cracha text-erro ring-1 ring-inset ring-erro/40 hover:bg-erro-fundo",
  discreto: "text-tinta-2 underline decoration-linha hover:text-tinta hover:decoration-tinta",
};

const BASE_BOTAO =
  "inline-flex min-h-11 items-center justify-center gap-2 rounded-controle px-5 font-bold transition-[filter,background-color] duration-150 disabled:cursor-not-allowed disabled:opacity-55";

type PropsBotao = ComponentProps<"button"> & { variante?: Variante; carregando?: boolean; largo?: boolean };

export function Botao({ variante = "primario", carregando, largo, className, children, disabled, ...props }: PropsBotao) {
  return (
    <button
      {...props}
      disabled={disabled || carregando}
      className={cx(BASE_BOTAO, variante !== "discreto" && VARIANTES[variante], variante === "discreto" && cx("min-h-11 px-1", VARIANTES.discreto), largo && "w-full", className)}
    >
      {carregando && <Loader2 aria-hidden className="size-5 animate-spin" />}
      {children}
    </button>
  );
}

type PropsLinkBotao = ComponentProps<typeof Link> & { variante?: Variante; largo?: boolean };

export function LinkBotao({ variante = "primario", largo, className, ...props }: PropsLinkBotao) {
  return (
    <Link
      {...props}
      className={cx(BASE_BOTAO, "no-underline", VARIANTES[variante], largo && "w-full", className)}
    />
  );
}

/* ---------- Formulário ---------- */

/** Caixa de seleção com largura do conteúdo (para filtros em linha). */
export const estiloSelecaoCompacta =
  "block min-h-12 rounded-controle bg-cracha px-3.5 text-[17px] text-tinta ring-1 ring-inset ring-linha hover:ring-tinta-3 focus:outline-none focus:ring-2 focus:ring-evento";

export const estiloEntrada =
  "block w-full min-h-12 rounded-controle bg-cracha px-3.5 text-[17px] text-tinta ring-1 ring-inset ring-linha placeholder:text-tinta-3 hover:ring-tinta-3 focus:outline-none focus:ring-2 focus:ring-evento disabled:bg-mesa aria-[invalid=true]:ring-2 aria-[invalid=true]:ring-erro";

export function Campo({
  rotulo,
  dica,
  erro,
  obrigatorio,
  children,
  htmlFor,
}: {
  rotulo: string;
  dica?: string;
  erro?: string;
  obrigatorio?: boolean;
  htmlFor: string;
  children: ReactNode;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={htmlFor} className="font-bold">
        {rotulo}
        {!obrigatorio && <span className="font-normal text-tinta-3"> (opcional)</span>}
      </label>
      {children}
      {dica && !erro && <p className="text-[15px] text-tinta-2">{dica}</p>}
      {erro && <p className="text-[15px] font-bold text-erro">{erro}</p>}
    </div>
  );
}

/* ---------- Selos e avisos ---------- */

const TONS: Record<Tom, { classe: string; icone: typeof Info }> = {
  ok: { classe: "bg-ok-fundo text-ok", icone: CheckCircle2 },
  atencao: { classe: "bg-atencao-fundo text-atencao-tinta", icone: AlertTriangle },
  erro: { classe: "bg-erro-fundo text-erro", icone: XCircle },
  neutro: { classe: "bg-mesa text-tinta-2", icone: Info },
};

/** Selo de estado: sempre ícone + texto, nunca só cor. */
export function Selo({ tom, children }: { tom: Tom; children: ReactNode }) {
  const { classe, icone: Icone } = TONS[tom];
  return (
    <span className={cx("inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-[15px] font-bold", classe)}>
      <Icone aria-hidden className="size-4 shrink-0" strokeWidth={2.5} />
      {children}
    </span>
  );
}

export function Aviso({ tom = "erro", titulo, children }: { tom?: Tom; titulo?: string; children: ReactNode }) {
  const { classe, icone: Icone } = TONS[tom];
  return (
    <div role={tom === "erro" ? "alert" : "status"} className={cx("flex gap-3 rounded-controle p-4", classe)}>
      <Icone aria-hidden className="mt-0.5 size-5 shrink-0" strokeWidth={2.5} />
      <div className="text-tinta">
        {titulo && <p className="font-bold">{titulo}</p>}
        <div className={titulo ? "text-tinta-2" : "font-bold"}>{children}</div>
      </div>
    </div>
  );
}

/* ---------- Estrutura ---------- */

export function Pagina({ children, estreita, className }: { children: ReactNode; estreita?: boolean; className?: string }) {
  return (
    <main className={cx("mx-auto w-full flex-1 px-4 pb-16 pt-6 sm:px-6 sm:pt-10", estreita ? "max-w-xl" : "max-w-6xl", className)}>
      {children}
    </main>
  );
}

export function TituloPagina({ children, descricao, acao, compacto }: { children: ReactNode; descricao?: ReactNode; acao?: ReactNode; compacto?: boolean }) {
  return (
    <div className={cx("flex flex-wrap items-end justify-between gap-4", compacto ? "mb-5 sm:mb-8" : "mb-8")}>
      <div>
        <h1 className={cx("font-extrabold leading-tight sm:text-[2.5rem]", compacto ? "text-[1.6rem]" : "text-[2rem]")}>{children}</h1>
        {descricao && <p className={cx("mt-2 max-w-[60ch] text-tinta-2", compacto && "max-sm:hidden")}>{descricao}</p>}
      </div>
      {acao}
    </div>
  );
}

/** Superfície de crachá: PVC branco sobre a mesa. */
export function Folha({ children, className }: { children: ReactNode; className?: string }) {
  return <div className={cx("rounded-cracha bg-cracha shadow-cracha", className)}>{children}</div>;
}

export function Carregando({ texto = "Carregando..." }: { texto?: string }) {
  return (
    <Pagina>
      <div role="status" aria-live="polite" className="flex flex-col gap-4">
        <span className="sr-only">{texto}</span>
        <div className="h-10 w-2/3 max-w-md animate-pulse rounded-controle bg-mesa-funda" />
        <div className="h-5 w-1/2 max-w-sm animate-pulse rounded-controle bg-mesa-funda" />
        <div className="mt-4 h-48 w-full animate-pulse rounded-cracha bg-mesa-funda" />
      </div>
    </Pagina>
  );
}

export function Vazio({ titulo, children, acao }: { titulo: string; children?: ReactNode; acao?: ReactNode }) {
  return (
    <Folha className="flex flex-col items-start gap-3 p-8">
      <h2 className="text-xl font-extrabold">{titulo}</h2>
      {children && <div className="max-w-[55ch] text-tinta-2">{children}</div>}
      {acao}
    </Folha>
  );
}

export function LinkVoltar({ href, children }: { href: string; children: ReactNode }) {
  return (
    <Link href={href} className="inline-flex min-h-11 items-center gap-2 font-bold text-tinta-2 no-underline hover:text-tinta">
      <ArrowLeft aria-hidden className="size-5 shrink-0" />
      {children}
    </Link>
  );
}

export function Rodape() {
  return (
    <footer className="px-4 pb-8 pt-4 text-center text-[14px] text-tinta-2">
      feito com <span className="font-titulo font-extrabold text-tinta-2">SLOT</span>
    </footer>
  );
}
