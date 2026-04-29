package br.com.fiap.salareuniao.dto;

import jakarta.validation.constraints.NotBlank;

public class CredenciaisRequisicao {

    @NotBlank
    private String usuario;

    @NotBlank
    private String senha;

    public CredenciaisRequisicao() {
    }

    public CredenciaisRequisicao(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
