/**
 * 筛选器相关类型定义
 * FE-207 ~ FE-211
 */

// ==================== 门店相关类型 ====================

/** 门店信息 */
export interface StoreInfo {
  id: string | number
  name: string
  code: string
  address?: string
  region?: string
  status?: 'active' | 'inactive'
}

/** 门店选择器值 */
export type StoreSelectorValue = string | number | (string | number)[]

/** 门店选择器Props */
export interface StoreSelectorProps {
  modelValue: StoreSelectorValue
  multiple?: boolean
  placeholder?: string
  disabled?: boolean
  maxTagCount?: number
}

// ==================== 商品筛选相关类型 ====================

/** 商品筛选维度Tab类型 */
export type ProductFilterTab = 'channel' | 'category' | 'shelf' | 'temperature' | 'shelfLife'

/** 商品筛选维度配置 */
export interface ProductFilterTabConfig {
  key: ProductFilterTab
  label: string
  icon?: string
}

/** 渠道信息 */
export interface ChannelInfo {
  id: string | number
  name: string
  code: string
}

/** 品类信息 */
export interface CategoryInfo {
  id: string | number
  name: string
  code: string
  parentId?: string | number | null
  level: number
  children?: CategoryInfo[]
}

/** 货架信息 */
export interface ShelfInfo {
  id: string | number
  name: string
  code: string
}

/** 温层信息 */
export interface TemperatureLayerInfo {
  id: string | number
  name: string
  code: string
  minTemp?: number
  maxTemp?: number
}

/** 保质期范围信息 */
export interface ShelfLifeInfo {
  id: string | number
  name: string
  minDays?: number
  maxDays?: number
}

/** 商品筛选器值 */
export interface ProductFilterValue {
  tab: ProductFilterTab
  channels?: (string | number)[]
  categories?: (string | number)[]
  shelves?: (string | number)[]
  temperatureLayers?: (string | number)[]
  shelfLifeRanges?: (string | number)[]
}

// ==================== 时间选择相关类型 ====================

/** 时间周期类型 */
export type PeriodType = 'day' | 'week' | 'month'

/** 快捷时间选项类型 */
export type QuickTimeOption =
  | 'today'
  | 'yesterday'
  | 'thisWeek'
  | 'lastWeek'
  | 'thisMonth'
  | 'lastMonth'
  | 'last7Days'
  | 'last14Days'
  | 'last4Weeks'
  | 'last8Weeks'
  | 'last6Months'
  | 'last12Months'

/** 快捷时间选项配置 */
export interface QuickTimeOptionConfig {
  key: QuickTimeOption
  label: string
  periodType: PeriodType
}

/** 时间范围值 */
export interface TimeRangeValue {
  startDate: string
  endDate: string
  quickOption?: QuickTimeOption
}

/** 时间选择器Props */
export interface TimeRangePickerProps {
  modelValue: TimeRangeValue
  periodType: PeriodType
  disabled?: boolean
}

// ==================== 指标选择相关类型 ====================

/** 计算方式类型 */
export type CalculationType = 'sum' | 'dailyAvg' | 'storeAvg' | 'storeDailyAvg'

/** 计算方式配置 */
export interface CalculationTypeConfig {
  key: CalculationType
  label: string
  description?: string
}

/** 指标分类 */
export interface MetricCategory {
  id: string | number
  name: string
  code: string
  metrics: MetricInfo[]
}

/** 指标信息 */
export interface MetricInfo {
  id: string | number
  name: string
  code: string
  unit?: string
  description?: string
  categoryId?: string | number
  supportedCalculations?: CalculationType[]
}

/** 指标选择器值 */
export interface MetricSelectorValue {
  metrics: (string | number)[]
  calculationType: CalculationType
}

/** 指标选择器Props */
export interface MetricSelectorProps {
  modelValue: (string | number)[]
  calculationType: CalculationType
  maxCount?: number
  disabled?: boolean
}

// ==================== 组件配置面板相关类型 ====================

/** 图表类型 */
export type ChartType = 'line' | 'bar' | 'pie' | 'table' | 'card' | 'gauge' | 'scatter'

/** 配置步骤 */
export type ConfigStep = 'store' | 'product' | 'time' | 'metric' | 'preview'

/** 配置步骤信息 */
export interface ConfigStepInfo {
  key: ConfigStep
  title: string
  description?: string
  icon?: string
}

/** 组件完整配置 */
export interface ComponentConfig {
  chartType: ChartType
  stores: StoreSelectorValue
  product: ProductFilterValue
  timeRange: TimeRangeValue
  periodType: PeriodType
  metrics: (string | number)[]
  calculationType: CalculationType
  title?: string
  description?: string
}

/** 组件配置面板Props */
export interface ComponentConfigPanelProps {
  chartType: ChartType
  modelValue: Partial<ComponentConfig>
}

// ==================== 通用类型 ====================

/** 树形节点 */
export interface TreeNode<T = unknown> {
  id: string | number
  label: string
  children?: TreeNode<T>[]
  data?: T
  disabled?: boolean
}

/** 选项类型 */
export interface SelectOption {
  label: string
  value: string | number
  disabled?: boolean
}

/** 筛选器公共事件 */
export interface FilterEmits {
  'update:modelValue': [value: unknown]
}
