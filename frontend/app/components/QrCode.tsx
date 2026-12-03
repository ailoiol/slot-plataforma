"use client";

import { useEffect, useState } from "react";
import QRCode from "qrcode";

/** QR desenhado em SVG (nítido em qualquer tela), com margem branca para leitura. */
export default function QrCode({ valor, rotulo, tamanho = 200 }: { valor: string; rotulo: string; tamanho?: number }) {
  const [svg, setSvg] = useState<string | null>(null);

  useEffect(() => {
    let ativo = true;
    QRCode.toString(valor, { type: "svg", margin: 0, errorCorrectionLevel: "M", color: { dark: "#1d1d1f", light: "#ffffff" } })
      .then((s) => ativo && setSvg(s))
      .catch(() => ativo && setSvg(""));
    return () => {
      ativo = false;
    };
  }, [valor]);

  return (
    <div
      role="img"
      aria-label={rotulo}
      style={{ width: tamanho, height: tamanho }}
      className="bg-white p-0 [&_svg]:block [&_svg]:h-full [&_svg]:w-full"
    >
      {svg === null ? (
        <div className="h-full w-full animate-pulse rounded-controle bg-mesa" />
      ) : (
        <div className="h-full w-full" dangerouslySetInnerHTML={{ __html: svg }} />
      )}
    </div>
  );
}
