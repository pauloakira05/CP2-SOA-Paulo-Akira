package br.com.fiap.salareuniao.repository;

import br.com.fiap.salareuniao.model.Reserva;
import br.com.fiap.salareuniao.model.StatusReserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RepositorioReserva extends JpaRepository<Reserva, Long> {

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.sala.id = :idSala
              AND r.situacao = br.com.fiap.salareuniao.model.StatusReserva.ATIVA
              AND r.inicio < :fim
              AND r.fim > :inicio
            """)
    List<Reserva> buscarChoques(
            @Param("idSala") Long idSala,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    Page<Reserva> findBySalaId(Long idSala, Pageable paginacao);

    Page<Reserva> findBySituacao(StatusReserva situacao, Pageable paginacao);

    Page<Reserva> findByInicioBetween(LocalDateTime de, LocalDateTime ate, Pageable paginacao);
}
