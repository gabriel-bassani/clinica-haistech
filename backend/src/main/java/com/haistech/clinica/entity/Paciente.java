package com.haistech.clinica.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pacientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 150, message = "Nome deve ter entre 2 e 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nome;

    @NotNull(message = "Data de nascimento é obrigatória")
    @Past(message = "Data de nascimento deve ser no passado")
    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos numéricos")
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Email(message = "E-mail inválido")
    @Column(length = 200)
    private String email;

    @Pattern(regexp = "\\d{10,11}", message = "Telefone deve conter 10 ou 11 dígitos")
    @Column(length = 11)
    private String telefone;

    @Size(max = 500, message = "Endereço pode ter no máximo 500 caracteres")
    @Column(length = 500)
    private String endereco;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_sanguineo", length = 6)
    private TipoSanguineo tipoSanguineo;

    @Size(max = 1000, message = "Alergias pode ter no máximo 1000 caracteres")
    @Column(length = 1000)
    private String alergias;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true,
               fetch = FetchType.LAZY)
    @OrderBy("criadoEm DESC")
    @Builder.Default
    private List<EvolucaoClinica> evolucoes = new ArrayList<>();

    public enum TipoSanguineo {
        A_POS("A+"), A_NEG("A-"),
        B_POS("B+"), B_NEG("B-"),
        AB_POS("AB+"), AB_NEG("AB-"),
        O_POS("O+"), O_NEG("O-");

        private final String display;
        TipoSanguineo(String display) { this.display = display; }
        public String getDisplay() { return display; }
    }
}
