<template>
  <div class="time-range-picker">
    <!-- 周期切换 -->
    <div class="time-range-picker__period">
      <span class="time-range-picker__label">统计周期:</span>
      <el-radio-group v-model="currentPeriodType" size="small" @change="handlePeriodChange">
        <el-radio-button
          v-for="period in periodTypes"
          :key="period.value"
          :value="period.value"
        >
          {{ period.label }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <!-- 快捷选项 -->
    <div class="time-range-picker__shortcuts">
      <span class="time-range-picker__label">快捷选项:</span>
      <div class="time-range-picker__shortcut-buttons">
        <el-button
          v-for="shortcut in currentShortcuts"
          :key="shortcut.key"
          :type="selectedQuickOption === shortcut.key ? 'primary' : 'default'"
          size="small"
          @click="handleShortcutClick(shortcut)"
        >
          {{ shortcut.label }}
        </el-button>
      </div>
    </div>

    <!-- 自定义时间范围 -->
    <div class="time-range-picker__custom">
      <span class="time-range-picker__label">自定义:</span>
      <el-date-picker
        v-model="dateRange"
        :type="datePickerType"
        :format="dateFormat"
        :value-format="valueFormat"
        :placeholder="startPlaceholder"
        :start-placeholder="startPlaceholder"
        :end-placeholder="endPlaceholder"
        :disabled-date="disabledDate"
        :disabled="disabled"
        range-separator="至"
        class="time-range-picker__date-picker"
        @change="handleDateChange"
      />
    </div>

    <!-- 选择结果展示 -->
    <div class="time-range-picker__result">
      <el-tag v-if="currentValue.startDate && currentValue.endDate" type="info" size="small">
        {{ formatDisplayDate(currentValue.startDate) }} 至 {{ formatDisplayDate(currentValue.endDate) }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { PeriodType, QuickTimeOption, TimeRangeValue, QuickTimeOptionConfig } from '@/types/filter'

// Props 定义
interface Props {
  modelValue?: TimeRangeValue
  periodType?: PeriodType
  disabled?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: () => ({
    startDate: '',
    endDate: '',
    quickOption: undefined
  }),
  periodType: 'day',
  disabled: false
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: TimeRangeValue]
  'update:periodType': [value: PeriodType]
}>()

// 周期类型配置
const periodTypes = [
  { value: 'day' as PeriodType, label: '按天' },
  { value: 'week' as PeriodType, label: '按周' },
  { value: 'month' as PeriodType, label: '按月' }
]

// 快捷选项配置
const shortcutConfigs: QuickTimeOptionConfig[] = [
  // 按天
  { key: 'today', label: '今日', periodType: 'day' },
  { key: 'yesterday', label: '昨日', periodType: 'day' },
  { key: 'last7Days', label: '近7天', periodType: 'day' },
  { key: 'last14Days', label: '近14天', periodType: 'day' },
  // 按周
  { key: 'thisWeek', label: '本周', periodType: 'week' },
  { key: 'lastWeek', label: '上周', periodType: 'week' },
  { key: 'last4Weeks', label: '近4周', periodType: 'week' },
  { key: 'last8Weeks', label: '近8周', periodType: 'week' },
  // 按月
  { key: 'thisMonth', label: '本月', periodType: 'month' },
  { key: 'lastMonth', label: '上月', periodType: 'month' },
  { key: 'last6Months', label: '近6月', periodType: 'month' },
  { key: 'last12Months', label: '近12月', periodType: 'month' }
]

// 当前周期类型
const currentPeriodType = ref<PeriodType>(props.periodType)

// 当前选择的快捷选项
const selectedQuickOption = ref<QuickTimeOption | undefined>(props.modelValue.quickOption)

// 当前值
const currentValue = ref<TimeRangeValue>({ ...props.modelValue })

// 日期范围
const dateRange = ref<[string, string] | null>(
  props.modelValue.startDate && props.modelValue.endDate
    ? [props.modelValue.startDate, props.modelValue.endDate]
    : null
)

// 根据周期类型过滤快捷选项
const currentShortcuts = computed(() => {
  return shortcutConfigs.filter(config => config.periodType === currentPeriodType.value)
})

// 日期选择器类型
const datePickerType = computed(() => {
  switch (currentPeriodType.value) {
    case 'week':
      return 'daterange'
    case 'month':
      return 'monthrange'
    default:
      return 'daterange'
  }
})

// 日期格式
const dateFormat = computed(() => {
  switch (currentPeriodType.value) {
    case 'month':
      return 'YYYY-MM'
    default:
      return 'YYYY-MM-DD'
  }
})

// 值格式
const valueFormat = computed(() => {
  switch (currentPeriodType.value) {
    case 'month':
      return 'YYYY-MM'
    default:
      return 'YYYY-MM-DD'
  }
})

// 开始占位符
const startPlaceholder = computed(() => {
  switch (currentPeriodType.value) {
    case 'month':
      return '开始月份'
    case 'week':
      return '开始日期'
    default:
      return '开始日期'
  }
})

// 结束占位符
const endPlaceholder = computed(() => {
  switch (currentPeriodType.value) {
    case 'month':
      return '结束月份'
    case 'week':
      return '结束日期'
    default:
      return '结束日期'
  }
})

// 禁用日期
const disabledDate = (date: Date) => {
  return date > new Date()
}

// 处理周期类型变化
const handlePeriodChange = (period: PeriodType) => {
  currentPeriodType.value = period
  // 清空选择
  selectedQuickOption.value = undefined
  dateRange.value = null
  currentValue.value = {
    startDate: '',
    endDate: '',
    quickOption: undefined
  }
  emit('update:periodType', period)
  emit('update:modelValue', currentValue.value)
}

// 处理快捷选项点击
const handleShortcutClick = (shortcut: QuickTimeOptionConfig) => {
  selectedQuickOption.value = shortcut.key
  const range = calculateDateRange(shortcut.key)
  dateRange.value = [range.startDate, range.endDate]
  currentValue.value = {
    ...range,
    quickOption: shortcut.key
  }
  emit('update:modelValue', currentValue.value)
}

// 处理日期变化
const handleDateChange = (value: [string, string] | null) => {
  selectedQuickOption.value = undefined
  if (value) {
    currentValue.value = {
      startDate: value[0],
      endDate: value[1],
      quickOption: undefined
    }
  } else {
    currentValue.value = {
      startDate: '',
      endDate: '',
      quickOption: undefined
    }
  }
  emit('update:modelValue', currentValue.value)
}

// 计算日期范围
const calculateDateRange = (option: QuickTimeOption): { startDate: string; endDate: string } => {
  const today = new Date()
  const formatDate = (date: Date): string => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return currentPeriodType.value === 'month' ? `${year}-${month}` : `${year}-${month}-${day}`
  }

  const getStartOfWeek = (date: Date): Date => {
    const d = new Date(date)
    const day = d.getDay()
    const diff = d.getDate() - day + (day === 0 ? -6 : 1) // 周一为一周开始
    d.setDate(diff)
    return d
  }

  const getEndOfWeek = (date: Date): Date => {
    const start = getStartOfWeek(date)
    const end = new Date(start)
    end.setDate(start.getDate() + 6)
    return end
  }

  let startDate: Date
  let endDate: Date

  switch (option) {
    case 'today':
      startDate = today
      endDate = today
      break

    case 'yesterday':
      startDate = new Date(today)
      startDate.setDate(today.getDate() - 1)
      endDate = startDate
      break

    case 'last7Days':
      endDate = today
      startDate = new Date(today)
      startDate.setDate(today.getDate() - 6)
      break

    case 'last14Days':
      endDate = today
      startDate = new Date(today)
      startDate.setDate(today.getDate() - 13)
      break

    case 'thisWeek':
      startDate = getStartOfWeek(today)
      endDate = today
      break

    case 'lastWeek':
      const lastWeekStart = getStartOfWeek(today)
      lastWeekStart.setDate(lastWeekStart.getDate() - 7)
      startDate = lastWeekStart
      endDate = getEndOfWeek(lastWeekStart)
      break

    case 'last4Weeks':
      endDate = getEndOfWeek(today)
      startDate = new Date(endDate)
      startDate.setDate(endDate.getDate() - 27)
      break

    case 'last8Weeks':
      endDate = getEndOfWeek(today)
      startDate = new Date(endDate)
      startDate.setDate(endDate.getDate() - 55)
      break

    case 'thisMonth':
      startDate = new Date(today.getFullYear(), today.getMonth(), 1)
      endDate = today
      break

    case 'lastMonth':
      startDate = new Date(today.getFullYear(), today.getMonth() - 1, 1)
      endDate = new Date(today.getFullYear(), today.getMonth(), 0)
      break

    case 'last6Months':
      startDate = new Date(today.getFullYear(), today.getMonth() - 5, 1)
      endDate = new Date(today.getFullYear(), today.getMonth() + 1, 0)
      break

    case 'last12Months':
      startDate = new Date(today.getFullYear(), today.getMonth() - 11, 1)
      endDate = new Date(today.getFullYear(), today.getMonth() + 1, 0)
      break

    default:
      startDate = today
      endDate = today
  }

  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

// 格式化显示日期
const formatDisplayDate = (date: string): string => {
  if (!date) return ''
  if (currentPeriodType.value === 'month') {
    return date
  }
  return date
}

// 监听外部值变化
watch(
  () => props.modelValue,
  newValue => {
    currentValue.value = { ...newValue }
    selectedQuickOption.value = newValue.quickOption
    if (newValue.startDate && newValue.endDate) {
      dateRange.value = [newValue.startDate, newValue.endDate]
    } else {
      dateRange.value = null
    }
  },
  { deep: true }
)

watch(
  () => props.periodType,
  newValue => {
    currentPeriodType.value = newValue
  }
)

// 暴露方法
defineExpose({
  reset: () => {
    selectedQuickOption.value = undefined
    dateRange.value = null
    currentValue.value = {
      startDate: '',
      endDate: '',
      quickOption: undefined
    }
    emit('update:modelValue', currentValue.value)
  }
})
</script>

<style scoped>
.time-range-picker {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.time-range-picker__period,
.time-range-picker__shortcuts,
.time-range-picker__custom {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.time-range-picker__label {
  flex-shrink: 0;
  width: 70px;
  font-size: 14px;
  color: #606266;
  line-height: 32px;
}

.time-range-picker__shortcut-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.time-range-picker__date-picker {
  width: 280px;
}

.time-range-picker__result {
  padding-left: 82px;
}
</style>
