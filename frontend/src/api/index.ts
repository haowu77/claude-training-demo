import { get, post, put, del } from '@/utils/request'
import type {
  Store,
  Category,
  Dashboard,
  Widget,
  ComponentConfig,
  ChannelInfo,
  ShelfInfo,
  TempLayerInfo,
  ShelfLifeInfo,
  MetricCategory
} from '@/types'
import type { DashboardGroup } from '@/stores/dashboard'

// ========== Store API ==========
export const storeApi = {
  getList: () => get<Store[]>('/store/list'),
  getById: (id: number) => get<Store>(`/store/${id}`),
  create: (data: Partial<Store>) => post<Store>('/store', data),
  update: (id: number, data: Partial<Store>) => put<Store>(`/store/${id}`, data),
  delete: (id: number) => del(`/store/${id}`),
}

// ========== Category API ==========
export const categoryApi = {
  getList: () => get<Category[]>('/category/list'),
  getTree: () => get<Category[]>('/category/tree'),
  getById: (id: number) => get<Category>(`/category/${id}`),
  create: (data: Partial<Category>) => post<Category>('/category', data),
  update: (id: number, data: Partial<Category>) => put<Category>(`/category/${id}`, data),
  delete: (id: number) => del(`/category/${id}`),
}

// ========== Dashboard API ==========
export interface CreateDashboardDTO {
  name: string
  description?: string
}

export interface UpdateDashboardDTO {
  name?: string
  description?: string
}

export interface LayoutConfig {
  widgets: Array<{
    id: string
    x: number
    y: number
    width: number
    height: number
  }>
}

export const dashboardApi = {
  // Dashboard CRUD
  getList: () => get<Dashboard[]>('/dashboard/list'),
  getById: (id: number) => get<Dashboard>(`/dashboard/${id}`),
  getDetail: (id: number) => get<Dashboard>(`/dashboard/${id}/detail`),
  create: (data: CreateDashboardDTO) => post<Dashboard>('/dashboard', data),
  update: (id: number, data: UpdateDashboardDTO) => put<Dashboard>(`/dashboard/${id}`, data),
  delete: (id: number) => del<boolean>(`/dashboard/${id}`),
  saveLayout: (id: number, layout: LayoutConfig) => put<Dashboard>(`/dashboard/${id}/layout`, layout),
  getPage: (pageNum: number, pageSize: number) =>
    get<{ total: number; list: Dashboard[] }>(`/dashboard/page?pageNum=${pageNum}&pageSize=${pageSize}`),
  getCount: () => get<number>('/dashboard/count'),
}

// ========== Dashboard Group API ==========
export const dashboardGroupApi = {
  getList: () => get<DashboardGroup[]>('/dashboard/groups'),
  create: (name: string) => post<DashboardGroup>('/dashboard/groups', { name }),
  update: (id: number, name: string) => put<DashboardGroup>(`/dashboard/groups/${id}`, { name }),
  delete: (id: number) => del(`/dashboard/groups/${id}`),
  addDashboard: (groupId: number, dashboardId: number) =>
    post(`/dashboard/groups/${groupId}/dashboards/${dashboardId}`, {}),
  removeDashboard: (groupId: number, dashboardId: number) =>
    del(`/dashboard/groups/${groupId}/dashboards/${dashboardId}`),
}

// ========== Component API ==========
export interface ComponentCreateDTO {
  dashboardId: number
  name: string
  type: string
  groupId?: number
  positionX?: number
  positionY?: number
  width?: number
  height?: number
  queryConfig?: Record<string, unknown>
  styleConfig?: Record<string, unknown>
  componentConfig?: ComponentConfig
}

export interface ComponentUpdateDTO {
  name?: string
  type?: string
  groupId?: number
  positionX?: number
  positionY?: number
  width?: number
  height?: number
  queryConfig?: Record<string, unknown>
  styleConfig?: Record<string, unknown>
  componentConfig?: ComponentConfig
}

export interface ComponentDTO {
  id: number
  dashboardId: number
  groupId?: number
  name: string
  type: string
  positionX: number
  positionY: number
  width: number
  height: number
  sortOrder: number
  queryConfig?: Record<string, unknown>
  styleConfig?: Record<string, unknown>
  componentConfig?: ComponentConfig
  createdAt: string
  updatedAt: string
}

export const componentApi = {
  // Component CRUD
  create: (data: ComponentCreateDTO) => post<ComponentDTO>('/component', data),
  getById: (id: number) => get<ComponentDTO>(`/component/${id}`),
  update: (id: number, data: ComponentUpdateDTO) => put<ComponentDTO>(`/component/${id}`, data),
  delete: (id: number) => del<boolean>(`/component/${id}`),

  // List components
  listByDashboard: (dashboardId: number) => get<ComponentDTO[]>(`/component/dashboard/${dashboardId}`),
  listByGroup: (groupId: number) => get<ComponentDTO[]>(`/component/group/${groupId}`),

  // Component data
  getData: (id: number) => get<Record<string, unknown>>(`/component/${id}/data`),

  // Batch operations
  batchUpdatePositions: (positions: Array<{
    id: number
    positionX: number
    positionY: number
    width: number
    height: number
  }>) => put<boolean>('/component/positions', positions),

  // Copy component
  copy: (id: number, targetDashboardId: number) =>
    post<ComponentDTO>(`/component/${id}/copy?targetDashboardId=${targetDashboardId}`, {}),
}

// ========== Base Data API ==========
export const baseDataApi = {
  // Channels
  getChannels: () => get<ChannelInfo[]>('/base/channels'),

  // Shelves
  getShelves: () => get<ShelfInfo[]>('/base/shelves'),

  // Temperature layers
  getTempLayers: () => get<TempLayerInfo[]>('/base/temp-layers'),

  // Shelf life ranges
  getShelfLifeRanges: () => get<ShelfLifeInfo[]>('/base/shelf-life-ranges'),

  // Metrics config
  getMetricsConfig: () => get<MetricCategory[]>('/base/metrics-config'),

  // Load all base data at once
  getAll: () => get<{
    channels: ChannelInfo[]
    shelves: ShelfInfo[]
    tempLayers: TempLayerInfo[]
    shelfLifeRanges: ShelfLifeInfo[]
    metricsConfig: MetricCategory[]
  }>('/base/all'),
}

// ========== Sales Data API ==========
export interface SalesQueryParams {
  storeIds?: number[]
  categoryIds?: number[]
  channels?: string[]
  temperatures?: string[]
  shelfLifes?: string[]
  shelfIds?: number[]
  periodType?: 'day' | 'week' | 'month'
  startDate?: string
  endDate?: string
  calculationType?: 'sum' | 'dailyAvg' | 'storeAvg' | 'storeDailyAvg'
}

export interface MetricsData {
  salesAmount: number
  grossProfit: number
  grossProfitRate: number
  netProfit?: number
  salesQuantity: number
  orderCount?: number
  avgPrice: number
  wasteAmount?: number
  wasteQuantity?: number
  wasteRate?: number
  inventoryCost?: number
  inventoryTurnover?: number
  penetrationRate?: number
  repurchaseRate?: number
  attachRate?: number
  skuCount?: number
}

export interface TimeSeriesData {
  date: string
  metrics: MetricsData
}

export const salesDataApi = {
  // Get metrics for today
  getToday: (params?: SalesQueryParams) => get<MetricsData>('/sales/today', params),

  // Get metrics for a period
  getPeriod: (params: SalesQueryParams) => get<MetricsData>('/sales/period', params),

  // Get time series data
  getTimeSeries: (params: SalesQueryParams) => get<TimeSeriesData[]>('/sales/time-series', params),

  // Get comparison data (e.g., this week vs last week)
  getComparison: (params: SalesQueryParams & { compareWith?: string }) =>
    get<{ current: MetricsData; previous: MetricsData; change: MetricsData }>('/sales/comparison', params),

  // Get breakdown data (for pie charts)
  getBreakdown: (params: SalesQueryParams & { groupBy: string }) =>
    get<Array<{ name: string; value: number; percentage: number }>>('/sales/breakdown', params),
}
