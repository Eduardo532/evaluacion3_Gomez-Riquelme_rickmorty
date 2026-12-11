package cl.ufro.isoft.rickmorty;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiEpisode;
import cl.ufro.isoft.rickmorty.controller.Desafio4Controller;
import cl.ufro.isoft.rickmorty.controller.GlobalExceptionHandler;
import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeDto;
import cl.ufro.isoft.rickmorty.service.Desafio4Service;
import cl.ufro.isoft.rickmorty.service.ResourceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas unitarias y de endpoint para el Desafío 4: Episodios por Temporada.
 */
@WebMvcTest(Desafio4Controller.class)
@Import(GlobalExceptionHandler.class)
class Desafio4Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Desafio4Service desafio4Service;

    @Test
    void endpointReturnsSeasonEpisodesInExpectedJsonFormat() throws Exception {
        List<SeasonEpisodeDto> episodes = List.of(
                new SeasonEpisodeDto("S01E01", "Pilot", "December 2, 2013", 19),
                new SeasonEpisodeDto("S01E02", "Lawnmower Dog", "December 9, 2013", 19)
        );
        when(desafio4Service.getEpisodesBySeason("1")).thenReturn(episodes);

        mockMvc.perform(get("/episodes/season/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo").value("S01E01"))
                .andExpect(jsonPath("$[0].nombre").value("Pilot"))
                .andExpect(jsonPath("$[0].fecha_emision").value("December 2, 2013"))
                .andExpect(jsonPath("$[0].total_personajes").value(19))
                .andExpect(jsonPath("$[1].codigo").value("S01E02"));
    }

    @Test
    void endpointReturns404WhenSeasonInvalid() throws Exception {
        when(desafio4Service.getEpisodesBySeason("9"))
                .thenThrow(new ResourceNotFoundException(
                        "Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"));

        mockMvc.perform(get("/episodes/season/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"));
    }

    @Test
    void serviceMapsEpisodesAndCachesPerSeason() {
        RickMortyApiClient apiClient = mock(RickMortyApiClient.class);
        Desafio4Service service = new Desafio4Service(apiClient);

        List<String> chars19 = java.util.stream.IntStream.rangeClosed(1, 19)
                .mapToObj(i -> "https://rickandmortyapi.com/api/character/" + i)
                .toList();
        when(apiClient.getEpisodesBySeason(1)).thenReturn(List.of(
                new ApiEpisode(1, "Pilot", "December 2, 2013", "S01E01", chars19)
        ));

        List<SeasonEpisodeDto> result = service.getEpisodesBySeason("1");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).codigo()).isEqualTo("S01E01");
        assertThat(result.get(0).nombre()).isEqualTo("Pilot");
        assertThat(result.get(0).fechaEmision()).isEqualTo("December 2, 2013");
        assertThat(result.get(0).totalPersonajes()).isEqualTo(19);

        // Segunda llamada usa caché sin repetir petición HTTP.
        service.getEpisodesBySeason("1");
        verify(apiClient, times(1)).getEpisodesBySeason(1);
    }

    @Test
    void serviceRejectsOutOfRangeAndNonNumericSeasonsWithoutCallingApi() {
        RickMortyApiClient apiClient = mock(RickMortyApiClient.class);
        Desafio4Service service = new Desafio4Service(apiClient);

        assertThatThrownBy(() -> service.getEpisodesBySeason("9"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");

        assertThatThrownBy(() -> service.getEpisodesBySeason("0"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Temporada '0' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");

        assertThatThrownBy(() -> service.getEpisodesBySeason("abc"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Temporada 'abc' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");

        verifyNoInteractions(apiClient);
    }
}
