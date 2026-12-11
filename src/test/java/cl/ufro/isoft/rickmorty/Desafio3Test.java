package cl.ufro.isoft.rickmorty;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiLocation;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiNamedResource;
import cl.ufro.isoft.rickmorty.controller.Desafio3Controller;
import cl.ufro.isoft.rickmorty.controller.GlobalExceptionHandler;
import cl.ufro.isoft.rickmorty.service.Desafio3Service;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({Desafio3Controller.class, GlobalExceptionHandler.class})
@Import(Desafio3Service.class)
class Desafio3Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RickMortyApiClient rickMortyApiClient;

    @Test
    void getLocationCensusReturnsExpectedCountsAndFields() throws Exception {
        ApiLocation location = new ApiLocation(
                35,
                "Planet Squanch",
                "Planet",
                "Replacement Dimension",
                List.of(
                        "https://rickandmortyapi.com/api/character/47",
                        "https://rickandmortyapi.com/api/character/75",
                        "https://rickandmortyapi.com/api/character/102",
                        "https://rickandmortyapi.com/api/character/194"
                )
        );

        List<ApiCharacter> residents = List.of(
                character(47, "Alive"),
                character(75, "Alive"),
                character(102, "Dead"),
                character(194, "unknown")
        );

        when(rickMortyApiClient.getLocationById(35)).thenReturn(Optional.of(location));
        when(rickMortyApiClient.getCharactersByIds(List.of(47, 75, 102, 194))).thenReturn(residents);

        mockMvc.perform(get("/locations/35/census"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(35))
                .andExpect(jsonPath("$.nombre").value("Planet Squanch"))
                .andExpect(jsonPath("$.tipo").value("Planet"))
                .andExpect(jsonPath("$.dimension").value("Replacement Dimension"))
                .andExpect(jsonPath("$.total_residentes").value(4))
                .andExpect(jsonPath("$.estado_residentes.Alive").value(2))
                .andExpect(jsonPath("$.estado_residentes.Dead").value(1))
                .andExpect(jsonPath("$.estado_residentes.unknown").value(1));

        verify(rickMortyApiClient).getLocationById(35);
        verify(rickMortyApiClient).getCharactersByIds(List.of(47, 75, 102, 194));
    }

    @Test
    void getLocationCensusWithNoResidentsSkipsCharacterLookup() throws Exception {
        ApiLocation emptyLocation = new ApiLocation(
                10,
                "Venzenulon 7",
                "Planet",
                "unknown",
                List.of()
        );

        when(rickMortyApiClient.getLocationById(10)).thenReturn(Optional.of(emptyLocation));

        mockMvc.perform(get("/locations/10/census"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Venzenulon 7"))
                .andExpect(jsonPath("$.tipo").value("Planet"))
                .andExpect(jsonPath("$.dimension").value("unknown"))
                .andExpect(jsonPath("$.total_residentes").value(0))
                .andExpect(jsonPath("$.estado_residentes.Alive").value(0))
                .andExpect(jsonPath("$.estado_residentes.Dead").value(0))
                .andExpect(jsonPath("$.estado_residentes.unknown").value(0));

        verify(rickMortyApiClient, never()).getCharactersByIds(anyList());
    }

    @Test
    void getLocationCensusReturns404WhenLocationDoesNotExist() throws Exception {
        when(rickMortyApiClient.getLocationById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/locations/999/census"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Ubicación '999' no encontrada"));
    }

    @Test
    void getLocationCensusReturns404WhenIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/locations/abc/census"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Ubicación 'abc' no encontrada"));

        verifyNoInteractions(rickMortyApiClient);
    }

    private ApiCharacter character(int id, String status) {
        return new ApiCharacter(
                id,
                "Character " + id,
                status,
                "Alien",
                "",
                "unknown",
                new ApiNamedResource("unknown", ""),
                new ApiNamedResource("Planet Squanch", ""),
                List.of()
        );
    }
}
