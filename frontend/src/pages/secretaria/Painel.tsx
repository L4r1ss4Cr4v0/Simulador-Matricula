import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  api,
  dataHora,
  SITUACAO_PERIODO,
  situacaoPeriodo,
  STATUS_TURMA,
  usuarioLogado,
  type Periodo,
  type StatusTurma,
  type Turma,
} from "../../api";
import { Icon, type IconName } from "../../components/Icon";
import { Card, Loading, Notice, PageHeader, Pill } from "../../components/ui";

interface Resumo {
  cursos: number;
  disciplinas: number;
  alunos: number;
  professores: number;
  periodo: Periodo | null;
  turmas: Turma[];
}

export function Painel() {
  const usuario = usuarioLogado()!;
  const [r, setR] = useState<Resumo | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    Promise.all([api.cursos(), api.disciplinas(), api.alunos(), api.professores(), api.periodos()])
      .then(async ([c, d, a, p, pe]) => {
        const periodo = pe.find((x) => !x.encerrado) ?? pe[0] ?? null;
        const turmas = periodo ? await api.turmas(periodo.semestre) : [];
        setR({ cursos: c.length, disciplinas: d.length, alunos: a.length, professores: p.length, periodo, turmas });
      })
      .catch((e: Error) => setErro(e.message));
  }, []);

  if (!r) return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;
  const sit = r.periodo ? situacaoPeriodo(r.periodo) : null;
  const inscricoes = r.turmas.reduce((s, t) => s + t.inscritos, 0);

  const passos: [string, string, string, boolean][] = [
    ["/secretaria/cursos?aba=disciplinas", "Cadastrar disciplinas", "Código, nome, créditos e valor.", r.disciplinas > 0],
    ["/secretaria/cursos", "Montar os cursos", "Nome, créditos e as disciplinas de cada curso.", r.cursos > 0],
    ["/secretaria/pessoas", "Cadastrar alunos e professores", "Cada pessoa recebe usuário e senha.", r.alunos > 0 && r.professores > 0],
    ["/secretaria/curriculos", "Gerar o currículo do semestre", "Disciplinas oferecidas e professor de cada uma.", r.turmas.length > 0],
    ["/secretaria/periodos", "Abrir o período de matrícula", "Datas em que os alunos podem se matricular.", r.periodo !== null],
  ];

  return (
    <>
      <PageHeader title={`Olá, ${usuario.nome.split(" ")[0]}`} subtitle="Resumo da matrícula e próximos passos da secretaria." />
      <div className="grid gap-4 lg:grid-cols-[1.3fr_1fr]">
        <Card className="flex flex-col gap-5 p-6">
          <div className="flex items-start justify-between gap-4">
            <div>
              <p className="text-[12px] tracking-wider text-muted uppercase">Período de matrícula</p>
              <h2 className="mt-1 text-[28px] leading-tight">{r.periodo ? r.periodo.semestre : "Nenhum período"}</h2>
              {r.periodo && (
                <p className="mt-1 text-sm text-muted">
                  {dataHora(r.periodo.inicio)} até {dataHora(r.periodo.fim)}
                </p>
              )}
            </div>
            {sit && (
              <Pill className={`border border-line ${SITUACAO_PERIODO[sit][1]}`}>
                <span className="h-1.5 w-1.5 rounded-full bg-current" />
                {SITUACAO_PERIODO[sit][0]}
              </Pill>
            )}
          </div>
          {r.periodo ? (
            <>
              <div className="grid grid-cols-4 gap-3">
                {(Object.keys(STATUS_TURMA) as StatusTurma[]).map((s) => (
                  <div key={s} className="rounded-md px-3 py-2.5" style={{ background: STATUS_TURMA[s].fundo }}>
                    <p className="text-[12px]" style={{ color: STATUS_TURMA[s].cor }}>
                      {STATUS_TURMA[s].rotulo}
                    </p>
                    <p className="text-[22px] tabular-nums">{r.turmas.filter((t) => t.status === s).length}</p>
                  </div>
                ))}
              </div>
              <p className="text-sm text-muted">
                {inscricoes} inscriç{inscricoes === 1 ? "ão" : "ões"} em {r.turmas.length} turma{r.turmas.length === 1 ? "" : "s"}.{" "}
                <Link to="/secretaria/turmas" className="text-ink underline underline-offset-4">
                  Ver turmas
                </Link>
              </p>
            </>
          ) : (
            <Link to="/secretaria/periodos" className="text-sm text-ink underline underline-offset-4">
              Abrir um período de matrícula
            </Link>
          )}
        </Card>
        <div className="grid grid-cols-2 gap-4">
          <Numero icone="layers" rotulo="Cursos" valor={r.cursos} to="/secretaria/cursos" />
          <Numero icone="book" rotulo="Disciplinas" valor={r.disciplinas} to="/secretaria/cursos?aba=disciplinas" />
          <Numero icone="cap" rotulo="Alunos" valor={r.alunos} to="/secretaria/pessoas" />
          <Numero icone="users" rotulo="Professores" valor={r.professores} to="/secretaria/pessoas?aba=professores" />
        </div>
      </div>
      <section className="flex flex-col gap-3">
        <h2 className="text-lg">Como preparar um semestre</h2>
        <ol className="grid gap-3 md:grid-cols-5">
          {passos.map(([to, titulo, texto, feito], i) => (
            <li key={to}>
              <Link to={to} className="flex h-full flex-col gap-1.5 rounded-lg border border-line p-4 transition hover:border-ink">
                <span className={`grid h-7 w-7 place-items-center rounded-full text-[13px] ${feito ? "bg-verde text-white" : "border border-line text-muted"}`}>
                  {feito ? <Icon name="check" size={14} /> : i + 1}
                </span>
                <span className="mt-1 text-[15px] font-medium">{titulo}</span>
                <span className="text-[13px] text-muted">{texto}</span>
              </Link>
            </li>
          ))}
        </ol>
      </section>
    </>
  );
}

function Numero({ icone, rotulo, valor, to }: { icone: IconName; rotulo: string; valor: number; to: string }) {
  return (
    <Link to={to} className="flex flex-col justify-between gap-3 rounded-lg border border-line p-5 transition hover:border-ink">
      <Icon name={icone} className="text-muted" />
      <div>
        <p className="text-[30px] leading-none tabular-nums">{valor}</p>
        <p className="mt-1 text-sm text-muted">{rotulo}</p>
      </div>
    </Link>
  );
}
