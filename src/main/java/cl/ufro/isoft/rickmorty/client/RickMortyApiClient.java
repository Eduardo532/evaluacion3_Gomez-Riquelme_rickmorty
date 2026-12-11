package cl.ufro.isoft.rickmorty.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP compartido para consultar los endpoints oficiales de la Rick and Morty API.
 * Centraliza paginación, consultas por lote y reintento breve ante HTTP 429.
 */
@Component
public class RickMortyApiClient {

    private static final int MAX_IDS_PER_BATCH = 100;
    private static final int MAX_RATE_LIMIT_RETRIES = 4;
    private static final long RATE_LIMIT_BACKOFF_MS = 2000L;
    private static final long PAGE_DELAY_MS = 120L;

    private final RestClient restClient;

    public RickMortyApiClient(RestClient rickMortyRestClient) {
        this.restClient = rickMortyRestClient;
    }

    /**
     * Obtiene múltiples personajes por su lista de IDs usando lotes por coma (/character/1,2,...).
     */
    public List<ApiCharacter> getCharactersByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        List<ApiCharacter> result = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += MAX_IDS_PER_BATCH) {
            List<Integer> batch = ids.subList(start, Math.min(start + MAX_IDS_PER_BATCH, ids.size()));
            fetchCharacterBatch(batch, result);
        }
        return result;
    }

    private void fetchCharacterBatch(List<Integer> batch, List<ApiCharacter> target) {
        try {
            if (batch.size() == 1) {
                ApiCharacter single = executeWithRetry(() -> restClient.get()
                        .uri("/character/{id}", batch.get(0))
                        .retrieve()
                        .body(ApiCharacter.class));
                if (single != null) {
                    target.add(single);
                }
                return;
            }

            String joinedIds = batch.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            ApiCharacter[] array = executeWithRetry(() -> restClient.get()
                    .uri("/character/" + joinedIds)
                    .retrieve()
                    .body(ApiCharacter[].class));
            if (array != null) {
                target.addAll(Arrays.asList(array));
            }
        } catch (HttpClientErrorException.NotFound ignored) {
            // Si algún ID o lote no existe, se omite sin abortar el resto.
        }
    }

    /**
     * Obtiene todos los personajes de una especie paginando /character/?species={species}.
     * Retorna Optional.empty() si la especie no existe en la API (404).
     */
    public Optional<SpeciesCharactersPage> getCharactersBySpecies(String species) {
        return fetchAllPages(
                page -> executeWithRetry(() -> restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/character/")
                                .queryParam("species", species)
                                .queryParam("page", page)
                                .build())
                        .retrieve()
                        .body(new ParameterizedTypeReference<PagedResponse<ApiCharacter>>() {}))
        ).map(paged -> new SpeciesCharactersPage(paged.totalCount(), paged.items()));
    }

    /**
     * Obtiene una ubicación por su ID (/location/{id}), o Optional.empty() si no existe (404).
     */
    public Optional<ApiLocation> getLocationById(int id) {
        try {
            ApiLocation location = executeWithRetry(() -> restClient.get()
                    .uri("/location/{id}", id)
                    .retrieve()
                    .body(ApiLocation.class));
            return Optional.ofNullable(location);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    /**
     * Obtiene todos los episodios de una temporada usando el filtro ?episode=S0{season}.
     * Retorna lista vacía si no existen episodios para esa temporada (404).
     */
    public List<ApiEpisode> getEpisodesBySeason(int season) {
        String seasonPrefix = String.format("S%02d", season);
        return fetchAllPages(
                page -> executeWithRetry(() -> restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/episode/")
                                .queryParam("episode", seasonPrefix)
                                .queryParam("page", page)
                                .build())
                        .retrieve()
                        .body(new ParameterizedTypeReference<PagedResponse<ApiEpisode>>() {}))
        ).map(CollectedPages::items).orElse(Collections.emptyList());
    }

    private <T> Optional<CollectedPages<T>> fetchAllPages(IntFunction<PagedResponse<T>> pageFetcher) {
        PagedResponse<T> firstPage;
        try {
            firstPage = pageFetcher.apply(1);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }

        if (firstPage == null || firstPage.info() == null) {
            return Optional.empty();
        }

        List<T> allItems = new ArrayList<>(
                firstPage.results() != null ? firstPage.results() : Collections.emptyList()
        );

        int totalPages = firstPage.info().pages();
        for (int page = 2; page <= totalPages; page++) {
            if (totalPages > 3) {
                sleepMillis(PAGE_DELAY_MS);
            }
            PagedResponse<T> nextPage = pageFetcher.apply(page);
            if (nextPage != null && nextPage.results() != null) {
                allItems.addAll(nextPage.results());
            }
        }

        return Optional.of(new CollectedPages<>(firstPage.info().count(), allItems));
    }

    private <T> T executeWithRetry(Supplier<T> call) {
        for (int attempt = 0; ; attempt++) {
            try {
                return call.get();
            } catch (HttpClientErrorException.TooManyRequests ex) {
                if (attempt >= MAX_RATE_LIMIT_RETRIES) {
                    throw ex;
                }
                sleepMillis(RATE_LIMIT_BACKOFF_MS * (attempt + 1));
            }
        }
    }

    private void sleepMillis(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private record CollectedPages<T>(int totalCount, List<T> items) {}

    public record PagedResponse<T>(ApiInfo info, List<T> results) {}

    public record ApiInfo(int count, int pages, String next, String prev) {}

    public record ApiCharacter(
            int id,
            String name,
            String status,
            String species,
            String type,
            String gender,
            ApiNamedResource origin,
            ApiNamedResource location,
            List<String> episode
    ) {}

    public record ApiNamedResource(String name, String url) {}

    public record ApiLocation(
            int id,
            String name,
            String type,
            String dimension,
            List<String> residents
    ) {}

    public record ApiEpisode(
            int id,
            String name,
            @JsonProperty("air_date") String airDate,
            String episode,
            List<String> characters
    ) {}

    public record SpeciesCharactersPage(int totalCount, List<ApiCharacter> characters) {}
}
