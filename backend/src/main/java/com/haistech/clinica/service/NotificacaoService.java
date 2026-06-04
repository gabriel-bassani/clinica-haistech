package com.haistech.clinica.service;

import com.haistech.clinica.entity.Notificacao;
import com.haistech.clinica.messaging.NotificacaoPayload;
import com.haistech.clinica.repository.NotificacaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    @Transactional
    public void salvar(NotificacaoPayload payload) {
        Notificacao notificacao = Notificacao.builder()
                .titulo(payload.getTitulo())
                .mensagem(payload.getMensagem())
                .nivel(Notificacao.Nivel.valueOf(payload.getNivel().name()))
                .pacienteId(payload.getPacienteId())
                .pacienteNome(payload.getPacienteNome())
                .evolucaoId(payload.getEvolucaoId())
                .build();
        notificacaoRepository.save(notificacao);
    }

    @Transactional(readOnly = true)
    public List<Notificacao> listarNaoLidas() {
        return notificacaoRepository.findByLidaFalseOrderByCriadoEmDesc();
    }

    @Transactional(readOnly = true)
    public List<Notificacao> listarRecentes() {
        return notificacaoRepository.findTop20ByOrderByCriadoEmDesc();
    }

    @Transactional(readOnly = true)
    public long contarNaoLidas() {
        return notificacaoRepository.countByLidaFalse();
    }

    @Transactional
    public int marcarTodasComoLidas() {
        int total = notificacaoRepository.marcarTodasComoLidas();
        log.info("{} notificações marcadas como lidas", total);
        return total;
    }

    @Transactional
    public void marcarComoLida(Long id) {
        notificacaoRepository.findById(id).ifPresent(n -> {
            n.setLida(true);
            notificacaoRepository.save(n);
        });
    }
}
