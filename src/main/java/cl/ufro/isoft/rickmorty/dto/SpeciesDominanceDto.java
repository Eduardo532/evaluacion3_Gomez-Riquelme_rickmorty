package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO de respuesta para el Desafío 2: Dominancia de Especie.
 */
public record SpeciesDominanceDto(
        String especie,
        @JsonProperty("total_personajes") int totalPersonajes,
        @JsonProperty("personaje_mas_frecuente") FrequentCharacterDto personajeMasFrecuente
) {

    /**
     * Subdocumento con los datos del personaje que aparece en más episodios.
     */
    public record FrequentCharacterDto(
            int id,
            String nombre,
            int episodios
    ) {}
}
