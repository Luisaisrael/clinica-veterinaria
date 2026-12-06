package br.fumec.clinica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.fumec.clinica.model.Consulta;
import br.fumec.clinica.model.Pet;
import br.fumec.clinica.model.Tutor;
import br.fumec.clinica.repository.ConsultaRepository;
import br.fumec.clinica.repository.PetRepository;
import br.fumec.clinica.service.ConsultaService;
import br.fumec.clinica.service.PetService;
import br.fumec.clinica.service.RegraNegocioException;
import br.fumec.clinica.service.TutorService;

/**
 * Teste de integração das camadas Service e Repository.
 *
 * Usa um banco H2 EM MEMÓRIA só para o teste (propriedade abaixo),
 * para não mexer nos dados do banco em arquivo da aplicação.
 *
 * Para rodar: botão direito neste arquivo -> Run As -> JUnit Test.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:teste")
class ClinicaServicesTest {

    @Autowired private TutorService tutorService;
    @Autowired private PetService petService;
    @Autowired private ConsultaService consultaService;
    @Autowired private PetRepository petRepository;
    @Autowired private ConsultaRepository consultaRepository;

    @Test
    void fluxoCompletoTutorPetConsulta() {
        // 1. Cadastra um tutor
        Tutor tutor = new Tutor();
        tutor.setNome("Maria");
        tutor.setTelefone("31999990000");
        tutor.setEmail("maria@email.com");
        tutor = tutorService.salvar(tutor);

        // 2. Regra: não pode repetir e-mail (mesmo com maiúsculas diferentes)
        Tutor outro = new Tutor();
        outro.setNome("João");
        outro.setTelefone("31988880000");
        outro.setEmail("MARIA@email.com");
        assertThrows(RegraNegocioException.class, () -> tutorService.salvar(outro));

        // 3. Edição do tutor mantendo o mesmo e-mail deve funcionar
        tutor.setNome("Maria Silva");
        tutorService.salvar(tutor);
        assertEquals("Maria Silva", tutorService.buscarPorId(tutor.getId()).getNome());

        // 4. Cadastra um pet para o tutor (o formulário envia só o id do tutor)
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setDataNascimento(LocalDate.of(2020, 1, 1));
        Tutor tutorRef = new Tutor();
        tutorRef.setId(tutor.getId());
        pet.setTutor(tutorRef);
        pet = petService.salvar(pet);

        // 5. Regra: consulta antes do nascimento do pet é recusada
        Consulta consulta = new Consulta();
        consulta.setData(LocalDate.of(2019, 1, 1));
        consulta.setMotivo("Vacina");
        consulta.setValor(new BigDecimal("120.00"));
        Pet petRef = new Pet();
        petRef.setId(pet.getId());
        consulta.setPet(petRef);
        assertThrows(RegraNegocioException.class, () -> consultaService.salvar(consulta));

        // 6. Com data válida, a consulta é salva
        consulta.setData(LocalDate.of(2024, 3, 10));
        consultaService.salvar(consulta);

        // 7. Consultas pelos relacionamentos
        assertEquals(1, petService.listarPorTutor(tutor.getId()).size());
        assertEquals(1, consultaService.listarPorPet(pet.getId()).size());
        assertEquals(1, consultaService.listarPorTutor(tutor.getId()).size());
        assertEquals(1, petRepository.pesquisarPorEspecie("cachorro").size());

        // 8. Excluir o tutor apaga em cascata o pet e a consulta
        tutorService.excluir(tutor.getId());
        assertEquals(0, petRepository.count());
        assertEquals(0, consultaRepository.count());
    }
}
