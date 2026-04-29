package br.com.fiap.salareuniao.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Component
public class ServicoToken {

    private static final Logger LOG = LoggerFactory.getLogger(ServicoToken.class);

    private final PropriedadesToken propriedades;

    public ServicoToken(PropriedadesToken propriedades) {
        this.propriedades = propriedades;
    }

    public TokenAssinado emitir(String usuario) {
        Instant agora = Instant.now();
        Instant expira = agora.plus(propriedades.getDuracaoMinutos(), ChronoUnit.MINUTES);
        String token = JWT.create()
                .withIssuer(propriedades.getEmissor())
                .withSubject(usuario)
                .withIssuedAt(agora)
                .withExpiresAt(expira)
                .sign(algoritmo());
        LOG.debug("token emitido para {}", usuario);
        return new TokenAssinado(token, LocalDateTime.ofInstant(expira, ZoneId.systemDefault()));
    }

    public Optional<String> usuarioDoToken(String token) {
        try {
            JWTVerifier verificador = JWT.require(algoritmo())
                    .withIssuer(propriedades.getEmissor())
                    .build();
            DecodedJWT decodificado = verificador.verify(token);
            return Optional.ofNullable(decodificado.getSubject());
        } catch (JWTVerificationException e) {
            LOG.debug("token invalido: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private Algorithm algoritmo() {
        return Algorithm.HMAC256(propriedades.getSegredo());
    }

    public record TokenAssinado(String valor, LocalDateTime expiraEm) {
    }
}
