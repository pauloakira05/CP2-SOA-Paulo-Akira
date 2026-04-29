package br.com.fiap.salareuniao.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class ConfiguracaoUsuarios {

    @Bean
    public PasswordEncoder codificadorSenha() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(PasswordEncoder codificador) {
        var operador = User.builder()
                .username("akira")
                .password(codificador.encode("fiap123"))
                .roles("OPERADOR")
                .build();
        var administrador = User.builder()
                .username("admin")
                .password(codificador.encode("admin"))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(operador, administrador);
    }
}
