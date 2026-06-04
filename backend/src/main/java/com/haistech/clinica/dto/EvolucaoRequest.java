package com.haistech.clinica.dto;

import com.haistech.clinica.entity.EvolucaoClinica;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EvolucaoRequest {

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Título pode ter no máximo 200 caracteres")
    private String titulo;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, message = "Descrição deve ter pelo menos 10 caracteres")
    private String descricao;

    private EvolucaoClinica.TipoEvolucao tipo = EvolucaoClinica.TipoEvolucao.CONSULTA;

    @Size(max = 150)
    private String profissionalResponsavel;

    private String prescricao;
}
