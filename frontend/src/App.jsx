import { Routes, Route } from 'react-router-dom'
import Layout from './pages/Layout'
import DashboardPage from './pages/DashboardPage'
import PacientesPage from './pages/PacientesPage'
import PacienteDetailPage from './pages/PacienteDetailPage'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<DashboardPage />} />
        <Route path="pacientes" element={<PacientesPage />} />
        <Route path="pacientes/:id" element={<PacienteDetailPage />} />
      </Route>
    </Routes>
  )
}
