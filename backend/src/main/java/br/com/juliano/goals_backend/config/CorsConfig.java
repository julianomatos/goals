package br.com.juliano.goals_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração de CORS para permitir que o frontend Angular (localhost:4200)
 * e futuros domínios de produção consumam a API sem bloqueio do browser.
 *
 * Permite os métodos HTTP utilizados pelos endpoints definidos no CONTEXT.md.
 * Spring Security não está no escopo — esta config é suficiente por enquanto.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                        "http://localhost:4200",  // Angular dev server
                        "http://localhost:3000"   // Alternativa React/Next (caso futuramente mude)
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600); // cache do preflight por 1 hora
    }
}
