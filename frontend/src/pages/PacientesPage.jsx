import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Search, UserPlus, Users } from 'lucide-react'
import toast from 'react-hot-toast'
import { pacientesService } from '../services/clinicaService'
import { PacienteCard } from '../components/patients/PacienteCard'
import { PacienteForm } from '../components/patients/PacienteForm'
import { Modal } from '../components/ui/Modal'
import { EmptyState } from '../components/ui/EmptyState'
import { Spinner } from '../components/ui/Spinner'

export default function PacientesPage() {
  const qc = useQueryClient()
  const [busca, setBusca] = useState('')
  const [page, setPage] = useState(0)
  const [modalAberto, setModalAberto] = useState(false)
  const [pacienteEditando, setPacienteEditando] = useState(null)
  const [confirmandoExclusao, setConfirmandoExclusao] = useState(null)

  const { data, isLoading } = useQuery({
    queryKey: ['pacientes', busca, page],
    queryFn: () => pacientesService.listar({ busca, page, size: 12 }),
    keepPreviousData: true,
  })

  const criarMutation = useMutation({
    mutationFn: pacientesService.criar,
    onSuccess: () => {
      qc.invalidateQueries(['pacientes'])
      setModalAberto(false)
      toast.success('Paciente cadastrado com sucesso!')
    },
    onError: (e) => toast.error(e.message),
  })

  const editarMutation = useMutation({
    mutationFn: ({ id, data }) => pacientesService.atualizar(id, data),
    onSuccess: () => {
      qc.invalidateQueries(['pacientes'])
      setPacienteEditando(null)
      toast.success('Paciente atualizado!')
    },
    onError: (e) => toast.error(e.message),
  })

  const excluirMutation = useMutation({
    mutationFn: pacientesService.excluir,
    onSuccess: () => {
      qc.invalidateQueries(['pacientes'])
      setConfirmandoExclusao(null)
      toast.success('Paciente excluído.')
    },
    onError: (e) => toast.error(e.message),
  })

  const defaultValuesParaEdicao = pacienteEditando
    ? {
        nome: pacienteEditando.nome,
        cpf: pacienteEditando.cpf,
        dataNascimento: pacienteEditando.dataNascimento,
        email: pacienteEditando.email ?? '',
        telefone: pacienteEditando.telefone ?? '',
        endereco: pacienteEditando.endereco ?? '',
        tipoSanguineo: pacienteEditando.tipoSanguineo
          ? Object.entries({ A_POS:'A+',A_NEG:'A-',B_POS:'B+',B_NEG:'B-',
              AB_POS:'AB+',AB_NEG:'AB-',O_POS:'O+',O_NEG:'O-' })
              .find(([,v]) => v === pacienteEditando.tipoSanguineo)?.[0] ?? ''
          : '',
        alergias: pacienteEditando.alergias ?? '',
      }
    : undefined

  return (
    <div>
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Pacientes</h1>
          <p className="text-sm text-gray-500 mt-0.5">
            {data?.totalElements ?? 0} paciente(s) cadastrado(s)
          </p>
        </div>
        <button className="btn-primary" onClick={() => setModalAberto(true)}>
          <UserPlus className="h-4 w-4" />
          Novo paciente
        </button>
      </div>

      <div className="relative mb-6">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-gray-400" />
        <input
          className="input pl-9"
          placeholder="Buscar por nome, CPF ou e-mail..."
          value={busca}
          onChange={(e) => { setBusca(e.target.value); setPage(0) }}
        />
      </div>

      {isLoading ? (
        <div className="flex justify-center py-20"><Spinner size="lg" /></div>
      ) : data?.content?.length === 0 ? (
        <EmptyState
          icon={Users}
          title="Nenhum paciente encontrado"
          description={busca ? `Nenhum resultado para "${busca}".` : 'Comece cadastrando o primeiro paciente.'}
          action={!busca && (
            <button className="btn-primary" onClick={() => setModalAberto(true)}>
              <UserPlus className="h-4 w-4" /> Cadastrar paciente
            </button>
          )}
        />
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
            {data?.content?.map((p) => (
              <PacienteCard
                key={p.id}
                paciente={p}
                onEdit={setPacienteEditando}
                onDelete={setConfirmandoExclusao}
              />
            ))}
          </div>

          {data?.totalPages > 1 && (
            <div className="flex justify-center items-center gap-2 mt-8">
              <button
                className="btn-secondary btn-sm"
                disabled={data.first}
                onClick={() => setPage((p) => p - 1)}
              >Anterior</button>
              <span className="text-sm text-gray-600">
                Página {data.page + 1} de {data.totalPages}
              </span>
              <button
                className="btn-secondary btn-sm"
                disabled={data.last}
                onClick={() => setPage((p) => p + 1)}
              >Próxima</button>
            </div>
          )}
        </>
      )}

      <Modal isOpen={modalAberto} onClose={() => setModalAberto(false)} title="Novo paciente" size="lg">
        <PacienteForm
          onSubmit={criarMutation.mutate}
          isLoading={criarMutation.isPending}
        />
      </Modal>

      <Modal
        isOpen={!!pacienteEditando}
        onClose={() => setPacienteEditando(null)}
        title="Editar paciente"
        size="lg"
      >
        <PacienteForm
          key={pacienteEditando?.id}
          defaultValues={defaultValuesParaEdicao}
          onSubmit={(data) => editarMutation.mutate({ id: pacienteEditando.id, data })}
          isLoading={editarMutation.isPending}
        />
      </Modal>

      <Modal
        isOpen={!!confirmandoExclusao}
        onClose={() => setConfirmandoExclusao(null)}
        title="Confirmar exclusão"
        size="sm"
      >
        <p className="text-sm text-gray-600">
          Deseja excluir o paciente <strong>{confirmandoExclusao?.nome}</strong>?
          Esta ação não pode ser desfeita e removerá todo o histórico clínico.
        </p>
        <div className="flex justify-end gap-3 mt-6">
          <button className="btn-secondary" onClick={() => setConfirmandoExclusao(null)}>
            Cancelar
          </button>
          <button
            className="btn-danger"
            onClick={() => excluirMutation.mutate(confirmandoExclusao.id)}
            disabled={excluirMutation.isPending}
          >
            {excluirMutation.isPending ? <Spinner size="sm" /> : 'Excluir'}
          </button>
        </div>
      </Modal>
    </div>
  )
}
