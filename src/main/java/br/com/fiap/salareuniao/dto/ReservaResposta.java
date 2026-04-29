package br.com.fiap.salareuniao.dto;

import br.com.fiap.salareuniao.model.Reserva;
import br.com.fiap.salareuniao.model.StatusReserva;

import java.time.LocalDateTime;

public class ReservaResposta {

    private Long id;
    private Long idSala;
    private String nomeSala;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private String responsavel;
    private StatusReserva situacao;

    public ReservaResposta() {
    }

    public ReservaResposta(Long id, Long idSala, String nomeSala, LocalDateTime inicio, LocalDateTime fim,
                           String responsavel, StatusReserva situacao) {
        this.id = id;
        this.idSala = idSala;
        this.nomeSala = nomeSala;
        this.inicio = inicio;
        this.fim = fim;
        this.responsavel = responsavel;
        this.situacao = situacao;
    }

    public static ReservaResposta a_partir(Reserva entidade) {
        return new ReservaResposta(
                entidade.getId(),
                entidade.getSala().getId(),
                entidade.getSala().getNome(),
                entidade.getInicio(),
                entidade.getFim(),
                entidade.getResponsavel(),
                entidade.getSituacao());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdSala() {
        return idSala;
    }

    public void setIdSala(Long idSala) {
        this.idSala = idSala;
    }

    public String getNomeSala() {
        return nomeSala;
    }

    public void setNomeSala(String nomeSala) {
        this.nomeSala = nomeSala;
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

    public StatusReserva getSituacao() {
        return situacao;
    }

    public void setSituacao(StatusReserva situacao) {
        this.situacao = situacao;
    }
}
