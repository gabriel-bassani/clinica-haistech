import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.response.use(
  (res) => res,
  (err) => {
    const msg =
      err.response?.data?.mensagem ||
      err.response?.data?.message ||
      'Erro inesperado. Tente novamente.'
    return Promise.reject(new Error(msg))
  }
)

export default api
