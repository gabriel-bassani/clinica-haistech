package com.haistech.clinica.repository;

import com.haistech.clinica.entity.EvolucaoClinica;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvolucaoClinicaRepository extends JpaRepository<EvolucaoClinica, Long> {

    Page<EvolucaoClinica> findByPacienteIdOrderByCriadoEmDesc(Long pacienteId, Pageable pageable);

    List<EvolucaoClinica> findTop5ByPacienteIdOrderByCriadoEmDesc(Long pacienteId);

    long countByPacienteId(Long pacienteId);

    @Query("""
        SELECT e FROM EvolucaoClinica e
        WHERE e.paciente.id = :pacienteId
        ORDER BY e.criadoEm DESC
        """)
    List<EvolucaoClinica> findHistoricoCompleto(@Param("pacienteId") Long pacienteId);
}
