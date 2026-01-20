<template>
  <div class="base-chart" ref="chartRef">
    <v-chart
      v-if="!loading && isReady"
      :option="chartOption"
      :autoresize="true"
      :theme="theme"
      :init-options="initOptions"
      @click="handleClick"
    />
    <div v-else class="chart-loading">
      <el-icon class="loading-icon"><Loading /></el-icon>
      <span>Loading...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import {
  LineChart,
  BarChart,
  PieChart,
  GaugeChart,
} from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DataZoomComponent,
  ToolboxComponent,
} from 'echarts/components'
import VChart from 'vue-echarts'
import type { EChartsOption } from 'echarts'
import { Loading } from '@element-plus/icons-vue'

// Register ECharts components
use([
  CanvasRenderer,
  LineChart,
  BarChart,
  PieChart,
  GaugeChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DataZoomComponent,
  ToolboxComponent,
])

interface Props {
  option: EChartsOption
  loading?: boolean
  theme?: 'light' | 'dark'
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  theme: 'light',
})

const emit = defineEmits<{
  click: [params: unknown]
}>()

const chartRef = ref<HTMLElement | null>(null)
const isReady = ref(false)

// Init options to prevent width/height warning
const initOptions = {
  renderer: 'canvas' as const,
}

// Wait for DOM to be ready before rendering chart
onMounted(() => {
  nextTick(() => {
    // Small delay to ensure container has dimensions
    setTimeout(() => {
      isReady.value = true
    }, 50)
  })
})

// Expose chart ref for parent component access
defineExpose({
  chartRef,
})

// Merge default options with provided options
const chartOption = computed<EChartsOption>(() => {
  const defaultOption: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderColor: '#e2e8f0',
      borderWidth: 1,
      textStyle: {
        color: '#2d3748',
      },
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true,
    },
  }

  return {
    ...defaultOption,
    ...props.option,
  }
})

// Handle chart click events
function handleClick(params: unknown) {
  emit('click', params)
}

// Watch for option changes
watch(
  () => props.option,
  () => {
    // Chart will automatically update due to reactive option
  },
  { deep: true }
)
</script>

<style scoped>
.base-chart {
  width: 100%;
  height: 100%;
  min-height: 300px;
}

.chart-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #718096;
}

.loading-icon {
  font-size: 32px;
  animation: rotate 1s linear infinite;
  margin-bottom: 8px;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
