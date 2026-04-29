package br.com.fiap.salareuniao.service;

import br.com.fiap.salareuniao.dto.SalaRequisicao;
import br.com.fiap.salareuniao.dto.SalaResposta;
import br.com.fiap.salareuniao.exception.RecursoNaoEncontradoException;
import br.com.fiap.salareuniao.model.Sala;
import br.com.fiap.salareuniao.repository.RepositorioSala;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServicoSala - operacoes de CRUD")
class ServicoSalaTest {

    @Mock
    private RepositorioSala repositorio;

    @InjectMocks
    private ServicoSala servico;

    @Test
    @DisplayName("cadastra uma sala persistindo todos os campos")
    void cadastraNova() {
        SalaRequisicao requisicao = new SalaRequisicao("Sala Olimpia", 12, "Andar 3");

        when(repositorio.save(any(Sala.class))).thenAnswer(chamada -> {
            Sala s = chamada.getArgument(0);
            s.setId(7L);
            return s;
        });

        SalaResposta resposta = servico.cadastrar(requisicao);

        assertThat(resposta.getId()).isEqualTo(7L);
        assertThat(resposta.getNome()).isEqualTo("Sala Olimpia");
        assertThat(resposta.getCapacidade()).isEqualTo(12);
        assertThat(resposta.getLocalizacao()).isEqualTo("Andar 3");
    }

    @Test
    @DisplayName("atualizar lanca quando o id nao existe")
    void atualizarLancaSeAusente() {
        SalaRequisicao requisicao = new SalaRequisicao("X", 5, "Y");
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.atualizar(99L, requisicao))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("remover lanca quando o id nao existe")
    void removerLancaSeAusente() {
        when(repositorio.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> servico.remover(404L))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        verify(repositorio, never()).deleteById(any());
    }
}
