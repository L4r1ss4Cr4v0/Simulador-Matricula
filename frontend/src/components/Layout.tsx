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
      aria-label="Universidade Thales de Mileto, página inicial"
    >
      <img src="/logo-utm.webp" alt="" className="h-10 w-auto" />
      <span className="flex flex-col leading-none">
        <span className={`text-[17px] font-semibold tracking-tight ${claro ? "text-white" : "text-primary"}`}>
          UTM
        </span>
        <span className={`mt-1 text-[11px] whitespace-nowrap ${claro ? "text-white/75" : "text-muted"} max-sm:hidden`}>
          Universidade Thales de Mileto
        </span>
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
      <header className="sticky top-0 z-40 border-t-[3px] border-b border-t-primary border-b-line bg-white">
        <div className="mx-auto flex max-w-[1280px] flex-wrap items-center gap-x-4 px-4 sm:px-8 lg:gap-x-10">
          <Logo to={AREA[perfil]} className="h-16" />
          <nav
            className="order-3 -mx-4 flex h-12 w-[calc(100%+2rem)] items-stretch gap-7 overflow-x-auto border-t border-line px-4 lg:order-none lg:mx-0 lg:h-16 lg:w-auto lg:border-0 lg:px-0"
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
                      ? "border-primary text-primary"
                      : "border-transparent text-muted hover:text-ink"
                  }`
                }
              >
                {rotulo}
              </NavLink>
            ))}
          </nav>
          <div className="ml-auto flex h-16 items-center gap-3 text-sm sm:gap-4">
            <div className="text-right leading-tight">
              <p className="max-w-[120px] truncate sm:max-w-[220px]">{usuario.nome}</p>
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
      <main className="mx-auto flex max-w-[1280px] flex-col gap-7 px-4 pt-8 pb-16 sm:px-8 sm:pt-10">
        {children}
      </main>
    </div>
  );
}
