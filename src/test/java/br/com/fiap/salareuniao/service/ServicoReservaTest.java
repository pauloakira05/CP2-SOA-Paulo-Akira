package br.com.fiap.salareuniao.service;

import br.com.fiap.salareuniao.dto.ReservaRequisicao;
import br.com.fiap.salareuniao.dto.ReservaResposta;
import br.com.fiap.salareuniao.exception.ConflitoReservaException;
import br.com.fiap.salareuniao.exception.IntervaloInvalidoException;
import br.com.fiap.salareuniao.exception.RecursoNaoEncontradoException;
import br.com.fiap.salareuniao.model.Reserva;
import br.com.fiap.salareuniao.model.Sala;
import br.com.fiap.salareuniao.model.StatusReserva;
import br.com.fiap.salareuniao.repository.RepositorioReserva;
import br.com.fiap.salareuniao.repository.RepositorioSala;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServicoReserva - regras de criacao e cancelamento")
class ServicoReservaTest {

    @Mock
    private RepositorioReserva repositorioReserva;

    @Mock
    private RepositorioSala repositorioSala;

    @InjectMocks
    private ServicoReserva servico;

    private Sala sala;
    private LocalDateTime inicio;
    private LocalDateTime fim;

    @BeforeEach
    void prepararCenario() {
        sala = new Sala("Sala Akira", 8, "Bloco B - Sala 201");
        sala.setId(10L);
        inicio = LocalDateTime.of(2030, 7, 10, 14, 0);
        fim = inicio.plusHours(1);
    }

    @Test
    @DisplayName("cria reserva quando nao ha choques")
    void criaReservaSemChoque() {
        ReservaRequisicao requisicao = new ReservaRequisicao(10L, inicio, fim, "Paulo");

        when(repositorioSala.findById(10L)).thenReturn(Optional.of(sala));
        when(repositorioReserva.buscarChoques(10L, inicio, fim)).thenReturn(List.of());
        when(repositorioReserva.save(any(Reserva.class))).thenAnswer(chamada -> {
            Reserva r = chamada.getArgument(0);
            r.setId(99L);
            return r;
        });

        ReservaResposta resposta = servico.cadastrar(requisicao);

        assertThat(resposta.getId()).isEqualTo(99L);
        assertThat(resposta.getNomeSala()).isEqualTo("Sala Akira");
        assertThat(resposta.getSituacao()).isEqualTo(StatusReserva.ATIVA);
        verify(repositorioReserva).save(any(Reserva.class));
    }

    @Test
    @DisplayName("recusa reserva quando existe choque ativo")
    void recusaReservaComChoque() {
        ReservaRequisicao requisicao = new ReservaRequisicao(10L, inicio, fim, "Paulo");
        Reserva choque = new Reserva(sala, inicio, fim, "Outro", StatusReserva.ATIVA);

        when(repositorioSala.findById(10L)).thenReturn(Optional.of(sala));
        when(repositorioReserva.buscarChoques(10L, inicio, fim)).thenReturn(List.of(choque));

        assertThatThrownBy(() -> servico.cadastrar(requisicao))
                .isInstanceOf(ConflitoReservaException.class)
                .hasMessageContaining("já existe reserva ativa");

        verify(repositorioReserva, never()).save(any());
    }

    @Test
    @DisplayName("rejeita reserva com intervalo invertido")
    void rejeitaIntervaloInvertido() {
        ReservaRequisicao requisicao = new ReservaRequisicao(10L, fim, inicio, "Paulo");

        assertThatThrownBy(() -> servico.cadastrar(requisicao))
                .isInstanceOf(IntervaloInvalidoException.class);

        verify(repositorioSala, never()).findById(any());
        verify(repositorioReserva, never()).save(any());
    }

    @Test
    @DisplayName("rejeita reserva com duracao menor que 15 minutos")
    void rejeitaDuracaoCurta() {
        ReservaRequisicao curta = new ReservaRequisicao(10L, inicio, inicio.plusMinutes(10), "Paulo");

        assertThatThrownBy(() -> servico.cadastrar(curta))
                .isInstanceOf(IntervaloInvalidoException.class)
                .hasMessageContaining("15");
    }

    @Test
    @DisplayName("falha quando sala nao existe")
    void falhaQuandoSalaInexistente() {
        ReservaRequisicao requisicao = new ReservaRequisicao(404L, inicio, fim, "Paulo");

        when(repositorioSala.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.cadastrar(requisicao))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("404");
    }

    @Test
    @DisplayName("cancelar marca a situacao como CANCELADA")
    void cancelarReservaMarcaSituacao() {
        Reserva existente = new Reserva(sala, inicio, fim, "Paulo", StatusReserva.ATIVA);
        existente.setId(50L);

        when(repositorioReserva.findById(50L)).thenReturn(Optional.of(existente));
        when(repositorioReserva.save(any(Reserva.class))).thenAnswer(c -> c.getArgument(0));

        ReservaResposta resposta = servico.cancelar(50L);

        assertThat(resposta.getSituacao()).isEqualTo(StatusReserva.CANCELADA);
    }

    @Test
    @DisplayName("permite reserva no horario de uma reserva cancelada")
    void permiteAposCancelamento() {
        ReservaRequisicao requisicao = new ReservaRequisicao(10L, inicio, fim, "Paulo");

        when(repositorioSala.findById(10L)).thenReturn(Optional.of(sala));
        when(repositorioReserva.buscarChoques(10L, inicio, fim)).thenReturn(List.of());
        when(repositorioReserva.save(any(Reserva.class))).thenAnswer(c -> c.getArgument(0));

        assertThatCode(() -> servico.cadastrar(requisicao)).doesNotThrowAnyException();
    }
}
