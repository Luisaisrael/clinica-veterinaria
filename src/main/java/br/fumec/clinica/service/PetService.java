package br.fumec.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.fumec.clinica.model.Pet;
import br.fumec.clinica.model.Tutor;
import br.fumec.clinica.repository.PetRepository;

/**
 * Service de Pet: regras de negócio dos pets.
 */
@Service
@Transactional(readOnly = true)
public class PetService {

    private final PetRepository petRepository;
    private final TutorService tutorService;

    public PetService(PetRepository petRepository, TutorService tutorService) {
        this.petRepository = petRepository;
        this.tutorService = tutorService;
    }

    public List<Pet> listarTodos() {
        return petRepository.findAllByOrderByNomeAsc();
    }

    public List<Pet> listarPorTutor(Long tutorId) {
        return petRepository.findByTutorIdOrderByNomeAsc(tutorId);
    }

    public Pet buscarPorId(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Pet não encontrado: " + id));
    }

    /**
     * Cadastra ou atualiza um pet.
     * Regra de negócio: o tutor informado precisa existir no banco.
     */
    @Transactional
    public Pet salvar(Pet pet) {
        if (pet.getTutor() == null || pet.getTutor().getId() == null) {
            throw new RegraNegocioException("Selecione o tutor do pet.");
        }
        // Busca o tutor completo no banco (o formulário envia só o id)
        Tutor tutor = tutorService.buscarPorId(pet.getTutor().getId());

        // Cadastro novo
        if (pet.getId() == null) {
            pet.setTutor(tutor);
            return petRepository.save(pet);
        }

        // Edição: copia os campos do formulário para o registro do banco,
        // preservando o histórico de consultas (que o formulário não envia).
        Pet existente = buscarPorId(pet.getId());
        existente.setNome(pet.getNome());
        existente.setEspecie(pet.getEspecie());
        existente.setRaca(pet.getRaca());
        existente.setDataNascimento(pet.getDataNascimento());
        existente.setTutor(tutor);
        return existente;
    }

    /** Exclui o pet e, em cascata, as consultas dele. */
    @Transactional
    public void excluir(Long id) {
        Pet pet = buscarPorId(id);
        // Remove o pet da lista do tutor para manter os dois lados do relacionamento coerentes
        pet.getTutor().getPets().remove(pet);
        petRepository.delete(pet);
    }
}
