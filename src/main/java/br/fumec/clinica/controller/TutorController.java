package br.fumec.clinica.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.fumec.clinica.model.Tutor;
import br.fumec.clinica.service.PetService;
import br.fumec.clinica.service.RegraNegocioException;
import br.fumec.clinica.service.TutorService;
import jakarta.validation.Valid;

// todas as rotas deste controller começam com /tutores
@Controller
@RequestMapping("/tutores")
public class TutorController {

    private final TutorService tutorService;
    private final PetService petService;

    public TutorController(TutorService tutorService, PetService petService) {
        this.tutorService = tutorService;
        this.petService = petService;
    }

    // lista todos os tutores
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tutores", tutorService.listarTodos());
        return "tutores/lista";
    }

    // abre o formulario vazio pra cadastrar
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("tutor", new Tutor());
        return "tutores/form";
    }

    // abre o formulario já preenchido pra editar
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {
        model.addAttribute("tutor", tutorService.buscarPorId(id));
        return "tutores/form";
    }

    // mostra os dados do tutor e os pets dele (relacionamento tutor - pets)
    @GetMapping("/{id}")
    public String detalhes(@PathVariable("id") Long id, Model model) {
        model.addAttribute("tutor", tutorService.buscarPorId(id));
        model.addAttribute("pets", petService.listarPorTutor(id));
        return "tutores/detalhes";
    }

    // recebe o formulario (serve pra ediçao tbm)
    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("tutor") Tutor tutor, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        // se alguma validaçao da entidade falhou, volta pro forms
        if (result.hasErrors()) {
            return "tutores/form";
        }
        try {
            tutorService.salvar(tutor);
        } catch (RegraNegocioException e) {
            // erro de regra de negocio
            model.addAttribute("erro", e.getMessage());
            return "tutores/form";
        }
        redirect.addFlashAttribute("mensagem", "Tutor salvo com sucesso!");
        return "redirect:/tutores";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect) {
        tutorService.excluir(id);
        redirect.addFlashAttribute("mensagem", "Tutor excluído.");
        return "redirect:/tutores";
    }
}
