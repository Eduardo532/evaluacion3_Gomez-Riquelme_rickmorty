package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiLocation;
import cl.ufro.isoft.rickmorty.dto.LocationCensusDto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio del Desafío 3: Censo de Ubicación.
 */
@Service
public class Desafio3Service {

    private static final String STATUS_ALIVE = "Alive";
    private static final String STATUS_DEAD = "Dead";
    private static final String STATUS_UNKNOWN = "unknown";

    private final RickMortyApiClient rickMortyApiClient;

    public Desafio3Service(RickMortyApiClient rickMortyApiClient) {
        this.rickMortyApiClient = rickMortyApiClient;
    }

    public LocationCensusDto getLocationCensus(String rawId) {
        int locationId = parseLocationId(rawId);

        ApiLocation location = rickMortyApiClient.getLocationById(locationId)
                .orElseThrow(() -> locationNotFound(rawId));

        List<String> residentUrls = location.residents() != null ? location.residents() : List.of();
        List<Integer> residentIds = extractResidentIds(residentUrls);

        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        statusCounts.put(STATUS_ALIVE, 0);
        statusCounts.put(STATUS_DEAD, 0);
        statusCounts.put(STATUS_UNKNOWN, 0);

        if (!residentIds.isEmpty()) {
            List<ApiCharacter> residents = rickMortyApiClient.getCharactersByIds(residentIds);
            for (ApiCharacter resident : residents) {
                String normalizedStatus = normalizeStatus(resident != null ? resident.status() : null);
                statusCounts.merge(normalizedStatus, 1, Integer::sum);
            }
        }

        return new LocationCensusDto(
                location.id(),
                location.name(),
                location.type(),
                location.dimension(),
                residentUrls.size(),
                statusCounts
        );
    }

    private int parseLocationId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            throw locationNotFound(rawId);
        }
        try {
            int parsed = Integer.parseInt(rawId.trim());
            if (parsed <= 0) {
                throw locationNotFound(rawId);
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw locationNotFound(rawId);
        }
    }

    private List<Integer> extractResidentIds(List<String> residentUrls) {
        List<Integer> ids = new ArrayList<>(residentUrls.size());
        for (String url : residentUrls) {
            if (url == null || url.isBlank()) {
                continue;
            }
            int lastSlash = url.lastIndexOf('/');
            if (lastSlash < 0 || lastSlash == url.length() - 1) {
                continue;
            }
            try {
                ids.add(Integer.parseInt(url.substring(lastSlash + 1).trim()));
            } catch (NumberFormatException ignored) {
                // Omite URLs de residentes sin ID numérico válido.
            }
        }
        return ids;
    }

    private String normalizeStatus(String status) {
        if (STATUS_ALIVE.equalsIgnoreCase(status)) {
            return STATUS_ALIVE;
        }
        if (STATUS_DEAD.equalsIgnoreCase(status)) {
            return STATUS_DEAD;
        }
        return STATUS_UNKNOWN;
    }

    private ResourceNotFoundException locationNotFound(String rawId) {
        return new ResourceNotFoundException("Ubicación '" + rawId + "' no encontrada");
    }
}
