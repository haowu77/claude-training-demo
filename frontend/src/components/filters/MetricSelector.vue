<template>
  <div class="metric-selector">
    <!-- 计算方式选择 -->
    <div class="metric-selector__calculation">
      <span class="metric-selector__label">计算方式:</span>
      <el-radio-group v-model="currentCalculationType" size="small" @change="handleCalculationChange">
        <el-radio-button
          v-for="calc in calculationTypes"
          :key="calc.key"
          :value="calc.key"
        >
          <el-tooltip :content="calc.description" placement="top" :show-after="500">
            <span>{{ calc.label }}</span>
          </el-tooltip>
        </el-radio-button>
      </el-radio-group>
    </div>

    <!-- 已选指标展示 -->
    <div class="metric-selector__selected">
      <span class="metric-selector__label">已选指标:</span>
      <div class="metric-selector__selected-tags">
        <el-tag
          v-for="metricId in selectedMetrics"
          :key="metricId"
          closable
          size="small"
          @close="handleRemoveMetric(metricId)"
        >
          {{ getMetricName(metricId) }}
        </el-tag>
        <span v-if="selectedMetrics.length === 0" class="metric-selector__empty">
          请从下方选择指标
        </span>
        <span v-if="maxCount" class="metric-selector__count">
          ({{ selectedMetrics.length }}/{{ maxCount }})
        </span>
      </div>
    </div>

    <!-- 指标分类展开选择 -->
    <div class="metric-selector__categories">
      <el-collapse v-model="expandedCategories" accordion>
        <el-collapse-item
          v-for="category in metricCategories"
          :key="category.id"
          :name="category.id"
        >
          <template #title>
            <div class="metric-selector__category-title">
              <span>{{ category.name }}</span>
              <el-tag size="small" type="info">
                {{ getCategorySelectedCount(category) }}/{{ category.metrics.length }}
              </el-tag>
            </div>
          </template>

          <div class="metric-selector__metrics">
            <el-checkbox-group v-model="selectedMetrics" @change="handleMetricsChange">
              <div
                v-for="metric in category.metrics"
                :key="metric.id"
                class="metric-selector__metric-item"
              >
                <el-checkbox
                  :value="metric.id"
                  :label="metric.id"
                  :disabled="isMetricDisabled(metric.id)"
                >
                  <div class="metric-selector__metric-content">
                    <span class="metric-selector__metric-name">{{ metric.name }}</span>
                    <span v-if="metric.unit" class="metric-selector__metric-unit">({{ metric.unit }})</span>
                  </div>
                </el-checkbox>
                <el-tooltip v-if="metric.description" :content="metric.description" placement="right">
                  <el-icon class="metric-selector__metric-info">
                    <InfoFilled />
                  </el-icon>
                </el-tooltip>
              </div>
            </el-checkbox-group>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- 操作按钮 -->
    <div class="metric-selector__actions">
      <el-button size="small" @click="handleClear">
        清空选择
      </el-button>
      <el-button size="small" type="primary" link @click="handleSelectRecommended">
        选择推荐指标
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'
import type {
  CalculationType,
  CalculationTypeConfig,
  MetricCategory
} from '@/types/filter'

// Props 定义
interface Props {
  modelValue?: (string | number)[]
  calculationType?: CalculationType
  maxCount?: number
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: () => [],
  calculationType: 'sum',
  maxCount: 10,
  disabled: false
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: (string | number)[]]
  'update:calculationType': [value: CalculationType]
}>()

// 计算方式配置
const calculationTypes: CalculationTypeConfig[] = [
  { key: 'sum', label: '求和', description: '对选定时间范围内的数据求和' },
  { key: 'dailyAvg', label: '日均', description: '计算每日平均值' },
  { key: 'storeAvg', label: '店均', description: '计算每店平均值' },
  { key: 'storeDailyAvg', label: '店均日均', description: '计算每店每日平均值' }
]

// 当前计算方式
const currentCalculationType = ref<CalculationType>(props.calculationType)

// 选中的指标
const selectedMetrics = ref<(string | number)[]>(
  Array.isArray(props.modelValue) ? [...props.modelValue] : []
)

// 展开的分类
const expandedCategories = ref<string | number>('')

// 指标分类数据
const metricCategories = ref<MetricCategory[]>([])

// 根据ID获取指标名称
const getMetricName = (id: string | number): string => {
  for (const category of metricCategories.value) {
    const metric = category.metrics.find(m => m.id === id)
    if (metric) {
      return metric.name
    }
  }
  return String(id)
}

// 获取分类中已选择的数量
const getCategorySelectedCount = (category: MetricCategory): number => {
  return category.metrics.filter(m => selectedMetrics.value.includes(m.id)).length
}

// 判断指标是否禁用
const isMetricDisabled = (id: string | number): boolean => {
  if (props.disabled) return true
  if (!props.maxCount) return false
  // 如果已经选中，不禁用（允许取消选择）
  if (selectedMetrics.value.includes(id)) return false
  // 如果已达上限，禁用未选中的
  return selectedMetrics.value.length >= props.maxCount
}

// 处理计算方式变化
const handleCalculationChange = (value: CalculationType) => {
  emit('update:calculationType', value)
}

// 处理指标选择变化
const handleMetricsChange = (value: (string | number)[]) => {
  // 如果有最大数量限制，截取
  if (props.maxCount && value.length > props.maxCount) {
    value = value.slice(0, props.maxCount)
    selectedMetrics.value = value
  }
  emit('update:modelValue', value)
}

// 移除指标
const handleRemoveMetric = (id: string | number) => {
  selectedMetrics.value = selectedMetrics.value.filter(m => m !== id)
  emit('update:modelValue', selectedMetrics.value)
}

// 清空选择
const handleClear = () => {
  selectedMetrics.value = []
  emit('update:modelValue', [])
}

// 选择推荐指标
const handleSelectRecommended = () => {
  // 推荐指标ID列表
  const recommendedIds = ['sales_amount', 'sales_qty', 'gross_profit', 'gross_profit_rate']
  const validIds = recommendedIds.filter(id => {
    return metricCategories.value.some(cat =>
      cat.metrics.some(m => m.id === id)
    )
  })

  const limitedIds = props.maxCount ? validIds.slice(0, props.maxCount) : validIds
  selectedMetrics.value = limitedIds
  emit('update:modelValue', limitedIds)
}

// 加载指标数据
const loadMetrics = async () => {
  // 模拟API数据加载
  // 实际项目中应替换为真实API调用
  metricCategories.value = [
    {
      id: 'sales',
      name: '销售指标',
      code: 'sales',
      metrics: [
        { id: 'sales_amount', name: '销售额', code: 'sales_amount', unit: '元', description: '商品销售总金额' },
        { id: 'sales_qty', name: '销售数量', code: 'sales_qty', unit: '件', description: '商品销售总件数' },
        { id: 'order_count', name: '订单数', code: 'order_count', unit: '单', description: '成交订单总数' },
        { id: 'avg_order_amount', name: '客单价', code: 'avg_order_amount', unit: '元', description: '平均每单金额' },
        { id: 'avg_price', name: '平均售价', code: 'avg_price', unit: '元', description: '商品平均售价' }
      ]
    },
    {
      id: 'profit',
      name: '利润指标',
      code: 'profit',
      metrics: [
        { id: 'gross_profit', name: '毛利额', code: 'gross_profit', unit: '元', description: '销售毛利总额' },
        { id: 'gross_profit_rate', name: '毛利率', code: 'gross_profit_rate', unit: '%', description: '毛利占销售额比例' },
        { id: 'net_profit', name: '净利润', code: 'net_profit', unit: '元', description: '扣除成本后的净利润' },
        { id: 'net_profit_rate', name: '净利率', code: 'net_profit_rate', unit: '%', description: '净利润占销售额比例' }
      ]
    },
    {
      id: 'inventory',
      name: '库存指标',
      code: 'inventory',
      metrics: [
        { id: 'stock_qty', name: '库存数量', code: 'stock_qty', unit: '件', description: '当前库存件数' },
        { id: 'stock_amount', name: '库存金额', code: 'stock_amount', unit: '元', description: '当前库存总金额' },
        { id: 'turnover_days', name: '周转天数', code: 'turnover_days', unit: '天', description: '库存平均周转天数' },
        { id: 'turnover_rate', name: '周转率', code: 'turnover_rate', unit: '次', description: '库存周转次数' },
        { id: 'out_of_stock_rate', name: '缺货率', code: 'out_of_stock_rate', unit: '%', description: '缺货商品占比' }
      ]
    },
    {
      id: 'loss',
      name: '损耗指标',
      code: 'loss',
      metrics: [
        { id: 'loss_qty', name: '损耗数量', code: 'loss_qty', unit: '件', description: '损耗商品件数' },
        { id: 'loss_amount', name: '损耗金额', code: 'loss_amount', unit: '元', description: '损耗商品总金额' },
        { id: 'loss_rate', name: '损耗率', code: 'loss_rate', unit: '%', description: '损耗占进货比例' },
        { id: 'expired_qty', name: '过期数量', code: 'expired_qty', unit: '件', description: '过期商品件数' }
      ]
    },
    {
      id: 'operation',
      name: '运营指标',
      code: 'operation',
      metrics: [
        { id: 'visitor_count', name: '客流量', code: 'visitor_count', unit: '人', description: '进店顾客数' },
        { id: 'conversion_rate', name: '转化率', code: 'conversion_rate', unit: '%', description: '成交顾客占客流比例' },
        { id: 'repurchase_rate', name: '复购率', code: 'repurchase_rate', unit: '%', description: '重复购买顾客比例' },
        { id: 'sku_count', name: 'SKU数', code: 'sku_count', unit: '个', description: '在售商品品种数' }
      ]
    }
  ]

  // 默认展开第一个分类
  if (metricCategories.value.length > 0) {
    const firstCategory = metricCategories.value[0]
    if (firstCategory) {
      expandedCategories.value = firstCategory.id
    }
  }
}

// 监听外部值变化
watch(
  () => props.modelValue,
  newValue => {
    selectedMetrics.value = Array.isArray(newValue) ? [...newValue] : []
  },
  { deep: true }
)

watch(
  () => props.calculationType,
  newValue => {
    currentCalculationType.value = newValue
  }
)

// 组件挂载时加载数据
onMounted(() => {
  loadMetrics()
})

// 暴露方法
defineExpose({
  refresh: loadMetrics,
  clear: handleClear,
  selectRecommended: handleSelectRecommended
})
</script>

<style scoped>
.metric-selector {
  width: 100%;
}

.metric-selector__calculation,
.metric-selector__selected {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
}

.metric-selector__label {
  flex-shrink: 0;
  width: 70px;
  font-size: 14px;
  color: #606266;
  line-height: 32px;
}

.metric-selector__selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-height: 32px;
}

.metric-selector__empty {
  color: #909399;
  font-size: 14px;
}

.metric-selector__count {
  color: #909399;
  font-size: 12px;
  margin-left: 8px;
}

.metric-selector__categories {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 16px;
}

.metric-selector__category-title {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.metric-selector__metrics {
  padding: 8px 0;
}

.metric-selector__metric-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  transition: background-color 0.2s;
}

.metric-selector__metric-item:hover {
  background-color: #f5f7fa;
}

.metric-selector__metric-content {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.metric-selector__metric-name {
  font-size: 14px;
}

.metric-selector__metric-unit {
  font-size: 12px;
  color: #909399;
}

.metric-selector__metric-info {
  margin-left: 8px;
  color: #909399;
  cursor: pointer;
}

.metric-selector__metric-info:hover {
  color: #409eff;
}

.metric-selector__actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
