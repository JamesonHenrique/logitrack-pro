package br.com.logitrack.shared;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI logitrackOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack Pro API")
                        .version("0.1.0")
                        .description("API REST para gestão de viagens e análise de frota — Protótipo técnico LogAp."));
    }
}
