package br.fumec.clinica.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
/**
 *Tutor: representa o dono de um ou mais pets.
 * Relacionamento: Tutor 1 -- N Pet
 * Um tutor pode ter vários pets, cada pet pertence a um único tutor.
 * O lado que tem a chave estrangeira do relacionamento é o Pet
 */
@Entity
public class Tutor {

    /** Chave primaria gerada automaticamente pelo banco */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100)
    private String nome;

    // aceita telefone com DDD, fixo ou celular, com ou sem parênteses, espaço e hífen
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(regexp = "^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$",
             message = "Telefone inválido. Use o formato (31) 99999-0000")
    @Size(max = 20)
    private String telefone;

    @Email(message = "E-mail inválido")
    @Size(max = 100)
    private String email;

    /**
     * Lista de pets deste tutor.
     * cascade = ALL e orphanRemoval = true: ao excluir um tutor,
     * os pets dele (e, em cascata, as consultas dos pets) também são excluídos,
     * evitando registros "órfãos" no banco.
     */
    @OneToMany(mappedBy = "tutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pet> pets = new ArrayList<>();


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Pet> getPets() {
        return pets;
    }

    public void setPets(List<Pet> pets) {
        this.pets = pets;
    }
}