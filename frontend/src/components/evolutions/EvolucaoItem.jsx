import { format } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { Stethoscope, FlaskConical, Syringe, RefreshCw, AlertTriangle, MoreHorizontal, Sparkles } from 'lucide-react'

const TIPO_CONFIG = {
  CONSULTA:     { label: 'Consulta',     icon: Stethoscope,   color: 'blue' },
  EXAME:        { label: 'Exame',        icon: FlaskConical,  color: 'purple' },
  PROCEDIMENTO: { label: 'Procedimento', icon: Syringe,       color: 'teal' },
  RETORNO:      { label: 'Retorno',      icon: RefreshCw,     color: 'green' },
  EMERGENCIA:   { label: 'Emergência',   icon: AlertTriangle, color: 'red' },
  OUTRO:        { label: 'Outro',        icon: MoreHorizontal,color: 'gray' },
}

const COLOR = {
  blue:   'bg-blue-50 text-blue-700 border-blue-200',
  purple: 'bg-purple-50 text-purple-700 border-purple-200',
  teal:   'bg-teal-50 text-teal-700 border-teal-200',
  green:  'bg-green-50 text-green-700 border-green-200',
  red:    'bg-red-50 text-red-700 border-red-200',
  gray:   'bg-gray-50 text-gray-700 border-gray-200',
}

export function EvolucaoItem({ evolucao }) {
  const config = TIPO_CONFIG[evolucao.tipo] ?? TIPO_CONFIG.OUTRO
  const Icon = config.icon

  return (
    <div className="relative pl-8">
      <div className="absolute left-3 top-5 bottom-0 w-px bg-gray-200" />

      <div className={`absolute left-0 top-1 h-6 w-6 rounded-full border flex items-center justify-center ${COLOR[config.color]}`}>
        <Icon className="h-3 w-3" />
      </div>

      <div className="card mb-4">
        <div className="flex items-start justify-between gap-4 flex-wrap">
          <div>
            <h4 className="font-semibold text-gray-900">{evolucao.titulo}</h4>
            <div className="flex flex-wrap items-center gap-2 mt-1">
              <span className={`badge text-xs border ${COLOR[config.color]}`}>{config.label}</span>
              {evolucao.profissionalResponsavel && (
                <span className="text-xs text-gray-500">· {evolucao.profissionalResponsavel}</span>
              )}
            </div>
          </div>
          <time className="text-xs text-gray-400 whitespace-nowrap">
            {format(new Date(evolucao.criadoEm), "dd/MM/yyyy 'às' HH:mm", { locale: ptBR })}
          </time>
        </div>

        <p className="mt-3 text-sm text-gray-700 whitespace-pre-wrap">{evolucao.descricao}</p>

        {evolucao.prescricao && (
          <div className="mt-3 p-3 bg-amber-50 border border-amber-100 rounded-lg">
            <p className="text-xs font-medium text-amber-800 mb-1">Prescrição / Conduta</p>
            <p className="text-sm text-amber-900 whitespace-pre-wrap">{evolucao.prescricao}</p>
          </div>
        )}

        {evolucao.resumoIa && (
          <div className="mt-3 p-3 bg-violet-50 border border-violet-100 rounded-lg flex gap-2">
            <Sparkles className="h-4 w-4 text-violet-500 flex-shrink-0 mt-0.5" />
            <div>
              <p className="text-xs font-medium text-violet-800 mb-1">Resumo gerado por IA</p>
              <p className="text-sm text-violet-900">{evolucao.resumoIa}</p>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
