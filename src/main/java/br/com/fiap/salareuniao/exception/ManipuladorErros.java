package br.com.fiap.salareuniao.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ManipuladorErros {

    private static final Logger LOG = LoggerFactory.getLogger(ManipuladorErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException erro) {
        LOG.warn("recurso ausente: {}", erro.getMessage());
        return montar(HttpStatus.NOT_FOUND, "recurso não encontrado", erro.getMessage());
    }

    @ExceptionHandler(ConflitoReservaException.class)
    public ResponseEntity<Map<String, Object>> tratarConflito(ConflitoReservaException erro) {
        LOG.warn("choque de horário: {}", erro.getMessage());
        return montar(HttpStatus.CONFLICT, "conflito de reserva", erro.getMessage());
    }

    @ExceptionHandler(IntervaloInvalidoException.class)
    public ResponseEntity<Map<String, Object>> tratarIntervalo(IntervaloInvalidoException erro) {
        return montar(HttpStatus.BAD_REQUEST, "intervalo inválido", erro.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(MethodArgumentNotValidException erro) {
        Map<String, String> campos = new LinkedHashMap<>();
        erro.getBindingResult().getFieldErrors()
                .forEach(fe -> campos.put(fe.getField(), fe.getDefaultMessage()));
        Map<String, Object> corpo = baseCorpo(HttpStatus.BAD_REQUEST, "validação falhou", "verifique os campos");
        corpo.put("campos", campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarCorpoInvalido(HttpMessageNotReadableException erro) {
        String detalhe = erro.getMostSpecificCause() != null
                ? erro.getMostSpecificCause().getMessage()
                : "corpo da requisição inválido";
        return montar(HttpStatus.BAD_REQUEST, "corpo inválido", detalhe);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarIntegridade(DataIntegrityViolationException erro) {
        LOG.warn("violação de integridade: {}", erro.getMostSpecificCause().getMessage());
        return montar(HttpStatus.CONFLICT, "violação de integridade",
                "operação impedida por relacionamentos existentes (ex.: sala com reservas)");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> tratarCredenciais(BadCredentialsException erro) {
        return montar(HttpStatus.UNAUTHORIZED, "credenciais inválidas", "usuário ou senha incorretos");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> tratarAutenticacao(AuthenticationException erro) {
        return montar(HttpStatus.UNAUTHORIZED, "não autenticado", erro.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarGenerico(Exception erro) {
        LOG.error("erro inesperado", erro);
        return montar(HttpStatus.INTERNAL_SERVER_ERROR, "erro interno", "tente novamente mais tarde");
    }

    private ResponseEntity<Map<String, Object>> montar(HttpStatus status, String titulo, String detalhe) {
        return ResponseEntity.status(status).body(baseCorpo(status, titulo, detalhe));
    }

    private Map<String, Object> baseCorpo(HttpStatus status, String titulo, String detalhe) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("instante", LocalDateTime.now());
        corpo.put("status", status.value());
        corpo.put("titulo", titulo);
        corpo.put("detalhe", detalhe);
        return corpo;
    }
}
