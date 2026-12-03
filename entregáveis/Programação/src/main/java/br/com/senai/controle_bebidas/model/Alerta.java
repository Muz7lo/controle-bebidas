package br.com.senai.controle_bebidas.model;

import br.com.senai.controle_bebidas.enums.SituacaoAlerta;

import java.math.BigDecimal;

public class Alerta {

    private Long insumoId;

    private String nome;

    private BigDecimal quantidadeAtual;

    private BigDecimal estoqueMinimo;

    private SituacaoAlerta situacao;

    public Alerta() {
    }

    public Long getInsumoId() {
        return insumoId;
    }

    public void setInsumoId(Long insumoId) {
        this.insumoId = insumoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getQuantidadeAtual() {
        return quantidadeAtual;
    }

    public void setQuantidadeAtual(BigDecimal quantidadeAtual) {
        this.quantidadeAtual = quantidadeAtual;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public SituacaoAlerta getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoAlerta situacao) {
        this.situacao = situacao;
    }
}
