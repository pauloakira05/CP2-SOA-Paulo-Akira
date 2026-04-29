package br.com.fiap.salareuniao.controller;

import br.com.fiap.salareuniao.dto.ReservaRequisicao;
import br.com.fiap.salareuniao.dto.ReservaResposta;
import br.com.fiap.salareuniao.model.StatusReserva;
import br.com.fiap.salareuniao.service.ServicoReserva;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/reservas")
@Tag(name = "Reservas", description = "gestão das reservas de salas")
public class ControladorReserva {

    private final ServicoReserva servicoReserva;

    public ControladorReserva(ServicoReserva servicoReserva) {
        this.servicoReserva = servicoReserva;
    }

    @GetMapping
    @Operation(summary = "listar reservas com filtros e paginação")
    public Page<ReservaResposta> listar(
            @RequestParam(required = false) Long idSala,
            @RequestParam(required = false) StatusReserva situacao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate,
            Pageable paginacao) {
        return servicoReserva.consultar(idSala, situacao, de, ate, paginacao);
    }

    @PostMapping
    @Operation(summary = "criar uma reserva")
    public ResponseEntity<ReservaResposta> cadastrar(@Valid @RequestBody ReservaRequisicao requisicao,
                                                      UriComponentsBuilder construtor) {
        ReservaResposta criada = servicoReserva.cadastrar(requisicao);
        URI local = construtor.path("/reservas/{id}").buildAndExpand(criada.getId()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "cancelar uma reserva (operação lógica)")
    public ReservaResposta cancelar(@PathVariable Long id) {
        return servicoReserva.cancelar(id);
    }
}
