package br.fumec.clinica.controller;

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

import br.fumec.clinica.model.Pet;
import br.fumec.clinica.model.Tutor;
import br.fumec.clinica.service.ConsultaService;
import br.fumec.clinica.service.PetService;
import br.fumec.clinica.service.RegraNegocioException;
import br.fumec.clinica.service.TutorService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final TutorService tutorService;
    private final ConsultaService consultaService;

    public PetController(PetService petService, TutorService tutorService, ConsultaService consultaService) {
        this.petService = petService;
        this.tutorService = tutorService;
        this.consultaService = consultaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pets", petService.listarTodos());
        return "pets/lista";
    }

    // tutorId é opcional: quando vem da tela do tutor o select já vem com ele selecionado
    @GetMapping("/novo")
    public String novo(@RequestParam(name = "tutorId", required = false) Long tutorId, Model model) {
        Pet pet = new Pet();
        pet.setTutor(new Tutor());
        pet.getTutor().setId(tutorId);
        return abrirFormulario(pet, model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {
        return abrirFormulario(petService.buscarPorId(id), model);
    }

    // mostra o pet e o histórico de consultas dele (relacionamento pet -> consultas)
    @GetMapping("/{id}")
    public String detalhes(@PathVariable("id") Long id, Model model) {
        model.addAttribute("pet", petService.buscarPorId(id));
        model.addAttribute("consultas", consultaService.listarPorPet(id));
        return "pets/detalhes";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("pet") Pet pet, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return abrirFormulario(pet, model);
        }
        try {
            petService.salvar(pet);
        } catch (RegraNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            return abrirFormulario(pet, model);
        }
        redirect.addFlashAttribute("mensagem", "Pet salvo com sucesso!");
        return "redirect:/pets";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect) {
        petService.excluir(id);
        redirect.addFlashAttribute("mensagem", "Pet excluído.");
        return "redirect:/pets";
    }

    // o form precisa da lista de tutores pro select, então coloquei num método só
    private String abrirFormulario(Pet pet, Model model) {
        model.addAttribute("pet", pet);
        model.addAttribute("tutores", tutorService.listarTodos());
        return "pets/form";
    }
}
