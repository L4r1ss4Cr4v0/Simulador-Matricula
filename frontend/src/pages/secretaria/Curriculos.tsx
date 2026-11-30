import { useEffect, useState, type FormEvent } from "react";
import {
  api,
  brl,
  MAXIMO_ALUNOS,
  STATUS_TURMA,
  type Curriculo,
  type Curso,
  type Disciplina,
  type Periodo,
  type Professor,
} from "../../api";
import { Icon } from "../../components/Icon";
import {
  Button,
  Card,
  Confirmar,
  Empty,
  Field,
  IconButton,
  Input,
  Loading,
  Modal,
  Notice,
  Ocupacao,
  PageHeader,
  Select,
  StatusTurmaPill,
  Tabela,
  Td,
} from "../../components/ui";
import { proximoSemestre } from "./Periodos";

export function Curriculos() {
  const [curriculos, setCurriculos] = useState<Curriculo[] | null>(null);
  const [cursos, setCursos] = useState<Curso[]>([]);
  const [disciplinas, setDisciplinas] = useState<Disciplina[]>([]);
  const [professores, setProfessores] = useState<Professor[]>([]);
  const [periodos, setPeriodos] = useState<Periodo[]>([]);
  const [semestre, setSemestre] = useState("");
  const [erro, setErro] = useState("");
  const [gerar, setGerar] = useState(false);
  const [adicionar, setAdicionar] = useState<Curriculo | null>(null);
  const [retirar, setRetirar] = useState<{ c: Curriculo; turmaId: string; nome: string } | null>(null);

  const carregar = () =>
    Promise.all([api.curriculos(), api.cursos(), api.disciplinas(), api.professores(), api.periodos()])
      .then(([cu, c, d, p, pe]) => {
        setCurriculos(cu);
        setCursos(c);
        setDisciplinas(d);
        setProfessores(p);
        setPeriodos(pe);
        setSemestre((atual) => atual || cu[0]?.semestre || pe[0]?.semestre || proximoSemestre());
      })
      .catch((e: Error) => setErro(e.message));

  useEffect(() => {
    carregar();
  }, []);

  const semestres = Array.from(
    new Set([semestre, ...(curriculos ?? []).map((c) => c.semestre), ...periodos.map((p) => p.semestre)].filter(Boolean)),
  ).sort((a, b) => b.localeCompare(a));
  const doSemestre = (curriculos ?? []).filter((c) => c.semestre === semestre);

  return (
    <>
      <PageHeader
        title="Currículos do semestre"
        subtitle="Para cada curso, escolha as disciplinas oferecidas no semestre e o professor de cada uma. Cada disciplina vira uma turma de até 60 alunos."
        actions={
          <>
            <div className="w-36">
              <Select aria-label="Semestre" value={semestre} onChange={(e) => setSemestre(e.target.value)}>
                {semestres.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </Select>
            </div>
            <Button onClick={() => setGerar(true)}>
              <Icon name="plus" size={16} />
              Gerar currículo
            </Button>
          </>
        }
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!curriculos && !erro && <Loading />}
      {curriculos && doSemestre.length === 0 && (
        <Empty>Nenhum currículo gerado para {semestre}.</Empty>
      )}
      {doSemestre.map((c) => (
        <Card key={c.id} className="overflow-hidden">
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-line px-5 py-4">
            <div>
              <h2 className="text-lg font-medium">{c.cursoNome}</h2>
              <p className="text-[13px] text-muted">
                {c.semestre} · {c.turmas.length} disciplina{c.turmas.length === 1 ? "" : "s"}
                {!c.editavel && " · período encerrado, currículo fechado"}
              </p>
            </div>
            {c.editavel && (
              <Button variant="outline" size="sm" onClick={() => setAdicionar(c)}>
                <Icon name="plus" size={14} />
                Incluir disciplina
              </Button>
            )}
          </div>
          <div className="p-4">
            <Tabela colunas={["Disciplina", "Professor", "Créditos", "Valor", "Inscritos", "Situação", ["", "w-14"]]}>
              {c.turmas.map((t) => {
                const s = STATUS_TURMA[t.status];
                return (
                  <tr key={t.id}>
                    <Td>
                      <p className="font-medium">{t.disciplina.codigo}</p>
                      <p className="text-[13px] text-muted">{t.disciplina.nome}</p>
                    </Td>
                    <Td>{t.professorNome}</Td>
                    <Td>{t.disciplina.creditos}</Td>
                    <Td className="whitespace-nowrap">{brl(t.disciplina.valor)}</Td>
                    <Td>
                      <Ocupacao inscritos={t.inscritos} maximo={MAXIMO_ALUNOS} />
                    </Td>
                    <Td>
                      <StatusTurmaPill status={t.status} rotulo={s.rotulo} cor={s.cor} />
                    </Td>
                    <Td>
                      {c.editavel && t.inscritos === 0 && (
                        <IconButton
                          icon="trash"
                          aria-label={`Retirar ${t.disciplina.nome}`}
                          onClick={() => setRetirar({ c, turmaId: t.id, nome: t.disciplina.nome })}
                        />
                      )}
                    </Td>
                  </tr>
                );
              })}
            </Tabela>
          </div>
        </Card>
      ))}

      {gerar && (
        <FormGerar
          semestreInicial={semestre}
          cursos={cursos}
          disciplinas={disciplinas}
          professores={professores}
          onFechar={() => setGerar(false)}
          onSalvo={(c) => {
            setGerar(false);
            setSemestre(c.semestre);
            carregar();
          }}
        />
      )}
      {adicionar && (
        <FormIncluir
          curriculo={adicionar}
          curso={cursos.find((c) => c.id === adicionar.cursoId)}
          disciplinas={disciplinas}
          professores={professores}
          onFechar={() => setAdicionar(null)}
          onSalvo={() => {
            setAdicionar(null);
            carregar();
          }}
        />
      )}
      {retirar && (
        <Confirmar
          titulo="Retirar disciplina"
          texto={
            <>
              Retirar <b>{retirar.nome}</b> do currículo de {retirar.c.cursoNome}?
            </>
          }
          acao="Retirar"
          onFechar={() => setRetirar(null)}
          onConfirmar={async () => {
            await api.removerTurma(retirar.c.id, retirar.turmaId);
            await carregar();
          }}
        />
      )}
    </>
  );
}

function FormGerar({
  semestreInicial,
  cursos,
  disciplinas,
  professores,
  onFechar,
  onSalvo,
}: {
  semestreInicial: string;
  cursos: Curso[];
  disciplinas: Disciplina[];
  professores: Professor[];
  onFechar: () => void;
  onSalvo: (c: Curriculo) => void;
}) {
  const [semestre, setSemestre] = useState(semestreInicial);
  const [cursoId, setCursoId] = useState("");
  const [escolha, setEscolha] = useState<Record<string, string>>({});
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const curso = cursos.find((c) => c.id === cursoId);
  const doCurso = disciplinas.filter((d) => curso?.disciplinaIds.includes(d.id));

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    const turmas = Object.entries(escolha)
      .filter(([, professorId]) => professorId)
      .map(([disciplinaId, professorId]) => ({ disciplinaId, professorId }));
    if (turmas.length === 0) {
      setErro("Escolha o professor de pelo menos uma disciplina.");
      return;
    }
    setEnviando(true);
    try {
      onSalvo(await api.gerarCurriculo({ semestre, cursoId, turmas }));
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <Modal
      title="Gerar currículo"
      subtitle="As disciplinas com professor escolhido entram no currículo."
      onClose={onFechar}
      width={680}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-curriculo" disabled={enviando || !curso}>
            {enviando ? "Gerando…" : "Gerar currículo"}
          </Button>
        </>
      }
    >
      <form id="form-curriculo" onSubmit={salvar} className="flex flex-col gap-5">
        <div className="grid grid-cols-[160px_1fr] gap-4">
          <Field label="Semestre">
            <Input name="semestre" required pattern="\d{4}/[12]" value={semestre} onChange={(e) => setSemestre(e.target.value)} />
          </Field>
          <Field label="Curso">
            <Select
              name="curso"
              required
              value={cursoId}
              onChange={(e) => {
                setCursoId(e.target.value);
                setEscolha({});
              }}
            >
              <option value="" disabled>
                Escolha…
              </option>
              {cursos.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome}
                </option>
              ))}
            </Select>
          </Field>
        </div>
        {curso && doCurso.length === 0 && (
          <Notice tone="warning">Esse curso ainda não tem disciplinas. Inclua-as em Cursos.</Notice>
        )}
        {doCurso.length > 0 && (
          <div className="flex max-h-80 flex-col divide-y divide-line overflow-y-auto rounded-md border border-line">
            {doCurso.map((d) => (
              <div key={d.id} className="grid grid-cols-[1fr_240px] items-center gap-4 px-4 py-2.5">
                <div className="min-w-0">
                  <p className="text-sm font-medium">{d.codigo}</p>
                  <p className="truncate text-[13px] text-muted">{d.nome}</p>
                </div>
                <Select
                  aria-label={`Professor de ${d.nome}`}
                  className="h-10"
                  value={escolha[d.id] ?? ""}
                  onChange={(e) => setEscolha((x) => ({ ...x, [d.id]: e.target.value }))}
                >
                  <option value="">Não oferecer</option>
                  {professores.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.nome}
                    </option>
                  ))}
                </Select>
              </div>
            ))}
          </div>
        )}
        {erro && <Notice tone="danger">{erro}</Notice>}
      </form>
    </Modal>
  );
}

function FormIncluir({
  curriculo,
  curso,
  disciplinas,
  professores,
  onFechar,
  onSalvo,
}: {
  curriculo: Curriculo;
  curso: Curso | undefined;
  disciplinas: Disciplina[];
  professores: Professor[];
  onFechar: () => void;
  onSalvo: () => void;
}) {
  const jaTem = new Set(curriculo.turmas.map((t) => t.disciplina.id));
  const livres = disciplinas.filter((d) => curso?.disciplinaIds.includes(d.id) && !jaTem.has(d.id));
  const [disciplinaId, setDisciplinaId] = useState("");
  const [professorId, setProfessorId] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await api.adicionarTurma(curriculo.id, { disciplinaId, professorId });
      onSalvo();
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <Modal
      title="Incluir disciplina"
      subtitle={`${curriculo.cursoNome} · ${curriculo.semestre}`}
      onClose={onFechar}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-incluir" disabled={enviando || livres.length === 0}>
            Incluir
          </Button>
        </>
      }
    >
      <form id="form-incluir" onSubmit={salvar} className="flex flex-col gap-4">
        {livres.length === 0 ? (
          <Notice tone="info">Todas as disciplinas do curso já estão no currículo.</Notice>
        ) : (
          <>
            <Field label="Disciplina">
              <Select required value={disciplinaId} onChange={(e) => setDisciplinaId(e.target.value)}>
                <option value="" disabled>
                  Escolha…
                </option>
                {livres.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.codigo} · {d.nome}
                  </option>
                ))}
              </Select>
            </Field>
            <Field label="Professor">
              <Select required value={professorId} onChange={(e) => setProfessorId(e.target.value)}>
                <option value="" disabled>
                  Escolha…
                </option>
                {professores.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome}
                  </option>
                ))}
              </Select>
            </Field>
          </>
        )}
        {erro && <Notice tone="danger">{erro}</Notice>}
      </form>
    </Modal>
  );
}
