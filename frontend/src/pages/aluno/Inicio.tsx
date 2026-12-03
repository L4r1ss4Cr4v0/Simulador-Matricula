import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  api,
  situacaoPeriodo,
  usuarioLogado,
  type Matricula,
  type Oferta,
} from "../../api";
import { Icon } from "../../components/Icon";
import { Loading, Notice } from "../../components/ui";
import { Banner, dataCurta, Prazo, Secao } from "../../components/Visao";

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
            <li key={m.id}>
              <Link
                to={`/aluno/disciplinas/${m.turma.id}`}
                className="group relative flex h-[84px] flex-col justify-between border border-ink bg-white px-4 py-3 transition hover:bg-ink hover:text-white"
              >
                <span className="truncate pr-4 text-[14px] leading-snug font-semibold">{m.turma.disciplina.nome}</span>
                <span className="flex items-center justify-between gap-2 text-[12px] text-muted group-hover:text-white/70">
                  <span className="truncate">{m.turma.professorNome}</span>
                  <span className="flex shrink-0 items-center gap-1">
                    Detalhes
                    <Icon name="arrowRight" size={13} />
                  </span>
                </span>
                <span
                  title={ativa ? "Turma confirmada" : "Aguardando confirmação da turma"}
                  className={`absolute top-3.5 right-3.5 h-2 w-2 rounded-full ${ativa ? "bg-verde" : "bg-primary"}`}
                />
              </Link>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
