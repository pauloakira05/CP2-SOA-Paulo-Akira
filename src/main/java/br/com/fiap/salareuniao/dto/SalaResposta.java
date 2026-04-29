package br.com.fiap.salareuniao.dto;

import br.com.fiap.salareuniao.model.Sala;

import java.io.Serializable;

public class SalaResposta implements Serializable {

    private Long id;
    private String nome;
    private Integer capacidade;
    private String localizacao;

    public SalaResposta() {
    }

    public SalaResposta(Long id, String nome, Integer capacidade, String localizacao) {
        this.id = id;
        this.nome = nome;
        this.capacidade = capacidade;
        this.localizacao = localizacao;
    }

    public static SalaResposta a_partir(Sala entidade) {
        return new SalaResposta(entidade.getId(), entidade.getNome(), entidade.getCapacidade(), entidade.getLocalizacao());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }
}
