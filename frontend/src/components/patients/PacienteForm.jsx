import { useForm } from 'react-hook-form'
import { FormField } from '../ui/FormField'
import { Spinner } from '../ui/Spinner'

const TIPOS_SANGUINEOS = ['A_POS','A_NEG','B_POS','B_NEG','AB_POS','AB_NEG','O_POS','O_NEG']
const LABEL_TIPO = { A_POS:'A+', A_NEG:'A-', B_POS:'B+', B_NEG:'B-', AB_POS:'AB+', AB_NEG:'AB-', O_POS:'O+', O_NEG:'O-' }

export function PacienteForm({ defaultValues, onSubmit, isLoading }) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ defaultValues })

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div className="sm:col-span-2">
          <FormField label="Nome completo" required error={errors.nome?.message}>
            <input
              className={`input ${errors.nome ? 'input-error' : ''}`}
              placeholder="Ex: Maria da Silva"
              {...register('nome', {
                required: 'Nome é obrigatório',
                minLength: { value: 2, message: 'Mínimo 2 caracteres' },
              })}
            />
          </FormField>
        </div>

        <FormField label="CPF" required error={errors.cpf?.message} hint="Somente números (11 dígitos)">
          <input
            className={`input ${errors.cpf ? 'input-error' : ''}`}
            placeholder="12345678901"
            maxLength={11}
            {...register('cpf', {
              required: 'CPF é obrigatório',
              pattern: { value: /^\d{11}$/, message: 'CPF deve ter 11 dígitos numéricos' },
            })}
          />
        </FormField>

        <FormField label="Data de nascimento" required error={errors.dataNascimento?.message}>
          <input
            type="date"
            className={`input ${errors.dataNascimento ? 'input-error' : ''}`}
            max={new Date().toISOString().split('T')[0]}
            {...register('dataNascimento', { required: 'Data de nascimento é obrigatória' })}
          />
        </FormField>

        <FormField label="E-mail" error={errors.email?.message}>
          <input
            type="email"
            className={`input ${errors.email ? 'input-error' : ''}`}
            placeholder="maria@email.com"
            {...register('email', {
              pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'E-mail inválido' },
            })}
          />
        </FormField>

        <FormField label="Telefone" error={errors.telefone?.message} hint="10 ou 11 dígitos">
          <input
            className={`input ${errors.telefone ? 'input-error' : ''}`}
            placeholder="85999998888"
            maxLength={11}
            {...register('telefone', {
              pattern: { value: /^\d{10,11}$/, message: 'Telefone inválido' },
            })}
          />
        </FormField>

        <FormField label="Tipo sanguíneo" error={errors.tipoSanguineo?.message}>
          <select className="input" {...register('tipoSanguineo')}>
            <option value="">Não informado</option>
            {TIPOS_SANGUINEOS.map((t) => (
              <option key={t} value={t}>{LABEL_TIPO[t]}</option>
            ))}
          </select>
        </FormField>

        <div className="sm:col-span-2">
          <FormField label="Endereço" error={errors.endereco?.message}>
            <input
              className={`input ${errors.endereco ? 'input-error' : ''}`}
              placeholder="Rua, número, bairro, cidade"
              {...register('endereco')}
            />
          </FormField>
        </div>

        <div className="sm:col-span-2">
          <FormField label="Alergias conhecidas" error={errors.alergias?.message}>
            <textarea
              className={`input resize-none h-20 ${errors.alergias ? 'input-error' : ''}`}
              placeholder="Ex: Penicilina, dipirona..."
              {...register('alergias')}
            />
          </FormField>
        </div>
      </div>

      <div className="flex justify-end gap-3 pt-2">
        <button type="submit" className="btn-primary" disabled={isLoading}>
          {isLoading && <Spinner size="sm" />}
          {isLoading ? 'Salvando...' : 'Salvar paciente'}
        </button>
      </div>
    </form>
  )
}
