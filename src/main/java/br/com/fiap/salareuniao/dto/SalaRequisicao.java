package br.com.fiap.salareuniao.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SalaRequisicao {

    @NotBlank(message = "informe o nome da sala")
    @Size(min = 2, max = 120)
    private String nome;

    @NotNull
    @Min(value = 1, message = "capacidade mínima é 1 pessoa")
    private Integer capacidade;

    @NotBlank(message = "informe a localização")
    @Size(max = 200)
    private String localizacao;

    public SalaRequisicao() {
    }

    public SalaRequisicao(String nome, Integer capacidade, String localizacao) {
        this.nome = nome;
        this.capacidade = capacidade;
        this.localizacao = localizacao;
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
