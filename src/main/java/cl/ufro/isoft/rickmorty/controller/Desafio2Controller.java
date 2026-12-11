package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceDto;
import cl.ufro.isoft.rickmorty.service.Desafio2Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Desafío 2: Dominancia de Especie.
 */
@RestController
@RequestMapping("/characters")
public class Desafio2Controller {

    private final Desafio2Service desafio2Service;

    public Desafio2Controller(Desafio2Service desafio2Service) {
        this.desafio2Service = desafio2Service;
    }

    /**
     * Retorna el total de personajes de la especie indicada y el que aparece en más episodios.
     */
    @GetMapping("/species-dominance/{species}")
    public SpeciesDominanceDto getSpeciesDominance(@PathVariable String species) {
        return desafio2Service.getSpeciesDominance(species);
    }
}
