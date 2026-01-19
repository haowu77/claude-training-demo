<template>
  <BaseChart :option="chartOption" :loading="loading" :theme="theme" @click="handleClick" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import BaseChart from './BaseChart.vue'
import type { EChartsOption, LineSeriesOption } from 'echarts'

interface SeriesItem {
  name: string
  data: number[]
  color?: string
  /** 是否显示为面积图 */
  showArea?: boolean
  /** 线条样式: solid, dashed, dotted */
  lineStyle?: 'solid' | 'dashed' | 'dotted'
  /** 线条宽度 */
  lineWidth?: number
  /** 是否显示数据标签 */
  showLabel?: boolean
  /** 是否使用右侧Y轴 */
  yAxisIndex?: number
  /** 标记点配置 */
  markPoints?: ('max' | 'min')[]
  /** 标记线配置 */
  markLines?: ('average' | 'max' | 'min')[]
}

interface Props {
  /** 图表标题 */
  title?: string
  /** X轴数据 */
  xData?: string[]
  /** 数据系列 */
  series?: SeriesItem[]
  /** 加载状态 */
  loading?: boolean
  /** 主题 */
  theme?: 'light' | 'dark'
  /** 是否平滑曲线 */
  smooth?: boolean
  /** 是否显示面积 */
  showArea?: boolean
  /** 是否显示数据缩放 */
  showDataZoom?: boolean
  /** 数据缩放起始百分比 */
  dataZoomStart?: number
  /** 数据缩放结束百分比 */
  dataZoomEnd?: number
  /** X轴类型: category(类目轴), time(时间轴) */
  xAxisType?: 'category' | 'time'
  /** 是否显示双Y轴 */
  dualYAxis?: boolean
  /** 左侧Y轴名称 */
  yAxisName?: string
  /** 右侧Y轴名称 */
  yAxisNameRight?: string
  /** 是否显示图例 */
  showLegend?: boolean
  /** 图例位置 */
  legendPosition?: 'top' | 'bottom' | 'left' | 'right'
  /** tooltip触发方式 */
  tooltipTrigger?: 'axis' | 'item'
  /** 网格边距 */
  gridMargin?: { top?: number; right?: number; bottom?: number; left?: number }
  /** Y轴最小值 */
  yMin?: number
  /** Y轴最大值 */
  yMax?: number
  /** 是否显示数据点 */
  showSymbol?: boolean
  /** 数据点大小 */
  symbolSize?: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  xData: () => [],
  series: () => [],
  loading: false,
  theme: 'light',
  smooth: true,
  showArea: false,
  showDataZoom: false,
  dataZoomStart: 0,
  dataZoomEnd: 100,
  xAxisType: 'category',
  dualYAxis: false,
  yAxisName: '',
  yAxisNameRight: '',
  showLegend: true,
  legendPosition: 'bottom',
  tooltipTrigger: 'axis',
  gridMargin: () => ({}),
  yMin: undefined,
  yMax: undefined,
  showSymbol: true,
  symbolSize: 4,
})

const emit = defineEmits<{
  click: [params: unknown]
}>()

// 默认颜色
const defaultColors = [
  '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de',
  '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc', '#48b8d0'
]

// 计算图例配置
const legendConfig = computed(() => {
  if (!props.showLegend) return { show: false }

  const positionMap = {
    top: { top: 10, left: 'center' },
    bottom: { bottom: 0, left: 'center' },
    left: { left: 10, top: 'center', orient: 'vertical' },
    right: { right: 10, top: 'center', orient: 'vertical' },
  }

  return {
    show: true,
    data: props.series.map(s => s.name),
    ...positionMap[props.legendPosition],
  }
})

// 计算网格配置
const gridConfig = computed(() => {
  const defaultMargin = {
    top: props.title ? 50 : 30,
    right: props.dualYAxis ? 60 : 30,
    bottom: props.showDataZoom ? 80 : (props.showLegend && props.legendPosition === 'bottom' ? 40 : 20),
    left: 50,
  }

  return {
    ...defaultMargin,
    ...props.gridMargin,
    containLabel: true,
  }
})

// 构建Y轴配置
const yAxisConfig = computed(() => {
  const baseAxis = {
    type: 'value' as const,
    name: props.yAxisName,
    nameTextStyle: {
      color: '#718096',
      fontSize: 12,
    },
    axisLine: {
      show: false,
    },
    splitLine: {
      lineStyle: {
        color: '#e2e8f0',
        type: 'dashed' as const,
      },
    },
    axisLabel: {
      color: '#718096',
    },
    min: props.yMin,
    max: props.yMax,
  }

  if (!props.dualYAxis) {
    return baseAxis
  }

  return [
    baseAxis,
    {
      ...baseAxis,
      name: props.yAxisNameRight,
      splitLine: { show: false },
    },
  ]
})

// 构建数据缩放配置
const dataZoomConfig = computed(() => {
  if (!props.showDataZoom) return []

  return [
    {
      type: 'slider',
      show: true,
      start: props.dataZoomStart,
      end: props.dataZoomEnd,
      bottom: 10,
      height: 20,
      borderColor: '#e2e8f0',
      fillerColor: 'rgba(80, 112, 198, 0.2)',
      handleStyle: {
        color: '#5470c6',
      },
    },
    {
      type: 'inside',
      start: props.dataZoomStart,
      end: props.dataZoomEnd,
    },
  ]
})

// 构建系列数据
const seriesConfig = computed<LineSeriesOption[]>(() => {
  return props.series.map((s, index) => {
    const color = s.color || defaultColors[index % defaultColors.length]

    const series: LineSeriesOption = {
      name: s.name,
      type: 'line',
      data: s.data,
      smooth: props.smooth,
      yAxisIndex: s.yAxisIndex || 0,
      showSymbol: props.showSymbol,
      symbolSize: props.symbolSize,
      itemStyle: { color },
      lineStyle: {
        width: s.lineWidth || 2,
        type: s.lineStyle || 'solid',
      },
      areaStyle: (s.showArea ?? props.showArea)
        ? { opacity: 0.3 }
        : undefined,
      label: s.showLabel
        ? {
            show: true,
            position: 'top',
            fontSize: 11,
            color: '#718096',
          }
        : undefined,
    }

    // 标记点
    if (s.markPoints && s.markPoints.length > 0) {
      series.markPoint = {
        data: s.markPoints.map(type => ({
          type,
          name: type === 'max' ? '最大值' : '最小值',
        })),
        symbolSize: 50,
        label: {
          fontSize: 11,
        },
      }
    }

    // 标记线
    if (s.markLines && s.markLines.length > 0) {
      series.markLine = {
        silent: true,
        data: s.markLines.map(type => ({
          type,
          name: type === 'average' ? '平均值' : type === 'max' ? '最大值' : '最小值',
        })),
        label: {
          fontSize: 11,
          position: 'end',
        },
      }
    }

    return series
  })
})

const chartOption = computed<EChartsOption>(() => ({
  title: props.title
    ? {
        text: props.title,
        textStyle: {
          fontSize: 14,
          fontWeight: 600,
          color: '#1a202c',
        },
      }
    : undefined,
  tooltip: {
    trigger: props.tooltipTrigger,
    axisPointer: {
      type: 'cross',
      crossStyle: {
        color: '#999',
      },
    },
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e2e8f0',
    borderWidth: 1,
    textStyle: {
      color: '#1a202c',
    },
    extraCssText: 'box-shadow: 0 2px 8px rgba(0,0,0,0.1);',
  },
  legend: legendConfig.value,
  grid: gridConfig.value,
  xAxis: {
    type: props.xAxisType,
    data: props.xAxisType === 'category' ? props.xData : undefined,
    boundaryGap: false,
    axisLine: {
      lineStyle: {
        color: '#e2e8f0',
      },
    },
    axisLabel: {
      color: '#718096',
      fontSize: 11,
    },
    axisTick: {
      alignWithLabel: true,
    },
  },
  yAxis: yAxisConfig.value,
  dataZoom: dataZoomConfig.value,
  series: seriesConfig.value,
}))

function handleClick(params: unknown) {
  emit('click', params)
}
</script>
