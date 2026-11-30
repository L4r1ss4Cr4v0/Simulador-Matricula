import type { ReactNode } from "react";
import { Link, Navigate, NavLink, useNavigate } from "react-router-dom";
import {
  AREA,
  NOME_PERFIL,
  sair,
  usuarioLogado,
  type Perfil,
} from "../api";

export function Logo({
  to = "/",
  claro = false,
  className = "",
}: {
  to?: string;
  claro?: boolean;
  className?: string;
}) {
  return (
    <Link
      to={to}
      className={`inline-flex shrink-0 items-center gap-2.5 ${claro ? "text-white" : "text-ink"} ${className}`}
      aria-label="Simulador de Matrículas"
    >
      <img src="/favicon.svg" alt="" className="h-8 w-8" />
      <span className="text-[17px] leading-none font-semibold tracking-tight">
        Matrículas
      </span>
    </Link>
  );
}

export const MENU: Record<Perfil, [string, string][]> = {
  SECRETARIA: [
    ["/secretaria", "Início"],
    ["/secretaria/cursos", "Cursos"],
    ["/secretaria/pessoas", "Pessoas"],
    ["/secretaria/curriculos", "Currículos"],
    ["/secretaria/periodos", "Períodos"],
    ["/secretaria/turmas", "Turmas"],
    ["/secretaria/cobrancas", "Cobranças"],
  ],
  ALUNO: [
    ["/aluno", "Matrícula"],
    ["/aluno/matriculas", "Minhas matrículas"],
  ],
  PROFESSOR: [["/professor", "Minhas turmas"]],
};

export function Layout({
  perfil,
  children,
}: {
  perfil: Perfil;
  children: ReactNode;
}) {
  const navigate = useNavigate();
  const usuario = usuarioLogado();
  if (!usuario) return <Navigate to="/login" replace />;
  if (usuario.perfil !== perfil)
    return <Navigate to={AREA[usuario.perfil]} replace />;

  return (
    <div className="min-h-screen bg-white">
      <header className="sticky top-0 z-40 border-b border-line bg-white">
        <div className="mx-auto flex h-16 max-w-[1280px] items-center gap-10 px-8">
          <Logo to={AREA[perfil]} />
          <nav
            className="flex h-full items-stretch gap-7 overflow-x-auto"
            aria-label="Menu"
          >
            {MENU[perfil].map(([to, rotulo]) => (
              <NavLink
                key={to}
                to={to}
                end
                className={({ isActive }) =>
                  `-mb-px flex items-center border-b-2 text-sm whitespace-nowrap transition ${
                    isActive
                      ? "border-ink text-ink"
                      : "border-transparent text-muted hover:text-ink"
                  }`
                }
              >
                {rotulo}
              </NavLink>
            ))}
          </nav>
          <div className="ml-auto flex items-center gap-4 text-sm">
            <div className="text-right leading-tight">
              <p className="max-w-[220px] truncate">{usuario.nome}</p>
              <p className="text-xs text-muted">{NOME_PERFIL[usuario.perfil]}</p>
            </div>
            <span className="h-6 w-px bg-line" />
            <button
              type="button"
              className="rounded-md border border-line px-4 py-2 text-muted transition hover:border-ink hover:text-ink"
              onClick={() => {
                sair();
                navigate("/login", { replace: true });
              }}
            >
              Sair
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto flex max-w-[1280px] flex-col gap-7 px-8 pt-10 pb-16">
        {children}
      </main>
    </div>
  );
}
