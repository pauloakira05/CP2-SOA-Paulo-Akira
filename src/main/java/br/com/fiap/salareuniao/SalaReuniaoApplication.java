package br.com.fiap.salareuniao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SalaReuniaoApplication {

    public static void main(String[] argumentos) {
        SpringApplication.run(SalaReuniaoApplication.class, argumentos);
    }
}
