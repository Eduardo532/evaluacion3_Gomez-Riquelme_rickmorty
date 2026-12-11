package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.SpeciesCharactersPage;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceDto;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceDto.FrequentCharacterDto;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio del Desafío 2: cálculo de dominancia por especie.
 */
@Service
public class Desafio2Service {

    private final RickMortyApiClient apiClient;
    private final Map<String, SpeciesDominanceDto> cache = new ConcurrentHashMap<>();

    public Desafio2Service(RickMortyApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Obtiene el total de personajes de la especie indicada y el personaje con más episodios
     * (desempatando por menor ID).
     */
    public SpeciesDominanceDto getSpeciesDominance(String species) {
        String normalizedKey = species.trim().toLowerCase(Locale.ROOT);
        SpeciesDominanceDto cached = cache.get(normalizedKey);
        if (cached != null) {
            return cached;
        }

        SpeciesCharactersPage pageResult = apiClient.getCharactersBySpecies(species)
                .orElseThrow(() -> new ResourceNotFoundException("Especie '" + species + "' no encontrada"));

        // El filtro ?species= de la API es parcial (ej. "Human" incluye "Humanoid"),
        // por eso filtramos coincidencia exacta ignorando mayúsculas/minúsculas.
        List<ApiCharacter> exactMatches = pageResult.characters().stream()
                .filter(character -> character.species() != null
                        && character.species().equalsIgnoreCase(species.trim()))
                .toList();

        if (exactMatches.isEmpty()) {
            throw new ResourceNotFoundException("Especie '" + species + "' no encontrada");
        }

        ApiCharacter mostFrequent = pickMostFrequent(exactMatches);
        int episodeCount = countEpisodes(mostFrequent);
        String canonicalSpecies = exactMatches.get(0).species();

        SpeciesDominanceDto dto = new SpeciesDominanceDto(
                canonicalSpecies,
                exactMatches.size(),
                new FrequentCharacterDto(mostFrequent.id(), mostFrequent.name(), episodeCount)
        );
        cache.put(normalizedKey, dto);
        return dto;
    }

    private ApiCharacter pickMostFrequent(List<ApiCharacter> characters) {
        ApiCharacter best = characters.get(0);
        int bestEpisodes = countEpisodes(best);

        for (int i = 1; i < characters.size(); i++) {
            ApiCharacter candidate = characters.get(i);
            int candidateEpisodes = countEpisodes(candidate);
            if (candidateEpisodes > bestEpisodes
                    || (candidateEpisodes == bestEpisodes && candidate.id() < best.id())) {
                best = candidate;
                bestEpisodes = candidateEpisodes;
            }
        }
        return best;
    }

    private int countEpisodes(ApiCharacter character) {
        return character.episode() != null ? character.episode().size() : 0;
    }
}
