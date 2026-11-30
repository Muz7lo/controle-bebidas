package br.com.senai.controle_bebidas.dtos;

import br.com.senai.controle_bebidas.enums.UnidadeMedida;

import java.math.BigDecimal;

public class InsumoAtualizacaoDTO {

    private String nome;
    private UnidadeMedida unidadeMedida;
    private BigDecimal estoqueMinimo;
    private Long fornecedorId;
    private Boolean ativo;

    public InsumoAtualizacaoDTO() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(UnidadeMedida unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Long fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}