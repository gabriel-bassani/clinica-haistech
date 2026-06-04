import { useState, useRef, useEffect } from 'react'
import { Bell, BellRing, CheckCheck, AlertTriangle, Info } from 'lucide-react'
import { format } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { useNavigate } from 'react-router-dom'

const NIVEL_ICON = {
  INFO:    <Info className="h-4 w-4 text-blue-500" />,
  ATENCAO: <AlertTriangle className="h-4 w-4 text-yellow-500" />,
  URGENTE: <AlertTriangle className="h-4 w-4 text-red-500" />,
}

export function NotificacaoBell({ notificacoes, naoLidas, onMarcarTodasLidas }) {
  const [open, setOpen] = useState(false)
  const ref = useRef(null)
  const navigate = useNavigate()

  useEffect(() => {
    const handler = (e) => { if (!ref.current?.contains(e.target)) setOpen(false) }
    document.addEventListener('mousedown', handler)
    return () => document.removeEventListener('mousedown', handler)
  }, [])

  return (
    <div className="relative" ref={ref}>
      <button
        onClick={() => setOpen((o) => !o)}
        className="relative p-2 rounded-lg hover:bg-gray-100 transition"
        title="Notificações"
      >
        {naoLidas > 0
          ? <BellRing className="h-5 w-5 text-blue-600" />
          : <Bell className="h-5 w-5 text-gray-500" />
        }
        {naoLidas > 0 && (
          <span className="absolute -top-0.5 -right-0.5 h-4 w-4 rounded-full bg-red-500 text-white
                           text-[10px] font-bold flex items-center justify-center">
            {naoLidas > 9 ? '9+' : naoLidas}
          </span>
        )}
      </button>

      {open && (
        <div className="absolute right-0 top-10 w-80 bg-white rounded-xl shadow-xl border border-gray-100 z-50">
          <div className="flex items-center justify-between px-4 py-3 border-b border-gray-100">
            <span className="font-semibold text-sm text-gray-900">Notificações</span>
            {naoLidas > 0 && (
              <button
                onClick={onMarcarTodasLidas}
                className="flex items-center gap-1 text-xs text-blue-600 hover:text-blue-800"
              >
                <CheckCheck className="h-3.5 w-3.5" />
                Marcar todas como lidas
              </button>
            )}
          </div>

          <div className="max-h-80 overflow-y-auto divide-y divide-gray-50">
            {notificacoes.length === 0 ? (
              <div className="py-8 text-center text-sm text-gray-400">Nenhuma notificação</div>
            ) : (
              notificacoes.map((n, i) => (
                <div
                  key={n.evolucaoId ?? i}
                  className={`px-4 py-3 hover:bg-gray-50 cursor-pointer transition
                    ${!n.lida ? 'bg-blue-50/40' : ''}`}
                  onClick={() => {
                    n.pacienteId && navigate(`/pacientes/${n.pacienteId}`)
                    setOpen(false)
                  }}
                >
                  <div className="flex items-start gap-2">
                    <div className="mt-0.5">{NIVEL_ICON[n.nivel] ?? NIVEL_ICON.INFO}</div>
                    <div className="flex-1 min-w-0">
                      <p className="text-xs font-medium text-gray-900 truncate">{n.titulo}</p>
                      <p className="text-xs text-gray-600 mt-0.5 line-clamp-2">{n.mensagem}</p>
                      <p className="text-[11px] text-gray-400 mt-1">
                        {n.timestamp
                          ? format(new Date(n.timestamp), "dd/MM 'às' HH:mm", { locale: ptBR })
                          : ''}
                      </p>
                    </div>
                    {!n.lida && <div className="h-2 w-2 rounded-full bg-blue-500 mt-1 flex-shrink-0" />}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  )
}
