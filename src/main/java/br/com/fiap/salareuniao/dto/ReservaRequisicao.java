package br.com.fiap.salareuniao.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class ReservaRequisicao {

    @NotNull(message = "informe o id da sala")
    private Long idSala;

    @NotNull
    @Future(message = "data de início precisa estar no futuro")
    private LocalDateTime inicio;

    @NotNull
    private LocalDateTime fim;

    @NotBlank(message = "informe o responsável pela reserva")
    private String responsavel;

    public ReservaRequisicao() {
    }

    public ReservaRequisicao(Long idSala, LocalDateTime inicio, LocalDateTime fim, String responsavel) {
        this.idSala = idSala;
        this.inicio = inicio;
        this.fim = fim;
        this.responsavel = responsavel;
    }

    public Long getIdSala() {
        return idSala;
    }

    public void setIdSala(Long idSala) {
        this.idSala = idSala;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }
}
