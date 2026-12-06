package br.fumec.clinica.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.fumec.clinica.model.Consulta;
import br.fumec.clinica.model.Pet;
import br.fumec.clinica.repository.ConsultaRepository;

/**
 * Service de Consulta: regras de negócio das consultas.
 */
@Service
@Transactional(readOnly = true)
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PetService petService;

    public ConsultaService(ConsultaRepository consultaRepository, PetService petService) {
        this.consultaRepository = consultaRepository;
        this.petService = petService;
    }

    public List<Consulta> listarTodas() {
        return consultaRepository.findAllByOrderByDataDesc();
    }

    public List<Consulta> listarPorPet(Long petId) {
        return consultaRepository.findByPetIdOrderByDataDesc(petId);
    }

    public List<Consulta> listarPorTutor(Long tutorId) {
        return consultaRepository.buscarPorTutor(tutorId);
    }

    public Consulta buscarPorId(Long id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Consulta não encontrada: " + id));
    }

    /**
     * Cadastra ou atualiza uma consulta.
     * Regras de negócio:
     *  - o pet informado precisa existir;
     *  - a data da consulta não pode ser anterior ao nascimento do pet.
     */
    @Transactional
    public Consulta salvar(Consulta consulta) {
        if (consulta.getPet() == null || consulta.getPet().getId() == null) {
            throw new RegraNegocioException("Selecione o pet da consulta.");
        }
        Pet pet = petService.buscarPorId(consulta.getPet().getId());
        consulta.setPet(pet);

        if (pet.getDataNascimento() != null && consulta.getData() != null
                && consulta.getData().isBefore(pet.getDataNascimento())) {
            throw new RegraNegocioException(
                    "A data da consulta não pode ser anterior ao nascimento do pet.");
        }
        return consultaRepository.save(consulta);
    }

    @Transactional
    public void excluir(Long id) {
        Consulta consulta = buscarPorId(id);
        // Remove da lista do pet para manter os dois lados do relacionamento coerentes
        consulta.getPet().getConsultas().remove(consulta);
        consultaRepository.delete(consulta);
    }
}
