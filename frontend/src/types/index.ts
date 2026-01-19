// API Response types
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}

// Store types
export interface Store {
  id: number
  name: string
  code: string
  address: string
  status: 'active' | 'inactive'
  createdAt: string
}

// Category types
export interface Category {
  id: number
  name: string
  code: string
  parentId: number | null
  level: number
  children?: Category[]
}

// Dashboard types
export interface Dashboard {
  id: number
  name: string
  description: string
  createdAt: string
  updatedAt: string
  widgets: Widget[]
}

export interface Widget {
  id: string
  type: WidgetType
  title: string
  x: number
  y: number
  width: number
  height: number
  config: WidgetConfig
}

export type WidgetType = 'line' | 'bar' | 'pie' | 'table' | 'card' | 'gauge'

export interface WidgetConfig {
  dataSource?: string
  chartOptions?: Record<string, unknown>
  filters?: Record<string, unknown>
}

// Menu types
export interface MenuItem {
  id: number
  name: string
  icon?: string
  path?: string
  children?: MenuItem[]
}
