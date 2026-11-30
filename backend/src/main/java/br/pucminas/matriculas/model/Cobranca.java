package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("cobrancas")
@CompoundIndex(name = "aluno_semestre", def = "{'alunoId': 1, 'semestre': 1}", unique = true)
public class Cobranca {

    @Id
    private String id;
    private String alunoId;
    private String semestre;
    private List<ItemCobranca> itens = new ArrayList<>();
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private Instant notificadaEm;
    private int notificacoes;

    public void atualizar(List<ItemCobranca> itens, Instant quando) {
        this.itens = new ArrayList<>(itens);
        this.valorTotal = itens.stream().map(ItemCobranca::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.notificadaEm = quando;
        this.notificacoes++;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<ItemCobranca> getItens() { return itens; }
    public void setItens(List<ItemCobranca> itens) { this.itens = itens; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public Instant getNotificadaEm() { return notificadaEm; }
    public void setNotificadaEm(Instant notificadaEm) { this.notificadaEm = notificadaEm; }
    public int getNotificacoes() { return notificacoes; }
    public void setNotificacoes(int notificacoes) { this.notificacoes = notificacoes; }
}
