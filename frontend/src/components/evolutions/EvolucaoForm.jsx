import { useForm } from 'react-hook-form'
import { FormField } from '../ui/FormField'
import { Spinner } from '../ui/Spinner'

const TIPOS = [
  { value: 'CONSULTA', label: 'Consulta' },
  { value: 'EXAME', label: 'Exame' },
  { value: 'PROCEDIMENTO', label: 'Procedimento' },
  { value: 'RETORNO', label: 'Retorno' },
  { value: 'EMERGENCIA', label: 'Emergência' },
  { value: 'OUTRO', label: 'Outro' },
]

export function EvolucaoForm({ onSubmit, isLoading }) {
  const { register, handleSubmit, reset, formState: { errors } } = useForm({
    defaultValues: { tipo: 'CONSULTA' }
  })

  const onValid = (data) => {
    onSubmit(data)
    reset()
  }

  return (
    <form onSubmit={handleSubmit(onValid)} className="space-y-4">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div className="sm:col-span-2">
          <FormField label="Título" required error={errors.titulo?.message}>
            <input
              className={`input ${errors.titulo ? 'input-error' : ''}`}
              placeholder="Ex: Consulta de rotina, Resultado de exame..."
              {...register('titulo', { required: 'Título é obrigatório' })}
            />
          </FormField>
        </div>

        <FormField label="Tipo" error={errors.tipo?.message}>
          <select className="input" {...register('tipo')}>
            {TIPOS.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
          </select>
        </FormField>

        <FormField label="Profissional responsável" error={errors.profissionalResponsavel?.message}>
          <input
            className="input"
            placeholder="Dr. João Silva"
            {...register('profissionalResponsavel')}
          />
        </FormField>

        <div className="sm:col-span-2">
          <FormField label="Descrição" required error={errors.descricao?.message}>
            <textarea
              className={`input resize-none h-28 ${errors.descricao ? 'input-error' : ''}`}
              placeholder="Descreva o atendimento, observações clínicas, diagnóstico..."
              {...register('descricao', {
                required: 'Descrição é obrigatória',
                minLength: { value: 10, message: 'Mínimo 10 caracteres' },
              })}
            />
          </FormField>
        </div>

        <div className="sm:col-span-2">
          <FormField label="Prescrição / Conduta" error={errors.prescricao?.message}>
            <textarea
              className="input resize-none h-20"
              placeholder="Medicamentos, orientações, retorno..."
              {...register('prescricao')}
            />
          </FormField>
        </div>
      </div>

      <div className="flex justify-end pt-2">
        <button type="submit" className="btn-primary" disabled={isLoading}>
          {isLoading && <Spinner size="sm" />}
          {isLoading ? 'Salvando...' : 'Registrar evolução'}
        </button>
      </div>
    </form>
  )
}
