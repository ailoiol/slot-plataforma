import type { Metadata } from "next";
import { Archivo, Atkinson_Hyperlegible } from "next/font/google";
import { Suspense } from "react";
import "./globals.css";
import Cabecalho from "./components/cabecalho";
import { Carregando, Rodape } from "./components/ui";

const fonteTitulo = Archivo({
  variable: "--fonte-titulo",
  subsets: ["latin"],
  weight: ["600", "800"],
});

const fonteTexto = Atkinson_Hyperlegible({
  variable: "--fonte-texto",
  subsets: ["latin"],
  weight: ["400", "700"],
});

export const metadata: Metadata = {
  title: "SLOT · Inscrição em eventos",
  description: "Inscrições, programação e check-in de eventos",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="pt-BR"
      className={`${fonteTitulo.variable} ${fonteTexto.variable} h-full antialiased`}
    >
      <body className="min-h-full flex flex-col">
        <Suspense fallback={<div className="h-[61px] border-b border-linha" />}>
          <Cabecalho />
        </Suspense>
        <Suspense fallback={<Carregando />}>{children}</Suspense>
        <Rodape />
      </body>
    </html>
  );
}
