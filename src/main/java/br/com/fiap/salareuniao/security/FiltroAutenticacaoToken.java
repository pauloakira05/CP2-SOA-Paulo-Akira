package br.com.fiap.salareuniao.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class FiltroAutenticacaoToken extends OncePerRequestFilter {

    private static final String CABECALHO = "Authorization";
    private static final String PREFIXO = "Bearer ";

    private final ServicoToken servicoToken;
    private final UserDetailsService usuarios;

    public FiltroAutenticacaoToken(ServicoToken servicoToken, UserDetailsService usuarios) {
        this.servicoToken = servicoToken;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        Optional<String> tokenOpt = extrairToken(requisicao);
        if (tokenOpt.isEmpty()) {
            cadeia.doFilter(requisicao, resposta);
            return;
        }

        servicoToken.usuarioDoToken(tokenOpt.get()).ifPresent(usuario -> autenticar(usuario, requisicao));
        cadeia.doFilter(requisicao, resposta);
    }

    private Optional<String> extrairToken(HttpServletRequest requisicao) {
        String cabecalho = requisicao.getHeader(CABECALHO);
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) {
            return Optional.empty();
        }
        return Optional.of(cabecalho.substring(PREFIXO.length()));
    }

    private void autenticar(String usuario, HttpServletRequest requisicao) {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            return;
        }
        UserDetails detalhes = usuarios.loadUserByUsername(usuario);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(detalhes, null, detalhes.getAuthorities());
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(requisicao));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
