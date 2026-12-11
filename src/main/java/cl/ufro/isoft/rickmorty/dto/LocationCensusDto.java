package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * DTO de respuesta para el Desafío 3 (GET /locations/{id}/census).
 */
public record LocationCensusDto(
        int id,
        String nombre,
        String tipo,
        String dimension,
        @JsonProperty("total_residentes") int totalResidentes,
        @JsonProperty("estado_residentes") Map<String, Integer> estadoResidentes
) {}
