<template>
  <BaseChart :option="chartOption" :loading="loading" :theme="theme" @click="handleClick" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import BaseChart from './BaseChart.vue'
import type { EChartsOption, BarSeriesOption } from 'echarts'

interface SeriesItem {
  name: string
  data: number[]
  color?: string
  /** 渐变色配置 [起始色, 结束色] */
  gradient?: [string, string]
  /** 堆叠组名，相同名称的系列会堆叠 */
  stack?: string
  /** 是否显示数据标签 */
  showLabel?: boolean
  /** 数据标签位置 */
  labelPosition?: 'top' | 'inside' | 'bottom' | 'left' | 'right'
  /** 柱条圆角 */
  borderRadius?: number | [number, number, number, number]
  /** 是否使用右侧Y轴 */
  yAxisIndex?: number
  /** 柱条宽度百分比 */
  barWidth?: string | number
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
  /** 是否水平显示 */
  horizontal?: boolean
  /** 是否显示数据缩放 */
  showDataZoom?: boolean
  /** 数据缩放起始百分比 */
  dataZoomStart?: number
  /** 数据缩放结束百分比 */
  dataZoomEnd?: number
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
  /** 网格边距 */
  gridMargin?: { top?: number; right?: number; bottom?: number; left?: number }
  /** Y轴最小值 */
  yMin?: number
  /** Y轴最大值 */
  yMax?: number
  /** 柱条最大宽度 */
  barMaxWidth?: number
  /** 柱条间距百分比 */
  barGap?: string
  /** 同组柱条间距百分比 */
  barCategoryGap?: string
  /** 是否按值排序 */
  sortByValue?: boolean
  /** 排序方向 */
  sortOrder?: 'asc' | 'desc'
  /** 显示背景柱条 */
  showBackground?: boolean
  /** 背景柱条颜色 */
  backgroundColor?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  xData: () => [],
  series: () => [],
  loading: false,
  theme: 'light',
  horizontal: false,
  showDataZoom: false,
  dataZoomStart: 0,
  dataZoomEnd: 100,
  dualYAxis: false,
  yAxisName: '',
  yAxisNameRight: '',
  showLegend: true,
  legendPosition: 'bottom',
  gridMargin: () => ({}),
  yMin: undefined,
  yMax: undefined,
  barMaxWidth: 40,
  barGap: '30%',
  barCategoryGap: '40%',
  sortByValue: false,
  sortOrder: 'desc',
  showBackground: false,
  backgroundColor: 'rgba(180, 180, 180, 0.1)',
})

const emit = defineEmits<{
  click: [params: unknown]
}>()

// 默认颜色
const defaultColors = [
  '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de',
  '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc', '#48b8d0'
]

// 排序后的数据
const sortedData = computed(() => {
  if (!props.sortByValue || props.series.length === 0) {
    return {
      xData: props.xData,
      series: props.series,
    }
  }

  // 基于第一个系列的数据进行排序
  const firstSeriesData = props.series[0].data
  const indices = firstSeriesData.map((_, i) => i)

  indices.sort((a, b) => {
    const valA = firstSeriesData[a]
    const valB = firstSeriesData[b]
    return props.sortOrder === 'asc' ? valA - valB : valB - valA
  })

  const sortedXData = indices.map(i => props.xData[i])
  const sortedSeries = props.series.map(s => ({
    ...s,
    data: indices.map(i => s.data[i]),
  }))

  return {
    xData: sortedXData,
    series: sortedSeries,
  }
})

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
    left: props.horizontal ? 80 : 50,
  }

  return {
    ...defaultMargin,
    ...props.gridMargin,
    containLabel: true,
  }
})

// 构建Y轴配置
const yAxisConfig = computed(() => {
  const baseValueAxis = {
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

  const baseCategoryAxis = {
    type: 'category' as const,
    data: sortedData.value.xData,
    axisLine: {
      lineStyle: {
        color: '#e2e8f0',
      },
    },
    axisLabel: {
      color: '#718096',
    },
  }

  if (props.horizontal) {
    return baseCategoryAxis
  }

  if (!props.dualYAxis) {
    return baseValueAxis
  }

  return [
    baseValueAxis,
    {
      ...baseValueAxis,
      name: props.yAxisNameRight,
      splitLine: { show: false },
    },
  ]
})

// 构建X轴配置
const xAxisConfig = computed(() => {
  const baseCategoryAxis = {
    type: 'category' as const,
    data: sortedData.value.xData,
    axisLine: {
      lineStyle: {
        color: '#e2e8f0',
      },
    },
    axisLabel: {
      color: '#718096',
      fontSize: 11,
      rotate: sortedData.value.xData.length > 10 ? 45 : 0,
    },
    axisTick: {
      alignWithLabel: true,
    },
  }

  const baseValueAxis = {
    type: 'value' as const,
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
  }

  return props.horizontal ? baseValueAxis : baseCategoryAxis
})

// 构建数据缩放配置
const dataZoomConfig = computed(() => {
  if (!props.showDataZoom) return []

  const orient = props.horizontal ? 'vertical' : 'horizontal'

  return [
    {
      type: 'slider',
      show: true,
      start: props.dataZoomStart,
      end: props.dataZoomEnd,
      ...(props.horizontal
        ? { right: 10, width: 20, yAxisIndex: 0 }
        : { bottom: 10, height: 20, xAxisIndex: 0 }),
      borderColor: '#e2e8f0',
      fillerColor: 'rgba(80, 112, 198, 0.2)',
      handleStyle: {
        color: '#5470c6',
      },
      orient,
    },
    {
      type: 'inside',
      start: props.dataZoomStart,
      end: props.dataZoomEnd,
      ...(props.horizontal ? { yAxisIndex: 0 } : { xAxisIndex: 0 }),
      orient,
    },
  ]
})

// 构建系列数据
const seriesConfig = computed<BarSeriesOption[]>(() => {
  return sortedData.value.series.map((s, index) => {
    const color = s.color || defaultColors[index % defaultColors.length]

    // 渐变色配置
    let itemStyle: BarSeriesOption['itemStyle'] = { color }
    if (s.gradient) {
      itemStyle = {
        color: {
          type: 'linear',
          x: props.horizontal ? 0 : 0,
          y: props.horizontal ? 0 : 1,
          x2: props.horizontal ? 1 : 0,
          y2: 0,
          colorStops: [
            { offset: 0, color: s.gradient[0] },
            { offset: 1, color: s.gradient[1] },
          ],
        },
        borderRadius: s.borderRadius || 0,
      }
    } else if (s.borderRadius) {
      itemStyle = {
        ...itemStyle,
        borderRadius: s.borderRadius,
      }
    }

    const series: BarSeriesOption = {
      name: s.name,
      type: 'bar',
      data: s.data,
      stack: s.stack,
      yAxisIndex: s.yAxisIndex || 0,
      barMaxWidth: props.barMaxWidth,
      barWidth: s.barWidth,
      barGap: props.barGap,
      barCategoryGap: props.barCategoryGap,
      itemStyle,
      showBackground: props.showBackground,
      backgroundStyle: props.showBackground
        ? { color: props.backgroundColor }
        : undefined,
      label: s.showLabel
        ? {
            show: true,
            position: s.labelPosition || (props.horizontal ? 'right' : 'top'),
            fontSize: 11,
            color: '#718096',
            formatter: '{c}',
          }
        : undefined,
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
    trigger: 'axis',
    axisPointer: {
      type: 'shadow',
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
  xAxis: xAxisConfig.value,
  yAxis: yAxisConfig.value,
  dataZoom: dataZoomConfig.value,
  series: seriesConfig.value,
}))

function handleClick(params: unknown) {
  emit('click', params)
}
</script>
