package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.LostCharacterDto;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

/**
 * Lógica de negocio del Desafío 1: Personajes Perdidos (IDs 1 al 100, status unknown y species Alien).
 */
@Service
public class Desafio1Service {

    private static final int MIN_CHARACTER_ID = 1;
    private static final int MAX_CHARACTER_ID = 100;
    private static final String LOST_STATUS = "unknown";
    private static final String LOST_SPECIES = "Alien";

    private final RickMortyApiClient rickMortyApiClient;

    public Desafio1Service(RickMortyApiClient rickMortyApiClient) {
        this.rickMortyApiClient = rickMortyApiClient;
    }

    public List<LostCharacterDto> getLostCharacters() {
        List<Integer> ids = IntStream.rangeClosed(MIN_CHARACTER_ID, MAX_CHARACTER_ID)
                .boxed()
                .toList();

        List<ApiCharacter> characters = rickMortyApiClient.getCharactersByIds(ids);

        return characters.stream()
                .filter(this::isInSearchRange)
                .filter(this::isLostCharacter)
                .sorted(Comparator.comparingInt(ApiCharacter::id))
                .map(this::toDto)
                .toList();
    }

    private boolean isInSearchRange(ApiCharacter character) {
        return character != null
                && character.id() >= MIN_CHARACTER_ID
                && character.id() <= MAX_CHARACTER_ID;
    }

    private boolean isLostCharacter(ApiCharacter character) {
        return LOST_STATUS.equalsIgnoreCase(character.status())
                && LOST_SPECIES.equalsIgnoreCase(character.species());
    }

    private LostCharacterDto toDto(ApiCharacter character) {
        String currentLocation = character.location() != null ? character.location().name() : "unknown";
        int episodeCount = character.episode() != null ? character.episode().size() : 0;

        return new LostCharacterDto(
                character.id(),
                character.name(),
                character.gender(),
                currentLocation,
                episodeCount
        );
    }
}
