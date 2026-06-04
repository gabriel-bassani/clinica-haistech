import { useState, useCallback } from 'react'
import toast from 'react-hot-toast'
import { useWebSocket } from './useWebSocket'
import { notificacoesService } from '../services/clinicaService'

const NIVEL_ICON = { INFO: '🔔', ATENCAO: '⚠️', URGENTE: '🚨' }
const NIVEL_STYLE = {
  INFO:    { style: { background: '#1d4ed8', color: '#fff' } },
  ATENCAO: { style: { background: '#d97706', color: '#fff' } },
  URGENTE: { style: { background: '#dc2626', color: '#fff' }, duration: 8000 },
}

export function useNotificacoes() {
  const [notificacoes, setNotificacoes] = useState([])
  const [naoLidas, setNaoLidas] = useState(0)

  const adicionarNotificacao = useCallback((payload) => {
    setNotificacoes((prev) => [payload, ...prev].slice(0, 50))
    setNaoLidas((n) => n + 1)

    const icon = NIVEL_ICON[payload.nivel] ?? '🔔'
    toast(`${icon} ${payload.mensagem}`, NIVEL_STYLE[payload.nivel])
  }, [])

  useWebSocket(adicionarNotificacao)

  const marcarTodasComoLidas = useCallback(async () => {
    await notificacoesService.marcarTodasComoLidas()
    setNaoLidas(0)
    setNotificacoes((prev) => prev.map((n) => ({ ...n, lida: true })))
  }, [])

  return { notificacoes, naoLidas, marcarTodasComoLidas }
}
