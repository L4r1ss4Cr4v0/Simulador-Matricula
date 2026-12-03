import { useEffect, useState } from "react";
import {
  api,
  brl,
  dataHora,
  STATUS_MATRICULA,
  TIPO,
  type Cobranca,
  type Matricula,
} from "../../api";
import {
  Card,
  Empty,
  Loading,
  Notice,
  PageHeader,
  Pill,
  Tabela,
  Td,
} from "../../components/ui";

export function MinhasMatriculas() {
  const [matriculas, setMatriculas] = useState<Matricula[] | null>(null);
  const [cobrancas, setCobrancas] = useState<Cobranca[]>([]);
  const [erro, setErro] = useState("");

  useEffect(() => {
    Promise.all([api.minhasMatriculas(), api.minhasCobrancas()])
      .then(([m, c]) => {
        setMatriculas(m);
        setCobrancas(c);
      })
      .catch((e: Error) => setErro(e.message));
  }, []);

  const semestres = Array.from(
    new Set((matriculas ?? []).map((m) => m.semestre)),
  );

  return (
    <>
      <PageHeader
        title="Minhas matrículas"
        subtitle="Todas as suas inscrições, por semestre, e o que foi enviado para cobrança."
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!matriculas && !erro && <Loading />}
      {matriculas && matriculas.length === 0 && (
        <Empty>Você ainda não se matriculou em nenhuma disciplina.</Empty>
      )}
      {semestres.map((s) => {
        const doSemestre = matriculas!
          .filter((m) => m.semestre === s)
          .sort(
            (a, b) =>
              Number(b.status === "ATIVA") - Number(a.status === "ATIVA"),
          );
        const cobranca = cobrancas.find((c) => c.semestre === s);
        return (
          <section key={s} className="flex flex-col gap-4">
            <div className="flex flex-wrap items-end justify-between gap-3">
              <h2 className="text-xl">Semestre {s}</h2>
              {cobranca && (
                <p className="text-sm text-muted">
                  Enviado para cobrança:{" "}
                  <b className="font-medium text-ink">
                    {brl(cobranca.valorTotal)}
                  </b>{" "}
                  · {cobranca.itens.length} disciplina
                  {cobranca.itens.length === 1 ? "" : "s"} · atualizado em{" "}
                  {dataHora(cobranca.notificadaEm)}
                </p>
              )}
            </div>
            <Tabela
              colunas={[
                "Disciplina",
                "Professor",
                "Tipo",
                "Situação",
                "Inscrição",
              ]}
            >
              {doSemestre.map((m) => {
                const [rotulo, cor] = STATUS_MATRICULA[m.status];
                const turmaAtiva =
                  m.status === "ATIVA" && m.turma.status === "ATIVA";
                return (
                  <tr
                    key={m.id}
                    className={m.status === "ATIVA" ? "" : "text-muted"}
                  >
                    <Td>
                      <p className={m.status === "ATIVA" ? "font-medium" : ""}>
                        {m.turma.disciplina.nome}
                      </p>
                      <p className="text-[13px] text-muted">
                        {m.turma.disciplina.codigo}
                      </p>
                    </Td>
                    <Td>{m.turma.professorNome}</Td>
                    <Td>{TIPO[m.tipo]}</Td>
                    <Td>
                      <Pill className="border border-line">
                        <span
                          className="h-1.5 w-1.5 rounded-full"
                          style={{ background: cor }}
                        />
                        <span style={{ color: cor }}>
                          {turmaAtiva ? "Confirmada" : rotulo}
                        </span>
                      </Pill>
                    </Td>
                    <Td className="text-[13px]">
                      {dataHora(m.criadaEm)}
                      {m.canceladaEm && (
                        <span className="block">
                          cancelada em {dataHora(m.canceladaEm)}
                        </span>
                      )}
                    </Td>
                  </tr>
                );
              })}
            </Tabela>
          </section>
        );
      })}
      {cobrancas.length > 0 && (
        <Card className="px-5 py-4 text-[13px] text-muted">
          "Confirmada" indica que o período terminou e a disciplina teve alunos
          suficientes para acontecer.
        </Card>
      )}
    </>
  );
}
