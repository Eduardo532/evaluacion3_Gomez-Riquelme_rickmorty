package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO de respuesta para el Desafío 1 (GET /characters/lost).
 */
public record LostCharacterDto(
        int id,
        String nombre,
        String genero,
        @JsonProperty("ubicacion_actual") String ubicacionActual,
        int episodios
) {}
