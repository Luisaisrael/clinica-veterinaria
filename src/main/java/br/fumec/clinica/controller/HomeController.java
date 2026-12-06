package br.fumec.clinica.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.fumec.clinica.service.ConsultaService;
import br.fumec.clinica.service.PetService;
import br.fumec.clinica.service.TutorService;

// controller da página inicial (localhost:8080/)
@Controller
public class HomeController {

    private final TutorService tutorService;
    private final PetService petService;
    private final ConsultaService consultaService;

    public HomeController(TutorService tutorService, PetService petService, ConsultaService consultaService) {
        this.tutorService = tutorService;
        this.petService = petService;
        this.consultaService = consultaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        // quantidades pra mostrar nos cards da tela inicial
        model.addAttribute("totalTutores", tutorService.listarTodos().size());
        model.addAttribute("totalPets", petService.listarTodos().size());
        model.addAttribute("totalConsultas", consultaService.listarTodas().size());
        return "index";
    }
}
