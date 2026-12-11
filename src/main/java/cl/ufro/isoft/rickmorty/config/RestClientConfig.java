package cl.ufro.isoft.rickmorty.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuración del cliente HTTP para consumir la Rick and Morty API.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient rickMortyRestClient(
            @Value("${rickmorty.api.base-url:https://rickandmortyapi.com/api}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
