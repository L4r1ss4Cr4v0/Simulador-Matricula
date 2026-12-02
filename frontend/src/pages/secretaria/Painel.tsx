import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  api,
  MINIMO_ALUNOS,
  situacaoPeriodo,
  type Periodo,
  type Turma,
} from "../../api";
import { Icon } from "../../components/Icon";
import { Loading, Notice } from "../../components/ui";
import { Banner, dataCurta, Prazo, Secao } from "../../components/Visao";

interface Resumo {
  cursos: number;
  disciplinas: number;
  alunos: number;
  professores: number;
  periodo: Periodo | null;
  turmas: Turma[];
}

export function Painel() {
  const [r, setR] = useState<Resumo | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    Promise.all([
      api.cursos(),
      api.disciplinas(),
      api.alunos(),
      api.professores(),
      api.periodos(),
    ])
      .then(async ([c, d, a, p, pe]) => {
        const periodo = pe.find((x) => !x.encerrado) ?? pe[0] ?? null;
        const turmas = periodo ? await api.turmas(periodo.semestre) : [];
        setR({
          cursos: c.length,
          disciplinas: d.length,
          alunos: a.length,
          professores: p.length,
          periodo,
          turmas,
        });
      })
      .catch((e: Error) => setErro(e.message));
  }, []);

  if (!r) return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;

  const passos: [string, string, string, boolean][] = [
    [
      "/secretaria/cursos?aba=disciplinas",
      "Cadastrar disciplinas",
      "Código, nome, créditos e valor.",
      r.disciplinas > 0,
    ],
    [
      "/secretaria/cursos",
      "Montar os cursos",
      "Nome, créditos e as disciplinas de cada curso.",
      r.cursos > 0,
    ],
    [
      "/secretaria/pessoas",
      "Cadastrar alunos e professores",
      "Cada pessoa recebe usuário e senha.",
      r.alunos > 0 && r.professores > 0,
    ],
    [
      "/secretaria/curriculos",
      "Gerar o currículo do semestre",
      "Disciplinas oferecidas e professor de cada uma.",
      r.turmas.length > 0,
    ],
    [
      "/secretaria/periodos",
      "Abrir o período de matrícula",
      "Datas em que os alunos podem se matricular.",
      r.periodo !== null,
    ],
  ];

  const pendentes = passos.filter((p) => !p[3]);
  const ativas = r.turmas.filter((t) => t.status !== "CANCELADA");
  const atencao = r.turmas
    .filter((t) => t.status === "ABERTA" && t.inscritos < MINIMO_ALUNOS)
    .sort((a, b) => a.inscritos - b.inscritos);
  const sit = r.periodo ? situacaoPeriodo(r.periodo) : null;

  return (
    <>
      <Banner
        sobre="Período de matrícula"
        titulo={r.periodo ? r.periodo.semestre : "Sem período"}
        texto={
          !r.periodo
            ? "Abra um período para os alunos se matricularem."
            : sit === "ABERTO"
              ? `Aberto até ${dataCurta(r.periodo.fim)}`
              : sit === "AGENDADO"
                ? `Abre em ${dataCurta(r.periodo.inicio)}`
                : "Período encerrado"
        }
        acao={
          r.periodo
            ? { to: "/secretaria/turmas", rotulo: "Turmas" }
            : { to: "/secretaria/periodos", rotulo: "Abrir período" }
        }
      />

      {pendentes.length > 0 && (
        <Secao
          titulo="Próximos passos"
          extra={`${passos.length - pendentes.length} de ${passos.length} feitos`}
        >
          <ul className="flex flex-col">
            {pendentes.map(([to, titulo, texto]) => (
              <li key={to} className="border-b border-line last:border-0">
                <Link
                  to={to}
                  className="group flex items-center justify-between gap-4 py-3.5"
                >
                  <span>
                    <span className="block text-[15px] font-semibold group-hover:text-primary">
                      {titulo}
                    </span>
                    <span className="text-[13px] text-muted">{texto}</span>
                  </span>
                  <Icon
                    name="arrowRight"
                    size={18}
                    className="text-primary transition group-hover:translate-x-1"
                  />
                </Link>
              </li>
            ))}
          </ul>
        </Secao>
      )}

      {r.periodo && (
        <div className="grid gap-x-14 gap-y-12 lg:grid-cols-2">
          <Secao titulo="Prazo">
            <Prazo periodo={r.periodo} />
          </Secao>
          <Secao titulo="Turmas" extra={`${ativas.length} no semestre`}>
            <Mosaico turmas={r.turmas} />
          </Secao>
        </div>
      )}

      {r.periodo && (
        <Secao
          titulo="Abaixo do mínimo"
          extra={`Turmas com menos de ${MINIMO_ALUNOS} alunos são canceladas no fim do período`}
        >
          {atencao.length === 0 ? (
            <p className="text-[14px] text-muted">
              Todas as turmas abertas já atingiram o mínimo.
            </p>
          ) : (
            <ul className="grid gap-x-10 sm:grid-cols-2">
              {atencao.map((t) => (
                <li
                  key={t.id}
                  className="flex items-center justify-between gap-4 border-b border-line py-3.5"
                >
                  <span className="min-w-0">
                    <span className="block truncate text-[14px] font-semibold">
                      {t.disciplina.nome}
                    </span>
                    <span className="block truncate text-[12px] text-muted">
                      {t.cursoNome} · {t.professorNome}
                    </span>
                  </span>
                  <span
                    className="flex shrink-0 items-center gap-1.5"
                    aria-label={`${t.inscritos} de ${MINIMO_ALUNOS} alunos`}
                  >
                    {Array.from({ length: MINIMO_ALUNOS }, (_, i) => (
                      <span
                        key={i}
                        className={`h-2.5 w-2.5 rounded-full ${i < t.inscritos ? "bg-ink" : "border border-ink/40"}`}
                      />
                    ))}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </Secao>
      )}
    </>
  );
}

const ESTILO: Record<string, [string, string]> = {
  ok: ["bg-ink", "Aberta, com o mínimo"],
  baixo: ["border border-primary bg-white", "Aberta, abaixo do mínimo"],
  lotada: ["bg-[#7c817e]", "Lotada"],
  ativa: ["bg-verde", "Ativa"],
  cancelada: [
    "bg-[repeating-linear-gradient(45deg,#d8d2c8_0_2px,transparent_2px_5px)]",
    "Cancelada",
  ],
};

function Mosaico({ turmas }: { turmas: Turma[] }) {
  const tipo = (t: Turma) =>
    t.status === "ABERTA"
      ? t.inscritos >= MINIMO_ALUNOS
        ? "ok"
        : "baixo"
      : t.status === "LOTADA"
        ? "lotada"
        : t.status === "ATIVA"
          ? "ativa"
          : "cancelada";
  const ordem = Object.keys(ESTILO);
  const lista = [...turmas].sort(
    (a, b) => ordem.indexOf(tipo(a)) - ordem.indexOf(tipo(b)),
  );
  const presentes = ordem.filter((k) => lista.some((t) => tipo(t) === k));
  return (
    <div>
      <ul className="flex flex-wrap gap-1.5" aria-label="Turmas por situação">
        {lista.map((t) => (
          <li
            key={t.id}
            title={`${t.disciplina.nome} · ${t.inscritos} alunos`}
            className={`h-7 w-7 ${ESTILO[tipo(t)][0]}`}
          />
        ))}
      </ul>
      <ul className="mt-5 flex flex-wrap gap-x-5 gap-y-2 text-[12px] text-muted">
        {presentes.map((k) => (
          <li key={k} className="flex items-center gap-2">
            <span className={`h-3 w-3 ${ESTILO[k][0]}`} />
            {ESTILO[k][1]} · {lista.filter((t) => tipo(t) === k).length}
          </li>
        ))}
      </ul>
    </div>
  );
}
