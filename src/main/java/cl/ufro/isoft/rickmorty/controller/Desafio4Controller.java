package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeDto;
import cl.ufro.isoft.rickmorty.service.Desafio4Service;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Desafío 4: Episodios por Temporada.
 */
@RestController
@RequestMapping("/episodes")
public class Desafio4Controller {

    private final Desafio4Service desafio4Service;

    public Desafio4Controller(Desafio4Service desafio4Service) {
        this.desafio4Service = desafio4Service;
    }

    /**
     * Retorna los episodios de la temporada solicitada (1 al 5) o HTTP 404 si es inválida.
     */
    @GetMapping("/season/{season}")
    public List<SeasonEpisodeDto> getEpisodesBySeason(@PathVariable String season) {
        return desafio4Service.getEpisodesBySeason(season);
    }
}
