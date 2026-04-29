package br.com.fiap.salareuniao.controller;

import br.com.fiap.salareuniao.dto.SalaRequisicao;
import br.com.fiap.salareuniao.dto.SalaResposta;
import br.com.fiap.salareuniao.service.ServicoSala;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/salas")
@Tag(name = "Salas", description = "operações de gestão de salas de reunião")
public class ControladorSala {

    private final ServicoSala servicoSala;

    public ControladorSala(ServicoSala servicoSala) {
        this.servicoSala = servicoSala;
    }

    @GetMapping
    @Operation(summary = "listar salas com filtros e paginação")
    public Page<SalaResposta> listar(
            @Parameter(description = "trecho do nome para filtrar") @RequestParam(required = false) String nome,
            @Parameter(description = "capacidade mínima") @RequestParam(required = false) Integer capacidadeMinima,
            Pageable paginacao) {
        return servicoSala.consultar(nome, capacidadeMinima, paginacao);
    }

    @GetMapping("/{id}")
    @Operation(summary = "obter sala por identificador")
    public SalaResposta obter(@PathVariable Long id) {
        return servicoSala.obter(id);
    }

    @PostMapping
    @Operation(summary = "cadastrar nova sala")
    public ResponseEntity<SalaResposta> cadastrar(@Valid @RequestBody SalaRequisicao requisicao,
                                                   UriComponentsBuilder construtor) {
        SalaResposta criada = servicoSala.cadastrar(requisicao);
        URI local = construtor.path("/salas/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "atualizar sala existente")
    public SalaResposta atualizar(@PathVariable Long id, @Valid @RequestBody SalaRequisicao requisicao) {
        return servicoSala.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "remover sala")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        servicoSala.remover(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
