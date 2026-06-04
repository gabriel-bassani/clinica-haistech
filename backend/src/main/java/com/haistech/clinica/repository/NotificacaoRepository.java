package com.haistech.clinica.repository;

import com.haistech.clinica.entity.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByLidaFalseOrderByCriadoEmDesc();

    List<Notificacao> findTop20ByOrderByCriadoEmDesc();

    long countByLidaFalse();

    @Modifying
    @Query("UPDATE Notificacao n SET n.lida = true WHERE n.lida = false")
    int marcarTodasComoLidas();
}
