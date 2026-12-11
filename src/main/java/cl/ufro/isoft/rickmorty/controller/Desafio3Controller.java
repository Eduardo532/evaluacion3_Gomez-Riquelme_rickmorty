package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.LocationCensusDto;
import cl.ufro.isoft.rickmorty.service.Desafio3Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Desafío 3: Censo de Ubicación.
 */
@RestController
@RequestMapping("/locations")
public class Desafio3Controller {

    private final Desafio3Service desafio3Service;

    public Desafio3Controller(Desafio3Service desafio3Service) {
        this.desafio3Service = desafio3Service;
    }

    @GetMapping("/{id}/census")
    public LocationCensusDto getLocationCensus(@PathVariable String id) {
        return desafio3Service.getLocationCensus(id);
    }
}
