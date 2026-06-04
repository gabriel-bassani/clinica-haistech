package com.haistech.clinica.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private Nivel nivel = Nivel.INFO;

    @Column(name = "paciente_id")
    private Long pacienteId;

    @Column(name = "paciente_nome", length = 150)
    private String pacienteNome;

    @Column(name = "evolucao_id")
    private Long evolucaoId;

    @Column(name = "lida")
    @Builder.Default
    private boolean lida = false;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    public enum Nivel { INFO, ATENCAO, URGENTE }
}
