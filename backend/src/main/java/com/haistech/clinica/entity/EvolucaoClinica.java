package com.haistech.clinica.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "evolucoes_clinicas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvolucaoClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Título pode ter no máximo 200 caracteres")
    @Column(nullable = false, length = 200)
    private String titulo;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, message = "Descrição deve ter pelo menos 10 caracteres")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TipoEvolucao tipo = TipoEvolucao.CONSULTA;

    @Column(name = "profissional_responsavel", length = 150)
    private String profissionalResponsavel;

    @Column(name = "prescricao", columnDefinition = "TEXT")
    private String prescricao;

    @Column(name = "resumo_ia", columnDefinition = "TEXT")
    private String resumoIa;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    public enum TipoEvolucao {
        CONSULTA, EXAME, PROCEDIMENTO, RETORNO, EMERGENCIA, OUTRO
    }
}
