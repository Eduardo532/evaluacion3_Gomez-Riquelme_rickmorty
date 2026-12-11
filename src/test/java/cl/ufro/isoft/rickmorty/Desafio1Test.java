package cl.ufro.isoft.rickmorty;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiCharacter;
import cl.ufro.isoft.rickmorty.client.RickMortyApiClient.ApiNamedResource;
import cl.ufro.isoft.rickmorty.controller.Desafio1Controller;
import cl.ufro.isoft.rickmorty.service.Desafio1Service;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(Desafio1Controller.class)
@Import(Desafio1Service.class)
class Desafio1Test {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RickMortyApiClient rickMortyApiClient;

    @Test
    void getLostCharactersReturnsExpectedAliensWithUnknownStatusInRange1To100() throws Exception {
        List<ApiCharacter> apiCharacters = List.of(
                character(1, "Rick Sanchez", "Alive", "Human", "Male", "Citadel of Ricks", 51),
                character(13, "Alien Googah", "unknown", "Alien", "unknown", "Earth (Replacement Dimension)", 1),
                character(14, "Alien Morty", "unknown", "Alien", "Male", "Citadel of Ricks", 1),
                character(15, "Alien Rick", "unknown", "Alien", "Male", "Citadel of Ricks", 1),
                character(23, "Arcade Alien", "unknown", "Alien", "Male", "Immortality Field Resort", 5),
                character(47, "Birdperson", "Alive", "Alien", "Male", "Planet Squanch", 7),
                character(50, "Unknown Human", "unknown", "Human", "Female", "Earth", 2),
                character(101, "Out Of Range Alien", "unknown", "Alien", "Male", "Space", 3)
        );

        when(rickMortyApiClient.getCharactersByIds(argThat(ids ->
                ids != null && ids.size() == 100 && ids.get(0) == 1 && ids.get(99) == 100)))
                .thenReturn(apiCharacters);

        mockMvc.perform(get("/characters/lost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].id").value(13))
                .andExpect(jsonPath("$[0].nombre").value("Alien Googah"))
                .andExpect(jsonPath("$[0].genero").value("unknown"))
                .andExpect(jsonPath("$[0].ubicacion_actual").value("Earth (Replacement Dimension)"))
                .andExpect(jsonPath("$[0].episodios").value(1))
                .andExpect(jsonPath("$[1].id").value(14))
                .andExpect(jsonPath("$[1].nombre").value("Alien Morty"))
                .andExpect(jsonPath("$[1].genero").value("Male"))
                .andExpect(jsonPath("$[1].ubicacion_actual").value("Citadel of Ricks"))
                .andExpect(jsonPath("$[1].episodios").value(1))
                .andExpect(jsonPath("$[2].id").value(15))
                .andExpect(jsonPath("$[2].nombre").value("Alien Rick"))
                .andExpect(jsonPath("$[2].genero").value("Male"))
                .andExpect(jsonPath("$[2].ubicacion_actual").value("Citadel of Ricks"))
                .andExpect(jsonPath("$[2].episodios").value(1))
                .andExpect(jsonPath("$[3].id").value(23))
                .andExpect(jsonPath("$[3].nombre").value("Arcade Alien"))
                .andExpect(jsonPath("$[3].genero").value("Male"))
                .andExpect(jsonPath("$[3].ubicacion_actual").value("Immortality Field Resort"))
                .andExpect(jsonPath("$[3].episodios").value(5));

        verify(rickMortyApiClient).getCharactersByIds(argThat(ids ->
                ids != null && ids.size() == 100 && ids.get(0) == 1 && ids.get(99) == 100));
    }

    @Test
    void getLostCharactersReturnsEmptyListWhenNoCharacterMatches() throws Exception {
        when(rickMortyApiClient.getCharactersByIds(argThat(ids -> ids != null && ids.size() == 100)))
                .thenReturn(List.of(
                        character(1, "Rick Sanchez", "Alive", "Human", "Male", "Citadel of Ricks", 51)
                ));

        mockMvc.perform(get("/characters/lost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private ApiCharacter character(
            int id,
            String name,
            String status,
            String species,
            String gender,
            String locationName,
            int episodeCount
    ) {
        List<String> episodes = java.util.Collections.nCopies(episodeCount, "https://rickandmortyapi.com/api/episode/1");
        return new ApiCharacter(
                id,
                name,
                status,
                species,
                "",
                gender,
                new ApiNamedResource("unknown", ""),
                new ApiNamedResource(locationName, ""),
                episodes
        );
    }
}
