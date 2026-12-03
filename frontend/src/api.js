import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000
})

http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      ElMessage.error(body.message || 'Request failed')
      return Promise.reject(new Error(body.message))
    }
    return body?.data
  },
  (err) => {
    const msg = err.response?.data?.message || err.message || 'Network error'
    ElMessage.error(msg)
    return Promise.reject(err)
  }
)

export const api = {
  dashboard: () => http.get('/dashboard'),
  meta: () => http.get('/meta'),
  assets: (params) => http.get('/assets', { params }),
  createAsset: (data) => http.post('/assets', data),
  updateAsset: (id, data) => http.put(`/assets/${id}`, data),
  deleteAsset: (id) => http.delete(`/assets/${id}`),
  accounts: () => http.get('/accounts'),
  accountSummaries: () => http.get('/accounts/summaries'),
  createAccount: (data) => http.post('/accounts', data),
  updateAccount: (id, data) => http.put(`/accounts/${id}`, data),
  deleteAccount: (id) => http.delete(`/accounts/${id}`),
  transactions: (params) => http.get('/transactions', { params }),
  createTransaction: (data) => http.post('/transactions', data),
  updateTransaction: (id, data) => http.put(`/transactions/${id}`, data),
  deleteTransaction: (id) => http.delete(`/transactions/${id}`),
  holdings: (params) => http.get('/holdings', { params }),
  rebuildHoldings: () => http.post('/holdings/rebuild'),
  prices: (params) => http.get('/prices', { params }),
  createPrice: (data) => http.post('/prices', data),
  updatePrice: (id, data) => http.put(`/prices/${id}`, data),
  deletePrice: (id) => http.delete(`/prices/${id}`)
}

export function money(n, digits = 2) {
  if (n == null || Number.isNaN(n)) return '-'
  return Number(n).toLocaleString('en-HK', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits
  })
}
