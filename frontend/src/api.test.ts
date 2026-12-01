import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  api,
  AREA,
  brl,
  dataHora,
  MAXIMO_ALUNOS,
  MINIMO_ALUNOS,
  sair,
  salvarSessao,
  sessao,
  situacaoPeriodo,
  TIPO,
  usuarioLogado,
  type Periodo,
  type Sessao,
} from "./api";

const CHAVE = "matriculas.sessao";

const sessaoValida = (horas = 1): Sessao => ({
  token: "token-de-teste",
  expiraEm: new Date(Date.now() + horas * 3600_000).toISOString(),
  usuario: { id: "a1", nome: "Ana Souza", login: "ana", email: null, perfil: "ALUNO" },
});

const resposta = (status: number, corpo?: unknown) =>
  new Response(corpo === undefined ? null : JSON.stringify(corpo), {
    status,
    headers: corpo === undefined ? {} : { "Content-Type": "application/json" },
  });

describe("regras exibidas no front-end", () => {
  it("usa os mesmos limites do enunciado: 60 alunos, mínimo de 3", () => {
    expect(MAXIMO_ALUNOS).toBe(60);
    expect(MINIMO_ALUNOS).toBe(3);
  });

  it("nomeia os tipos de matrícula como no enunciado", () => {
    expect(TIPO).toEqual({ OBRIGATORIA: "Obrigatória", OPTATIVA: "Optativa" });
  });

  it("leva cada perfil para a sua área", () => {
    expect(AREA).toEqual({ SECRETARIA: "/secretaria", ALUNO: "/aluno", PROFESSOR: "/professor" });
  });
});

describe("situacaoPeriodo", () => {
  const periodo: Periodo = {
    id: "p1",
    semestre: "2027/1",
    inicio: "2027-02-01T08:00:00",
    fim: "2027-02-15T18:00:00",
    encerrado: false,
    encerradoEm: null,
  };
  const em = (iso: string) => Date.parse(iso);

  it("é agendado antes do início", () => {
    expect(situacaoPeriodo(periodo, em("2027-01-31T12:00:00"))).toBe("AGENDADO");
  });

  it("é aberto entre o início e o fim, inclusive nas bordas", () => {
    expect(situacaoPeriodo(periodo, em("2027-02-01T08:00:00"))).toBe("ABERTO");
    expect(situacaoPeriodo(periodo, em("2027-02-15T18:00:00"))).toBe("ABERTO");
  });

  it("aguarda o encerramento depois do fim", () => {
    expect(situacaoPeriodo(periodo, em("2027-02-15T18:01:00"))).toBe("AGUARDANDO");
  });

  it("encerrado vale mesmo dentro das datas", () => {
    expect(situacaoPeriodo({ ...periodo, encerrado: true }, em("2027-02-05T12:00:00"))).toBe("ENCERRADO");
  });
});

describe("sessão", () => {
  beforeEach(() => localStorage.clear());

  it("guarda e devolve a sessão e o usuário logado", () => {
    const s = sessaoValida();
    salvarSessao(s);
    expect(sessao()).toEqual(s);
    expect(usuarioLogado()?.perfil).toBe("ALUNO");
  });

  it("descarta a sessão vencida", () => {
    salvarSessao(sessaoValida(-1));
    expect(sessao()).toBeNull();
    expect(localStorage.getItem(CHAVE)).toBeNull();
  });

  it("ignora conteúdo inválido no armazenamento", () => {
    localStorage.setItem(CHAVE, "{não é json");
    expect(sessao()).toBeNull();
  });

  it("sair apaga a sessão", () => {
    salvarSessao(sessaoValida());
    sair();
    expect(usuarioLogado()).toBeNull();
  });
});

describe("chamadas à API", () => {
  const fetchFalso = vi.fn<typeof fetch>();

  beforeEach(() => {
    localStorage.clear();
    fetchFalso.mockReset();
    vi.stubGlobal("fetch", fetchFalso);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    vi.useRealTimers();
  });

  it("envia o token JWT no cabeçalho Authorization", async () => {
    salvarSessao(sessaoValida());
    fetchFalso.mockResolvedValue(resposta(200, []));
    await api.cursos();
    const [url, opcoes] = fetchFalso.mock.calls[0]!;
    expect(String(url)).toMatch(/\/cursos$/);
    expect((opcoes?.headers as Record<string, string>).Authorization).toBe("Bearer token-de-teste");
  });

  it("o login vai sem token e com o corpo em JSON", async () => {
    fetchFalso.mockResolvedValue(resposta(200, sessaoValida()));
    await api.login("ana", "senha123");
    const [, opcoes] = fetchFalso.mock.calls[0]!;
    expect(opcoes?.method).toBe("POST");
    expect(JSON.parse(String(opcoes?.body))).toEqual({ login: "ana", senha: "senha123" });
    expect((opcoes?.headers as Record<string, string>).Authorization).toBeUndefined();
  });

  it("pede o código e redefine a senha nas rotas públicas", async () => {
    fetchFalso.mockImplementation(async () => resposta(200, { message: "ok" }));
    await api.esqueciSenha("ana.souza@utm.edu.br");
    await api.redefinirSenha("ana.souza", "123456", "novaSenha1");
    const [[url1, op1], [url2, op2]] = fetchFalso.mock.calls as [string, RequestInit][];
    expect(String(url1)).toMatch(/\/auth\/senha\/esqueci$/);
    expect(JSON.parse(String(op1.body))).toEqual({ identificacao: "ana.souza@utm.edu.br" });
    expect(String(url2)).toMatch(/\/auth\/senha\/redefinir$/);
    expect(op2.method).toBe("POST");
    expect(JSON.parse(String(op2.body))).toEqual({ identificacao: "ana.souza", codigo: "123456", novaSenha: "novaSenha1" });
    expect((op2.headers as Record<string, string>).Authorization).toBeUndefined();
  });

  it("mostra a mensagem de regra de negócio que vem da API", async () => {
    salvarSessao(sessaoValida());
    fetchFalso.mockResolvedValue(
      resposta(409, { status: 409, message: "Você já tem 2 disciplinas optativas. Cancele uma para escolher outra." }),
    );
    await expect(api.matricular("t1", "OPTATIVA")).rejects.toThrow(
      "Você já tem 2 disciplinas optativas. Cancele uma para escolher outra.",
    );
  });

  it("esconde detalhes técnicos de erros 500", async () => {
    fetchFalso.mockResolvedValue(resposta(500, { status: 500, message: "NullPointerException em Foo.java:42" }));
    await expect(api.cursos()).rejects.toThrow("Ocorreu um erro no servidor. Tente novamente em instantes.");
  });

  it("avisa quando não consegue falar com o servidor", async () => {
    fetchFalso.mockRejectedValue(new TypeError("Failed to fetch"));
    await expect(api.matricular("t1", "OBRIGATORIA")).rejects.toThrow(/Não foi possível falar com o servidor/);
    expect(fetchFalso).toHaveBeenCalledTimes(1);
  });

  it("repete uma vez as leituras quando o servidor está acordando (503)", async () => {
    fetchFalso.mockResolvedValueOnce(resposta(503)).mockResolvedValueOnce(resposta(200, []));
    await expect(api.cursos()).resolves.toEqual([]);
    expect(fetchFalso).toHaveBeenCalledTimes(2);
  });

  it("não repete operações que alteram dados", async () => {
    fetchFalso.mockResolvedValue(resposta(503));
    await expect(api.matricular("t1", "OBRIGATORIA")).rejects.toThrow();
    expect(fetchFalso).toHaveBeenCalledTimes(1);
  });

  it("com a sessão expirada no servidor (401), sai e volta para o login", async () => {
    salvarSessao(sessaoValida());
    const assign = vi.fn();
    vi.stubGlobal("location", { ...window.location, assign });
    fetchFalso.mockResolvedValue(resposta(401, { status: 401, message: "Sua sessão expirou. Entre novamente." }));
    await expect(api.cursos()).rejects.toThrow("Sua sessão expirou. Entre novamente.");
    expect(sessao()).toBeNull();
    expect(assign).toHaveBeenCalledWith("/login");
  });

  it("sem período aberto, periodoAtual devolve null (204)", async () => {
    salvarSessao(sessaoValida());
    fetchFalso.mockResolvedValue(resposta(204));
    await expect(api.periodoAtual()).resolves.toBeNull();
  });
});

describe("formatação", () => {
  it("formata valores em reais", () => {
    expect(brl(890).replace(/\s/g, " ")).toBe("R$ 890,00");
    expect(brl("1490.5").replace(/\s/g, " ")).toBe("R$ 1.490,50");
    expect(brl(null).replace(/\s/g, " ")).toBe("R$ 0,00");
  });

  it("formata data e hora no padrão brasileiro", () => {
    expect(dataHora("2027-02-15T18:00:00")).toBe("15/02/2027, 18:00");
    expect(dataHora(null)).toBe("—");
  });
});
