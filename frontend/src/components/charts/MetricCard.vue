<template>
  <div
    class="metric-card"
    :class="{ 'is-loading': loading }"
    :data-positive-is-bad="!positiveIsGood"
  >
    <div v-if="loading" class="metric-loading">
      <el-icon class="loading-icon"><Loading /></el-icon>
    </div>
    <template v-else>
      <div class="metric-header">
        <span class="metric-title">{{ title }}</span>
        <el-tooltip v-if="tooltip" :content="tooltip" placement="top">
          <el-icon class="info-icon"><InfoFilled /></el-icon>
        </el-tooltip>
      </div>
      <div class="metric-body">
        <span class="metric-value">{{ formattedValue }}</span>
        <span v-if="unit" class="metric-unit">{{ unit }}</span>
      </div>
      <!-- 双指标显示：同比和环比 -->
      <div v-if="showDualTrend" class="metric-footer dual-trend">
        <div class="trend-item">
          <span class="trend-label">同比</span>
          <span
            class="metric-trend"
            :class="getTrendClass(yoyTrendDirection)"
          >
            <el-icon v-if="yoyTrendDirection === 'up'"><ArrowUp /></el-icon>
            <el-icon v-else-if="yoyTrendDirection === 'down'"><ArrowDown /></el-icon>
            <el-icon v-else><Minus /></el-icon>
            <span class="trend-value">{{ formattedYoyValue }}</span>
          </span>
        </div>
        <div class="trend-item">
          <span class="trend-label">环比</span>
          <span
            class="metric-trend"
            :class="getTrendClass(momTrendDirection)"
          >
            <el-icon v-if="momTrendDirection === 'up'"><ArrowUp /></el-icon>
            <el-icon v-else-if="momTrendDirection === 'down'"><ArrowDown /></el-icon>
            <el-icon v-else><Minus /></el-icon>
            <span class="trend-value">{{ formattedMomValue }}</span>
          </span>
        </div>
      </div>
      <!-- 单指标显示 -->
      <div v-else-if="showTrend" class="metric-footer">
        <span
          class="metric-trend"
          :class="getTrendClass(trendDirection)"
        >
          <el-icon v-if="trendDirection === 'up'"><ArrowUp /></el-icon>
          <el-icon v-else-if="trendDirection === 'down'"><ArrowDown /></el-icon>
          <el-icon v-else><Minus /></el-icon>
          <span class="trend-value">{{ formattedTrendValue }}</span>
        </span>
        <span class="trend-label">{{ trendLabel }}</span>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Loading, InfoFilled, ArrowUp, ArrowDown, Minus } from '@element-plus/icons-vue'

interface Props {
  /** Card title */
  title: string
  /** Main value to display */
  value: number | string
  /** Unit of the value */
  unit?: string
  /** Trend direction: 'up', 'down', or 'neutral' */
  trend?: 'up' | 'down' | 'neutral'
  /** Trend value (percentage or absolute) */
  trendValue?: number | string
  /** Label for the trend (e.g., '同比', '环比') */
  trendLabel?: string
  /** Whether positive trend is good (affects color) */
  positiveIsGood?: boolean
  /** Loading state */
  loading?: boolean
  /** Tooltip text */
  tooltip?: string
  /** Number of decimal places for value */
  precision?: number
  /** Format value as percentage */
  isPercentage?: boolean
  /** Year-over-Year value (同比) */
  yoyValue?: number | string
  /** Month-over-Month value (环比) */
  momValue?: number | string
}

const props = withDefaults(defineProps<Props>(), {
  unit: '',
  trend: undefined,
  trendValue: undefined,
  trendLabel: '较上期',
  positiveIsGood: true,
  loading: false,
  tooltip: '',
  precision: 2,
  isPercentage: false,
  yoyValue: undefined,
  momValue: undefined,
})

// Format the main value
const formattedValue = computed(() => {
  if (typeof props.value === 'string') {
    return props.value
  }

  const num = props.value

  // Format large numbers with abbreviations
  if (Math.abs(num) >= 1e8) {
    return (num / 1e8).toFixed(props.precision) + '亿'
  } else if (Math.abs(num) >= 1e4) {
    return (num / 1e4).toFixed(props.precision) + '万'
  }

  if (props.isPercentage) {
    return num.toFixed(props.precision) + '%'
  }

  return num.toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: props.precision,
  })
})

// Determine if trend should be shown
const showTrend = computed(() => {
  return props.trend !== undefined || props.trendValue !== undefined
})

// Calculate trend direction
const trendDirection = computed(() => {
  if (props.trend) {
    return props.trend
  }

  if (typeof props.trendValue === 'number') {
    if (props.trendValue > 0) return 'up'
    if (props.trendValue < 0) return 'down'
    return 'neutral'
  }

  return 'neutral'
})

// Format trend value
const formattedTrendValue = computed(() => {
  if (props.trendValue === undefined) return ''

  if (typeof props.trendValue === 'string') {
    return props.trendValue
  }

  const absValue = Math.abs(props.trendValue)
  return absValue.toFixed(props.precision) + '%'
})

// Check if dual trend mode (both YoY and MoM)
const showDualTrend = computed(() => {
  return props.yoyValue !== undefined && props.momValue !== undefined
})

// Calculate YoY trend direction
const yoyTrendDirection = computed(() => {
  if (typeof props.yoyValue === 'number') {
    if (props.yoyValue > 0) return 'up'
    if (props.yoyValue < 0) return 'down'
  }
  return 'neutral'
})

// Calculate MoM trend direction
const momTrendDirection = computed(() => {
  if (typeof props.momValue === 'number') {
    if (props.momValue > 0) return 'up'
    if (props.momValue < 0) return 'down'
  }
  return 'neutral'
})

// Format YoY value
const formattedYoyValue = computed(() => {
  if (props.yoyValue === undefined) return ''
  if (typeof props.yoyValue === 'string') return props.yoyValue
  const absValue = Math.abs(props.yoyValue)
  return absValue.toFixed(props.precision) + '%'
})

// Format MoM value
const formattedMomValue = computed(() => {
  if (props.momValue === undefined) return ''
  if (typeof props.momValue === 'string') return props.momValue
  const absValue = Math.abs(props.momValue)
  return absValue.toFixed(props.precision) + '%'
})

// Get trend CSS class based on direction
const getTrendClass = (direction: 'up' | 'down' | 'neutral') => {
  return {
    'trend-up': direction === 'up',
    'trend-down': direction === 'down',
    'trend-neutral': direction === 'neutral',
  }
}
</script>

<style scoped>
.metric-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: box-shadow 0.3s ease;
  min-height: 120px;
  display: flex;
  flex-direction: column;
}

.metric-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.metric-card.is-loading {
  justify-content: center;
  align-items: center;
}

.metric-loading {
  display: flex;
  align-items: center;
  justify-content: center;
}

.loading-icon {
  font-size: 24px;
  color: #718096;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.metric-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.metric-title {
  font-size: 14px;
  color: #718096;
  font-weight: 500;
}

.info-icon {
  font-size: 14px;
  color: #a0aec0;
  cursor: help;
}

.metric-body {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin-bottom: 12px;
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a202c;
  line-height: 1.2;
}

.metric-unit {
  font-size: 14px;
  color: #718096;
  font-weight: 500;
}

.metric-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: auto;
}

.metric-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 14px;
  font-weight: 600;
}

.trend-up {
  color: #48bb78;
}

.trend-down {
  color: #f56565;
}

.trend-neutral {
  color: #718096;
}

/* When positive is NOT good (e.g., costs, errors), reverse colors */
.metric-card[data-positive-is-bad="true"] .trend-up {
  color: #f56565;
}

.metric-card[data-positive-is-bad="true"] .trend-down {
  color: #48bb78;
}

.trend-value {
  font-size: 14px;
}

.trend-label {
  font-size: 12px;
  color: #a0aec0;
}

/* Dual trend display (同比/环比) */
.dual-trend {
  display: flex;
  justify-content: space-between;
  gap: 16px;
}

.trend-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.trend-item .trend-label {
  font-size: 12px;
  color: #718096;
  font-weight: 500;
}

.trend-item .metric-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
  font-weight: 600;
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .metric-card {
    padding: 16px;
    min-height: 100px;
  }

  .metric-value {
    font-size: 24px;
  }

  .metric-title {
    font-size: 13px;
  }

  .dual-trend {
    flex-direction: column;
    gap: 8px;
  }

  .trend-item .metric-trend {
    font-size: 12px;
  }
}
</style>
