<template>
  <div class="config-preview">
    <!-- Component Type -->
    <div class="preview-section">
      <div class="preview-label">组件类型</div>
      <div class="preview-value">
        <el-tag type="primary" size="large">{{ getWidgetLabel(config.type) }}</el-tag>
      </div>
    </div>

    <!-- Selected Stores -->
    <div class="preview-section">
      <div class="preview-label">门店范围</div>
      <div class="preview-value">
        <el-tag
          v-for="storeId in (config.filters?.storeIds || []).slice(0, 5)"
          :key="storeId"
          size="small"
          class="store-tag"
        >
          {{ getStoreName(storeId) }}
        </el-tag>
        <el-tag v-if="(config.filters?.storeIds?.length || 0) > 5" size="small" type="info">
          +{{ (config.filters?.storeIds?.length || 0) - 5 }} 更多
        </el-tag>
        <span v-if="!config.filters?.storeIds?.length" class="empty-hint">
          未选择门店
        </span>
      </div>
    </div>

    <!-- Product Filters -->
    <div class="preview-section">
      <div class="preview-label">商品筛选</div>
      <div class="preview-value product-filters">
        <div v-if="hasProductFilters" class="filter-items">
          <div v-if="config.filters?.products?.channels?.length" class="filter-item">
            <span class="filter-name">渠道:</span>
            <el-tag
              v-for="channel in config.filters.products.channels"
              :key="channel"
              size="small"
            >
              {{ getChannelName(channel) }}
            </el-tag>
          </div>
          <div v-if="config.filters?.products?.categories?.length" class="filter-item">
            <span class="filter-name">品类:</span>
            <el-tag
              v-for="catId in config.filters.products.categories.slice(0, 3)"
              :key="catId"
              size="small"
            >
              {{ getCategoryName(catId) }}
            </el-tag>
            <span v-if="config.filters.products.categories.length > 3" class="more-hint">
              +{{ config.filters.products.categories.length - 3 }} 更多
            </span>
          </div>
          <div v-if="config.filters?.products?.shelves?.length" class="filter-item">
            <span class="filter-name">货架:</span>
            <el-tag size="small">{{ config.filters.products.shelves.length }} 个货架</el-tag>
          </div>
          <div v-if="config.filters?.products?.temperatures?.length" class="filter-item">
            <span class="filter-name">温层:</span>
            <el-tag
              v-for="temp in config.filters.products.temperatures"
              :key="temp"
              size="small"
            >
              {{ getTempName(temp) }}
            </el-tag>
          </div>
          <div v-if="config.filters?.products?.shelfLifes?.length" class="filter-item">
            <span class="filter-name">保质期:</span>
            <el-tag
              v-for="sl in config.filters.products.shelfLifes"
              :key="sl"
              size="small"
            >
              {{ getShelfLifeName(sl) }}
            </el-tag>
          </div>
        </div>
        <span v-else class="empty-hint">未设置筛选条件 (全部商品)</span>
      </div>
    </div>

    <!-- Time Range -->
    <div class="preview-section">
      <div class="preview-label">统计时间</div>
      <div class="preview-value">
        <el-tag size="small" type="success">{{ getPeriodTypeName() }}</el-tag>
        <el-tag v-if="config.filters.timeRange.quickOption" size="small">
          {{ getQuickOptionName(config.filters.timeRange.quickOption) }}
        </el-tag>
        <span v-else-if="config.filters.timeRange.customRange" class="time-range">
          {{ config.filters.timeRange.customRange[0] }} 至 {{ config.filters.timeRange.customRange[1] }}
        </span>
      </div>
    </div>

    <!-- Selected Metrics -->
    <div class="preview-section">
      <div class="preview-label">数据指标</div>
      <div class="preview-value">
        <div class="metrics-list">
          <el-tag
            v-for="metricId in (config.metrics?.selected || [])"
            :key="metricId"
            type="warning"
            size="small"
            class="metric-tag"
          >
            {{ getMetricName(metricId) }}
          </el-tag>
        </div>
        <div class="calculation-type">
          <span class="calc-label">计算方式:</span>
          <el-tag size="small" type="info">{{ getCalculationTypeName() }}</el-tag>
        </div>
      </div>
    </div>

    <!-- Pie Chart Rule (if applicable) -->
    <div v-if="config.type === 'pie' && config.pieRule" class="preview-section">
      <div class="preview-label">占比规则</div>
      <div class="preview-value">
        <el-tag type="danger" size="small">{{ getPieRuleName() }}</el-tag>
      </div>
    </div>

    <!-- Summary Stats -->
    <div class="preview-summary">
      <div class="summary-item">
        <span class="summary-value">{{ config.filters?.storeIds?.length || 0 }}</span>
        <span class="summary-label">门店</span>
      </div>
      <div class="summary-item">
        <span class="summary-value">{{ config.metrics?.selected?.length || 0 }}</span>
        <span class="summary-label">指标</span>
      </div>
      <div class="summary-item">
        <span class="summary-value">{{ getFilterCount() }}</span>
        <span class="summary-label">筛选条件</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ComponentConfig, Store, Category, WidgetType, PieChartRule } from '@/types'

interface Props {
  config: ComponentConfig
  stores: Store[]
  categories: Category[]
}

const props = defineProps<Props>()

// Widget type labels
const widgetLabels: Record<WidgetType, string> = {
  card: '指标卡',
  line: '折线图',
  bar: '柱状图',
  mixed: '线柱组合图',
  pie: '饼图',
  table: '数据表格',
  gauge: '仪表盘'
}

// Channel names
const channelNames: Record<string, string> = {
  all: '全店商品',
  delivery: '外卖渠道',
  offline: '线下渠道'
}

// Temperature layer names
const tempNames: Record<string, string> = {
  normal: '常温商品',
  cold: '冷链商品'
}

// Shelf life names
const shelfLifeNames: Record<string, string> = {
  long: '长保商品',
  short: '短保商品'
}

// Period type names
const periodTypeNames: Record<string, string> = {
  day: '按天统计',
  week: '按周统计',
  month: '按月统计'
}

// Quick option names
const quickOptionNames: Record<string, string> = {
  today: '今日',
  yesterday: '昨日',
  last7Days: '近7天',
  last14Days: '近14天',
  thisWeek: '本周',
  lastWeek: '上周',
  last4Weeks: '近4周',
  last8Weeks: '近8周',
  thisMonth: '本月',
  lastMonth: '上月',
  last6Months: '近6个月',
  last12Months: '近12个月'
}

// Calculation type names
const calculationTypeNames: Record<string, string> = {
  sum: '求和',
  dailyAvg: '日均',
  storeAvg: '店均',
  storeDailyAvg: '店均日均'
}

// Metric names (should match MetricSelector)
const metricNames: Record<string, string> = {
  sales_amount: '销售额',
  gross_profit: '毛利额',
  gross_profit_rate: '毛利率',
  net_profit: '净毛额',
  sales_quantity: '销售量',
  order_count: '客单数',
  avg_price: '客单价',
  waste_amount: '废弃额',
  waste_quantity: '废弃量',
  waste_rate: '废弃率',
  inventory_cost: '库存成本额',
  inventory_turnover: '库存周转天数',
  penetration_rate: '渗透率',
  repurchase_rate: '复购率',
  attach_rate: '连带率',
  sku_count: '经营SKU数'
}

// Pie chart rule names
const pieRuleNames: Record<PieChartRule, string> = {
  store_vs_all: '单店占全店',
  delivery_vs_all: '外卖占全店',
  offline_vs_all: '线下占全店',
  channel_breakdown: '渠道构成',
  category_vs_all: '品类占全店',
  shelf_vs_all: '陈列分类占比',
  temp_vs_all: '温层占比',
  shelflife_vs_all: '保质期占比'
}

// Computed: has any product filters
const hasProductFilters = computed(() => {
  const p = props.config?.filters?.products
  if (!p) return false
  return (p.channels?.length || 0) > 0 ||
         (p.categories?.length || 0) > 0 ||
         (p.shelves?.length || 0) > 0 ||
         (p.temperatures?.length || 0) > 0 ||
         (p.shelfLifes?.length || 0) > 0
})

// Helper functions
function getWidgetLabel(type: WidgetType): string {
  return widgetLabels[type] || type
}

function getStoreName(storeId: number | string): string {
  // 使用字符串比较以兼容 string/number 类型的 ID
  const store = props.stores.find(s => String(s.id) === String(storeId))
  return store?.name || `门店 ${storeId}`
}

function getCategoryName(catId: number): string {
  // Recursively find category
  function findCategory(cats: Category[], id: number): Category | null {
    for (const cat of cats) {
      if (cat.id === id) return cat
      if (cat.children) {
        const found = findCategory(cat.children, id)
        if (found) return found
      }
    }
    return null
  }
  const cat = findCategory(props.categories, catId)
  return cat?.name || `品类 ${catId}`
}

function getChannelName(code: string): string {
  return channelNames[code] || code
}

function getTempName(code: string): string {
  return tempNames[code] || code
}

function getShelfLifeName(code: string): string {
  return shelfLifeNames[code] || code
}

function getPeriodTypeName(): string {
  return periodTypeNames[props.config.filters.timeRange.periodType] || ''
}

function getQuickOptionName(option: string): string {
  return quickOptionNames[option] || option
}

function getMetricName(metricId: string): string {
  return metricNames[metricId] || metricId
}

function getCalculationTypeName(): string {
  const calcType = props.config?.metrics?.calculationType
  return calcType ? (calculationTypeNames[calcType] || '') : ''
}

function getPieRuleName(): string {
  return props.config.pieRule ? pieRuleNames[props.config.pieRule] : ''
}

function getFilterCount(): number {
  const p = props.config?.filters?.products
  if (!p) return 0
  return ((p.channels?.length || 0) > 0 ? 1 : 0) +
         ((p.categories?.length || 0) > 0 ? 1 : 0) +
         ((p.shelves?.length || 0) > 0 ? 1 : 0) +
         ((p.temperatures?.length || 0) > 0 ? 1 : 0) +
         ((p.shelfLifes?.length || 0) > 0 ? 1 : 0)
}
</script>

<style scoped>
.config-preview {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.preview-section {
  background: #f8fafc;
  border-radius: 8px;
  padding: 12px 16px;
}

.preview-label {
  font-size: 12px;
  font-weight: 600;
  color: #718096;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.preview-value {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.store-tag {
  margin-right: 4px;
}

.empty-hint {
  color: #a0aec0;
  font-size: 13px;
  font-style: italic;
}

.product-filters {
  flex-direction: column;
  align-items: flex-start;
}

.filter-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-name {
  font-size: 12px;
  color: #4a5568;
  min-width: 48px;
}

.more-hint {
  font-size: 12px;
  color: #718096;
}

.time-range {
  font-size: 13px;
  color: #2d3748;
}

.metrics-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;
}

.metric-tag {
  margin: 0;
}

.calculation-type {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px solid #e2e8f0;
  width: 100%;
}

.calc-label {
  font-size: 12px;
  color: #718096;
}

/* Summary Stats */
.preview-summary {
  display: flex;
  justify-content: space-around;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  margin-top: 8px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #fff;
}

.summary-value {
  font-size: 24px;
  font-weight: 700;
}

.summary-label {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}
</style>
