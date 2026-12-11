package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.LostCharacterDto;
import cl.ufro.isoft.rickmorty.service.Desafio1Service;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Desafío 1: Personajes Perdidos.
 */
@RestController
public class Desafio1Controller {

    private final Desafio1Service desafio1Service;

    public Desafio1Controller(Desafio1Service desafio1Service) {
        this.desafio1Service = desafio1Service;
    }

    @GetMapping("/characters/lost")
    public List<LostCharacterDto> getLostCharacters() {
        return desafio1Service.getLostCharacters();
    }
}
