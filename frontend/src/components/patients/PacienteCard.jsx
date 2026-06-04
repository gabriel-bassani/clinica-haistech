import { User, Phone, Mail, Droplets, ClipboardList, Pencil, Trash2 } from 'lucide-react'
import { useNavigate } from 'react-router-dom'

export function PacienteCard({ paciente, onEdit, onDelete }) {
  const navigate = useNavigate()

  return (
    <div
      className="card hover:shadow-md transition-shadow cursor-pointer group"
      onClick={() => navigate(`/pacientes/${paciente.id}`)}
    >
      <div className="flex items-start justify-between">
        <div className="flex items-center gap-3">
          <div className="h-10 w-10 rounded-full bg-blue-100 flex items-center justify-center flex-shrink-0">
            <User className="h-5 w-5 text-blue-600" />
          </div>
          <div>
            <h3 className="font-semibold text-gray-900 group-hover:text-blue-600 transition-colors">
              {paciente.nome}
            </h3>
            <p className="text-xs text-gray-500">
              {paciente.idade} anos · CPF {paciente.cpf.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4')}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity"
          onClick={(e) => e.stopPropagation()}>
          <button
            className="p-1.5 rounded-lg hover:bg-blue-50 text-gray-400 hover:text-blue-600 transition"
            onClick={() => onEdit(paciente)}
            title="Editar"
          >
            <Pencil className="h-4 w-4" />
          </button>
          <button
            className="p-1.5 rounded-lg hover:bg-red-50 text-gray-400 hover:text-red-600 transition"
            onClick={() => onDelete(paciente)}
            title="Excluir"
          >
            <Trash2 className="h-4 w-4" />
          </button>
        </div>
      </div>

      <div className="mt-3 flex flex-wrap gap-x-4 gap-y-1">
        {paciente.email && (
          <span className="flex items-center gap-1 text-xs text-gray-500">
            <Mail className="h-3 w-3" /> {paciente.email}
          </span>
        )}
        {paciente.telefone && (
          <span className="flex items-center gap-1 text-xs text-gray-500">
            <Phone className="h-3 w-3" /> {paciente.telefone}
          </span>
        )}
        {paciente.tipoSanguineo && (
          <span className="flex items-center gap-1 text-xs text-gray-500">
            <Droplets className="h-3 w-3 text-red-400" /> {paciente.tipoSanguineo}
          </span>
        )}
      </div>

      <div className="mt-3 pt-3 border-t border-gray-50 flex items-center gap-1 text-xs text-gray-400">
        <ClipboardList className="h-3.5 w-3.5" />
        {paciente.totalEvolucoes ?? 0} evolução(ões) clínica(s)
      </div>
    </div>
  )
}
