package br.com.senai.controle_bebidas.dtos;

public class LoginRequestDTO {

    private String login;
    private String senha;

    public LoginRequestDTO() {
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
