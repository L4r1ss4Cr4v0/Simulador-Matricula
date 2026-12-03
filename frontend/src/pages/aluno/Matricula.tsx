import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  api,
  brl,
  dataHora,
  MAXIMO_ALUNOS,
  STATUS_TURMA,
  TIPO,
  type Matricula as MatriculaT,
  type Oferta,
  type TipoMatricula,
  type Turma,
} from "../../api";
import {
  Button,
  Card,
  Confirmar,
  Empty,
  Loading,
  Notice,
  Ocupacao,
  PageHeader,
  Pill,
  StatusTurmaPill,
  Tabela,
  Td,
} from "../../components/ui";

export function Matricula() {
  const [oferta, setOferta] = useState<Oferta | null>(null);
  const [erro, setErro] = useState("");
  const [aviso, setAviso] = useState("");
  const [ocupado, setOcupado] = useState<string | null>(null);
  const [cancelar, setCancelar] = useState<MatriculaT | null>(null);

  const carregar = () =>
    api
      .oferta()
      .then(setOferta)
      .catch((e: Error) => setErro(e.message));

  useEffect(() => {
    carregar();
  }, []);

  const matricular = async (t: Turma, tipo: TipoMatricula) => {
    setErro("");
    setAviso("");
    setOcupado(t.id);
    try {
      await api.matricular(t.id, tipo);
      setAviso(
        `Matrícula em ${t.disciplina.nome} confirmada como ${TIPO[tipo].toLowerCase()}. O sistema de cobranças foi avisado.`,
      );
    } catch (e) {
      setErro((e as Error).message);
    }
    await carregar();
    setOcupado(null);
  };

  if (!oferta)
    return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;
  const p = oferta.periodo;
  const minhaPorTurma = new Map(oferta.matriculas.map((m) => [m.turma.id, m]));
  const cheioObrig = oferta.obrigatorias >= oferta.limiteObrigatorias;
  const cheioOpt = oferta.optativas >= oferta.limiteOptativas;
  const total = oferta.matriculas.reduce(
    (s, m) => s + Number(m.turma.disciplina.valor),
    0,
  );

  return (
    <>
      <PageHeader
        title={p ? `Matrícula ${p.semestre}` : "Matrícula"}
        subtitle={
          p
            ? `${oferta.cursoNome} · período aberto até ${dataHora(p.fim)}`
            : oferta.cursoNome
        }
      />
      {!p && (
        <Empty>
          Não há período de matrícula aberto agora. Acompanhe suas inscrições em{" "}
          <Link
            to="/aluno/matriculas"
            className="text-ink underline underline-offset-4"
          >
            Minhas matrículas
          </Link>
          .
        </Empty>
      )}
      {p && (
        <>
          <div className="grid gap-4 sm:grid-cols-3">
            <Contador
              rotulo="Obrigatórias (1ª opção)"
              usado={oferta.obrigatorias}
              limite={oferta.limiteObrigatorias}
            />
            <Contador
              rotulo="Optativas (alternativas)"
              usado={oferta.optativas}
              limite={oferta.limiteOptativas}
            />
            <Card className="px-5 py-4">
              <p className="text-[12px] tracking-wider text-muted uppercase">
                Valor do semestre
              </p>
              <p className="mt-1 text-[28px] leading-tight tabular-nums">
                {brl(total)}
              </p>
            </Card>
          </div>
          {aviso && <Notice tone="success">{aviso}</Notice>}
          {erro && <Notice tone="danger">{erro}</Notice>}
          {oferta.turmas.length === 0 ? (
            <Empty>
              A secretaria ainda não gerou o currículo do seu curso para{" "}
              {p.semestre}.
            </Empty>
          ) : (
            <Tabela
              colunas={[
                "Disciplina",
                "Professor",
                "Créditos",
                "Valor",
                "Vagas",
                "Situação",
                ["Matrícula", "text-right"],
              ]}
            >
              {oferta.turmas.map((t) => {
                const minha = minhaPorTurma.get(t.id);
                const s = STATUS_TURMA[t.status];
                const aceita = t.status === "ABERTA" && t.vagas > 0;
                return (
                  <tr key={t.id} className={minha ? "bg-[#f6faf7]" : ""}>
                    <Td>
                      <p className="font-medium">{t.disciplina.nome}</p>
                      <p className="text-[13px] text-muted">
                        {t.disciplina.codigo}
                      </p>
                    </Td>
                    <Td>{t.professorNome}</Td>
                    <Td>{t.disciplina.creditos}</Td>
                    <Td className="whitespace-nowrap">
                      {brl(t.disciplina.valor)}
                    </Td>
                    <Td>
                      <Ocupacao
                        inscritos={t.inscritos}
                        maximo={MAXIMO_ALUNOS}
                      />
                    </Td>
                    <Td>
                      <StatusTurmaPill
                        status={t.status}
                        rotulo={s.rotulo}
                        cor={s.cor}
                      />
                    </Td>
                    <Td>
                      <div className="flex items-center justify-end gap-2">
                        {minha ? (
                          <>
                            <Pill className="border border-line text-ok">
                              <span className="h-1.5 w-1.5 rounded-full bg-current" />
                              {TIPO[minha.tipo]}
                            </Pill>
                            <Button
                              size="sm"
                              variant="danger"
                              onClick={() => setCancelar(minha)}
                            >
                              Cancelar
                            </Button>
                          </>
                        ) : aceita ? (
                          <>
                            <Button
                              size="sm"
                              disabled={cheioObrig || ocupado !== null}
                              title={
                                cheioObrig
                                  ? "Você já tem 4 obrigatórias"
                                  : undefined
                              }
                              onClick={() => matricular(t, "OBRIGATORIA")}
                            >
                              Obrigatória
                            </Button>
                            <Button
                              size="sm"
                              variant="outline"
                              disabled={cheioOpt || ocupado !== null}
                              title={
                                cheioOpt ? "Você já tem 2 optativas" : undefined
                              }
                              onClick={() => matricular(t, "OPTATIVA")}
                            >
                              Optativa
                            </Button>
                          </>
                        ) : (
                          <span className="text-[13px] text-muted">
                            Inscrições encerradas
                          </span>
                        )}
                      </div>
                    </Td>
                  </tr>
                );
              })}
            </Tabela>
          )}
          <p className="text-[13px] text-muted">
            Cada aluno pode ter até 4 disciplinas obrigatórias e 2 optativas por
            semestre. A disciplina só acontece se tiver pelo menos 3 alunos ao
            fim do período; com 60 alunos, as inscrições dela são encerradas.
          </p>
        </>
      )}
      {cancelar && (
        <Confirmar
          titulo="Cancelar matrícula"
          texto={
            <>
              Cancelar sua matrícula em <b>{cancelar.turma.disciplina.nome}</b>?
              A vaga volta para a turma e a cobrança é atualizada.
            </>
          }
          acao="Cancelar matrícula"
          onFechar={() => setCancelar(null)}
          onConfirmar={async () => {
            await api.cancelarMatricula(cancelar.id);
            setAviso(
              `Matrícula em ${cancelar.turma.disciplina.nome} cancelada.`,
            );
            setErro("");
            await carregar();
          }}
        />
      )}
    </>
  );
}

function Contador({
  rotulo,
  usado,
  limite,
}: {
  rotulo: string;
  usado: number;
  limite: number;
}) {
  return (
    <Card className="px-5 py-4">
      <p className="text-[12px] tracking-wider text-muted uppercase">
        {rotulo}
      </p>
      <div className="mt-1 flex items-baseline gap-3">
        <p className="text-[28px] leading-tight tabular-nums">
          {usado} <span className="text-muted">/ {limite}</span>
        </p>
        <div className="flex gap-1" aria-hidden>
          {Array.from({ length: limite }, (_, i) => (
            <span
              key={i}
              className={`h-2 w-5 rounded-full ${i < usado ? "bg-primary" : "bg-stage-2"}`}
            />
          ))}
        </div>
      </div>
    </Card>
  );
}
