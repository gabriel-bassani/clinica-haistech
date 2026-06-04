import api from './api'

export const pacientesService = {
  listar: (params) =>
    api.get('/api/pacientes', { params }).then((r) => r.data),

  buscarPorId: (id) =>
    api.get(`/api/pacientes/${id}`).then((r) => r.data),

  criar: (data) =>
    api.post('/api/pacientes', data).then((r) => r.data),

  atualizar: (id, data) =>
    api.put(`/api/pacientes/${id}`, data).then((r) => r.data),

  excluir: (id) =>
    api.delete(`/api/pacientes/${id}`).then((r) => r.data),
}

export const evolucoesService = {
  listar: (pacienteId, params) =>
    api.get(`/api/pacientes/${pacienteId}/evolucoes`, { params }).then((r) => r.data),

  historico: (pacienteId) =>
    api.get(`/api/pacientes/${pacienteId}/evolucoes/historico`).then((r) => r.data),

  criar: (pacienteId, data) =>
    api.post(`/api/pacientes/${pacienteId}/evolucoes`, data).then((r) => r.data),
}

export const notificacoesService = {
  recentes: () =>
    api.get('/api/notificacoes/recentes').then((r) => r.data),

  contagem: () =>
    api.get('/api/notificacoes/contagem').then((r) => r.data),

  marcarComoLida: (id) =>
    api.patch(`/api/notificacoes/${id}/lida`).then((r) => r.data),

  marcarTodasComoLidas: () =>
    api.patch('/api/notificacoes/marcar-todas-lidas').then((r) => r.data),
}
