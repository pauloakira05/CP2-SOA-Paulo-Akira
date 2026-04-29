package br.com.fiap.salareuniao.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoOpenApi {

    private static final String NOME_ESQUEMA_SEGURANCA = "tokenBearer";

    @Bean
    public OpenAPI definicaoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Salas de Reunião")
                        .description("CP2 SOA - Paulo Akira (RM 556840) - Gestão de salas e reservas")
                        .version("1.0.0")
                        .contact(new Contact().name("Paulo Akira").email("paulo.akira@fiap.com.br")))
                .addSecurityItem(new SecurityRequirement().addList(NOME_ESQUEMA_SEGURANCA))
                .components(new Components()
                        .addSecuritySchemes(NOME_ESQUEMA_SEGURANCA, new SecurityScheme()
                                .name(NOME_ESQUEMA_SEGURANCA)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
