import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  api,
  brl,
  situacaoPeriodo,
  usuarioLogado,
  type Matricula,
  type Oferta,
} from "../../api";
import { Icon } from "../../components/Icon";
import { Loading, Notice } from "../../components/ui";
import { Banner, dataCurta, Prazo, Secao } from "../../components/Visao";

const TONS = ["#1c2320", "#4b514e", "#7c817e", "#a9ada9", "#cfd1cc", "#e3e4df"];

export function InicioAluno() {
  const [oferta, setOferta] = useState<Oferta | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    api
      .oferta()
      .then(setOferta)
      .catch((e: Error) => setErro(e.message));
  }, []);

  if (!oferta)
    return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;

  const nome = usuarioLogado()?.nome.split(" ")[0] ?? "";
  const p = oferta.periodo;
  const aberto = p !== null && situacaoPeriodo(p) === "ABERTO";
  const ativas = oferta.matriculas.filter((m) => m.status === "ATIVA");
  const obrig = ativas.filter((m) => m.tipo === "OBRIGATORIA");
  const opt = ativas.filter((m) => m.tipo === "OPTATIVA");
  const total = ativas.reduce(
    (s, m) => s + Number(m.turma.disciplina.valor),
    0,
  );

  const texto = !p
    ? "Nenhum período de matrícula no momento."
    : aberto
      ? `Matrículas abertas até ${dataCurta(p.fim)}.`
      : situacaoPeriodo(p) === "AGENDADO"
        ? `Matrículas abrem em ${dataCurta(p.inicio)}.`
        : `Matrículas do ${p.semestre} encerradas.`;

  return (
    <>
      <Banner
        sobre={oferta.cursoNome}
        titulo={`Olá, ${nome}`}
        texto={texto}
        acao={
          aberto
            ? {
                to: "/aluno/matricula",
                rotulo: ativas.length ? "Ajustar matrícula" : "Fazer matrícula",
              }
            : undefined
        }
      />

      <div className="grid gap-x-14 gap-y-12 lg:grid-cols-[1.25fr_1fr]">
        <Secao titulo="Sua grade" extra={p?.semestre}>
          <Grupo
            rotulo="Obrigatórias"
            itens={obrig}
            limite={oferta.limiteObrigatorias}
            aberto={aberto}
          />
          <Grupo
            rotulo="Optativas"
            itens={opt}
            limite={oferta.limiteOptativas}
            aberto={aberto}
            className="mt-6"
          />
        </Secao>

        <div className="flex flex-col gap-12">
          {p && (
            <Secao titulo="Prazo">
              <Prazo periodo={p} />
            </Secao>
          )}
          <Secao titulo="Valor do semestre">
            <p className="font-display text-[40px] leading-none font-extrabold tracking-[-0.04em] tabular-nums">
              {brl(total)}
            </p>
            {ativas.length > 0 ? (
              <>
                <div
                  className="mt-5 flex h-3 gap-[2px]"
                  role="img"
                  aria-label="Divisão do valor por disciplina"
                >
                  {ativas.map((m, i) => (
                    <span
                      key={m.id}
                      style={{
                        flexGrow: Number(m.turma.disciplina.valor),
                        background: TONS[i % TONS.length],
                      }}
                    />
                  ))}
                </div>
                <ul className="mt-5 flex flex-col gap-2.5">
                  {ativas.map((m, i) => (
                    <li
                      key={m.id}
                      className="flex items-center gap-3 text-[13px]"
                    >
                      <span
                        className="h-2.5 w-2.5 shrink-0"
                        style={{ background: TONS[i % TONS.length] }}
                      />
                      <span className="min-w-0 flex-1 truncate">
                        {m.turma.disciplina.nome}
                      </span>
                      <span className="text-muted tabular-nums">
                        {brl(m.turma.disciplina.valor)}
                      </span>
                    </li>
                  ))}
                </ul>
              </>
            ) : (
              <p className="mt-3 text-[14px] text-muted">
                A cobrança é calculada a partir das disciplinas em que você se
                matricular.
              </p>
            )}
          </Secao>
        </div>
      </div>
    </>
  );
}

function Grupo({
  rotulo,
  itens,
  limite,
  aberto,
  className = "",
}: {
  rotulo: string;
  itens: Matricula[];
  limite: number;
  aberto: boolean;
  className?: string;
}) {
  return (
    <div className={className}>
      <p className="mb-3 flex items-center justify-between text-[12px] font-medium text-muted">
        {rotulo}
        <span className="tabular-nums">
          {itens.length} de {limite}
        </span>
      </p>
      <ul className="grid gap-2 sm:grid-cols-2">
        {Array.from({ length: limite }, (_, i) => {
          const m = itens[i];
          if (!m)
            return (
              <li key={`vaga-${i}`}>
                {aberto ? (
                  <Link
                    to="/aluno/matricula"
                    className="group flex h-[84px] items-center justify-center gap-2 border border-dashed border-[#cfc6b9] text-[13px] text-muted transition hover:border-ink hover:text-ink"
                  >
                    <Icon name="plus" size={15} />
                    Escolher disciplina
                  </Link>
                ) : (
                  <span className="flex h-[84px] items-center justify-center border border-dashed border-[#cfc6b9] text-[13px] text-muted">
                    Vaga livre
                  </span>
                )}
              </li>
            );
          const ativa = m.turma.status === "ATIVA";
          return (
            <li
              key={m.id}
              className="relative flex h-[84px] flex-col justify-between border border-ink bg-white px-4 py-3"
            >
              <span className="truncate pr-4 text-[14px] leading-snug font-semibold">
                {m.turma.disciplina.nome}
              </span>
              <span className="flex items-center justify-between gap-2 text-[12px] text-muted">
                <span className="truncate">{m.turma.professorNome}</span>
                <span className="shrink-0">
                  {m.turma.disciplina.creditos} créditos
                </span>
              </span>
              <span
                title={
                  ativa ? "Turma confirmada" : "Aguardando confirmação da turma"
                }
                className={`absolute top-3.5 right-3.5 h-2 w-2 rounded-full ${ativa ? "bg-verde" : "bg-primary"}`}
              />
            </li>
          );
        })}
      </ul>
    </div>
  );
}
