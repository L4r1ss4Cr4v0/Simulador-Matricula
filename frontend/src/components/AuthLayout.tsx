import type { ReactNode } from "react";
import { Logo } from "./Layout";

export function AuthLayout({
  titulo,
  subtitulo,
  children,
  largura = 420,
}: {
  titulo: string;
  subtitulo: string;
  children: ReactNode;
  largura?: number;
}) {
  return (
    <div className="grid min-h-screen lg:grid-cols-[minmax(0,1fr)_minmax(0,0.92fr)]">
      <section className="flex min-h-screen flex-col items-center px-8 py-10 sm:px-14 xl:px-20">
        <Logo className="self-start" to="/login" />
        <div className="my-auto w-full py-14" style={{ maxWidth: largura }}>
          <h1 className="text-[44px] leading-[1.05] font-normal tracking-tight">
            {titulo}
          </h1>
          <p className="mt-4 text-[17px] leading-relaxed text-muted">
            {subtitulo}
          </p>
          <div className="mt-10">{children}</div>
        </div>
      </section>
      <aside
        className="sticky top-0 flex h-screen flex-col items-center justify-center gap-8 overflow-hidden bg-verde-escuro px-12 text-center max-lg:hidden"
        style={{
          backgroundImage:
            "radial-gradient(circle at 50% 42%, rgba(15,67,45,0.95) 0%, rgba(10,46,36,1) 62%), repeating-linear-gradient(45deg, rgba(179,154,107,0.06) 0 2px, transparent 2px 22px)",
        }}
      >
        <img
          src="/logo-utm-grande.webp"
          alt="Brasão da Universidade Thales de Mileto"
          className="w-[min(78%,440px)] drop-shadow-[0_18px_40px_rgba(0,0,0,0.45)]"
        />
        <div>
          <p className="text-[13px] tracking-[0.28em] text-dourado uppercase">Portal de matrículas</p>
          <p className="mt-2 text-[22px] text-white">Universidade Thales de Mileto</p>
        </div>
        <span aria-hidden className="absolute inset-x-0 bottom-0 h-1.5 bg-primary" />
      </aside>
    </div>
  );
}
