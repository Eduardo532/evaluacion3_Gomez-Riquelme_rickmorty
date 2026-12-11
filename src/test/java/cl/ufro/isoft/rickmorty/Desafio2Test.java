package cl.ufro.isoft.rickmorty;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiNamedResource;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.SpeciesCharactersPage;
import cl.ufro.isoft.rickmorty.controller.Desafio2Controller;
import cl.ufro.isoft.rickmorty.controller.GlobalExceptionHandler;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceDto;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceDto.FrequentCharacterDto;
import cl.ufro.isoft.rickmorty.service.Desafio2Service;
import cl.ufro.isoft.rickmorty.service.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas unitarias y de endpoint para el Desafío 2: Dominancia de Especie.
 */
@WebMvcTest(Desafio2Controller.class)
@Import(GlobalExceptionHandler.class)
class Desafio2Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Desafio2Service desafio2Service;

    @Test
    void endpointReturnsExpectedJsonFormat() throws Exception {
        SpeciesDominanceDto dto = new SpeciesDominanceDto(
                "Human",
                366,
                new FrequentCharacterDto(1, "Rick Sanchez", 51)
        );
        when(desafio2Service.getSpeciesDominance("Human")).thenReturn(dto);

        mockMvc.perform(get("/characters/species-dominance/Human"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.especie").value("Human"))
                .andExpect(jsonPath("$.total_personajes").value(366))
                .andExpect(jsonPath("$.personaje_mas_frecuente.id").value(1))
                .andExpect(jsonPath("$.personaje_mas_frecuente.nombre").value("Rick Sanchez"))
                .andExpect(jsonPath("$.personaje_mas_frecuente.episodios").value(51));
    }

    @Test
    void endpointReturns404WhenSpeciesNotFound() throws Exception {
        when(desafio2Service.getSpeciesDominance("Inexistente"))
                .thenThrow(new ResourceNotFoundException("Especie 'Inexistente' no encontrada"));

        mockMvc.perform(get("/characters/species-dominance/Inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Especie 'Inexistente' no encontrada"));
    }

    @Test
    void serviceFiltersExactSpeciesAndBreaksTiesByLowestId() {
        RickMortyApiClient apiClient = mock(RickMortyApiClient.class);
        Desafio2Service service = new Desafio2Service(apiClient);

        List<ApiCharacter> characters = List.of(
                character(20, "Humanoid Extra", "Humanoid", 10),
                character(50, "Human Tie High Id", "Human", 5),
                character(12, "Human Tie Low Id", "Human", 5),
                character(30, "Human Fewer Episodes", "Human", 2)
        );
        when(apiClient.getCharactersBySpecies("human"))
                .thenReturn(Optional.of(new SpeciesCharactersPage(4, characters)));

        SpeciesDominanceDto result = service.getSpeciesDominance("human");

        assertThat(result.especie()).isEqualTo("Human");
        assertThat(result.totalPersonajes()).isEqualTo(3);
        assertThat(result.personajeMasFrecuente().id()).isEqualTo(12);
        assertThat(result.personajeMasFrecuente().nombre()).isEqualTo("Human Tie Low Id");
        assertThat(result.personajeMasFrecuente().episodios()).isEqualTo(5);

        // Segunda llamada usa caché sin repetir peticiones HTTP.
        service.getSpeciesDominance("HUMAN");
        verify(apiClient, times(1)).getCharactersBySpecies("human");
    }

    @Test
    void serviceThrowsNotFoundWhenNoExactSpeciesMatch() {
        RickMortyApiClient apiClient = mock(RickMortyApiClient.class);
        Desafio2Service service = new Desafio2Service(apiClient);

        when(apiClient.getCharactersBySpecies("Hum"))
                .thenReturn(Optional.of(new SpeciesCharactersPage(1, List.of(
                        character(1, "Rick Sanchez", "Human", 51)
                ))));

        assertThatThrownBy(() -> service.getSpeciesDominance("Hum"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Especie 'Hum' no encontrada");
    }

    private ApiCharacter character(int id, String name, String species, int episodeCount) {
        List<String> episodes = java.util.stream.IntStream.rangeClosed(1, episodeCount)
                .mapToObj(i -> "https://rickandmortyapi.com/api/episode/" + i)
                .toList();
        return new ApiCharacter(
                id,
                name,
                "Alive",
                species,
                "",
                "unknown",
                new ApiNamedResource("Origin", ""),
                new ApiNamedResource("Location", ""),
                episodes
        );
    }
}
