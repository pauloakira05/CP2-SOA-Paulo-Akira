package br.com.fiap.salareuniao.repository;

import br.com.fiap.salareuniao.model.Sala;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositorioSala extends JpaRepository<Sala, Long> {

    Page<Sala> findByNomeContainingIgnoreCase(String trecho, Pageable paginacao);

    Page<Sala> findByCapacidadeGreaterThanEqual(Integer capacidadeMinima, Pageable paginacao);
}
