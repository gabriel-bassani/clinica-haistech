import { useQuery } from '@tanstack/react-query'
import { Users, ClipboardList, Bell, Activity } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { pacientesService, notificacoesService } from '../services/clinicaService'
import { Spinner } from '../components/ui/Spinner'
import { format } from 'date-fns'
import { ptBR } from 'date-fns/locale'

function StatCard({ label, value, icon: Icon, color, onClick }) {
  const colors = {
    blue:   'bg-blue-50 text-blue-600',
    green:  'bg-green-50 text-green-600',
    purple: 'bg-purple-50 text-purple-600',
    amber:  'bg-amber-50 text-amber-600',
  }
  return (
    <div
      className={`card flex items-center gap-4 ${onClick ? 'cursor-pointer hover:shadow-md transition' : ''}`}
      onClick={onClick}
    >
      <div className={`p-3 rounded-xl ${colors[color]}`}>
        <Icon className="h-6 w-6" />
      </div>
      <div>
        <p className="text-2xl font-bold text-gray-900">{value ?? '—'}</p>
        <p className="text-sm text-gray-500">{label}</p>
      </div>
    </div>
  )
}

export default function DashboardPage() {
  const navigate = useNavigate()

  const { data: pacientes, isLoading: loadingP } = useQuery({
    queryKey: ['pacientes', '', 0],
    queryFn: () => pacientesService.listar({ page: 0, size: 5 }),
  })

  const { data: notificacoes, isLoading: loadingN } = useQuery({
    queryKey: ['notificacoes-recentes'],
    queryFn: notificacoesService.recentes,
    refetchInterval: 30_000,
  })

  return (
    <div>
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-sm text-gray-500 mt-0.5">Visão geral do sistema</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <StatCard
          label="Total de pacientes"
          value={loadingP ? '...' : pacientes?.totalElements}
          icon={Users}
          color="blue"
          onClick={() => navigate('/pacientes')}
        />
        <StatCard
          label="Notificações"
          value={loadingN ? '...' : notificacoes?.length}
          icon={Bell}
          color="amber"
        />
        <StatCard label="Registros hoje" value="—" icon={ClipboardList} color="green" />
        <StatCard label="Sistema" value="Online" icon={Activity} color="purple" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-semibold text-gray-900">Pacientes recentes</h2>
            <button
              onClick={() => navigate('/pacientes')}
              className="text-sm text-blue-600 hover:text-blue-800"
            >Ver todos</button>
          </div>
          {loadingP ? (
            <div className="flex justify-center py-6"><Spinner /></div>
          ) : (
            <ul className="divide-y divide-gray-50">
              {pacientes?.content?.map((p) => (
                <li
                  key={p.id}
                  className="py-3 flex items-center justify-between cursor-pointer hover:bg-gray-50 -mx-2 px-2 rounded-lg transition"
                  onClick={() => navigate(`/pacientes/${p.id}`)}
                >
                  <div>
                    <p className="text-sm font-medium text-gray-900">{p.nome}</p>
                    <p className="text-xs text-gray-500">{p.idade} anos</p>
                  </div>
                  <span className="text-xs text-gray-400">{p.totalEvolucoes} evolução(ões)</span>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="card">
          <h2 className="font-semibold text-gray-900 mb-4">Notificações recentes</h2>
          {loadingN ? (
            <div className="flex justify-center py-6"><Spinner /></div>
          ) : notificacoes?.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-6">Nenhuma notificação ainda.</p>
          ) : (
            <ul className="divide-y divide-gray-50">
              {notificacoes?.slice(0, 5).map((n) => (
                <li key={n.id} className="py-3">
                  <p className="text-sm font-medium text-gray-900">{n.titulo}</p>
                  <p className="text-xs text-gray-500 mt-0.5">{n.mensagem}</p>
                  <p className="text-xs text-gray-400 mt-1">
                    {format(new Date(n.criadoEm), "dd/MM/yyyy 'às' HH:mm", { locale: ptBR })}
                  </p>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </div>
  )
}
