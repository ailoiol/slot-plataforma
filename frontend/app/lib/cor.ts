import type { CSSProperties } from "react";

export const COR_PADRAO = "#2f5fd0";

function luminancia(hex: string) {
  const canais = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255);
  const [r, g, b] = canais.map((c) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

/** Branco ou tinta, o que tiver mais contraste sobre a cor do evento. */
export function textoSobre(hex: string) {
  const l = luminancia(hex);
  const contrasteBranco = 1.05 / (l + 0.05);
  const contrasteTinta = (l + 0.05) / (luminancia("#1d1d1f") + 0.05);
  return contrasteBranco >= contrasteTinta ? "#ffffff" : "#1d1d1f";
}

/** Variáveis CSS que pintam cordão, faixa, botões e foco na cor do evento. */
export function estiloDoEvento(cor: string | null | undefined): CSSProperties {
  const hex = cor && /^#[0-9a-f]{6}$/i.test(cor) ? cor.toLowerCase() : COR_PADRAO;
  return { "--evento": hex, "--sobre-evento": textoSobre(hex) } as CSSProperties;
}
