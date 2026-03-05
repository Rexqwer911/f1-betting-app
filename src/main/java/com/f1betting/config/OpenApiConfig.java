package com.f1betting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI f1BettingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("F1 Betting API")
                        .description("Formula 1 Betting Service — REST API for placing bets on F1 race outcomes")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("F1 Betting Team")
                                .email("support@f1betting.com")))
                .tags(List.of(
                        new Tag().name("Users").description("User registration and balance management"),
                        new Tag().name("Events").description("F1 sessions and driver listings with odds"),
                        new Tag().name("Bets").description("Bet placement"),
                        new Tag().name("Outcomes").description("Race outcome registration and bet settlement")
                ));
    }
}

