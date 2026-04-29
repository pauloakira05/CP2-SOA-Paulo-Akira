package br.com.fiap.salareuniao.dto;

import java.time.LocalDateTime;

public class TokenResposta {

    private String token;
    private String tipo;
    private LocalDateTime expiraEm;

    public TokenResposta() {
    }

    public TokenResposta(String token, String tipo, LocalDateTime expiraEm) {
        this.token = token;
        this.tipo = tipo;
        this.expiraEm = expiraEm;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDateTime getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(LocalDateTime expiraEm) {
        this.expiraEm = expiraEm;
    }
}
