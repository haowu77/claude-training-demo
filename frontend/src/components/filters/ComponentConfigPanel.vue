<template>
  <div class="config-panel">
    <!-- 步骤指示器 -->
    <el-steps
      :active="currentStepIndex"
      :align-center="true"
      class="config-panel__steps"
    >
      <el-step
        v-for="step in steps"
        :key="step.key"
        :title="step.title"
        :description="step.description"
        :icon="step.icon"
      />
    </el-steps>

    <!-- 步骤内容区域 -->
    <div class="config-panel__content">
      <!-- 步骤1: 门店选择 -->
      <div v-show="currentStep === 'store'" class="config-panel__step">
        <h3 class="config-panel__step-title">选择门店</h3>
        <p class="config-panel__step-desc">选择要分析的门店范围，支持单选或多选</p>
        <StoreSelector
          v-model="config.stores"
          :multiple="true"
          placeholder="请选择门店"
        />
      </div>

      <!-- 步骤2: 商品筛选 -->
      <div v-show="currentStep === 'product'" class="config-panel__step">
        <h3 class="config-panel__step-title">筛选商品</h3>
        <p class="config-panel__step-desc">选择要分析的商品维度和范围</p>
        <ProductFilter v-model="config.product" />
      </div>

      <!-- 步骤3: 时间选择 -->
      <div v-show="currentStep === 'time'" class="config-panel__step">
        <h3 class="config-panel__step-title">选择时间范围</h3>
        <p class="config-panel__step-desc">设置数据分析的时间周期和范围</p>
        <TimeRangePicker
          v-model="config.timeRange"
          v-model:period-type="config.periodType"
        />
      </div>

      <!-- 步骤4: 指标选择 -->
      <div v-show="currentStep === 'metric'" class="config-panel__step">
        <h3 class="config-panel__step-title">选择分析指标</h3>
        <p class="config-panel__step-desc">选择要展示的数据指标和计算方式</p>
        <MetricSelector
          v-model="config.metrics"
          v-model:calculation-type="config.calculationType"
          :max-count="getMaxMetricCount"
        />
      </div>

      <!-- 步骤5: 预览确认 -->
      <div v-show="currentStep === 'preview'" class="config-panel__step">
        <h3 class="config-panel__step-title">配置预览</h3>
        <p class="config-panel__step-desc">确认配置信息后保存</p>

        <el-descriptions :column="1" border class="config-panel__preview">
          <el-descriptions-item label="图表类型">
            {{ getChartTypeName(chartType) }}
          </el-descriptions-item>
          <el-descriptions-item label="门店范围">
            {{ getStoresSummary }}
          </el-descriptions-item>
          <el-descriptions-item label="商品筛选">
            {{ getProductSummary }}
          </el-descriptions-item>
          <el-descriptions-item label="时间范围">
            {{ getTimeSummary }}
          </el-descriptions-item>
          <el-descriptions-item label="分析指标">
            {{ getMetricsSummary }}
          </el-descriptions-item>
          <el-descriptions-item label="计算方式">
            {{ getCalculationTypeName(config.calculationType) }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 组件标题和描述 -->
        <div class="config-panel__extra">
          <el-form label-width="80px">
            <el-form-item label="组件标题">
              <el-input
                v-model="config.title"
                placeholder="请输入组件标题"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>
            <el-form-item label="组件描述">
              <el-input
                v-model="config.description"
                type="textarea"
                placeholder="请输入组件描述（可选）"
                :rows="2"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 底部操作按钮 -->
    <div class="config-panel__footer">
      <el-button v-if="!isFirstStep" @click="handlePrev">
        上一步
      </el-button>
      <el-button v-if="!isLastStep" type="primary" @click="handleNext">
        下一步
      </el-button>
      <el-button v-if="isLastStep" type="primary" @click="handleSave">
        保存配置
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, reactive } from 'vue'
import StoreSelector from './StoreSelector.vue'
import ProductFilter from './ProductFilter.vue'
import TimeRangePicker from './TimeRangePicker.vue'
import MetricSelector from './MetricSelector.vue'
import type {
  ChartType,
  ConfigStep,
  ConfigStepInfo,
  ComponentConfig,
  CalculationType
} from '@/types/filter'

// Props 定义
interface Props {
  chartType: ChartType
  modelValue: Partial<ComponentConfig>
}

const props = withDefaults(defineProps<Props>(), {
  chartType: 'line',
  modelValue: () => ({})
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: ComponentConfig]
  save: [value: ComponentConfig]
}>()

// 步骤配置
const steps: ConfigStepInfo[] = [
  { key: 'store', title: '门店选择', description: '选择分析范围', icon: 'Shop' },
  { key: 'product', title: '商品筛选', description: '筛选商品维度', icon: 'Goods' },
  { key: 'time', title: '时间选择', description: '设置时间范围', icon: 'Calendar' },
  { key: 'metric', title: '指标选择', description: '选择分析指标', icon: 'DataAnalysis' },
  { key: 'preview', title: '预览确认', description: '确认并保存', icon: 'Check' }
]

// 当前步骤
const currentStep = ref<ConfigStep>('store')

// 当前步骤索引
const currentStepIndex = computed(() => {
  return steps.findIndex(s => s.key === currentStep.value)
})

// 是否是第一步
const isFirstStep = computed(() => currentStepIndex.value === 0)

// 是否是最后一步
const isLastStep = computed(() => currentStepIndex.value === steps.length - 1)

// 配置数据
const config = reactive<ComponentConfig>({
  chartType: props.chartType,
  stores: props.modelValue.stores || [],
  product: props.modelValue.product || {
    tab: 'channel',
    channels: [],
    categories: [],
    shelves: [],
    temperatureLayers: [],
    shelfLifeRanges: []
  },
  timeRange: props.modelValue.timeRange || {
    startDate: '',
    endDate: '',
    quickOption: undefined
  },
  periodType: props.modelValue.periodType || 'day',
  metrics: props.modelValue.metrics || [],
  calculationType: props.modelValue.calculationType || 'sum',
  title: props.modelValue.title || '',
  description: props.modelValue.description || ''
})

// 根据图表类型获取最大指标数量
const getMaxMetricCount = computed(() => {
  switch (props.chartType) {
    case 'pie':
      return 1
    case 'card':
      return 4
    case 'gauge':
      return 1
    default:
      return 10
  }
})

// 获取图表类型名称
const getChartTypeName = (type: ChartType): string => {
  const names: Record<ChartType, string> = {
    line: '折线图',
    bar: '柱状图',
    pie: '饼图',
    table: '表格',
    card: '指标卡',
    gauge: '仪表盘',
    scatter: '散点图'
  }
  return names[type] || type
}

// 获取计算方式名称
const getCalculationTypeName = (type: CalculationType): string => {
  const names: Record<CalculationType, string> = {
    sum: '求和',
    dailyAvg: '日均',
    storeAvg: '店均',
    storeDailyAvg: '店均日均'
  }
  return names[type] || type
}

// 门店摘要
const getStoresSummary = computed(() => {
  if (!config.stores || (Array.isArray(config.stores) && config.stores.length === 0)) {
    return '未选择'
  }
  if (Array.isArray(config.stores)) {
    return `已选择 ${config.stores.length} 家门店`
  }
  return '已选择 1 家门店'
})

// 商品筛选摘要
const getProductSummary = computed(() => {
  const { tab, channels, categories, shelves, temperatureLayers, shelfLifeRanges } = config.product
  const tabNames: Record<string, string> = {
    channel: '渠道',
    category: '品类',
    shelf: '货架',
    temperature: '温层',
    shelfLife: '保质期'
  }

  let count = 0
  switch (tab) {
    case 'channel':
      count = channels?.length || 0
      break
    case 'category':
      count = categories?.length || 0
      break
    case 'shelf':
      count = shelves?.length || 0
      break
    case 'temperature':
      count = temperatureLayers?.length || 0
      break
    case 'shelfLife':
      count = shelfLifeRanges?.length || 0
      break
  }

  return count > 0 ? `按${tabNames[tab]}筛选，已选 ${count} 项` : '未筛选'
})

// 时间摘要
const getTimeSummary = computed(() => {
  const { startDate, endDate } = config.timeRange
  if (!startDate || !endDate) {
    return '未选择'
  }
  return `${startDate} 至 ${endDate}`
})

// 指标摘要
const getMetricsSummary = computed(() => {
  if (!config.metrics || config.metrics.length === 0) {
    return '未选择'
  }
  return `已选择 ${config.metrics.length} 个指标`
})

// 上一步
const handlePrev = () => {
  const index = currentStepIndex.value
  if (index > 0) {
    const prevStep = steps[index - 1]
    if (prevStep) {
      currentStep.value = prevStep.key
    }
  }
}

// 下一步
const handleNext = () => {
  // 验证当前步骤
  if (!validateCurrentStep()) {
    return
  }

  const index = currentStepIndex.value
  if (index < steps.length - 1) {
    const nextStep = steps[index + 1]
    if (nextStep) {
      currentStep.value = nextStep.key
    }
    emitUpdate()
  }
}

// 验证当前步骤
const validateCurrentStep = (): boolean => {
  switch (currentStep.value) {
    case 'store':
      if (!config.stores || (Array.isArray(config.stores) && config.stores.length === 0)) {
        // 可以添加 ElMessage 提示
        return true // 允许跳过门店选择
      }
      return true

    case 'product':
      return true // 商品筛选可选

    case 'time':
      if (!config.timeRange.startDate || !config.timeRange.endDate) {
        // ElMessage.warning('请选择时间范围')
        return false
      }
      return true

    case 'metric':
      if (!config.metrics || config.metrics.length === 0) {
        // ElMessage.warning('请选择至少一个指标')
        return false
      }
      return true

    default:
      return true
  }
}

// 保存配置
const handleSave = () => {
  const finalConfig: ComponentConfig = {
    ...config,
    chartType: props.chartType
  }
  emit('save', finalConfig)
  emit('update:modelValue', finalConfig)
}

// 发送更新事件
const emitUpdate = () => {
  const finalConfig: ComponentConfig = {
    ...config,
    chartType: props.chartType
  }
  emit('update:modelValue', finalConfig)
}

// 监听外部值变化
watch(
  () => props.modelValue,
  newValue => {
    if (newValue.stores !== undefined) config.stores = newValue.stores
    if (newValue.product !== undefined) config.product = { ...config.product, ...newValue.product }
    if (newValue.timeRange !== undefined) config.timeRange = { ...config.timeRange, ...newValue.timeRange }
    if (newValue.periodType !== undefined) config.periodType = newValue.periodType
    if (newValue.metrics !== undefined) config.metrics = [...newValue.metrics]
    if (newValue.calculationType !== undefined) config.calculationType = newValue.calculationType
    if (newValue.title !== undefined) config.title = newValue.title
    if (newValue.description !== undefined) config.description = newValue.description
  },
  { deep: true }
)

watch(
  () => props.chartType,
  newValue => {
    config.chartType = newValue
  }
)

// 暴露方法
defineExpose({
  goToStep: (step: ConfigStep) => {
    currentStep.value = step
  },
  getCurrentConfig: () => ({ ...config }),
  reset: () => {
    currentStep.value = 'store'
    config.stores = []
    config.product = {
      tab: 'channel',
      channels: [],
      categories: [],
      shelves: [],
      temperatureLayers: [],
      shelfLifeRanges: []
    }
    config.timeRange = {
      startDate: '',
      endDate: '',
      quickOption: undefined
    }
    config.periodType = 'day'
    config.metrics = []
    config.calculationType = 'sum'
    config.title = ''
    config.description = ''
  }
})
</script>

<style scoped>
.config-panel {
  width: 100%;
  padding: 20px;
}

.config-panel__steps {
  margin-bottom: 32px;
}

.config-panel__content {
  min-height: 400px;
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fafafa;
}

.config-panel__step {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.config-panel__step-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.config-panel__step-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 24px;
}

.config-panel__preview {
  margin-bottom: 24px;
}

.config-panel__extra {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.config-panel__footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}
</style>
