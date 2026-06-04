import { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, Plus, Sparkles, User, Droplets, Phone, Mail, AlertCircle } from 'lucide-react'
import toast from 'react-hot-toast'
import { pacientesService, evolucoesService } from '../services/clinicaService'
import { EvolucaoForm } from '../components/evolutions/EvolucaoForm'
import { EvolucaoItem } from '../components/evolutions/EvolucaoItem'
import { Modal } from '../components/ui/Modal'
import { EmptyState } from '../components/ui/EmptyState'
import { Spinner } from '../components/ui/Spinner'
import api from '../services/api'

export default function PacienteDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const qc = useQueryClient()
  const [modalEvolucao, setModalEvolucao] = useState(false)
  const [resumoIa, setResumoIa] = useState(null)
  const [gerandoResumo, setGerandoResumo] = useState(false)

  const { data: paciente, isLoading: loadingPaciente } = useQuery({
    queryKey: ['paciente', id],
    queryFn: () => pacientesService.buscarPorId(id),
  })

  const { data: historico, isLoading: loadingHistorico } = useQuery({
    queryKey: ['historico', id],
    queryFn: () => evolucoesService.historico(id),
  })

  const criarEvolucaoMutation = useMutation({
    mutationFn: (data) => evolucoesService.criar(id, data),
    onSuccess: () => {
      qc.invalidateQueries(['historico', id])
      qc.invalidateQueries(['paciente', id])
      setModalEvolucao(false)
      toast.success('Evolução registrada! Notificação enviada.')
    },
    onError: (e) => toast.error(e.message),
  })

  const gerarResumoIa = async () => {
    setGerandoResumo(true)
    try {
      const { data } = await api.post(`/api/pacientes/${id}/resumo-ia`)
      setResumoIa(data.resumo)
    } catch (e) {
      toast.error(e.message ?? 'Erro ao gerar resumo com IA')
    } finally {
      setGerandoResumo(false)
    }
  }

  if (loadingPaciente) {
    return <div className="flex justify-center py-20"><Spinner size="lg" /></div>
  }

  if (!paciente) return null

  return (
    <div className="max-w-3xl mx-auto">
      <button
        onClick={() => navigate('/pacientes')}
        className="flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-800 mb-6 transition"
      >
        <ArrowLeft className="h-4 w-4" />
        Voltar para pacientes
      </button>

      <div className="card mb-6">
        <div className="flex items-start gap-4">
          <div className="h-14 w-14 rounded-full bg-blue-100 flex items-center justify-center flex-shrink-0">
            <User className="h-7 w-7 text-blue-600" />
          </div>
          <div className="flex-1 min-w-0">
            <h1 className="text-xl font-bold text-gray-900">{paciente.nome}</h1>
            <p className="text-sm text-gray-500">{paciente.idade} anos · CPF {paciente.cpf}</p>

            <div className="flex flex-wrap gap-x-5 gap-y-1.5 mt-3">
              {paciente.tipoSanguineo && (
                <span className="flex items-center gap-1.5 text-sm text-gray-600">
                  <Droplets className="h-4 w-4 text-red-400" /> {paciente.tipoSanguineo}
                </span>
              )}
              {paciente.email && (
                <span className="flex items-center gap-1.5 text-sm text-gray-600">
                  <Mail className="h-4 w-4" /> {paciente.email}
                </span>
              )}
              {paciente.telefone && (
                <span className="flex items-center gap-1.5 text-sm text-gray-600">
                  <Phone className="h-4 w-4" /> {paciente.telefone}
                </span>
              )}
            </div>

            {paciente.alergias && (
              <div className="flex items-start gap-1.5 mt-3 text-sm text-amber-800 bg-amber-50 px-3 py-2 rounded-lg">
                <AlertCircle className="h-4 w-4 flex-shrink-0 mt-0.5" />
                <span><strong>Alergias:</strong> {paciente.alergias}</span>
              </div>
            )}
          </div>
        </div>
      </div>

      {resumoIa && (
        <div className="card mb-6 border-violet-200 bg-violet-50">
          <div className="flex items-start gap-2">
            <Sparkles className="h-5 w-5 text-violet-600 flex-shrink-0 mt-0.5" />
            <div>
              <p className="font-semibold text-violet-900 text-sm mb-1">Resumo clínico gerado por IA</p>
              <p className="text-sm text-violet-800 whitespace-pre-wrap">{resumoIa}</p>
            </div>
          </div>
        </div>
      )}

      <div className="flex flex-wrap gap-3 mb-6">
        <button className="btn-primary" onClick={() => setModalEvolucao(true)}>
          <Plus className="h-4 w-4" />
          Nova evolução
        </button>
        <button
          className="btn-secondary"
          onClick={gerarResumoIa}
          disabled={gerandoResumo || !historico?.length}
          title={!historico?.length ? 'Nenhuma evolução para resumir' : ''}
        >
          {gerandoResumo ? <Spinner size="sm" /> : <Sparkles className="h-4 w-4" />}
          {gerandoResumo ? 'Gerando...' : 'Resumo com IA'}
        </button>
      </div>

      <h2 className="font-semibold text-gray-900 mb-4">
        Histórico clínico
        {historico?.length > 0 && (
          <span className="ml-2 text-sm font-normal text-gray-400">
            ({historico.length} registro(s))
          </span>
        )}
      </h2>

      {loadingHistorico ? (
        <div className="flex justify-center py-10"><Spinner /></div>
      ) : historico?.length === 0 ? (
        <EmptyState
          title="Nenhuma evolução registrada"
          description="Clique em 'Nova evolução' para registrar o primeiro atendimento."
        />
      ) : (
        <div>
          {historico.map((e) => <EvolucaoItem key={e.id} evolucao={e} />)}
        </div>
      )}

      <Modal
        isOpen={modalEvolucao}
        onClose={() => setModalEvolucao(false)}
        title="Nova evolução clínica"
        size="lg"
      >
        <EvolucaoForm
          onSubmit={criarEvolucaoMutation.mutate}
          isLoading={criarEvolucaoMutation.isPending}
        />
      </Modal>
    </div>
  )
}
