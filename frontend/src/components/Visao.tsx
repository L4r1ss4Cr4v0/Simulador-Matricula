import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import type { Periodo } from "../api";
import { FundoVinho } from "./FundoVinho";
import { Icon } from "./Icon";

const DIA = 86_400_000;

export const dataCurta = (iso: string | number) =>
  new Date(iso)
    .toLocaleDateString("pt-BR", { day: "2-digit", month: "short" })
    .replace(".", "");

export function Banner({
  sobre,
  titulo,
  texto,
  acao,
}: {
  sobre: string;
  titulo: string;
  texto?: string;
  acao?: { to: string; rotulo: string };
}) {
  return (
    <section className="relative isolate overflow-hidden px-7 py-10 text-white sm:px-12 sm:py-12">
      <FundoVinho />
      <div className="flex flex-wrap items-end justify-between gap-6">
        <div className="min-w-0">
          <p className="text-[12px] font-medium tracking-[0.22em] text-white/70 uppercase">
            {sobre}
          </p>
          <h1 className="mt-3 font-display text-[44px] leading-[0.95] font-extrabold tracking-[-0.04em] sm:text-[56px]">
            {titulo}
          </h1>
          {texto && <p className="mt-4 text-[15px] text-white/80">{texto}</p>}
        </div>
        {acao && (
          <Link
            to={acao.to}
            className="inline-flex h-11 items-center gap-2 bg-white px-5 text-[12px] font-semibold tracking-[0.16em] text-ink uppercase transition hover:bg-marfim"
          >
            {acao.rotulo}
            <Icon name="arrowRight" size={16} className="text-primary" />
          </Link>
        )}
      </div>
    </section>
  );
}

export function Secao({
  titulo,
  extra,
  children,
  className = "",
}: {
  titulo: string;
  extra?: ReactNode;
  children: ReactNode;
  className?: string;
}) {
  return (
    <section className={`border-t border-ink pt-5 ${className}`}>
      <div className="mb-6 flex items-baseline justify-between gap-4">
        <h2 className="text-[12px] font-bold tracking-[0.22em] uppercase">
          {titulo}
        </h2>
        {extra && <div className="text-[13px] text-muted">{extra}</div>}
      </div>
      {children}
    </section>
  );
}

/** Régua do período: cada traço é um dia; o ponto vermelho marca hoje. */
export function Prazo({
  periodo,
  agora = Date.now(),
}: {
  periodo: Periodo;
  agora?: number;
}) {
  const inicio = new Date(periodo.inicio).getTime();
  const fim = new Date(periodo.fim).getTime();
  const total = Math.max(1, Math.round((fim - inicio) / DIA));
  const pos = Math.min(1, Math.max(0, (agora - inicio) / (fim - inicio)));
  const encerrado = periodo.encerrado || agora > fim;
  const antes = agora < inicio;
  const dias = Math.ceil(((antes ? inicio : fim) - agora) / DIA);

  const [numero, legenda] = encerrado
    ? ["—", "Período encerrado"]
    : antes
      ? [String(dias), dias === 1 ? "dia para abrir" : "dias para abrir"]
      : [
          String(Math.max(0, dias)),
          dias === 1 ? "dia restante" : "dias restantes",
        ];

  return (
    <div className="grid items-end gap-x-10 gap-y-6 md:grid-cols-[auto_1fr]">
      <div>
        <p className="font-display text-[88px] leading-[0.8] font-extrabold tracking-[-0.06em] tabular-nums">
          {numero}
        </p>
        <p className="mt-3 text-[14px] text-muted">{legenda}</p>
      </div>
      <div
        className="pb-1"
        role="img"
        aria-label={`Período de ${dataCurta(inicio)} a ${dataCurta(fim)}`}
      >
        <div className="relative h-10">
          <div className="absolute inset-x-0 bottom-0 flex h-full items-end justify-between">
            {Array.from({ length: total + 1 }, (_, i) => (
              <span
                key={i}
                className={`w-px ${i === 0 || i === total ? "h-full bg-ink" : i % 7 === 0 ? "h-1/2 bg-ink/50" : "h-1/4 bg-ink/25"}`}
              />
            ))}
          </div>
          <span
            className="absolute bottom-0 left-0 h-[2px] bg-ink"
            style={{ width: `${pos * 100}%` }}
          />
          <span className="absolute right-0 bottom-0 left-0 h-px bg-ink/20" />
          {!encerrado && !antes && (
            <span
              className="absolute -top-1 -translate-x-1/2"
              style={{ left: `${pos * 100}%` }}
            >
              <span className="block h-2.5 w-2.5 rounded-full bg-primary ring-4 ring-white" />
            </span>
          )}
        </div>
        <div className="relative mt-3 flex justify-between text-[12px] font-medium text-muted">
          <span>{dataCurta(inicio)}</span>
          {!encerrado && !antes && pos > 0.12 && pos < 0.88 && (
            <span
              className="absolute -translate-x-1/2 text-primary"
              style={{ left: `${pos * 100}%` }}
            >
              hoje
            </span>
          )}
          <span>{dataCurta(fim)}</span>
        </div>
      </div>
    </div>
  );
}
