import { useEffect, useState } from "react";
import { api, brl, dataHora, type Cobranca, type Oferta } from "../../api";
import { Loading, Notice } from "../../components/ui";
import { Secao } from "../../components/Visao";

const TONS = ["#1c2320", "#4b514e", "#7c817e", "#a9ada9", "#cfd1cc", "#e3e4df"];

interface Item {
  chave: string;
  nome: string;
  creditos: number;
  valor: number;
}

export function Financeiro() {
  const [dados, setDados] = useState<{
    oferta: Oferta;
    cobrancas: Cobranca[];
  } | null>(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    Promise.all([api.oferta(), api.minhasCobrancas()])
      .then(([oferta, cobrancas]) => setDados({ oferta, cobrancas }))
      .catch((e: Error) => setErro(e.message));
  }, []);

  if (!dados) return erro ? <Notice tone="danger">{erro}</Notice> : <Loading />;

  const { oferta, cobrancas } = dados;
  const semestre = oferta.periodo?.semestre ?? cobrancas[0]?.semestre ?? "";
  const cobranca = cobrancas.find((c) => c.semestre === semestre);
  const itens: Item[] = cobranca
    ? cobranca.itens.map((i) => ({
        chave: i.disciplinaCodigo,
        nome: i.disciplinaNome,
        creditos: i.creditos,
        valor: Number(i.valor),
      }))
    : oferta.matriculas
        .filter((m) => m.status === "ATIVA")
        .map((m) => ({
          chave: m.id,
          nome: m.turma.disciplina.nome,
          creditos: m.turma.disciplina.creditos,
          valor: Number(m.turma.disciplina.valor),
        }));
  const total = cobranca
    ? Number(cobranca.valorTotal)
    : itens.reduce((s, i) => s + i.valor, 0);
  const creditos = itens.reduce((s, i) => s + i.creditos, 0);
  const anteriores = cobrancas
    .filter((c) => c.semestre !== semestre)
    .sort((a, b) => b.semestre.localeCompare(a.semestre));

  return (
    <>
      <section className="pb-4">
        <p className="text-[12px] font-bold tracking-[0.22em] uppercase">
          Financeiro · {semestre || "sem período"}
        </p>
        <p className="mt-6 font-display text-[56px] leading-[0.9] font-extrabold tracking-[-0.05em] tabular-nums sm:text-[88px]">
          {brl(total)}
        </p>
        <p className="mt-5 text-[15px] text-muted">
          {itens.length === 0
            ? "Nenhuma disciplina matriculada neste semestre."
            : `${itens.length} disciplina${itens.length > 1 ? "s" : ""} · ${creditos} créditos`}
        </p>
        <p className="mt-2 flex items-center gap-2 text-[13px] text-muted">
          <span
            className={`h-2 w-2 rounded-full ${cobranca ? "bg-verde" : "bg-primary"}`}
          />
          {cobranca
            ? `Enviado ao sistema de cobranças em ${dataHora(cobranca.notificadaEm)}`
            : "O valor é enviado ao sistema de cobranças quando você se matricula."}
        </p>
      </section>

      {itens.length > 0 && (
        <Secao titulo="Composição">
          <div
            className="flex h-4 gap-[2px]"
            role="img"
            aria-label="Divisão do valor por disciplina"
          >
            {itens.map((i, n) => (
              <span
                key={i.chave}
                style={{ flexGrow: i.valor, background: TONS[n % TONS.length] }}
              />
            ))}
          </div>
          <ul className="mt-6">
            {itens.map((i, n) => (
              <li
                key={i.chave}
                className="grid grid-cols-[12px_1fr_auto] items-center gap-x-4 border-b border-line py-3.5 sm:grid-cols-[12px_1fr_120px_auto]"
              >
                <span
                  className="h-3 w-3"
                  style={{ background: TONS[n % TONS.length] }}
                />
                <span className="truncate text-[15px] font-semibold">
                  {i.nome}
                </span>
                <span className="text-[13px] text-muted max-sm:hidden">
                  {i.creditos} créditos
                </span>
                <span className="text-[15px] tabular-nums">{brl(i.valor)}</span>
              </li>
            ))}
            <li className="grid grid-cols-[12px_1fr_auto] items-center gap-x-4 pt-4 sm:grid-cols-[12px_1fr_120px_auto]">
              <span />
              <span className="text-[13px] font-bold tracking-[0.18em] uppercase">
                Total
              </span>
              <span className="max-sm:hidden" />
              <span className="text-[17px] font-extrabold tabular-nums">
                {brl(total)}
              </span>
            </li>
          </ul>
        </Secao>
      )}

      {anteriores.length > 0 && (
        <Secao titulo="Semestres anteriores">
          <ul>
            {anteriores.map((c) => (
              <li
                key={c.id}
                className="flex items-center justify-between border-b border-line py-3.5 text-[15px]"
              >
                <span className="font-semibold">{c.semestre}</span>
                <span className="tabular-nums">{brl(c.valorTotal)}</span>
              </li>
            ))}
          </ul>
        </Secao>
      )}
    </>
  );
}
