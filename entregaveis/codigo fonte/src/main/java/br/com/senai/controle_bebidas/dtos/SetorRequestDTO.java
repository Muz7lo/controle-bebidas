package br.com.senai.controle_bebidas.dtos;

public class SetorRequestDTO {

    private String nome;
    private String descricao;

    public SetorRequestDTO() {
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
}
