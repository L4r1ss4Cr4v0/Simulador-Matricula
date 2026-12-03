import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { FundoVinho } from "./FundoVinho";

export function AuthLayout({
  titulo,
  subtitulo,
  children,
}: {
  titulo: string;
  subtitulo?: string;
  children: ReactNode;
}) {
  return (
    <div className="relative isolate grid min-h-screen place-items-center overflow-hidden px-4 py-4">
      <FundoVinho />
      <main className="w-full max-w-[400px] border-[5px] border-white bg-white px-7 pt-7 pb-7 shadow-[0_40px_90px_-30px_rgba(0,0,0,0.75)] outline outline-1 -outline-offset-[10px] outline-primary/40 sm:px-10 [&_input]:h-11 [&_input]:text-[14px] [&_input]:rounded-none [&_input]:border-0 [&_input]:border-b [&_input]:border-line [&_input]:bg-transparent [&_input]:px-0 [&_input]:focus:border-primary">
        <Link
          to="/login"
          className="mx-auto block w-fit"
          aria-label="Universidade Thales de Mileto"
        >
          <img
            src="/logo-utm.webp"
            alt="Brasão da Universidade Thales de Mileto"
            className="h-30 w-auto"
          />
        </Link>
        <h1 className="mt-4 text-center font-display text-[26px] leading-none font-extrabold tracking-[-0.03em] text-ink">
          {titulo}
        </h1>
        <span
          aria-hidden
          className="mx-auto mt-3 block h-[2px] w-8 bg-primary"
        />
        {subtitulo && (
          <p className="mt-3 text-center text-[13px] leading-relaxed text-muted">
            {subtitulo}
          </p>
        )}
        <div className="mt-6 text-[14px]">{children}</div>
      </main>
    </div>
  );
}

export function CampoIcone({
  icone,
  children,
}: {
  icone: ReactNode;
  children: ReactNode;
}) {
  return (
    <div className="relative [&_input]:!pl-8">
      <span className="pointer-events-none absolute top-1/2 left-0 -translate-y-1/2 text-muted">
        {icone}
      </span>
      {children}
    </div>
  );
}
