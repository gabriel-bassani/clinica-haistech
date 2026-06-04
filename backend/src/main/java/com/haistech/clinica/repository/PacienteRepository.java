package com.haistech.clinica.repository;

import com.haistech.clinica.entity.Paciente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    Optional<Paciente> findByCpf(String cpf);

    @Query("""
        SELECT p FROM Paciente p
        WHERE (:busca IS NULL OR :busca = ''
            OR LOWER(p.nome) LIKE LOWER(CONCAT('%', :busca, '%'))
            OR p.cpf LIKE CONCAT('%', :busca, '%')
            OR LOWER(p.email) LIKE LOWER(CONCAT('%', :busca, '%')))
        """)
    Page<Paciente> buscarPorFiltro(@Param("busca") String busca, Pageable pageable);
}
