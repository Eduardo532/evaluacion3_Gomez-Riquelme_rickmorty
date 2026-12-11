package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO de respuesta para el Desafío 4: Episodios por Temporada.
 */
public record SeasonEpisodeDto(
        String codigo,
        String nombre,
        @JsonProperty("fecha_emision") String fechaEmision,
        @JsonProperty("total_personajes") int totalPersonajes
) {}
