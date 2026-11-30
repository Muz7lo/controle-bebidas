package br.com.senai.controle_bebidas.dtos;

public class SetorAtualizacaoDTO {

    private String nome;
    private String descricao;
    private Boolean ativo;

    public SetorAtualizacaoDTO() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}