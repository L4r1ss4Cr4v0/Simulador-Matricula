import { useEffect, useState, type FormEvent } from "react";
import {
  api,
  dataHora,
  SITUACAO_PERIODO,
  situacaoPeriodo,
  type Periodo,
} from "../../api";
import { Icon } from "../../components/Icon";
import {
  Button,
  Confirmar,
  Empty,
  Field,
  Input,
  Loading,
  Modal,
  Notice,
  PageHeader,
  Pill,
  Tabela,
  Td,
} from "../../components/ui";

export function proximoSemestre(base = new Date()) {
  const ano = base.getFullYear();
  return base.getMonth() < 6 ? `${ano}/2` : `${ano + 1}/1`;
}

const paraInput = (d: Date) => {
  const local = new Date(d.getTime() - d.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 16);
};

export function Periodos() {
  const [periodos, setPeriodos] = useState<Periodo[] | null>(null);
  const [erro, setErro] = useState("");
  const [novo, setNovo] = useState(false);
  const [encerrar, setEncerrar] = useState<Periodo | null>(null);

  const carregar = () =>
    api
      .periodos()
      .then(setPeriodos)
      .catch((e: Error) => setErro(e.message));

  useEffect(() => {
    carregar();
  }, []);

  return (
    <>
      <PageHeader
        title="Períodos de matrícula"
        subtitle="Durante o período, os alunos se matriculam e cancelam matrículas. No fim, as disciplinas com pelo menos 3 alunos ficam ativas."
        actions={
          <Button onClick={() => setNovo(true)}>
            <Icon name="plus" size={16} />
            Novo período
          </Button>
        }
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!periodos && !erro && <Loading />}
      {periodos &&
        (periodos.length === 0 ? (
          <Empty>Nenhum período de matrícula cadastrado.</Empty>
        ) : (
          <Tabela colunas={["Semestre", "Início", "Fim", "Situação", ["", "w-40"]]}>
            {periodos.map((p) => {
              const [rotulo, cor] = SITUACAO_PERIODO[situacaoPeriodo(p)];
              return (
                <tr key={p.id}>
                  <Td className="font-medium">{p.semestre}</Td>
                  <Td>{dataHora(p.inicio)}</Td>
                  <Td>{dataHora(p.fim)}</Td>
                  <Td>
                    <Pill className={`border border-line ${cor}`}>
                      <span className="h-1.5 w-1.5 rounded-full bg-current" />
                      {rotulo}
                    </Pill>
                    {p.encerrado && (
                      <span className="ml-2 text-[13px] text-muted">
                        em {dataHora(p.encerradoEm)}
                      </span>
                    )}
                  </Td>
                  <Td className="text-right">
                    {!p.encerrado && situacaoPeriodo(p) !== "AGENDADO" && (
                      <Button size="sm" variant="outline" onClick={() => setEncerrar(p)}>
                        <Icon name="lock" size={14} />
                        Encerrar agora
                      </Button>
                    )}
                  </Td>
                </tr>
              );
            })}
          </Tabela>
        ))}
      {encerrar && (
        <Confirmar
          titulo={`Encerrar o período ${encerrar.semestre}`}
          texto={
            <div className="flex flex-col gap-3">
              <p>Os alunos não poderão mais se matricular nem cancelar matrículas em {encerrar.semestre}.</p>
              <p>
                Turmas com pelo menos 3 alunos ficam <b>ativas</b>. As outras são <b>canceladas</b>, e o sistema de cobranças é
                avisado sobre os alunos afetados.
              </p>
            </div>
          }
          acao="Encerrar período"
          onFechar={() => setEncerrar(null)}
          onConfirmar={async () => {
            await api.encerrarPeriodo(encerrar.id);
            await carregar();
          }}
        />
      )}
      {novo && (
        <FormPeriodo
          onFechar={() => setNovo(false)}
          onSalvo={() => {
            setNovo(false);
            carregar();
          }}
        />
      )}
    </>
  );
}

function FormPeriodo({
  onFechar,
  onSalvo,
}: {
  onFechar: () => void;
  onSalvo: () => void;
}) {
  const agora = new Date();
  const [semestre, setSemestre] = useState(proximoSemestre(agora));
  const [inicio, setInicio] = useState(paraInput(agora));
  const [fim, setFim] = useState(paraInput(new Date(agora.getTime() + 14 * 86400000)));
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      await api.criarPeriodo({ semestre, inicio, fim });
      onSalvo();
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <Modal
      title="Novo período de matrícula"
      subtitle="Com o início agora, o período já abre para os alunos."
      onClose={onFechar}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-periodo" disabled={enviando}>
            {enviando ? "Salvando…" : "Salvar"}
          </Button>
        </>
      }
    >
      <form id="form-periodo" onSubmit={salvar} className="grid grid-cols-2 gap-4">
        <Field label="Semestre" className="col-span-2">
          <Input
            name="semestre"
            required
            pattern="\d{4}/[12]"
            placeholder="2027/1"
            value={semestre}
            onChange={(e) => setSemestre(e.target.value)}
          />
        </Field>
        <Field label="Início">
          <Input name="inicio" type="datetime-local" required value={inicio} onChange={(e) => setInicio(e.target.value)} />
        </Field>
        <Field label="Fim">
          <Input name="fim" type="datetime-local" required value={fim} onChange={(e) => setFim(e.target.value)} />
        </Field>
        {erro && (
          <div className="col-span-2">
            <Notice tone="danger">{erro}</Notice>
          </div>
        )}
      </form>
    </Modal>
  );
}
