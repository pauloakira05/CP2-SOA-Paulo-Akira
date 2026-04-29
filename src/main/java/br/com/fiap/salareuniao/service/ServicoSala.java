package br.com.fiap.salareuniao.service;

import br.com.fiap.salareuniao.dto.SalaRequisicao;
import br.com.fiap.salareuniao.dto.SalaResposta;
import br.com.fiap.salareuniao.exception.RecursoNaoEncontradoException;
import br.com.fiap.salareuniao.model.Sala;
import br.com.fiap.salareuniao.repository.RepositorioSala;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoSala {

    private static final Logger LOG = LoggerFactory.getLogger(ServicoSala.class);

    private final RepositorioSala repositorio;

    public ServicoSala(RepositorioSala repositorio) {
        this.repositorio = repositorio;
    }

    @Cacheable(value = "salasPagina", key = "#paginacao.pageNumber + '_' + #paginacao.pageSize + '_' + (#trechoNome ?: '') + '_' + (#capacidadeMinima ?: 0)")
    public Page<SalaResposta> consultar(String trechoNome, Integer capacidadeMinima, Pageable paginacao) {
        LOG.info("listando salas trecho={} capMin={} pag={}", trechoNome, capacidadeMinima, paginacao.getPageNumber());
        if (trechoNome != null && !trechoNome.isBlank()) {
            return repositorio.findByNomeContainingIgnoreCase(trechoNome.trim(), paginacao).map(SalaResposta::a_partir);
        }
        if (capacidadeMinima != null && capacidadeMinima > 0) {
            return repositorio.findByCapacidadeGreaterThanEqual(capacidadeMinima, paginacao).map(SalaResposta::a_partir);
        }
        return repositorio.findAll(paginacao).map(SalaResposta::a_partir);
    }

    @Cacheable(value = "salas", key = "#id")
    public SalaResposta obter(Long id) {
        LOG.info("buscando sala id={}", id);
        return SalaResposta.a_partir(buscarOuFalhar(id));
    }

    @Transactional
    @CacheEvict(value = {"salas", "salasPagina"}, allEntries = true)
    public SalaResposta cadastrar(SalaRequisicao requisicao) {
        LOG.info("cadastrando sala nome={}", requisicao.getNome());
        Sala nova = new Sala(requisicao.getNome(), requisicao.getCapacidade(), requisicao.getLocalizacao());
        return SalaResposta.a_partir(repositorio.save(nova));
    }

    @Transactional
    @CacheEvict(value = {"salas", "salasPagina"}, allEntries = true)
    public SalaResposta atualizar(Long id, SalaRequisicao requisicao) {
        LOG.info("atualizando sala id={}", id);
        Sala existente = buscarOuFalhar(id);
        existente.setNome(requisicao.getNome());
        existente.setCapacidade(requisicao.getCapacidade());
        existente.setLocalizacao(requisicao.getLocalizacao());
        return SalaResposta.a_partir(repositorio.save(existente));
    }

    @Transactional
    @CacheEvict(value = {"salas", "salasPagina"}, allEntries = true)
    public void remover(Long id) {
        LOG.info("removendo sala id={}", id);
        if (!repositorio.existsById(id)) {
            throw new RecursoNaoEncontradoException("sala " + id + " não existe");
        }
        repositorio.deleteById(id);
    }

    private Sala buscarOuFalhar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("sala " + id + " não existe"));
    }
}
