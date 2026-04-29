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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ServicoReserva {

    private static final Logger LOG = LoggerFactory.getLogger(ServicoReserva.class);

    private final RepositorioReserva repositorioReserva;
    private final RepositorioSala repositorioSala;

    public ServicoReserva(RepositorioReserva repositorioReserva, RepositorioSala repositorioSala) {
        this.repositorioReserva = repositorioReserva;
        this.repositorioSala = repositorioSala;
    }

    @Transactional(readOnly = true)
    public Page<ReservaResposta> consultar(Long idSala, StatusReserva situacao,
                                            LocalDateTime de, LocalDateTime ate, Pageable paginacao) {
        LOG.info("listando reservas idSala={} situacao={} de={} ate={}", idSala, situacao, de, ate);

        if (idSala != null) {
            return repositorioReserva.findBySalaId(idSala, paginacao).map(ReservaResposta::a_partir);
        }
        if (situacao != null) {
            return repositorioReserva.findBySituacao(situacao, paginacao).map(ReservaResposta::a_partir);
        }
        if (de != null && ate != null) {
            return repositorioReserva.findByInicioBetween(de, ate, paginacao).map(ReservaResposta::a_partir);
        }
        return repositorioReserva.findAll(paginacao).map(ReservaResposta::a_partir);
    }

    @Transactional
    public ReservaResposta cadastrar(ReservaRequisicao requisicao) {
        LOG.info("cadastrando reserva idSala={} responsavel={}", requisicao.getIdSala(), requisicao.getResponsavel());

        validarIntervalo(requisicao.getInicio(), requisicao.getFim());

        Sala sala = repositorioSala.findById(requisicao.getIdSala())
                .orElseThrow(() -> new RecursoNaoEncontradoException("sala " + requisicao.getIdSala() + " não existe"));

        boolean haChoque = !repositorioReserva.buscarChoques(
                requisicao.getIdSala(), requisicao.getInicio(), requisicao.getFim()).isEmpty();
        if (haChoque) {
            LOG.warn("conflito detectado idSala={} inicio={} fim={}",
                    requisicao.getIdSala(), requisicao.getInicio(), requisicao.getFim());
            throw new ConflitoReservaException("já existe reserva ativa no intervalo informado");
        }

        Reserva nova = new Reserva(sala, requisicao.getInicio(), requisicao.getFim(),
                requisicao.getResponsavel(), StatusReserva.ATIVA);
        return ReservaResposta.a_partir(repositorioReserva.save(nova));
    }

    @Transactional
    public ReservaResposta cancelar(Long id) {
        LOG.info("cancelando reserva id={}", id);
        Reserva reserva = repositorioReserva.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("reserva " + id + " não existe"));
        reserva.setSituacao(StatusReserva.CANCELADA);
        return ReservaResposta.a_partir(repositorioReserva.save(reserva));
    }

    private void validarIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IntervaloInvalidoException("início e fim são obrigatórios");
        }
        if (!fim.isAfter(inicio)) {
            throw new IntervaloInvalidoException("o fim precisa ser posterior ao início");
        }
        if (inicio.plusMinutes(15).isAfter(fim)) {
            throw new IntervaloInvalidoException("a reserva precisa ter no mínimo 15 minutos");
        }
    }
}
