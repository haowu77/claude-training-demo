import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '@/types'

// Create axios instance
const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Add token if exists
    const token = localStorage.getItem('token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // Add timestamp to prevent caching
    if (config.method === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now(),
      }
    }

    return config
  },
  (error) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// Response interceptor
service.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const res = response.data

    // Check business status code
    if (res.code !== 200 && res.code !== 0) {
      ElMessage.error(res.message || 'Request failed')

      // Handle specific error codes
      if (res.code === 401) {
        // Unauthorized - clear token and redirect to login
        localStorage.removeItem('token')
        window.location.href = '/login'
      }

      return Promise.reject(new Error(res.message || 'Request failed'))
    }

    return response
  },
  (error) => {
    console.error('Response error:', error)

    // Handle HTTP errors
    let message = 'Network error'
    if (error.response) {
      switch (error.response.status) {
        case 400:
          message = 'Bad request'
          break
        case 401:
          message = 'Unauthorized'
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          message = 'Forbidden'
          break
        case 404:
          message = 'Resource not found'
          break
        case 500:
          message = 'Internal server error'
          break
        default:
          message = error.response.data?.message || 'Unknown error'
      }
    } else if (error.code === 'ECONNABORTED') {
      message = 'Request timeout'
    }

    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// Request methods
export function get<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
  return service.get(url, config).then(res => res.data)
}

export function post<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
  return service.post(url, data, config).then(res => res.data)
}

export function put<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
  return service.put(url, data, config).then(res => res.data)
}

export function del<T = unknown>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
  return service.delete(url, config).then(res => res.data)
}

export default service
