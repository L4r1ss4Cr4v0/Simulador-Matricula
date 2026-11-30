import { Fragment, useEffect, useState } from "react";
import { api, brl, dataHora, type CobrancaAluno, type Periodo } from "../../api";
import { Icon } from "../../components/Icon";
import {
  Busca,
  Empty,
  Loading,
  Notice,
  PageHeader,
  Select,
  Tabela,
  Td,
} from "../../components/ui";

export function Cobrancas() {
  const [cobrancas, setCobrancas] = useState<CobrancaAluno[] | null>(null);
  const [periodos, setPeriodos] = useState<Periodo[]>([]);
  const [semestre, setSemestre] = useState("");
  const [busca, setBusca] = useState("");
  const [aberta, setAberta] = useState<string | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    api.periodos().then(setPeriodos).catch(() => {});
  }, []);

  useEffect(() => {
    setCobrancas(null);
    api
      .cobrancas(semestre || undefined)
      .then(setCobrancas)
      .catch((e: Error) => setErro(e.message));
  }, [semestre]);

  const termo = busca.trim().toLowerCase();
  const lista = (cobrancas ?? []).filter(
    (c) => !termo || `${c.alunoNome} ${c.alunoMatricula}`.toLowerCase().includes(termo),
  );
  const total = lista.reduce((s, c) => s + Number(c.cobranca.valorTotal), 0);

  return (
    <>
      <PageHeader
        title="Cobranças enviadas"
        subtitle="O sistema de cobranças recebe a lista de disciplinas e o valor de cada aluno sempre que a inscrição dele muda."
        actions={
          <>
            <Busca valor={busca} onChange={setBusca} placeholder="Aluno ou RA…" />
            <div className="w-52">
              <Select aria-label="Semestre" value={semestre} onChange={(e) => setSemestre(e.target.value)}>
                <option value="">Todos os semestres</option>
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
      {erro && <Notice tone="danger">{erro}</Notice>}
      {!cobrancas && !erro && <Loading />}
      {cobrancas &&
        (lista.length === 0 ? (
          <Empty>Nenhuma cobrança enviada ainda.</Empty>
        ) : (
          <>
            <p className="text-sm text-muted">
              {lista.length} aluno{lista.length === 1 ? "" : "s"} · total enviado{" "}
              <b className="font-medium text-ink">{brl(total)}</b>
            </p>
            <Tabela
              colunas={["Aluno", "Semestre", "Disciplinas", "Valor", "Última notificação", ["Envios", "text-right"], ["", "w-12"]]}
            >
              {lista.map(({ cobranca: c, alunoNome, alunoMatricula }) => (
                <Fragment key={c.id}>
                  <tr className="cursor-pointer hover:bg-stage" onClick={() => setAberta(aberta === c.id ? null : c.id)}>
                    <Td>
                      <p className="font-medium">{alunoNome}</p>
                      <p className="text-[13px] text-muted">RA {alunoMatricula}</p>
                    </Td>
                    <Td>{c.semestre}</Td>
                    <Td>{c.itens.length === 0 ? <span className="text-muted">nenhuma</span> : c.itens.length}</Td>
                    <Td className="font-medium whitespace-nowrap">{brl(c.valorTotal)}</Td>
                    <Td className="text-muted">{dataHora(c.notificadaEm)}</Td>
                    <Td className="text-right tabular-nums">{c.notificacoes}</Td>
                    <Td>
                      <Icon name={aberta === c.id ? "chevDown" : "chevRight"} size={16} className="text-muted" />
                    </Td>
                  </tr>
                  {aberta === c.id && (
                    <tr className="bg-stage">
                      <td colSpan={7} className="px-4 py-3">
                        {c.itens.length === 0 ? (
                          <p className="text-sm text-muted">O aluno não tem disciplinas ativas no semestre: nada a cobrar.</p>
                        ) : (
                          <ul className="flex flex-col gap-1.5 text-sm">
                            {c.itens.map((i) => (
                              <li key={i.disciplinaCodigo} className="flex justify-between gap-4">
                                <span>
                                  <b className="font-medium">{i.disciplinaCodigo}</b> · {i.disciplinaNome} · {i.creditos} créditos
                                </span>
                                <span className="tabular-nums">{brl(i.valor)}</span>
                              </li>
                            ))}
                          </ul>
                        )}
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))}
            </Tabela>
          </>
        ))}
    </>
  );
}
