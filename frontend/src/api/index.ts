import { get, post, put, del } from '@/utils/request'
import type { Store, Category, Dashboard } from '@/types'

// Store API
export const storeApi = {
  getList: () => get<Store[]>('/stores'),
  getById: (id: number) => get<Store>(`/stores/${id}`),
  create: (data: Partial<Store>) => post<Store>('/stores', data),
  update: (id: number, data: Partial<Store>) => put<Store>(`/stores/${id}`, data),
  delete: (id: number) => del(`/stores/${id}`),
}

// Category API
export const categoryApi = {
  getList: () => get<Category[]>('/categories'),
  getTree: () => get<Category[]>('/categories/tree'),
  getById: (id: number) => get<Category>(`/categories/${id}`),
  create: (data: Partial<Category>) => post<Category>('/categories', data),
  update: (id: number, data: Partial<Category>) => put<Category>(`/categories/${id}`, data),
  delete: (id: number) => del(`/categories/${id}`),
}

// Dashboard API
export const dashboardApi = {
  getList: () => get<Dashboard[]>('/dashboards'),
  getById: (id: number) => get<Dashboard>(`/dashboards/${id}`),
  create: (data: Partial<Dashboard>) => post<Dashboard>('/dashboards', data),
  update: (id: number, data: Partial<Dashboard>) => put<Dashboard>(`/dashboards/${id}`, data),
  delete: (id: number) => del(`/dashboards/${id}`),
}
