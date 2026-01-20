import type { ComponentConfig, WidgetType, ChartConstraint } from '@/types'

/**
 * 图表类型约束配置
 * 定义每种图表类型的限制和要求
 */
export const CHART_CONSTRAINTS: Record<WidgetType, ChartConstraint> = {
  card: {
    maxMetrics: 1,
    requiresTimeRange: false,
    requiresPieRule: false,
    description: '指标卡仅支持1个指标，适用于展示单一KPI'
  },
  line: {
    maxMetrics: 5,
    requiresTimeRange: true,
    requiresPieRule: false,
    description: '折线图最多支持5条曲线，需要时间范围'
  },
  bar: {
    maxMetrics: 3,
    requiresTimeRange: true,
    requiresPieRule: false,
    description: '柱状图最多支持3个柱条，需要时间范围'
  },
  mixed: {
    maxMetrics: 6,
    requiresTimeRange: true,
    requiresPieRule: false,
    description: '线柱组合图最多支持6个指标（3条线+3个柱）'
  },
  pie: {
    maxMetrics: 1,
    requiresTimeRange: false,
    requiresPieRule: true,
    description: '饼图仅支持1个指标，必须设定占比规则'
  },
  table: {
    maxMetrics: 20,
    requiresTimeRange: false,
    requiresPieRule: false,
    description: '表格支持多列数据展示'
  },
  gauge: {
    maxMetrics: 1,
    requiresTimeRange: false,
    requiresPieRule: false,
    description: '仪表盘仅支持1个指标'
  }
}

/**
 * 验证结果接口
 */
export interface ValidationResult {
  valid: boolean
  errors: string[]
  warnings: string[]
}

/**
 * 获取图表类型的约束
 */
export function getChartConstraint(type: WidgetType): ChartConstraint {
  return CHART_CONSTRAINTS[type]
}

/**
 * 获取图表类型的最大指标数
 */
export function getMaxMetrics(type: WidgetType): number {
  return CHART_CONSTRAINTS[type]?.maxMetrics ?? 1
}

/**
 * 检查图表是否需要时间范围
 */
export function requiresTimeRange(type: WidgetType): boolean {
  return CHART_CONSTRAINTS[type]?.requiresTimeRange ?? false
}

/**
 * 检查图表是否需要饼图规则
 */
export function requiresPieRule(type: WidgetType): boolean {
  return CHART_CONSTRAINTS[type]?.requiresPieRule ?? false
}

/**
 * 验证组件配置
 * @param config 组件配置
 * @returns 验证结果
 */
export function validateComponentConfig(config: ComponentConfig): ValidationResult {
  const errors: string[] = []
  const warnings: string[] = []
  const constraints = CHART_CONSTRAINTS[config.type]

  if (!constraints) {
    errors.push(`未知的图表类型: ${config.type}`)
    return { valid: false, errors, warnings }
  }

  // 验证指标数量
  const metricCount = config.metrics.selected.length
  if (metricCount === 0) {
    errors.push('请至少选择一个指标')
  } else if (metricCount > constraints.maxMetrics) {
    errors.push(`${getChartTypeName(config.type)}最多支持${constraints.maxMetrics}个指标，当前已选择${metricCount}个`)
  }

  // 验证门店选择
  if (config.filters.storeIds.length === 0) {
    errors.push('请至少选择一个门店')
  }

  // 验证时间范围
  if (constraints.requiresTimeRange) {
    const timeRange = config.filters.timeRange
    if (!timeRange.quickOption && !timeRange.customRange) {
      errors.push(`${getChartTypeName(config.type)}需要设置统计时间范围`)
    }
  }

  // 验证饼图规则
  if (constraints.requiresPieRule && !config.pieRule) {
    errors.push('饼图必须设定占比规则')
  }

  // 警告：选择过多门店可能影响性能
  if (config.filters.storeIds.length > 50) {
    warnings.push('选择门店数量较多，可能影响数据加载速度')
  }

  // 警告：时间范围过长
  if (config.filters.timeRange.quickOption === 'last12Months') {
    warnings.push('时间范围较长，建议使用日均或店均计算方式')
  }

  // 警告：指标与计算方式的兼容性
  const nonCalculatableMetrics = getNonCalculatableMetrics(config.metrics.selected)
  if (nonCalculatableMetrics.length > 0 && config.metrics.calculationType !== 'sum') {
    warnings.push(`以下指标不支持${getCalculationTypeName(config.metrics.calculationType)}计算：${nonCalculatableMetrics.join('、')}`)
  }

  return {
    valid: errors.length === 0,
    errors,
    warnings
  }
}

/**
 * 验证步骤完成状态
 * @param step 当前步骤 (0-4)
 * @param config 部分配置
 * @returns 该步骤是否可以继续
 */
export function validateStep(
  step: number,
  config: Partial<ComponentConfig>
): { canProceed: boolean; message?: string } {
  switch (step) {
    case 0: // 门店选择
      if (!config.filters?.storeIds?.length) {
        return { canProceed: false, message: '请至少选择一个门店' }
      }
      return { canProceed: true }

    case 1: // 商品筛选
      // 商品筛选是可选的，允许继续
      return { canProceed: true }

    case 2: // 时间设置
      if (config.type && requiresTimeRange(config.type)) {
        const timeRange = config.filters?.timeRange
        if (!timeRange?.quickOption && !timeRange?.customRange) {
          return { canProceed: false, message: '请设置统计时间范围' }
        }
      }
      return { canProceed: true }

    case 3: // 指标选择
      if (!config.metrics?.selected?.length) {
        return { canProceed: false, message: '请至少选择一个指标' }
      }
      if (config.type) {
        const maxMetrics = getMaxMetrics(config.type)
        if (config.metrics.selected.length > maxMetrics) {
          return {
            canProceed: false,
            message: `${getChartTypeName(config.type)}最多支持${maxMetrics}个指标`
          }
        }
      }
      if (config.type === 'pie' && !config.pieRule) {
        return { canProceed: false, message: '饼图必须设定占比规则' }
      }
      return { canProceed: true }

    case 4: // 预览确认
      return { canProceed: true }

    default:
      return { canProceed: false, message: '未知步骤' }
  }
}

/**
 * 获取图表类型中文名称
 */
export function getChartTypeName(type: WidgetType): string {
  const names: Record<WidgetType, string> = {
    card: '指标卡',
    line: '折线图',
    bar: '柱状图',
    mixed: '线柱组合图',
    pie: '饼图',
    table: '数据表格',
    gauge: '仪表盘'
  }
  return names[type] || type
}

/**
 * 获取计算方式中文名称
 */
export function getCalculationTypeName(type: string): string {
  const names: Record<string, string> = {
    sum: '求和',
    dailyAvg: '日均',
    storeAvg: '店均',
    storeDailyAvg: '店均日均'
  }
  return names[type] || type
}

/**
 * 不支持计算方式的指标
 */
const NON_CALCULATABLE_METRICS = [
  'gross_profit_rate',  // 毛利率
  'avg_price',          // 客单价
  'waste_rate',         // 废弃率
  'inventory_turnover', // 库存周转天数
  'penetration_rate',   // 渗透率
  'repurchase_rate',    // 复购率
  'attach_rate'         // 连带率
]

/**
 * 获取不支持计算方式的指标列表
 */
export function getNonCalculatableMetrics(selectedMetrics: string[]): string[] {
  const metricNames: Record<string, string> = {
    gross_profit_rate: '毛利率',
    avg_price: '客单价',
    waste_rate: '废弃率',
    inventory_turnover: '库存周转天数',
    penetration_rate: '渗透率',
    repurchase_rate: '复购率',
    attach_rate: '连带率'
  }

  return selectedMetrics
    .filter(m => NON_CALCULATABLE_METRICS.includes(m))
    .map(m => metricNames[m] || m)
}

/**
 * 检查指标是否支持计算方式
 */
export function supportsCalculation(metricId: string): boolean {
  return !NON_CALCULATABLE_METRICS.includes(metricId)
}

/**
 * 获取推荐的图表类型
 * 基于选择的指标数量和特性推荐合适的图表类型
 */
export function getRecommendedChartTypes(metricCount: number, hasTimeRange: boolean): WidgetType[] {
  const recommendations: WidgetType[] = []

  if (metricCount === 1) {
    recommendations.push('card', 'pie', 'gauge')
    if (hasTimeRange) {
      recommendations.push('line', 'bar')
    }
  } else if (metricCount <= 3) {
    if (hasTimeRange) {
      recommendations.push('line', 'bar', 'mixed')
    }
    recommendations.push('table')
  } else if (metricCount <= 5) {
    if (hasTimeRange) {
      recommendations.push('line', 'mixed')
    }
    recommendations.push('table')
  } else {
    recommendations.push('table')
  }

  return recommendations
}

/**
 * 生成配置摘要
 */
export function generateConfigSummary(config: ComponentConfig): string {
  const parts: string[] = []

  parts.push(`类型: ${getChartTypeName(config.type)}`)
  parts.push(`门店: ${config.filters.storeIds.length}个`)
  parts.push(`指标: ${config.metrics.selected.length}个`)
  parts.push(`计算方式: ${getCalculationTypeName(config.metrics.calculationType)}`)

  if (config.pieRule) {
    parts.push(`占比规则: ${config.pieRule}`)
  }

  return parts.join(' | ')
}
