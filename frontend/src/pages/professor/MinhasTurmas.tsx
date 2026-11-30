import { useEffect, useState } from "react";
import {
  api,
  MAXIMO_ALUNOS,
  STATUS_TURMA,
  TIPO,
  type TurmaComAlunos,
} from "../../api";
import {
  Avatar,
  Card,
  Empty,
  Loading,
  Notice,
  Ocupacao,
  PageHeader,
  Seg,
  StatusTurmaPill,
  Tabela,
  Td,
} from "../../components/ui";

export function MinhasTurmas() {
  const [turmas, setTurmas] = useState<TurmaComAlunos[] | null>(null);
  const [semestre, setSemestre] = useState("");
  const [erro, setErro] = useState("");

  useEffect(() => {
    api
      .minhasTurmas()
      .then((t) => {
        setTurmas(t);
        setSemestre(t[0]?.turma.semestre ?? "");
      })
      .catch((e: Error) => setErro(e.message));
  }, []);

  const semestres = Array.from(new Set((turmas ?? []).map((t) => t.turma.semestre)));
  const doSemestre = (turmas ?? []).filter((t) => t.turma.semestre === semestre);

  return (
    <>
      <PageHeader
        title="Minhas turmas"
        subtitle="Alunos matriculados em cada disciplina que você leciona."
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!turmas && !erro && <Loading />}
      {turmas && turmas.length === 0 && <Empty>Você ainda não leciona nenhuma disciplina.</Empty>}
      {semestres.length > 1 && (
        <Seg value={semestre} options={semestres.map((s) => [s, s] as [string, string])} onChange={setSemestre} />
      )}
      {doSemestre.map(({ turma: t, alunos }) => {
        const s = STATUS_TURMA[t.status];
        return (
          <Card key={t.id} className="overflow-hidden">
            <div className="flex flex-wrap items-center justify-between gap-4 border-b border-line px-5 py-4">
              <div>
                <p className="text-[12px] font-medium text-muted">
                  {t.disciplina.codigo} · {t.semestre} · {t.cursoNome}
                </p>
                <h2 className="text-lg font-medium">{t.disciplina.nome}</h2>
              </div>
              <div className="flex items-center gap-5">
                <Ocupacao inscritos={t.inscritos} maximo={MAXIMO_ALUNOS} />
                <StatusTurmaPill status={t.status} rotulo={s.rotulo} cor={s.cor} />
              </div>
            </div>
            <div className="p-4">
              {t.status === "CANCELADA" ? (
                <Notice tone="warning">A disciplina foi cancelada por ter menos de 3 alunos no fim do período.</Notice>
              ) : alunos.length === 0 ? (
                <Empty>Nenhum aluno matriculado ainda.</Empty>
              ) : (
                <Tabela colunas={["Aluno", "Matrícula (RA)", "E-mail", "Inscrição"]}>
                  {alunos.map((a) => (
                    <tr key={a.id}>
                      <Td>
                        <div className="flex items-center gap-3">
                          <Avatar nome={a.nome} size={30} />
                          <span className="font-medium">{a.nome}</span>
                        </div>
                      </Td>
                      <Td>{a.matricula}</Td>
                      <Td className="text-muted">{a.email ?? "—"}</Td>
                      <Td>{TIPO[a.tipo]}</Td>
                    </tr>
                  ))}
                </Tabela>
              )}
            </div>
          </Card>
        );
      })}
    </>
  );
}
