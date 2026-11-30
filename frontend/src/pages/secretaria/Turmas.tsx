import { useEffect, useState } from "react";
import {
  api,
  MAXIMO_ALUNOS,
  MINIMO_ALUNOS,
  STATUS_TURMA,
  type Periodo,
  type StatusTurma,
  type Turma,
} from "../../api";
import { Busca, Loading, Notice, Ocupacao, PageHeader, Select } from "../../components/ui";
import { proximoSemestre } from "./Periodos";

const COLUNAS: { status: StatusTurma; dica: string }[] = [
  { status: "ABERTA", dica: "Recebendo inscrições." },
  { status: "LOTADA", dica: "Chegou a 60 alunos: inscrições encerradas." },
  { status: "ATIVA", dica: "Vai acontecer no semestre." },
  { status: "CANCELADA", dica: "Menos de 3 alunos no fim do período." },
];

export function Turmas() {
  const [periodos, setPeriodos] = useState<Periodo[]>([]);
  const [semestre, setSemestre] = useState("");
  const [turmas, setTurmas] = useState<Turma[] | null>(null);
  const [busca, setBusca] = useState("");
  const [erro, setErro] = useState("");

  useEffect(() => {
    api
      .periodos()
      .then((p) => {
        setPeriodos(p);
        setSemestre(p[0]?.semestre ?? proximoSemestre());
      })
      .catch((e: Error) => setErro(e.message));
  }, []);

  useEffect(() => {
    if (!semestre) return;
    setTurmas(null);
    api
      .turmas(semestre)
      .then(setTurmas)
      .catch((e: Error) => setErro(e.message));
  }, [semestre]);

  const termo = busca.trim().toLowerCase();
  const filtradas = (turmas ?? []).filter(
    (t) =>
      !termo ||
      `${t.disciplina.codigo} ${t.disciplina.nome} ${t.professorNome} ${t.cursoNome}`.toLowerCase().includes(termo),
  );
  const periodo = periodos.find((p) => p.semestre === semestre);

  return (
    <>
      <PageHeader
        title="Turmas do semestre"
        subtitle="Acompanhe as inscrições de cada disciplina. No encerramento do período, as turmas abertas ou lotadas viram ativas ou canceladas."
        actions={
          <>
            <Busca valor={busca} onChange={setBusca} placeholder="Disciplina ou professor…" />
            <div className="w-36">
              <Select aria-label="Semestre" value={semestre} onChange={(e) => setSemestre(e.target.value)}>
                {periodos.length === 0 && <option value={semestre}>{semestre}</option>}
                {periodos.map((p) => (
                  <option key={p.id} value={p.semestre}>
                    {p.semestre}
                  </option>
                ))}
              </Select>
            </div>
          </>
        }
      />
      {periodo && !periodo.encerrado && (
        <Notice tone="info">
          O período de {semestre} ainda não foi encerrado. Turmas abertas com menos de {MINIMO_ALUNOS} alunos serão canceladas no
          encerramento.
        </Notice>
      )}
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!turmas && !erro && <Loading />}
      {turmas && (
        <div className="-mx-4 overflow-x-auto px-4 pb-2 sm:-mx-8 sm:px-8">
          <div className="grid min-w-[1100px] grid-cols-4 items-start gap-4">
            {COLUNAS.map(({ status, dica }) => {
              const s = STATUS_TURMA[status];
              const lista = filtradas.filter((t) => t.status === status);
              return (
                <section
                  key={status}
                  aria-label={s.rotulo}
                  className="flex min-w-0 flex-col gap-3 rounded-lg border-t-[3px] p-3"
                  style={{ borderTopColor: s.cor, background: s.fundo }}
                >
                  <header className="px-1 pt-1">
                    <div className="flex items-center justify-between">
                      <span className="flex items-center gap-2 text-sm font-medium">
                        <span className="h-2 w-2 rounded-full" style={{ background: s.cor }} />
                        {s.rotulo}
                      </span>
                      <span className="text-[13px] text-muted tabular-nums">{lista.length}</span>
                    </div>
                    <p className="mt-1 text-[12px] text-muted">{dica}</p>
                  </header>
                  {lista.length === 0 && <p className="px-1 py-4 text-center text-[13px] text-muted">Nenhuma turma</p>}
                  {lista.map((t) => (
                    <article key={t.id} className="flex flex-col gap-2.5 rounded-md border border-line bg-white p-3.5">
                      <div>
                        <p className="text-[12px] font-medium text-muted">{t.disciplina.codigo}</p>
                        <p className="text-[15px] leading-snug font-medium">{t.disciplina.nome}</p>
                      </div>
                      <p className="text-[13px] text-muted">
                        {t.professorNome}
                        <span className="block">{t.cursoNome}</span>
                      </p>
                      <Ocupacao inscritos={t.inscritos} maximo={MAXIMO_ALUNOS} />
                    </article>
                  ))}
                </section>
              );
            })}
          </div>
        </div>
      )}
    </>
  );
}
