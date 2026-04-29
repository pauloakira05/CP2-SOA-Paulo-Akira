package br.com.fiap.salareuniao.controller;

import br.com.fiap.salareuniao.dto.CredenciaisRequisicao;
import br.com.fiap.salareuniao.dto.TokenResposta;
import br.com.fiap.salareuniao.security.ServicoToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/autenticacao")
@Tag(name = "Autenticação", description = "login e emissão de token JWT")
public class ControladorAutenticacao {

    private final AuthenticationManager gerente;
    private final ServicoToken servicoToken;

    public ControladorAutenticacao(AuthenticationManager gerente, ServicoToken servicoToken) {
        this.gerente = gerente;
        this.servicoToken = servicoToken;
    }

    @PostMapping("/entrar")
    @Operation(summary = "validar credenciais e gerar token JWT")
    public TokenResposta entrar(@Valid @RequestBody CredenciaisRequisicao credenciais) {
        gerente.authenticate(new UsernamePasswordAuthenticationToken(
                credenciais.getUsuario(), credenciais.getSenha()));
        ServicoToken.TokenAssinado assinado = servicoToken.emitir(credenciais.getUsuario());
        return new TokenResposta(assinado.valor(), "Bearer", assinado.expiraEm());
    }
}
