/**
 * 筛选器组件统一导出
 * FE-207 ~ FE-211
 */

// 组件导出
export { default as StoreSelector } from './StoreSelector.vue'
export { default as ProductFilter } from './ProductFilter.vue'
export { default as TimeRangePicker } from './TimeRangePicker.vue'
export { default as MetricSelector } from './MetricSelector.vue'
export { default as ComponentConfigPanel } from './ComponentConfigPanel.vue'

// 类型导出
export type {
  // 门店相关
  StoreInfo,
  StoreSelectorValue,
  StoreSelectorProps,
  // 商品相关
  ProductFilterTab,
  ProductFilterTabConfig,
  ProductFilterValue,
  ChannelInfo,
  CategoryInfo,
  ShelfInfo,
  TemperatureLayerInfo,
  ShelfLifeInfo,
  // 时间相关
  PeriodType,
  QuickTimeOption,
  QuickTimeOptionConfig,
  TimeRangeValue,
  TimeRangePickerProps,
  // 指标相关
  CalculationType,
  CalculationTypeConfig,
  MetricCategory,
  MetricInfo,
  MetricSelectorValue,
  MetricSelectorProps,
  // 配置面板相关
  ChartType,
  ConfigStep,
  ConfigStepInfo,
  ComponentConfig,
  ComponentConfigPanelProps,
  // 通用类型
  TreeNode,
  SelectOption,
  FilterEmits
} from '@/types/filter'
