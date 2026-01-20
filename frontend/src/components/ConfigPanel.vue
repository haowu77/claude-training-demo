<template>
  <div class="config-panel">
    <!-- Widget Type Selection (Always Visible) -->
    <div class="widget-type-section">
      <div class="section-header">
        <span class="section-title">选择组件类型</span>
        <span class="section-hint">点击选择要添加的图表类型</span>
      </div>
      <div class="widget-grid">
        <div
          v-for="widget in widgetTypes"
          :key="widget.type"
          class="widget-card"
          :class="{ active: selectedType === widget.type }"
          @click="handleSelectType(widget.type)"
        >
          <div class="widget-preview" :class="`preview-${widget.type}`">
            <component :is="getPreviewComponent(widget.type)" />
          </div>
          <div class="widget-info">
            <span class="widget-name">{{ widget.label }}</span>
            <span class="widget-desc">{{ getWidgetDesc(widget.type) }}</span>
          </div>
          <div class="widget-badge">
            <span class="badge-text">{{ widget.maxMetrics }}个指标</span>
          </div>
          <div v-if="selectedType === widget.type" class="selected-check">
            <el-icon><Check /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <!-- Step-based Configuration Flow -->
    <div v-if="selectedType" class="config-flow">
      <!-- Horizontal step indicator for narrow panel -->
      <div class="step-indicator">
        <div
          v-for="(step, index) in stepNames"
          :key="index"
          class="step-item"
          :class="{
            'is-active': index === currentStep,
            'is-finished': index < currentStep
          }"
          @click="goToStep(index)"
        >
          <div class="step-circle">{{ index + 1 }}</div>
          <div class="step-label">{{ step }}</div>
        </div>
      </div>

      <div class="step-content">
        <!-- Step 1: Store Selection -->
        <div v-show="currentStep === 0" class="step-panel">
          <div class="step-header">
            <span class="step-title">选择门店范围</span>
            <span class="step-desc">可选择单店、多店或全部门店</span>
          </div>
          <StoreSelector
            v-model="filters.storeIds"
            :store-data="enrichedStores"
            multiple
            group-by-region
          />
        </div>

        <!-- Step 2: Product Filter -->
        <div v-show="currentStep === 1" class="step-panel">
          <div class="step-header">
            <span class="step-title">筛选商品范围</span>
            <span class="step-desc">可按渠道、品类、货架、温层、保质期筛选</span>
          </div>
          <ProductFilter
            v-model="filters.products"
            :categories="categories"
          />
        </div>

        <!-- Step 3: Time Range -->
        <div v-show="currentStep === 2" class="step-panel">
          <div class="step-header">
            <span class="step-title">设置统计时间</span>
            <span class="step-desc">选择统计周期和时间范围</span>
          </div>
          <TimeRangePicker v-model="filters.timeRange" />
        </div>

        <!-- Step 4: Metric Selection -->
        <div v-show="currentStep === 3" class="step-panel">
          <div class="step-header">
            <span class="step-title">选择数据指标</span>
            <span class="step-desc">
              {{ selectedType ? `${getWidgetLabel(selectedType)}最多支持${getMaxMetrics()}个指标` : '' }}
            </span>
          </div>
          <MetricSelector
            v-model="metricSelection.selected"
            v-model:calculationType="metricSelection.calculationType"
            :max-count="getMaxMetrics()"
          />

          <!-- Pie Chart Rule (Conditional) -->
          <div v-if="selectedType === 'pie'" class="pie-rule-section">
            <PieChartRuleSelector v-model="pieRule" />
          </div>
        </div>

        <!-- Step 5: Preview & Confirm -->
        <div v-show="currentStep === 4" class="step-panel">
          <div class="step-header">
            <span class="step-title">配置预览</span>
            <span class="step-desc">确认配置信息后添加到看板</span>
          </div>

          <!-- 组件标题输入 -->
          <div class="title-input-section">
            <el-form-item label="组件标题">
              <el-input
                v-model="componentTitle"
                placeholder="请输入组件标题（可选）"
                clearable
              />
            </el-form-item>
          </div>

          <ConfigPreview
            :config="buildComponentConfig()"
            :stores="stores"
            :categories="categories"
          />
        </div>
      </div>

      <!-- Navigation Buttons -->
      <div class="step-actions">
        <el-button
          v-if="currentStep > 0"
          @click="prevStep"
        >
          上一步
        </el-button>
        <el-button
          v-if="currentStep < 4"
          type="primary"
          @click="nextStep"
          :disabled="!canProceed"
        >
          下一步
        </el-button>
        <el-button
          v-if="currentStep === 4"
          type="success"
          @click="handleAddToCanvas"
          :disabled="!isConfigValid"
        >
          添加到看板
        </el-button>
        <el-button @click="resetConfig">重置</el-button>
      </div>

      <!-- Validation Messages -->
      <div v-if="validationErrors.length > 0" class="validation-errors">
        <el-alert
          v-for="(error, index) in validationErrors"
          :key="index"
          :title="error"
          type="warning"
          :closable="false"
          show-icon
        />
      </div>
    </div>

    <!-- Selected Widget Properties (When editing existing widget) -->
    <div v-if="selectedWidget && !selectedType" class="widget-properties">
      <div class="section-title">组件属性</div>
      <el-form label-position="top" size="small">
        <el-form-item label="标题">
          <el-input v-model="widgetTitle" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="宽度 (栅格)">
          <el-slider v-model="widgetWidth" :min="2" :max="12" :step="1" show-input />
        </el-form-item>
        <el-form-item label="高度 (栅格)">
          <el-slider v-model="widgetHeight" :min="2" :max="8" :step="1" show-input />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleEditConfig">
            编辑配置
          </el-button>
          <el-button type="danger" @click="handleDeleteWidget">
            删除组件
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed, nextTick } from 'vue'
import {
  DataLine,
  Histogram,
  PieChart as PieChartIcon,
  DataBoard,
  Grid,
  TrendCharts,
  Check,
} from '@element-plus/icons-vue'
import { h } from 'vue'
import StoreSelector from './filters/StoreSelector.vue'
import ProductFilter from './filters/ProductFilter.vue'
import TimeRangePicker from './filters/TimeRangePicker.vue'
import MetricSelector from './filters/MetricSelector.vue'
import PieChartRuleSelector from './filters/PieChartRuleSelector.vue'
import ConfigPreview from './ConfigPreview.vue'
import { enrichStoresWithRegion } from '@/utils/storeUtils'
import type {
  Store,
  Category,
  Widget,
  WidgetType,
  ProductFilterValue,
  TimeRangeValue,
  MetricSelectorValue,
  PieChartRule,
  ComponentConfig,
  ChartConstraint
} from '@/types'

interface Props {
  stores: Store[]
  categories: Category[]
  selectedWidget?: Widget | null
}

const props = withDefaults(defineProps<Props>(), {
  stores: () => [],
  categories: () => [],
  selectedWidget: null,
})

// 为门店数据添加区域信息，用于分组显示
const enrichedStores = computed(() => enrichStoresWithRegion(props.stores))

const emit = defineEmits<{
  addWidget: [config: ComponentConfig]
  updateWidget: [updates: Partial<Widget>]
  deleteWidget: []
  filterChange: [filters: { storeId?: number; categoryId?: number; dateRange?: [string, string] }]
}>()

// Widget type configuration with constraints
const widgetTypes = [
  { type: 'card' as WidgetType, label: '指标卡', icon: DataBoard, maxMetrics: 1 },
  { type: 'line' as WidgetType, label: '折线图', icon: DataLine, maxMetrics: 5 },
  { type: 'bar' as WidgetType, label: '柱状图', icon: Histogram, maxMetrics: 3 },
  { type: 'mixed' as WidgetType, label: '线柱组合', icon: TrendCharts, maxMetrics: 6 },
  { type: 'pie' as WidgetType, label: '饼图', icon: PieChartIcon, maxMetrics: 1 },
  { type: 'table' as WidgetType, label: '表格', icon: Grid, maxMetrics: 20 },
]

// Chart constraints
const CHART_CONSTRAINTS: Record<WidgetType, ChartConstraint> = {
  card: { maxMetrics: 1, requiresTimeRange: false, requiresPieRule: false, description: '指标卡仅支持1个指标' },
  line: { maxMetrics: 5, requiresTimeRange: true, requiresPieRule: false, description: '折线图最多支持5条曲线' },
  bar: { maxMetrics: 3, requiresTimeRange: true, requiresPieRule: false, description: '柱状图最多支持3个柱条' },
  mixed: { maxMetrics: 6, requiresTimeRange: true, requiresPieRule: false, description: '线柱组合最多支持6个指标' },
  pie: { maxMetrics: 1, requiresTimeRange: false, requiresPieRule: true, description: '饼图需设定占比规则' },
  table: { maxMetrics: 20, requiresTimeRange: false, requiresPieRule: false, description: '表格支持多列数据' },
  gauge: { maxMetrics: 1, requiresTimeRange: false, requiresPieRule: false, description: '仪表盘仅支持1个指标' },
}

// State
const selectedType = ref<WidgetType | null>(null)
const currentStep = ref(0)

// Step names for the custom step indicator
const stepNames = ['门店', '商品', '时间', '指标', '确认']

// Go to a specific step (only allow going back or to completed steps)
function goToStep(index: number) {
  if (index <= currentStep.value) {
    currentStep.value = index
  }
}

// Filter values
const filters = ref<{
  storeIds: number[]
  products: ProductFilterValue
  timeRange: TimeRangeValue
}>({
  storeIds: [],
  products: {
    channels: [],
    categories: [],
    shelves: [],
    temperatures: [],
    shelfLifes: []
  },
  timeRange: {
    periodType: 'day',
    quickOption: 'today'
  }
})

// Metric selection
const metricSelection = ref<MetricSelectorValue>({
  selected: [],
  calculationType: 'sum'
})

// Component title (user customizable)
const componentTitle = ref('')

// Pie chart rule
const pieRule = ref<PieChartRule | undefined>()

// Widget properties (for editing)
const widgetTitle = ref('')
const widgetWidth = ref(6)
const widgetHeight = ref(4)

// Flag to prevent recursive updates during initialization
const isInitializing = ref(false)

// Computed: validation errors
const validationErrors = computed(() => {
  const errors: string[] = []
  if (!selectedType.value) return errors

  const constraints = CHART_CONSTRAINTS[selectedType.value]

  // Step-specific validation
  if (currentStep.value === 0 && filters.value.storeIds.length === 0) {
    errors.push('请至少选择一个门店')
  }

  if (currentStep.value === 3) {
    if (metricSelection.value.selected.length === 0) {
      errors.push('请至少选择一个指标')
    }
    if (metricSelection.value.selected.length > constraints.maxMetrics) {
      errors.push(`${getWidgetLabel(selectedType.value)}最多支持${constraints.maxMetrics}个指标`)
    }
    if (selectedType.value === 'pie' && !pieRule.value) {
      errors.push('饼图必须设定占比规则')
    }
  }

  if (currentStep.value === 2 && constraints.requiresTimeRange) {
    if (!filters.value.timeRange.quickOption && !filters.value.timeRange.customRange) {
      errors.push('请设置统计时间范围')
    }
  }

  return errors
})

// Computed: can proceed to next step
const canProceed = computed(() => {
  if (currentStep.value === 0) {
    return filters.value.storeIds.length > 0
  }
  if (currentStep.value === 3) {
    const constraints = CHART_CONSTRAINTS[selectedType.value!]
    if (metricSelection.value.selected.length === 0) return false
    if (metricSelection.value.selected.length > constraints.maxMetrics) return false
    if (selectedType.value === 'pie' && !pieRule.value) return false
  }
  return true
})

// Computed: is config valid for adding
const isConfigValid = computed(() => {
  if (!selectedType.value) return false
  if (filters.value.storeIds.length === 0) return false
  if (metricSelection.value.selected.length === 0) return false

  const constraints = CHART_CONSTRAINTS[selectedType.value]
  if (metricSelection.value.selected.length > constraints.maxMetrics) return false
  if (constraints.requiresPieRule && !pieRule.value) return false

  return true
})

// Watch for selected widget changes
watch(
  () => props.selectedWidget,
  (widget) => {
    if (widget) {
      // Set flag to prevent recursive updates during initialization
      isInitializing.value = true
      widgetTitle.value = widget.title
      widgetWidth.value = widget.width
      widgetHeight.value = widget.height
      // Load existing config if available
      if (widget.config?.componentConfig) {
        loadFromComponentConfig(widget.config.componentConfig)
      }
      // Reset flag after next tick using nextTick for proper timing
      nextTick(() => {
        isInitializing.value = false
      })
    }
  },
  { immediate: true }
)

// Watch for property changes - only emit if values actually changed
watch([widgetTitle, widgetWidth, widgetHeight], () => {
  // Skip if initializing to prevent recursive updates
  if (isInitializing.value) return
  if (props.selectedWidget) {
    // Only emit if values are different from original widget
    const hasChanges =
      widgetTitle.value !== props.selectedWidget.title ||
      widgetWidth.value !== props.selectedWidget.width ||
      widgetHeight.value !== props.selectedWidget.height

    if (hasChanges) {
      emit('updateWidget', {
        title: widgetTitle.value,
        width: widgetWidth.value,
        height: widgetHeight.value,
      })
    }
  }
})

// Methods
function handleSelectType(type: WidgetType) {
  if (selectedType.value === type) {
    // Deselect if clicking same type
    selectedType.value = null
    currentStep.value = 0
  } else {
    selectedType.value = type
    currentStep.value = 0
    // Reset metric selection when changing type
    metricSelection.value = { selected: [], calculationType: 'sum' }
    pieRule.value = undefined
  }
}

function getWidgetLabel(type: WidgetType): string {
  const widget = widgetTypes.find(w => w.type === type)
  return widget?.label || type
}

function getWidgetDesc(type: WidgetType): string {
  const descriptions: Record<WidgetType, string> = {
    card: '展示单一核心指标',
    line: '展示趋势变化',
    bar: '对比不同维度',
    mixed: '多维度分析',
    pie: '展示占比分布',
    table: '详细数据列表',
    gauge: '目标达成度'
  }
  return descriptions[type] || ''
}

// SVG preview components for each widget type
function getPreviewComponent(type: WidgetType) {
  const previews: Record<WidgetType, () => ReturnType<typeof h>> = {
    card: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('rect', { x: '5', y: '8', width: '50', height: '24', rx: '3', fill: '#e0f2fe' }),
      h('text', { x: '30', y: '24', 'text-anchor': 'middle', 'font-size': '12', fill: '#0284c7', 'font-weight': 'bold' }, '¥1,234')
    ]),
    line: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('polyline', { points: '5,30 15,25 25,15 35,20 45,10 55,12', fill: 'none', stroke: '#3b82f6', 'stroke-width': '2', 'stroke-linecap': 'round' }),
      h('polyline', { points: '5,32 15,28 25,22 35,26 45,18 55,20', fill: 'none', stroke: '#93c5fd', 'stroke-width': '2', 'stroke-linecap': 'round' })
    ]),
    bar: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('rect', { x: '8', y: '15', width: '8', height: '20', rx: '2', fill: '#3b82f6' }),
      h('rect', { x: '20', y: '8', width: '8', height: '27', rx: '2', fill: '#60a5fa' }),
      h('rect', { x: '32', y: '12', width: '8', height: '23', rx: '2', fill: '#3b82f6' }),
      h('rect', { x: '44', y: '18', width: '8', height: '17', rx: '2', fill: '#60a5fa' })
    ]),
    mixed: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('rect', { x: '8', y: '18', width: '6', height: '17', rx: '1', fill: '#3b82f6' }),
      h('rect', { x: '18', y: '12', width: '6', height: '23', rx: '1', fill: '#60a5fa' }),
      h('rect', { x: '28', y: '15', width: '6', height: '20', rx: '1', fill: '#3b82f6' }),
      h('rect', { x: '38', y: '20', width: '6', height: '15', rx: '1', fill: '#60a5fa' }),
      h('rect', { x: '48', y: '10', width: '6', height: '25', rx: '1', fill: '#3b82f6' }),
      h('polyline', { points: '11,15 21,8 31,12 41,18 51,6', fill: 'none', stroke: '#f97316', 'stroke-width': '2', 'stroke-linecap': 'round' })
    ]),
    pie: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('circle', { cx: '30', cy: '20', r: '15', fill: '#dbeafe' }),
      h('path', { d: 'M30,20 L30,5 A15,15 0 0,1 45,20 Z', fill: '#3b82f6' }),
      h('path', { d: 'M30,20 L45,20 A15,15 0 0,1 30,35 Z', fill: '#60a5fa' })
    ]),
    table: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('rect', { x: '5', y: '5', width: '50', height: '8', rx: '2', fill: '#3b82f6' }),
      h('rect', { x: '5', y: '15', width: '50', height: '6', rx: '1', fill: '#e0f2fe' }),
      h('rect', { x: '5', y: '23', width: '50', height: '6', rx: '1', fill: '#f0f9ff' }),
      h('rect', { x: '5', y: '31', width: '50', height: '6', rx: '1', fill: '#e0f2fe' })
    ]),
    gauge: () => h('svg', { viewBox: '0 0 60 40', class: 'preview-svg' }, [
      h('path', { d: 'M10,30 A20,20 0 0,1 50,30', fill: 'none', stroke: '#e5e7eb', 'stroke-width': '4', 'stroke-linecap': 'round' }),
      h('path', { d: 'M10,30 A20,20 0 0,1 35,12', fill: 'none', stroke: '#3b82f6', 'stroke-width': '4', 'stroke-linecap': 'round' })
    ])
  }
  return previews[type] || (() => h('div'))
}

function getMaxMetrics(): number {
  if (!selectedType.value) return 0
  return CHART_CONSTRAINTS[selectedType.value].maxMetrics
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

function nextStep() {
  if (currentStep.value < 4 && canProceed.value) {
    currentStep.value++
  }
}

function resetConfig() {
  selectedType.value = null
  currentStep.value = 0
  filters.value = {
    storeIds: [],
    products: {
      channels: [],
      categories: [],
      shelves: [],
      temperatures: [],
      shelfLifes: []
    },
    timeRange: {
      periodType: 'day',
      quickOption: 'today'
    }
  }
  metricSelection.value = { selected: [], calculationType: 'sum' }
  pieRule.value = undefined
  componentTitle.value = ''  // 清空自定义标题
}

function buildComponentConfig(): ComponentConfig {
  // 生成友好的默认标题
  const defaultTitle = generateDefaultTitle()

  return {
    type: selectedType.value!,
    title: componentTitle.value.trim() || defaultTitle,
    filters: {
      storeIds: filters.value.storeIds,
      products: filters.value.products,
      timeRange: filters.value.timeRange
    },
    metrics: metricSelection.value,
    pieRule: selectedType.value === 'pie' ? pieRule.value : undefined
  }
}

// 生成友好的默认标题
function generateDefaultTitle(): string {
  const typeName = getWidgetLabel(selectedType.value!)
  const storeCount = filters.value.storeIds.length
  const metricCount = metricSelection.value.selected.length

  // 根据配置生成更有意义的标题
  if (storeCount > 0 && metricCount > 0) {
    return `${typeName} - ${storeCount}门店${metricCount}指标`
  } else if (storeCount > 0) {
    return `${typeName} - ${storeCount}门店`
  } else if (metricCount > 0) {
    return `${typeName} - ${metricCount}指标`
  }
  return typeName
}

function loadFromComponentConfig(config: ComponentConfig) {
  // 安全检查：确保 config 存在且有效
  if (!config || !config.filters) {
    console.warn('Invalid component config:', config)
    return
  }
  selectedType.value = config.type
  filters.value = {
    storeIds: config.filters.storeIds || [],
    products: config.filters.products || {
      channels: [],
      categories: [],
      shelves: [],
      temperatures: [],
      shelfLifes: []
    },
    timeRange: config.filters.timeRange || {
      periodType: 'day',
      quickOption: 'today'
    }
  }
  metricSelection.value = config.metrics || { selected: [], calculationType: 'sum' }
  pieRule.value = config.pieRule
}

function handleAddToCanvas() {
  if (isConfigValid.value) {
    const config = buildComponentConfig()
    emit('addWidget', config)
    resetConfig()
  }
}

function handleEditConfig() {
  if (props.selectedWidget?.config?.componentConfig) {
    loadFromComponentConfig(props.selectedWidget.config.componentConfig)
  }
}

function handleDeleteWidget() {
  emit('deleteWidget')
}
</script>

<style scoped>
.config-panel {
  height: 100%;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section-header {
  margin-bottom: 16px;
}

.section-title {
  font-weight: 600;
  font-size: 15px;
  color: #1e293b;
  display: block;
}

.section-hint {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
  display: block;
}

/* Widget Type Selection */
.widget-type-section {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.widget-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.widget-card {
  position: relative;
  background: #ffffff;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.25s ease;
  overflow: hidden;
}

.widget-card:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.15);
  transform: translateY(-2px);
}

.widget-card.active {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.2);
}

.widget-preview {
  width: 100%;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  border-radius: 8px;
  margin-bottom: 10px;
  overflow: hidden;
}

.widget-card.active .widget-preview {
  background: rgba(255, 255, 255, 0.8);
}

.widget-preview :deep(.preview-svg) {
  width: 100%;
  height: 100%;
}

.widget-info {
  text-align: center;
}

.widget-name {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 2px;
}

.widget-desc {
  display: block;
  font-size: 11px;
  color: #64748b;
}

.widget-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  padding: 2px 8px;
  border-radius: 10px;
}

.badge-text {
  font-size: 10px;
  color: #ffffff;
  font-weight: 500;
}

.selected-check {
  position: absolute;
  bottom: 8px;
  right: 8px;
  width: 20px;
  height: 20px;
  background: #22c55e;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.selected-check .el-icon {
  color: #ffffff;
  font-size: 12px;
}

/* Step-based Configuration Flow */
.config-flow {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* Custom Step Indicator */
.step-indicator {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 8px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  position: relative;
}

.step-indicator::before {
  content: '';
  position: absolute;
  top: 24px;
  left: 24px;
  right: 24px;
  height: 2px;
  background: #e2e8f0;
  z-index: 0;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  position: relative;
  z-index: 1;
  flex: 1;
  min-width: 0;
}

.step-item:hover .step-circle {
  border-color: #3b82f6;
}

.step-circle {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #fff;
  border: 2px solid #d1d5db;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #9ca3af;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.step-item.is-active .step-circle {
  background: #3b82f6;
  border-color: #3b82f6;
  color: #fff;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
}

.step-item.is-finished .step-circle {
  background: #22c55e;
  border-color: #22c55e;
  color: #fff;
}

.step-label {
  margin-top: 6px;
  font-size: 11px;
  color: #9ca3af;
  text-align: center;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.step-item.is-active .step-label {
  color: #3b82f6;
  font-weight: 600;
}

.step-item.is-finished .step-label {
  color: #22c55e;
}

.step-content {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.step-panel {
  padding: 16px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
}

.step-header {
  margin-bottom: 16px;
}

.step-title {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 4px;
}

.step-desc {
  display: block;
  font-size: 12px;
  color: #718096;
}

.pie-rule-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e2e8f0;
}

/* Navigation Buttons */
.step-actions {
  display: flex;
  gap: 8px;
  padding: 12px 0;
  border-top: 1px solid #e2e8f0;
}

.step-actions .el-button {
  flex: 1;
}

/* Validation Errors */
.validation-errors {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.validation-errors :deep(.el-alert) {
  padding: 8px 12px;
}

.validation-errors :deep(.el-alert__title) {
  font-size: 12px;
}

/* Widget Properties */
.widget-properties {
  background: #f8fafc;
  border-radius: 8px;
  padding: 16px;
}

.widget-properties :deep(.el-form-item) {
  margin-bottom: 16px;
}

.widget-properties :deep(.el-form-item__label) {
  font-weight: 500;
  color: #4a5568;
}
</style>
