import { useState, type ReactNode } from "react";
import {
  Link,
  Navigate,
  NavLink,
  useLocation,
  useNavigate,
} from "react-router-dom";
import { Icon, type IconName } from "./Icon";
import { AREA, NOME_PERFIL, sair, usuarioLogado, type Perfil } from "../api";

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
        <span
          className={`text-[17px] font-semibold tracking-tight ${claro ? "text-white" : "text-primary"}`}
        >
          UTM
        </span>
        <span
          className={`mt-1 text-[11px] whitespace-nowrap ${claro ? "text-white/75" : "text-muted"} max-sm:hidden`}
        >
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
    ["/aluno", "Início"],
    ["/aluno/matricula", "Matrícula"],
    ["/aluno/matriculas", "Minhas matrículas"],
    ["/aluno/financeiro", "Financeiro"],
  ],
  PROFESSOR: [["/professor", "Minhas turmas"]],
};

function Listras() {
  return (
    <span aria-hidden className="absolute inset-y-0 left-0 z-10 flex">
      <span className="w-[5px] bg-primary" />
      <span className="w-[3px] bg-white" />
      <span className="w-[2px] bg-primary" />
    </span>
  );
}

function iniciais(nome: string) {
  return nome
    .split(" ")
    .filter(Boolean)
    .map((p) => p[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();
}

const ICONE: Record<string, IconName> = {
  "/secretaria": "dashboard",
  "/secretaria/cursos": "book",
  "/secretaria/pessoas": "users",
  "/secretaria/curriculos": "layers",
  "/secretaria/periodos": "calendar",
  "/secretaria/turmas": "grid",
  "/secretaria/cobrancas": "receipt",
  "/aluno": "dashboard",
  "/aluno/matricula": "cap",
  "/aluno/financeiro": "wallet",
  "/aluno/matriculas": "list",
  "/professor": "users",
};

function Menu({
  perfil,
  onNavegar,
  curta = false,
}: {
  perfil: Perfil;
  onNavegar?: () => void;
  curta?: boolean;
}) {
  return (
    <nav
      className={`flex flex-col gap-1 ${curta ? "px-3" : "pr-3 pl-5"}`}
      aria-label="Menu"
    >
      {!curta && (
        <p className="px-3 pb-3 text-[10px] tracking-[0.3em] text-muted uppercase">
          {NOME_PERFIL[perfil]}
        </p>
      )}
      {MENU[perfil].map(([to, rotulo]) => (
        <NavLink
          key={to}
          to={to}
          end
          onClick={onNavegar}
          title={curta ? rotulo : undefined}
          aria-label={curta ? rotulo : undefined}
          className={({ isActive }) =>
            `relative flex h-11 items-center gap-3 text-[14px] transition ${curta ? "justify-center" : "px-3"} ${
              isActive
                ? "bg-primary-50 font-medium text-primary before:absolute before:inset-y-0 before:left-0 before:w-[3px] before:bg-primary"
                : "text-ink/70 hover:bg-stage hover:text-primary"
            }`
          }
        >
          <Icon name={ICONE[to] ?? "file"} size={18} />
          {!curta && rotulo}
        </NavLink>
      ))}
    </nav>
  );
}

export function Layout({
  perfil,
  children,
}: {
  perfil: Perfil;
  children: ReactNode;
}) {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const [aberto, setAberto] = useState(false);
  const [recolhida, setRecolhida] = useState(() => {
    try {
      return localStorage.getItem("menu-recolhido") === "1";
    } catch {
      return false;
    }
  });
  const alternar = () =>
    setRecolhida((r) => {
      try {
        localStorage.setItem("menu-recolhido", r ? "0" : "1");
      } catch {
        /* sem armazenamento: só não lembra a escolha */
      }
      return !r;
    });
  const usuario = usuarioLogado();
  if (!usuario) return <Navigate to="/login" replace />;
  if (usuario.perfil !== perfil)
    return <Navigate to={AREA[usuario.perfil]} replace />;

  const secao = MENU[perfil].find(([to]) => to === pathname)?.[1] ?? "";
  const sairDaConta = () => {
    sair();
    navigate("/login", { replace: true });
  };

  const lateral = (curta: boolean) => (
    <>
      <Link
        to={AREA[perfil]}
        className={`flex flex-col items-center gap-2.5 border-b border-line ${curta ? "px-2 pt-6 pb-5" : "px-6 pt-8 pb-6"}`}
        aria-label="Universidade Thales de Mileto, página inicial"
      >
        <img
          src="/logo-utm.webp"
          alt=""
          className={`w-auto transition-all ${curta ? "h-10" : "h-[72px]"}`}
        />
        <span
          className={`font-display leading-none font-extrabold text-primary ${curta ? "text-[13px] tracking-[0.18em]" : "text-[22px] tracking-[0.28em]"}`}
        >
          UTM
        </span>
      </Link>
      <div className="mt-7 flex-1 overflow-y-auto">
        <Menu
          perfil={perfil}
          curta={curta}
          onNavegar={() => setAberto(false)}
        />
      </div>
      <button
        type="button"
        onClick={sairDaConta}
        title={curta ? "Sair" : undefined}
        aria-label={curta ? "Sair" : undefined}
        className={`flex h-14 items-center gap-3 border-t border-line text-[12px] tracking-[0.18em] text-muted uppercase transition hover:text-primary ${curta ? "justify-center" : "px-6"}`}
      >
        <Icon name="logout" size={18} />
        {!curta && "Sair"}
      </button>
    </>
  );

  return (
    <div
      className={`min-h-screen bg-stage lg:grid ${recolhida ? "lg:grid-cols-[82px_minmax(0,1fr)]" : "lg:grid-cols-[256px_minmax(0,1fr)]"}`}
    >
      <aside className="relative border-r border-line bg-white max-lg:hidden">
        <Listras />
        <div className="sticky top-0 flex h-screen flex-col pl-[10px]">
          {lateral(recolhida)}
          <button
            type="button"
            onClick={alternar}
            aria-label={recolhida ? "Expandir menu" : "Recolher menu"}
            title={recolhida ? "Expandir menu" : "Recolher menu"}
            className="absolute top-[86px] -right-3.5 z-20 grid h-7 w-7 place-items-center rounded-full border border-line bg-white text-muted shadow-sm transition hover:border-primary hover:text-primary"
          >
            <Icon name={recolhida ? "chevRight" : "chevLeft"} size={14} />
          </button>
        </div>
      </aside>
      {aberto && (
        <div
          className="fixed inset-0 z-50 lg:hidden"
          role="dialog"
          aria-modal="true"
          aria-label="Menu"
        >
          <button
            type="button"
            aria-label="Fechar menu"
            className="absolute inset-0 bg-black/50"
            onClick={() => setAberto(false)}
          />
          <aside className="relative flex h-full w-72 max-w-[85vw] flex-col bg-white pl-[10px]">
            <Listras />
            {lateral(false)}
          </aside>
        </div>
      )}
      <div className="min-w-0">
        <header className="sticky top-0 z-30 flex h-[68px] items-center gap-3 border-b-2 border-primary bg-white px-4 sm:px-8">
          <button
            type="button"
            aria-label="Abrir menu"
            onClick={() => setAberto(true)}
            className="grid h-10 w-10 place-items-center rounded-md text-ink hover:bg-stage lg:hidden"
          >
            <Icon name="menu" size={20} />
          </button>
          <img src="/logo-utm.webp" alt="" className="h-9 w-auto lg:hidden" />
          <p className="truncate text-[12px] tracking-[0.22em] text-muted uppercase max-sm:hidden">
            {secao}
          </p>
          <div className="ml-auto flex items-center gap-3">
            <div className="text-right leading-tight">
              <p className="max-w-[140px] truncate text-sm sm:max-w-[220px]">
                {usuario.nome}
              </p>
              <p className="text-xs text-muted">
                {NOME_PERFIL[usuario.perfil]}
              </p>
            </div>
            <span className="grid h-10 w-10 place-items-center rounded-full bg-primary text-[13px] font-medium tracking-wider text-white">
              {iniciais(usuario.nome)}
            </span>
          </div>
        </header>
        <main className="mx-auto flex max-w-[1240px] flex-col gap-8 px-4 pt-10 pb-20 sm:px-10">
          {children}
        </main>
      </div>
    </div>
  );
}
