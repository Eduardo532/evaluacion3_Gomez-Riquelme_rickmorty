package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiEpisode;
import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeDto;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio del Desafío 4: consulta de episodios por temporada (1 a 5).
 */
@Service
public class Desafio4Service {

    private static final int MIN_SEASON = 1;
    private static final int MAX_SEASON = 5;

    private final RickMortyApiClient apiClient;
    private final Map<Integer, List<SeasonEpisodeDto>> cache = new ConcurrentHashMap<>();

    public Desafio4Service(RickMortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Retorna todos los episodios de una temporada válida (1 a 5), o lanza ResourceNotFoundException (404).
     */
    public List<SeasonEpisodeDto> getEpisodesBySeason(String rawSeason) {
        int seasonNumber = parseAndValidateSeason(rawSeason);

        List<SeasonEpisodeDto> cached = cache.get(seasonNumber);
        if (cached != null) {
            return cached;
        }

        List<ApiEpisode> apiEpisodes = apiClient.getEpisodesBySeason(seasonNumber);
        if (apiEpisodes.isEmpty()) {
            throw buildSeasonNotFound(rawSeason);
        }

        List<SeasonEpisodeDto> result = apiEpisodes.stream()
                .map(this::toDto)
                .toList();
        cache.put(seasonNumber, result);
        return result;
    }

    private int parseAndValidateSeason(String rawSeason) {
        try {
            int parsed = Integer.parseInt(rawSeason.trim());
            if (parsed < MIN_SEASON || parsed > MAX_SEASON) {
                throw buildSeasonNotFound(rawSeason);
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw buildSeasonNotFound(rawSeason);
        }
    }

    private ResourceNotFoundException buildSeasonNotFound(String rawSeason) {
        return new ResourceNotFoundException(
                "Temporada '" + rawSeason + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"
        );
    }

    private SeasonEpisodeDto toDto(ApiEpisode episode) {
        int characterCount = episode.characters() != null ? episode.characters().size() : 0;
        return new SeasonEpisodeDto(
                episode.episode(),
                episode.name(),
                episode.airDate(),
                characterCount
        );
    }
}
