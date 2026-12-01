export const API_URL =
  (import.meta.env.VITE_API_URL as string | undefined) ??
  "http://localhost:8080/api";

export type Perfil = "ALUNO" | "PROFESSOR" | "SECRETARIA";

export interface Usuario {
  id: string;
  nome: string;
  login: string;
  email: string | null;
  perfil: Perfil;
}

export interface Aluno extends Usuario {
  matricula: string;
  cursoId: string;
}

export interface Professor extends Usuario {
  titulacao: string | null;
}

export interface DadosPessoa {
  nome: string;
  email: string;
  login: string;
  senha: string;
}

export interface Disciplina {
  id: string;
  codigo: string;
  nome: string;
  creditos: number;
  valor: number;
}

export interface Curso {
  id: string;
  nome: string;
  creditos: number;
  disciplinaIds: string[];
}

export type StatusTurma = "ABERTA" | "LOTADA" | "ATIVA" | "CANCELADA";

export interface Turma {
  id: string;
  semestre: string;
  cursoNome: string;
  disciplina: Disciplina;
  professorId: string;
  professorNome: string;
  inscritos: number;
  vagas: number;
  status: StatusTurma;
}

export const MAXIMO_ALUNOS = 60;
export const MINIMO_ALUNOS = 3;

export const STATUS_TURMA: Record<StatusTurma, { rotulo: string; cor: string; fundo: string }> = {
  ABERTA: { rotulo: "Aberta", cor: "#2b6cb0", fundo: "#eef4fb" },
  LOTADA: { rotulo: "Lotada", cor: "#b7791f", fundo: "#fbf6ea" },
  ATIVA: { rotulo: "Ativa", cor: "#2f855a", fundo: "#eef7f2" },
  CANCELADA: { rotulo: "Cancelada", cor: "#c0392b", fundo: "#fbefed" },
};

export interface Curriculo {
  id: string;
  semestre: string;
  cursoId: string;
  cursoNome: string;
  turmas: Turma[];
  geradoEm: string;
  editavel: boolean;
}

export interface ItemCobranca {
  disciplinaCodigo: string;
  disciplinaNome: string;
  creditos: number;
  valor: number;
}

export interface Cobranca {
  id: string;
  alunoId: string;
  semestre: string;
  itens: ItemCobranca[];
  valorTotal: number;
  notificadaEm: string;
  notificacoes: number;
}

export interface CobrancaAluno {
  cobranca: Cobranca;
  alunoNome: string;
  alunoMatricula: string;
}

export type TipoMatricula = "OBRIGATORIA" | "OPTATIVA";
export type StatusMatricula = "ATIVA" | "CANCELADA" | "TURMA_CANCELADA";

export const TIPO: Record<TipoMatricula, string> = {
  OBRIGATORIA: "Obrigatória",
  OPTATIVA: "Optativa",
};

export const STATUS_MATRICULA: Record<StatusMatricula, [string, string]> = {
  ATIVA: ["Ativa", "#2f855a"],
  CANCELADA: ["Cancelada por você", "#6b7385"],
  TURMA_CANCELADA: ["Disciplina cancelada", "#c0392b"],
};

export interface Matricula {
  id: string;
  semestre: string;
  tipo: TipoMatricula;
  status: StatusMatricula;
  criadaEm: string;
  canceladaEm: string | null;
  turma: Turma;
}

export interface Oferta {
  periodo: Periodo | null;
  cursoNome: string;
  turmas: Turma[];
  matriculas: Matricula[];
  obrigatorias: number;
  optativas: number;
  limiteObrigatorias: number;
  limiteOptativas: number;
}

export interface AlunoResumo {
  id: string;
  nome: string;
  matricula: string;
  email: string | null;
  tipo: TipoMatricula;
}

export interface TurmaComAlunos {
  turma: Turma;
  alunos: AlunoResumo[];
}

export interface Periodo {
  id: string;
  semestre: string;
  inicio: string;
  fim: string;
  encerrado: boolean;
  encerradoEm: string | null;
}

export type SituacaoPeriodo = "AGENDADO" | "ABERTO" | "AGUARDANDO" | "ENCERRADO";

export function situacaoPeriodo(p: Periodo, agora = Date.now()): SituacaoPeriodo {
  if (p.encerrado) return "ENCERRADO";
  if (agora < Date.parse(p.inicio)) return "AGENDADO";
  if (agora <= Date.parse(p.fim)) return "ABERTO";
  return "AGUARDANDO";
}

export const SITUACAO_PERIODO: Record<SituacaoPeriodo, [string, string]> = {
  AGENDADO: ["Agendado", "text-ink"],
  ABERTO: ["Aberto", "text-ok"],
  AGUARDANDO: ["Prazo encerrado", "text-warn"],
  ENCERRADO: ["Encerrado", "text-muted"],
};

export interface Sessao {
  token: string;
  expiraEm: string;
  usuario: Usuario;
}

const CHAVE = "matriculas.sessao";

export function sessao(): Sessao | null {
  try {
    const salva = localStorage.getItem(CHAVE);
    if (!salva) return null;
    const s = JSON.parse(salva) as Sessao;
    if (Date.parse(s.expiraEm) <= Date.now()) {
      localStorage.removeItem(CHAVE);
      return null;
    }
    return s;
  } catch {
    return null;
  }
}

export function usuarioLogado<T extends Usuario = Usuario>(): T | null {
  return (sessao()?.usuario as T | undefined) ?? null;
}

export function salvarSessao(s: Sessao) {
  localStorage.setItem(CHAVE, JSON.stringify(s));
}

export function sair() {
  localStorage.removeItem(CHAVE);
}

export const AREA: Record<Perfil, string> = {
  SECRETARIA: "/secretaria",
  ALUNO: "/aluno",
  PROFESSOR: "/professor",
};

export const NOME_PERFIL: Record<Perfil, string> = {
  SECRETARIA: "Secretaria",
  ALUNO: "Aluno",
  PROFESSOR: "Professor",
};

const MENSAGEM_PADRAO: Record<number, string> = {
  400: "Confira os dados informados e tente novamente.",
  401: "Usuário ou senha inválidos.",
  403: "Você não tem permissão para fazer isso.",
  404: "Não encontramos o que você procurou.",
  409: "Essa operação conflita com os dados atuais.",
  429: "Muitas tentativas. Aguarde alguns minutos.",
  503: "O serviço está temporariamente indisponível. Tente novamente em alguns instantes.",
};
const SEM_CONEXAO =
  "Não foi possível falar com o servidor. Verifique sua internet e tente novamente.";
const ERRO_SERVIDOR =
  "Ocorreu um erro no servidor. Tente novamente em instantes.";

const esperar = (ms: number) => new Promise((r) => setTimeout(r, ms));

async function req<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const token = sessao()?.token;
  const leitura = !opcoes.method || opcoes.method === "GET";
  const headers: Record<string, string> = {
    ...(opcoes.body ? { "Content-Type": "application/json" } : {}),
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
  let resp: Response | null = null;
  for (let tentativa = 0; tentativa < (leitura ? 2 : 1); tentativa++) {
    if (tentativa > 0) await esperar(800);
    try {
      resp = await fetch(API_URL + caminho, { ...opcoes, headers });
    } catch {
      resp = null;
      continue;
    }
    if (resp.status !== 503) break;
  }
  if (!resp) throw new Error(SEM_CONEXAO);

  if (resp.status === 401 && token) {
    sair();
    window.location.assign("/login");
  }
  if (!resp.ok) {
    const erro = await resp.json().catch(() => null);
    const doServidor =
      typeof erro?.message === "string" ? erro.message.trim() : "";
    if (resp.status < 500 && doServidor) throw new Error(doServidor);
    throw new Error(
      MENSAGEM_PADRAO[resp.status] ??
        (resp.status >= 500 ? ERRO_SERVIDOR : MENSAGEM_PADRAO[400]!),
    );
  }
  if (resp.status === 204 || resp.headers.get("Content-Length") === "0")
    return undefined as T;
  try {
    return (await resp.json()) as T;
  } catch {
    throw new Error(ERRO_SERVIDOR);
  }
}

const POST = (corpo?: unknown): RequestInit => ({
  method: "POST",
  body: corpo === undefined ? undefined : JSON.stringify(corpo),
});
const PUT = (corpo: unknown): RequestInit => ({
  method: "PUT",
  body: JSON.stringify(corpo),
});
const DELETE: RequestInit = { method: "DELETE" };

export const api = {
  login: (login: string, senha: string) =>
    req<Sessao>("/auth/login", POST({ login, senha })),
  eu: () => req<Usuario>("/auth/eu"),
  esqueciSenha: (identificacao: string) =>
    req<{ message: string }>("/auth/senha/esqueci", POST({ identificacao })),
  redefinirSenha: (identificacao: string, codigo: string, novaSenha: string) =>
    req<{ message: string }>("/auth/senha/redefinir", POST({ identificacao, codigo, novaSenha })),

  disciplinas: () => req<Disciplina[]>("/disciplinas"),
  criarDisciplina: (d: Omit<Disciplina, "id">) =>
    req<Disciplina>("/disciplinas", POST(d)),
  salvarDisciplina: (id: string, d: Omit<Disciplina, "id">) =>
    req<Disciplina>(`/disciplinas/${id}`, PUT(d)),
  removerDisciplina: (id: string) => req<void>(`/disciplinas/${id}`, DELETE),

  cursos: () => req<Curso[]>("/cursos"),
  criarCurso: (c: Omit<Curso, "id">) => req<Curso>("/cursos", POST(c)),
  salvarCurso: (id: string, c: Omit<Curso, "id">) =>
    req<Curso>(`/cursos/${id}`, PUT(c)),
  removerCurso: (id: string) => req<void>(`/cursos/${id}`, DELETE),

  alunos: () => req<Aluno[]>("/alunos"),
  criarAluno: (a: DadosPessoa & { matricula: string; cursoId: string }) =>
    req<Aluno>("/alunos", POST(a)),
  salvarAluno: (
    id: string,
    a: DadosPessoa & { matricula: string; cursoId: string },
  ) => req<Aluno>(`/alunos/${id}`, PUT(a)),
  removerAluno: (id: string) => req<void>(`/alunos/${id}`, DELETE),

  professores: () => req<Professor[]>("/professores"),
  criarProfessor: (p: DadosPessoa & { titulacao: string }) =>
    req<Professor>("/professores", POST(p)),
  salvarProfessor: (id: string, p: DadosPessoa & { titulacao: string }) =>
    req<Professor>(`/professores/${id}`, PUT(p)),
  removerProfessor: (id: string) => req<void>(`/professores/${id}`, DELETE),
  minhasTurmas: () => req<TurmaComAlunos[]>("/professores/eu/turmas"),

  periodos: () => req<Periodo[]>("/periodos"),
  periodoAtual: () =>
    req<Periodo | undefined>("/periodos/atual").then((p) => p ?? null),
  criarPeriodo: (p: { semestre: string; inicio: string; fim: string }) =>
    req<Periodo>("/periodos", POST(p)),
  encerrarPeriodo: (id: string) => req<Periodo>(`/periodos/${id}/encerrar`, POST()),

  curriculos: (semestre?: string) =>
    req<Curriculo[]>(
      semestre ? `/curriculos?semestre=${encodeURIComponent(semestre)}` : "/curriculos",
    ),
  gerarCurriculo: (c: {
    semestre: string;
    cursoId: string;
    turmas: { disciplinaId: string; professorId: string }[];
  }) => req<Curriculo>("/curriculos", POST(c)),
  adicionarTurma: (
    curriculoId: string,
    t: { disciplinaId: string; professorId: string },
  ) => req<Curriculo>(`/curriculos/${curriculoId}/turmas`, POST(t)),
  removerTurma: (curriculoId: string, turmaId: string) =>
    req<Curriculo>(`/curriculos/${curriculoId}/turmas/${turmaId}`, DELETE),
  cobrancas: (semestre?: string) =>
    req<CobrancaAluno[]>(
      semestre ? `/cobrancas?semestre=${encodeURIComponent(semestre)}` : "/cobrancas",
    ),
  minhasCobrancas: () => req<Cobranca[]>("/cobrancas/minhas"),
  oferta: () => req<Oferta>("/matriculas/oferta"),
  minhasMatriculas: () => req<Matricula[]>("/matriculas/minhas"),
  matricular: (turmaId: string, tipo: TipoMatricula) =>
    req<Matricula>("/matriculas", POST({ turmaId, tipo })),
  cancelarMatricula: (id: string) =>
    req<Matricula>(`/matriculas/${id}/cancelar`, POST()),
  turmas: (semestre: string) =>
    req<Turma[]>(`/turmas?semestre=${encodeURIComponent(semestre)}`),
};

const moeda = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});
export const brl = (v: number | string | null | undefined) =>
  moeda.format(Number(v ?? 0));

export const dataHora = (iso: string | null | undefined) =>
  iso
    ? new Date(iso).toLocaleString("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      })
    : "—";
