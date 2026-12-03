import { useEffect, useState, type FormEvent } from "react";
import { useSearchParams } from "react-router-dom";
import { api, type Aluno, type Curso, type Professor } from "../../api";
import { Icon } from "../../components/Icon";
import {
  Avatar,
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
  Seg,
  Select,
  Tabela,
  Td,
} from "../../components/ui";

type Aba = "alunos" | "professores";

export function Pessoas() {
  const [params, setParams] = useSearchParams();
  const aba: Aba = params.get("aba") === "professores" ? "professores" : "alunos";
  const [alunos, setAlunos] = useState<Aluno[] | null>(null);
  const [professores, setProfessores] = useState<Professor[] | null>(null);
  const [cursos, setCursos] = useState<Curso[]>([]);
  const [erro, setErro] = useState("");
  const [busca, setBusca] = useState("");
  const [editAluno, setEditAluno] = useState<Aluno | "novo" | null>(null);
  const [editProf, setEditProf] = useState<Professor | "novo" | null>(null);
  const [excluir, setExcluir] = useState<Aluno | Professor | null>(null);

  const carregar = () =>
    Promise.all([api.alunos(), api.professores(), api.cursos()])
      .then(([a, p, c]) => {
        setAlunos(a);
        setProfessores(p);
        setCursos(c);
      })
      .catch((e: Error) => setErro(e.message));

  useEffect(() => {
    carregar();
  }, []);

  const nomeCurso = new Map(cursos.map((c) => [c.id, c.nome]));
  const termo = busca.trim().toLowerCase();
  const confere = (texto: string) => !termo || texto.toLowerCase().includes(termo);

  return (
    <>
      <PageHeader
        title="Alunos e professores"
        subtitle="Cadastre quem usa o sistema. Cada pessoa entra com o usuário e a senha definidos aqui."
        actions={
          <>
            <Busca valor={busca} onChange={setBusca} placeholder="Nome, usuário ou RA…" />
            <Button onClick={() => (aba === "alunos" ? setEditAluno("novo") : setEditProf("novo"))}>
              <Icon name="plus" size={16} />
              {aba === "alunos" ? "Novo aluno" : "Novo professor"}
            </Button>
          </>
        }
      />
      <Seg<Aba>
        value={aba}
        options={[
          ["alunos", `Alunos${alunos ? ` (${alunos.length})` : ""}`],
          ["professores", `Professores${professores ? ` (${professores.length})` : ""}`],
        ]}
        onChange={(v) => setParams(v === "alunos" ? {} : { aba: v })}
      />
      {erro && <Notice tone="danger">{erro}</Notice>}
      {(!alunos || !professores) && !erro && <Loading />}

      {alunos && aba === "alunos" &&
        (alunos.length === 0 ? (
          <Empty>Nenhum aluno cadastrado ainda.</Empty>
        ) : (
          <Tabela colunas={["Aluno", "Matrícula (RA)", "Curso", "Usuário", ["", "w-24"]]}>
            {alunos
              .filter((a) => confere(`${a.nome} ${a.login} ${a.matricula}`))
              .map((a) => (
                <tr key={a.id}>
                  <Td>
                    <div className="flex items-center gap-3">
                      <Avatar nome={a.nome} size={32} />
                      <div className="min-w-0">
                        <p className="font-medium">{a.nome}</p>
                        <p className="text-[13px] text-muted">{a.email ?? "sem e-mail"}</p>
                      </div>
                    </div>
                  </Td>
                  <Td>{a.matricula}</Td>
                  <Td>{nomeCurso.get(a.cursoId) ?? "—"}</Td>
                  <Td className="text-muted">{a.login}</Td>
                  <Td>
                    <div className="flex justify-end gap-2">
                      <IconButton icon="edit" aria-label={`Editar ${a.nome}`} onClick={() => setEditAluno(a)} />
                      <IconButton icon="trash" aria-label={`Excluir ${a.nome}`} onClick={() => setExcluir(a)} />
                    </div>
                  </Td>
                </tr>
              ))}
          </Tabela>
        ))}

      {professores && aba === "professores" &&
        (professores.length === 0 ? (
          <Empty>Nenhum professor cadastrado ainda.</Empty>
        ) : (
          <Tabela colunas={["Professor", "Titulação", "Usuário", ["", "w-24"]]}>
            {professores
              .filter((p) => confere(`${p.nome} ${p.login}`))
              .map((p) => (
                <tr key={p.id}>
                  <Td>
                    <div className="flex items-center gap-3">
                      <Avatar nome={p.nome} size={32} />
                      <div className="min-w-0">
                        <p className="font-medium">{p.nome}</p>
                        <p className="text-[13px] text-muted">{p.email ?? "sem e-mail"}</p>
                      </div>
                    </div>
                  </Td>
                  <Td>{p.titulacao ?? "—"}</Td>
                  <Td className="text-muted">{p.login}</Td>
                  <Td>
                    <div className="flex justify-end gap-2">
                      <IconButton icon="edit" aria-label={`Editar ${p.nome}`} onClick={() => setEditProf(p)} />
                      <IconButton icon="trash" aria-label={`Excluir ${p.nome}`} onClick={() => setExcluir(p)} />
                    </div>
                  </Td>
                </tr>
              ))}
          </Tabela>
        ))}

      {editAluno && (
        <FormPessoa
          tipo="aluno"
          pessoa={editAluno === "novo" ? null : editAluno}
          cursos={cursos}
          onFechar={() => setEditAluno(null)}
          onSalvo={() => {
            setEditAluno(null);
            carregar();
          }}
        />
      )}
      {editProf && (
        <FormPessoa
          tipo="professor"
          pessoa={editProf === "novo" ? null : editProf}
          cursos={cursos}
          onFechar={() => setEditProf(null)}
          onSalvo={() => {
            setEditProf(null);
            carregar();
          }}
        />
      )}
      {excluir && (
        <Confirmar
          titulo={excluir.perfil === "ALUNO" ? "Excluir aluno" : "Excluir professor"}
          texto={
            <>
              Excluir <b>{excluir.nome}</b>? A pessoa perde o acesso ao sistema.
              {excluir.perfil === "ALUNO" && (
                <>
                  {" "}
                  Todo o histórico dela (matrículas e cobranças) também é apagado e as vagas nas turmas são liberadas. Não
                  dá para desfazer.
                </>
              )}
            </>
          }
          acao="Excluir"
          onFechar={() => setExcluir(null)}
          onConfirmar={async () => {
            if (excluir.perfil === "ALUNO") await api.removerAluno(excluir.id);
            else await api.removerProfessor(excluir.id);
            await carregar();
          }}
        />
      )}
    </>
  );
}

function FormPessoa({
  tipo,
  pessoa,
  cursos,
  onFechar,
  onSalvo,
}: {
  tipo: "aluno" | "professor";
  pessoa: Aluno | Professor | null;
  cursos: Curso[];
  onFechar: () => void;
  onSalvo: () => void;
}) {
  const aluno = pessoa?.perfil === "ALUNO" ? (pessoa as Aluno) : null;
  const prof = pessoa?.perfil === "PROFESSOR" ? (pessoa as Professor) : null;
  const [nome, setNome] = useState(pessoa?.nome ?? "");
  const [email, setEmail] = useState(pessoa?.email ?? "");
  const [login, setLogin] = useState(pessoa?.login ?? "");
  const [senha, setSenha] = useState("");
  const [matricula, setMatricula] = useState(aluno?.matricula ?? "");
  const [cursoId, setCursoId] = useState(aluno?.cursoId ?? "");
  const [titulacao, setTitulacao] = useState(prof?.titulacao ?? "");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const salvar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const base = { nome, email, login, senha };
      if (tipo === "aluno") {
        const dados = { ...base, matricula, cursoId };
        if (pessoa) await api.salvarAluno(pessoa.id, dados);
        else await api.criarAluno(dados);
      } else {
        const dados = { ...base, titulacao };
        if (pessoa) await api.salvarProfessor(pessoa.id, dados);
        else await api.criarProfessor(dados);
      }
      onSalvo();
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  const titulo = `${pessoa ? "Editar" : "Novo"} ${tipo}`;
  return (
    <Modal
      title={titulo}
      onClose={onFechar}
      width={600}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Cancelar
          </Button>
          <Button type="submit" form="form-pessoa" disabled={enviando}>
            {enviando ? "Salvando…" : "Salvar"}
          </Button>
        </>
      }
    >
      <form id="form-pessoa" onSubmit={salvar} className="grid grid-cols-2 gap-4">
        <Field label="Nome completo" className="col-span-2">
          <Input name="nome" required value={nome} onChange={(e) => setNome(e.target.value)} />
        </Field>
        {tipo === "aluno" ? (
          <>
            <Field label="Matrícula (RA)">
              <Input name="matricula" required value={matricula} onChange={(e) => setMatricula(e.target.value)} />
            </Field>
            <Field label="Curso">
              <Select name="curso" required value={cursoId} onChange={(e) => setCursoId(e.target.value)}>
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
          </>
        ) : (
          <Field label="Titulação" className="col-span-2">
            <Input name="titulacao" placeholder="Doutor, Mestre…" value={titulacao} onChange={(e) => setTitulacao(e.target.value)} />
          </Field>
        )}
        <Field label="E-mail" className="col-span-2">
          <Input name="email" type="email" placeholder="nome.sobrenome@utm.edu.br" value={email} onChange={(e) => setEmail(e.target.value)} />
        </Field>
        <Field label="Usuário de acesso">
          <Input name="login" required autoComplete="off" value={login} onChange={(e) => setLogin(e.target.value)} />
        </Field>
        <Field label={pessoa ? "Nova senha (opcional)" : "Senha"}>
          <Input
            name="senha"
            type="password"
            autoComplete="new-password"
            required={!pessoa}
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
          />
        </Field>
        <p className="col-span-2 -mt-1 text-[13px] text-muted">
          A senha precisa ter pelo menos 8 caracteres, com letras e números. Ela é guardada criptografada.
        </p>
        {erro && (
          <div className="col-span-2">
            <Notice tone="danger">{erro}</Notice>
          </div>
        )}
      </form>
    </Modal>
  );
}
