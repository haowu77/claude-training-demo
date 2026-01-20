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

export type WidgetType = 'line' | 'bar' | 'pie' | 'table' | 'card' | 'gauge' | 'mixed'

// 饼图占比规则
export type PieChartRule =
  | 'store_vs_all'      // 单店占全店
  | 'delivery_vs_all'   // 外卖占全店
  | 'offline_vs_all'    // 线下占全店
  | 'channel_breakdown' // 渠道构成
  | 'category_vs_all'   // 品类占全店
  | 'shelf_vs_all'      // 陈列分类占比
  | 'temp_vs_all'       // 温层占比
  | 'shelflife_vs_all'  // 保质期占比

// 渠道信息
export interface ChannelInfo {
  id: number
  code: 'all' | 'delivery' | 'offline'
  name: string
}

// 货架/陈列信息
export interface ShelfInfo {
  id: number
  code: string
  name: string
  sortOrder: number
}

// 温层信息
export interface TempLayerInfo {
  id: number
  code: 'normal' | 'cold'
  name: string
}

// 保质期信息
export interface ShelfLifeInfo {
  id: number
  code: 'long' | 'short'
  name: string
  minDays: number
  maxDays: number | null
}

// 指标计算方式
export type CalculationType = 'sum' | 'dailyAvg' | 'storeAvg' | 'storeDailyAvg'

// 指标定义
export interface MetricInfo {
  id: string
  name: string
  unit: string
  category: string
  supportsCalculation: boolean
}

// 指标分类
export interface MetricCategory {
  category: string
  metrics: MetricInfo[]
}

// 商品筛选值
export interface ProductFilterValue {
  channels: string[]
  categories: number[]
  shelves: number[]
  temperatures: string[]
  shelfLifes: string[]
}

// 时间范围值
export interface TimeRangeValue {
  periodType: 'day' | 'week' | 'month'
  quickOption?: string
  customRange?: [string, string]
}

// 指标选择值
export interface MetricSelectorValue {
  selected: string[]
  calculationType: CalculationType
}

// 组件配置（完整版）
export interface ComponentConfig {
  type: WidgetType
  title: string
  description?: string
  filters: {
    storeIds: number[]
    products: ProductFilterValue
    timeRange: TimeRangeValue
  }
  metrics: MetricSelectorValue
  pieRule?: PieChartRule  // 仅饼图
}

// 图表类型约束配置
export interface ChartConstraint {
  maxMetrics: number
  requiresTimeRange: boolean
  requiresPieRule: boolean
  description: string
}

export interface WidgetConfig {
  dataSource?: string
  chartOptions?: Record<string, unknown>
  filters?: Record<string, unknown>
  componentConfig?: ComponentConfig
}

// Menu types
export interface MenuItem {
  id: number
  name: string
  icon?: string
  path?: string
  children?: MenuItem[]
}
