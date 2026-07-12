package br.com.juliano.goals_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Configuração geral da aplicação.
 *
 * Clock é exposto como Bean para que os Services possam injetá-lo,
 * permitindo testes determinísticos que controlam o "hoje" via Clock.fixed().
 */
@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
