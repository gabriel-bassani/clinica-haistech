package com.haistech.clinica.controller;

import com.haistech.clinica.entity.Notificacao;
import com.haistech.clinica.service.NotificacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    /**
     * GET /api/notificacoes/recentes
     * Últimas 20 notificações (para popular o sino ao abrir o sistema).
     */
    @GetMapping("/recentes")
    public ResponseEntity<List<Notificacao>> listarRecentes() {
        return ResponseEntity.ok(notificacaoService.listarRecentes());
    }

    /**
     * GET /api/notificacoes/nao-lidas
     */
    @GetMapping("/nao-lidas")
    public ResponseEntity<List<Notificacao>> listarNaoLidas() {
        return ResponseEntity.ok(notificacaoService.listarNaoLidas());
    }

    /**
     * GET /api/notificacoes/contagem
     * Retorna { "total": N } — usado para o badge do sino.
     */
    @GetMapping("/contagem")
    public ResponseEntity<Map<String, Long>> contagem() {
        return ResponseEntity.ok(Map.of("total", notificacaoService.contarNaoLidas()));
    }

    /**
     * PATCH /api/notificacoes/{id}/lida
     */
    @PatchMapping("/{id}/lida")
    public ResponseEntity<Void> marcarComoLida(@PathVariable Long id) {
        notificacaoService.marcarComoLida(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/notificacoes/marcar-todas-lidas
     */
    @PatchMapping("/marcar-todas-lidas")
    public ResponseEntity<Map<String, Integer>> marcarTodasComoLidas() {
        int total = notificacaoService.marcarTodasComoLidas();
        return ResponseEntity.ok(Map.of("marcadas", total));
    }
}
