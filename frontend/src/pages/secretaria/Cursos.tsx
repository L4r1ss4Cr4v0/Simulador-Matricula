import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import { api, brl, type Curso, type Disciplina } from "../../api";
import { Icon } from "../../components/Icon";
import {
  Busca,
  Button,
  Confirmar,
  Empty,
  Field,
  IconButton,
  Input,
  Loading,
  Modal,
  Notice,
  PageHeader,
  Pill,
  Seg,
  Tabela,
  Td,
} from "../../components/ui";

type Aba = "cursos" | "disciplinas";

export function Cursos() {
  const [params, setParams] = useSearchParams();
  const aba: Aba = params.get("aba") === "disciplinas" ? "disciplinas" : "cursos";
  const [cursos, setCursos] = useState<Curso[] | null>(null);
  const [disciplinas, setDisciplinas] = useState<Disciplina[] | null>(null);
  const [erro, setErro] = useState("");
  const [busca, setBusca] = useState("");
  const [editandoCurso, setEditandoCurso] = useState<Curso | "novo" | null>(null);
  const [editandoDisc, setEditandoDisc] = useState<Disciplina | "nova" | null>(null);
  const [excluir, setExcluir] = useState<
    { tipo: "curso"; item: Curso } | { tipo: "disciplina"; item: Disciplina } | null
  >(null);

  const carregar = () =>
    Promise.all([api.cursos(), api.disciplinas()])
      .then(([c, d]) => {
        setCursos(c);
        setDisciplinas(d);
      })
      .catch((e: Error) => setErro(e.message));

  useEffect(() => {
    carregar();
  }, []);

  const porId = new Map((disciplinas ?? []).map((d) => [d.id, d]));
  const termo = busca.trim().toLowerCase();

  return (
    <>
      <PageHeader
        title="Cursos e disciplinas"
        subtitle="Cada curso tem um nome, um número de créditos e as disciplinas que o compõem."
        actions={
          <>
            <Busca
              valor={busca}
              onChange={setBusca}
              placeholder={aba === "cursos" ? "Buscar curso…" : "Código ou nome…"}
            />
            <Button
              onClick={() =>
                aba === "cursos" ? setEditandoCurso("novo") : setEditandoDisc("nova")
              }
            >
              <Icon name="plus" size={16} />
              {aba === "cursos" ? "Novo curso" : "Nova disciplina"}
            </Button>
          </>
        }
      />
      <Seg<Aba>
        value={aba}
        options={[
          ["cursos", `Cursos${cursos ? ` (${cursos.length})` : ""}`],
          ["disciplinas", `Disciplinas${disciplinas ? ` (${disciplinas.length})` : ""}`],
        ]}
        onChange={(v) => setParams(v === "cursos" ? {} : { aba: v })}
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {(!cursos || !disciplinas) && !erro && <Loading />}

      {cursos && disciplinas && aba === "cursos" &&
        (cursos.length === 0 ? (
          <Empty>Nenhum curso cadastrado ainda.</Empty>
        ) : (
          <Tabela colunas={["Curso", "Créditos", "Disciplinas", ["", "w-24"]]}>
            {cursos
              .filter((c) => !termo || c.nome.toLowerCase().includes(termo))
              .map((c) => (
                <tr key={c.id}>
                  <Td className="font-medium">{c.nome}</Td>
                  <Td>{c.creditos}</Td>
                  <Td>
                    <div className="flex max-w-[560px] flex-wrap gap-1.5">
                      {c.disciplinaIds.length === 0 && (
                        <span className="text-muted">Nenhuma</span>
                      )}
                      {c.disciplinaIds.map((id) => (
                        <Pill key={id} className="border border-line text-ink">
                          {porId.get(id)?.codigo ?? "?"}
                        </Pill>
                      ))}
                    </div>
                  </Td>
                  <Td>
                    <div className="flex justify-end gap-2">
                      <IconButton icon="edit" aria-label={`Editar ${c.nome}`} onClick={() => setEditandoCurso(c)} />
                      <IconButton icon="trash" aria-label={`Excluir ${c.nome}`} onClick={() => setExcluir({ tipo: "curso", item: c })} />
                    </div>
                  </Td>
                </tr>
              ))}
          </Tabela>
        ))}

      {cursos && disciplinas && aba === "disciplinas" &&
        (disciplinas.length === 0 ? (
          <Empty>Nenhuma disciplina cadastrada ainda.</Empty>
        ) : (
          <Tabela colunas={["Código", "Disciplina", "Créditos", "Valor no semestre", ["", "w-24"]]}>
            {disciplinas
              .filter(
                (d) =>
                  !termo ||
                  `${d.codigo} ${d.nome}`.toLowerCase().includes(termo),
              )
              .map((d) => (
                <tr key={d.id}>
                  <Td className="font-medium whitespace-nowrap">{d.codigo}</Td>
                  <Td>{d.nome}</Td>
                  <Td>{d.creditos}</Td>
                  <Td>{brl(d.valor)}</Td>
                  <Td>
                    <div className="flex justify-end gap-2">
                      <IconButton icon="edit" aria-label={`Editar ${d.nome}`} onClick={() => setEditandoDisc(d)} />
                      <IconButton icon="trash" aria-label={`Excluir ${d.nome}`} onClick={() => setExcluir({ tipo: "disciplina", item: d })} />
                    </div>
                  </Td>
                </tr>
              ))}
          </Tabela>
        ))}

      {editandoCurso && disciplinas && (
        <FormCurso
          curso={editandoCurso === "novo" ? null : editandoCurso}
          disciplinas={disciplinas}
          onFechar={() => setEditandoCurso(null)}
          onSalvo={() => {
            setEditandoCurso(null);
            carregar();
          }}
        />
      )}
      {editandoDisc && (
        <FormDisciplina
          disciplina={editandoDisc === "nova" ? null : editandoDisc}
          onFechar={() => setEditandoDisc(null)}
          onSalvo={() => {
            setEditandoDisc(null);
            carregar();
          }}
        />
      )}
      {excluir && (
        <Confirmar
          titulo={excluir.tipo === "curso" ? "Excluir curso" : "Excluir disciplina"}
          texto={
            <>
              Excluir <b>{excluir.item.nome}</b>? Essa ação não pode ser desfeita.
            </>
          }
          acao="Excluir"
          onFechar={() => setExcluir(null)}
          onConfirmar={async () => {
            if (excluir.tipo === "curso") await api.removerCurso(excluir.item.id);
            else await api.removerDisciplina(excluir.item.id);
            await carregar();
          }}
        />
      )}
    </>
  );
}

function FormCurso({
  curso,
  disciplinas,
  onFechar,
  onSalvo,
}: {
  curso: Curso | null;
  disciplinas: Disciplina[];
  onFechar: () => void;
  onSalvo: () => void;
}) {
  const [nome, setNome] = useState(curso?.nome ?? "");
  const [creditos, setCreditos] = useState(String(curso?.creditos ?? ""));
  const [escolhidas, setEscolhidas] = useState<string[]>(curso?.disciplinaIds ?? []);
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const dados = { nome, creditos: Number(creditos), disciplinaIds: escolhidas };
      if (curso) await api.salvarCurso(curso.id, dados);
      else await api.criarCurso(dados);
      onSalvo();
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  const alternar = (id: string) =>
    setEscolhidas((l) => (l.includes(id) ? l.filter((x) => x !== id) : [...l, id]));

  return (
    <Modal
      title={curso ? "Editar curso" : "Novo curso"}
      onClose={onFechar}
      width={620}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-curso" disabled={enviando}>
            {enviando ? "Salvando…" : "Salvar"}
          </Button>
        </>
      }
    >
      <form id="form-curso" onSubmit={salvar} className="flex flex-col gap-5">
        <div className="grid grid-cols-[1fr_140px] gap-4">
          <Field label="Nome do curso">
            <Input required value={nome} onChange={(e) => setNome(e.target.value)} />
          </Field>
          <Field label="Créditos">
            <Input
              required
              type="number"
              min={1}
              value={creditos}
              onChange={(e) => setCreditos(e.target.value)}
            />
          </Field>
        </div>
        <fieldset className="flex flex-col gap-2">
          <legend className="mb-2 text-[13px] text-muted">
            Disciplinas do curso ({escolhidas.length})
          </legend>
          {disciplinas.length === 0 && (
            <p className="text-sm text-muted">Cadastre disciplinas primeiro.</p>
          )}
          <div className="grid max-h-72 grid-cols-2 gap-2 overflow-y-auto pr-1">
            {disciplinas.map((d) => (
              <label
                key={d.id}
                className={`flex cursor-pointer items-start gap-2.5 rounded-md border px-3 py-2.5 text-sm transition ${
                  escolhidas.includes(d.id) ? "border-primary bg-primary-50" : "border-line hover:border-ink"
                }`}
              >
                <input
                  type="checkbox"
                  className="mt-0.5 accent-[#781d1c]"
                  checked={escolhidas.includes(d.id)}
                  onChange={() => alternar(d.id)}
                />
                <span>
                  <span className="font-medium">{d.codigo}</span>
                  <span className="block text-muted">{d.nome}</span>
                </span>
              </label>
            ))}
          </div>
        </fieldset>
        {erro && <Notice tone="danger">{erro}</Notice>}
      </form>
    </Modal>
  );
}

function FormDisciplina({
  disciplina,
  onFechar,
  onSalvo,
}: {
  disciplina: Disciplina | null;
  onFechar: () => void;
  onSalvo: () => void;
}) {
  const [codigo, setCodigo] = useState(disciplina?.codigo ?? "");
  const [nome, setNome] = useState(disciplina?.nome ?? "");
  const [creditos, setCreditos] = useState(String(disciplina?.creditos ?? "4"));
  const [valor, setValor] = useState(String(disciplina?.valor ?? ""));
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const dados = {
        codigo,
        nome,
        creditos: Number(creditos),
        valor: Number(valor.replace(",", ".")),
      };
      if (disciplina) await api.salvarDisciplina(disciplina.id, dados);
      else await api.criarDisciplina(dados);
      onSalvo();
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <Modal
      title={disciplina ? "Editar disciplina" : "Nova disciplina"}
      onClose={onFechar}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-disciplina" disabled={enviando}>
            {enviando ? "Salvando…" : "Salvar"}
          </Button>
        </>
      }
    >
      <form id="form-disciplina" onSubmit={salvar} className="grid grid-cols-2 gap-4">
        <Field label="Código">
          <Input required placeholder="ES101" value={codigo} onChange={(e) => setCodigo(e.target.value)} />
        </Field>
        <Field label="Créditos">
          <Input required type="number" min={1} value={creditos} onChange={(e) => setCreditos(e.target.value)} />
        </Field>
        <Field label="Nome" className="col-span-2">
          <Input required value={nome} onChange={(e) => setNome(e.target.value)} />
        </Field>
        <Field label="Valor no semestre (R$)" className="col-span-2">
          <Input
            required
            inputMode="decimal"
            placeholder="890,00"
            value={valor}
            onChange={(e) => setValor(e.target.value)}
          />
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
