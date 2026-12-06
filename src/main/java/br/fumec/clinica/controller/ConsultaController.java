package br.fumec.clinica.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.fumec.clinica.model.Consulta;
import br.fumec.clinica.model.Pet;
import br.fumec.clinica.service.ConsultaService;
import br.fumec.clinica.service.PetService;
import br.fumec.clinica.service.RegraNegocioException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;
    private final PetService petService;

    public ConsultaController(ConsultaService consultaService, PetService petService) {
        this.consultaService = consultaService;
        this.petService = petService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("consultas", consultaService.listarTodas());
        return "consultas/lista";
    }

    // petId é opcional, igual no cadastro de pet com o tutorId
    @GetMapping("/novo")
    public String nova(@RequestParam(name = "petId", required = false) Long petId, Model model) {
        Consulta consulta = new Consulta();
        consulta.setData(LocalDate.now()); // já deixa a data de hoje preenchida
        consulta.setPet(new Pet());
        consulta.getPet().setId(petId);
        return abrirFormulario(consulta, model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {
        return abrirFormulario(consultaService.buscarPorId(id), model);
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("consulta") Consulta consulta, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return abrirFormulario(consulta, model);
        }
        Consulta salva;
        try {
            salva = consultaService.salvar(consulta);
        } catch (RegraNegocioException e) {
            // ex: data da consulta antes do pet nascer
            model.addAttribute("erro", e.getMessage());
            return abrirFormulario(consulta, model);
        }
        redirect.addFlashAttribute("mensagem", "Consulta salva com sucesso!");
        // depois de salvar volta pra tela do pet, pra ver o histórico atualizado
        return "redirect:/pets/" + salva.getPet().getId();
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect) {
        consultaService.excluir(id);
        redirect.addFlashAttribute("mensagem", "Consulta excluída.");
        return "redirect:/consultas";
    }

    private String abrirFormulario(Consulta consulta, Model model) {
        model.addAttribute("consulta", consulta);
        model.addAttribute("pets", petService.listarTodos());
        return "consultas/form";
    }
}
