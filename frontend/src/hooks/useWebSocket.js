import { useEffect, useRef, useCallback } from 'react'

const WS_URL = import.meta.env.VITE_WS_URL ?? 'http://localhost:8080/ws'

export function useWebSocket(onNotificacao) {
  const clientRef = useRef(null)
  const reconnectTimer = useRef(null)
  const tentativas = useRef(0)
  const onNotificacaoRef = useRef(onNotificacao)

  useEffect(() => { onNotificacaoRef.current = onNotificacao }, [onNotificacao])

  const conectar = useCallback(() => {
    if (typeof window.SockJS === 'undefined' || typeof window.Stomp === 'undefined') {
      console.warn('SockJS/STOMP ainda não carregados, tentando novamente...')
      reconnectTimer.current = setTimeout(conectar, 1000)
      return
    }

    const socket = new window.SockJS(WS_URL)
    const client = window.Stomp.over(socket)
    client.debug = () => {}

    client.connect(
      {},
      () => {
        tentativas.current = 0
        client.subscribe('/topic/notificacoes', (msg) => {
          try {
            const payload = JSON.parse(msg.body)
            onNotificacaoRef.current?.(payload)
          } catch (e) {
            console.error('Erro ao parsear notificação WebSocket', e)
          }
        })
      },
      () => {
        const delay = Math.min(2000 * Math.pow(2, tentativas.current), 30_000)
        tentativas.current += 1
        reconnectTimer.current = setTimeout(conectar, delay)
      }
    )

    clientRef.current = client
  }, [])

  useEffect(() => {
    conectar()
    return () => {
      clearTimeout(reconnectTimer.current)
      clientRef.current?.disconnect?.()
    }
  }, [conectar])
}
