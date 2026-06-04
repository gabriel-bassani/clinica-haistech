import { NavLink, Outlet } from 'react-router-dom'
import { Users, LayoutDashboard, Activity } from 'lucide-react'
import { NotificacaoBell } from '../components/notifications/NotificacaoBell'
import { useNotificacoes } from '../hooks/useNotificacoes'

const NAV = [
  { to: '/',         icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/pacientes', icon: Users,           label: 'Pacientes'  },
]

export default function Layout() {
  const { notificacoes, naoLidas, marcarTodasComoLidas } = useNotificacoes()

  return (
    <div className="min-h-screen flex bg-gray-50">
      <aside className="hidden md:flex flex-col w-56 bg-white border-r border-gray-100 py-6">
        <div className="px-5 mb-8">
          <div className="flex items-center gap-2">
            <Activity className="h-6 w-6 text-blue-600" />
            <span className="font-bold text-gray-900 text-lg">Clínica</span>
          </div>
          <p className="text-xs text-gray-400 mt-0.5">Acompanhamento clínico</p>
        </div>

        <nav className="flex-1 px-3 space-y-1">
          {NAV.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition
                ${isActive
                  ? 'bg-blue-50 text-blue-700'
                  : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
                }`
              }
            >
              <Icon className="h-4 w-4" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="px-5 pt-4 border-t border-gray-100">
          <p className="text-xs text-gray-400">HaisTech © 2024</p>
        </div>
      </aside>

      <div className="flex-1 flex flex-col min-w-0">
        <header className="h-14 bg-white border-b border-gray-100 px-6 flex items-center justify-between">
          <div className="flex items-center gap-2 md:hidden">
            <Activity className="h-5 w-5 text-blue-600" />
            <span className="font-bold text-gray-900">Clínica</span>
          </div>
          <div className="hidden md:block" />

          <NotificacaoBell
            notificacoes={notificacoes}
            naoLidas={naoLidas}
            onMarcarTodasLidas={marcarTodasComoLidas}
          />
        </header>

        <nav className="md:hidden flex border-b border-gray-100 bg-white px-4 gap-1">
          {NAV.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              end={to === '/'}
              className={({ isActive }) =>
                `flex items-center gap-2 px-3 py-3 text-sm font-medium border-b-2 transition
                ${isActive
                  ? 'border-blue-600 text-blue-700'
                  : 'border-transparent text-gray-500 hover:text-gray-700'
                }`
              }
            >
              <Icon className="h-4 w-4" />
              {label}
            </NavLink>
          ))}
        </nav>

        <main className="flex-1 p-6 overflow-auto">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
