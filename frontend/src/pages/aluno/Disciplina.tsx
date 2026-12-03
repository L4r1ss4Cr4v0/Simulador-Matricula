import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  api,
  brl,
  dataHora,
  MAXIMO_ALUNOS,
  MINIMO_ALUNOS,
  situacaoPeriodo,
  STATUS_TURMA,
  TIPO,
  type Oferta,
} from "../../api";
import { Icon } from "../../components/Icon";
import { Button, Confirmar, Empty, Loading, Notice } from "../../components/ui";
import { Secao } from "../../components/Visao";

export function DisciplinaAluno() {
  const { turmaId } = useParams();
  const navigate = useNavigate();
  const [oferta, setOferta] = useState<Oferta | null>(null);
  const [erro, setErro] = useState("");
  const [cancelar, setCancelar] = useState(false);

  useEffect(() => {
    api
      .oferta()
      .then(setOferta)
      .catch((e: Error) => setErro(e.message));
  }, []);

  if (!oferta)
    return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;

  const matricula = oferta.matriculas.find(
    (m) => m.turma.id === turmaId && m.status === "ATIVA",
  );
  const turma = matricula?.turma ?? oferta.turmas.find((t) => t.id === turmaId);
  const voltar = (
    <Link
      to="/aluno"
      className="inline-flex items-center gap-1.5 text-[13px] text-muted hover:text-primary"
    >
      <Icon name="chevLeft" size={15} />
      Início
    </Link>
  );
  if (!turma)
    return (
      <>
        {voltar}
        <Empty>Disciplina não encontrada neste semestre.</Empty>
      </>
    );

  const d = turma.disciplina;
  const aberto =
    oferta.periodo !== null && situacaoPeriodo(oferta.periodo) === "ABERTO";
  const status = STATUS_TURMA[turma.status];
  const ficha: [string, string][] = [
    ["Professor", turma.professorNome],
    ["Curso", turma.cursoNome],
    ["Créditos", String(d.creditos)],
    ["Valor no semestre", brl(d.valor)],
    ...(matricula
      ? ([
          ["Sua matrícula", TIPO[matricula.tipo]],
          ["Matriculado em", dataHora(matricula.criadaEm)],
        ] as [string, string][])
      : []),
  ];

  return (
    <>
      {voltar}
      <header className="-mt-2">
        <p className="text-[12px] font-semibold tracking-[0.22em] text-muted uppercase">
          {d.codigo}
        </p>
        <h1 className="mt-2 font-display text-[36px] leading-[1.05] font-extrabold tracking-[-0.03em] sm:text-[44px]">
          {d.nome}
        </h1>
        <p className="mt-3 flex items-center gap-2 text-[14px] text-muted">
          <span
            className={`h-2 w-2 rounded-full ${turma.status === "ATIVA" ? "bg-verde" : turma.status === "CANCELADA" ? "bg-muted" : "bg-primary"}`}
          />
          Turma {status.rotulo.toLowerCase()} · {turma.semestre}
        </p>
      </header>

      <div className="grid gap-x-14 gap-y-12 lg:grid-cols-[1fr_1.1fr]">
        <Secao titulo="Ficha">
          <dl>
            {ficha.map(([k, v]) => (
              <div
                key={k}
                className="flex items-baseline justify-between gap-6 border-b border-line py-3.5 first:pt-0"
              >
                <dt className="text-[13px] text-muted">{k}</dt>
                <dd className="text-right text-[15px] font-semibold">{v}</dd>
              </div>
            ))}
          </dl>
        </Secao>

        <Secao
          titulo="Lugares na turma"
          extra={`${turma.inscritos} de ${MAXIMO_ALUNOS}`}
        >
          <Lugares inscritos={turma.inscritos} voce={!!matricula} />
          <p className="mt-5 text-[13px] leading-relaxed text-muted">
            {turma.status === "ATIVA"
              ? "Turma confirmada."
              : turma.inscritos >= MINIMO_ALUNOS
                ? `A turma já tem o mínimo de ${MINIMO_ALUNOS} alunos e será confirmada no fim do período.`
                : `A turma precisa de pelo menos ${MINIMO_ALUNOS} alunos para ser confirmada no fim do período.`}
          </p>
        </Secao>
      </div>

      {matricula && aberto && (
        <div className="flex flex-wrap gap-3 border-t border-line pt-6">
          <Button variant="outline" onClick={() => setCancelar(true)}>
            Cancelar matrícula
          </Button>
          <Link
            to="/aluno/matricula"
            className="inline-flex h-11 items-center gap-2 px-2 text-[13px] font-semibold text-primary hover:underline"
          >
            Trocar disciplina
            <Icon name="arrowRight" size={15} />
          </Link>
        </div>
      )}

      {cancelar && matricula && (
        <Confirmar
          titulo="Cancelar matrícula"
          texto={
            <>
              Cancelar sua matrícula em <b>{d.nome}</b>? A vaga volta a ficar
              livre.
            </>
          }
          acao="Cancelar matrícula"
          onFechar={() => setCancelar(false)}
          onConfirmar={async () => {
            await api.cancelarMatricula(matricula.id);
            navigate("/aluno", { replace: true });
          }}
        />
      )}
    </>
  );
}

/** Um ponto por lugar: preenchido = ocupado; o anel vermelho é o seu; a linha marca o mínimo. */
function Lugares({ inscritos, voce }: { inscritos: number; voce: boolean }) {
  return (
    <>
      <ul
        className="grid grid-cols-[repeat(15,minmax(0,1fr))] gap-2 sm:grid-cols-[repeat(20,minmax(0,1fr))]"
        aria-label={`${inscritos} de ${MAXIMO_ALUNOS} lugares ocupados`}
      >
        {Array.from({ length: MAXIMO_ALUNOS }, (_, i) => {
          const ocupado = i < inscritos;
          const seu = voce && i === 0;
          return (
            <li key={i} className="relative aspect-square">
              <span
                className={`absolute inset-0 rounded-full ${
                  seu
                    ? "bg-primary ring-2 ring-primary/25"
                    : ocupado
                      ? "bg-ink"
                      : "border border-ink/20"
                }`}
              />
              {i === MINIMO_ALUNOS - 1 && (
                <span
                  aria-hidden
                  className="absolute -right-[5px] -inset-y-1 w-px bg-verde"
                />
              )}
            </li>
          );
        })}
      </ul>
      <ul className="mt-4 flex flex-wrap gap-x-5 gap-y-2 text-[12px] text-muted">
        {voce && (
          <li className="flex items-center gap-2">
            <span className="h-2.5 w-2.5 rounded-full bg-primary" />
            Você
          </li>
        )}
        <li className="flex items-center gap-2">
          <span className="h-2.5 w-2.5 rounded-full bg-ink" />
          Ocupado
        </li>
        <li className="flex items-center gap-2">
          <span className="h-2.5 w-2.5 rounded-full border border-ink/30" />
          Livre
        </li>
        <li className="flex items-center gap-2">
          <span className="h-3 w-px bg-verde" />
          Mínimo para confirmar
        </li>
      </ul>
    </>
  );
}
