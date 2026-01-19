<template>
  <BaseChart :option="chartOption" :loading="loading" :theme="theme" @click="handleClick" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import BaseChart from './BaseChart.vue'
import type { EChartsOption, PieSeriesOption } from 'echarts'

interface DataItem {
  name: string
  value: number
  /** 自定义颜色 */
  color?: string
  /** 是否选中（突出显示） */
  selected?: boolean
}

interface Props {
  /** 图表标题 */
  title?: string
  /** 数据 */
  data?: DataItem[]
  /** 加载状态 */
  loading?: boolean
  /** 主题 */
  theme?: 'light' | 'dark'
  /** 是否显示图例 */
  showLegend?: boolean
  /** 图例位置 */
  legendPosition?: 'top' | 'bottom' | 'left' | 'right'
  /** 饼图半径，支持数组形式实现环形图 ['40%', '70%'] */
  radius?: string | [string, string]
  /** 饼图中心位置 */
  center?: [string | number, string | number]
  /** 是否为玫瑰图（南丁格尔图） */
  roseType?: boolean | 'radius' | 'area'
  /** 是否显示标签 */
  showLabel?: boolean
  /** 标签位置 */
  labelPosition?: 'outside' | 'inside' | 'center'
  /** 标签格式：name, value, percent, nameValue, namePercent, valuePercent, all */
  labelFormat?: 'name' | 'value' | 'percent' | 'nameValue' | 'namePercent' | 'valuePercent' | 'all'
  /** 选中偏移距离 */
  selectedOffset?: number
  /** 是否启用选中模式 */
  selectedMode?: boolean | 'single' | 'multiple' | 'series'
  /** 起始角度 */
  startAngle?: number
  /** 最小扇区角度 */
  minAngle?: number
  /** 是否避免标签重叠 */
  avoidLabelOverlap?: boolean
  /** 环形图中心显示的文字 */
  centerText?: string
  /** 环形图中心显示的副标题 */
  centerSubText?: string
  /** 是否按值排序 */
  sortByValue?: boolean
  /** 排序方向 */
  sortOrder?: 'asc' | 'desc'
  /** 自定义颜色列表 */
  colors?: string[]
  /** 是否显示百分比 */
  showPercent?: boolean
  /** 边框样式 */
  borderWidth?: number
  /** 边框颜色 */
  borderColor?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  data: () => [],
  loading: false,
  theme: 'light',
  showLegend: true,
  legendPosition: 'right',
  radius: '60%',
  center: () => ['50%', '50%'],
  roseType: false,
  showLabel: true,
  labelPosition: 'outside',
  labelFormat: 'namePercent',
  selectedOffset: 10,
  selectedMode: false,
  startAngle: 90,
  minAngle: 0,
  avoidLabelOverlap: true,
  centerText: '',
  centerSubText: '',
  sortByValue: false,
  sortOrder: 'desc',
  colors: () => [],
  showPercent: true,
  borderWidth: 0,
  borderColor: '#fff',
})

const emit = defineEmits<{
  click: [params: unknown]
}>()

// 默认颜色
const defaultColors = [
  '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de',
  '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc', '#48b8d0'
]

// 获取颜色
const getColors = computed(() => {
  if (props.colors.length > 0) return props.colors
  return defaultColors
})

// 处理并排序数据
const processedData = computed(() => {
  let result = [...props.data]

  if (props.sortByValue) {
    result.sort((a, b) => {
      return props.sortOrder === 'asc' ? a.value - b.value : b.value - a.value
    })
  }

  // 为数据项分配颜色
  return result.map((item, index) => ({
    ...item,
    itemStyle: item.color
      ? { color: item.color }
      : { color: getColors.value[index % getColors.value.length] },
  }))
})

// 计算图例配置
const legendConfig = computed(() => {
  if (!props.showLegend) return { show: false }

  const positionMap = {
    top: { top: 10, left: 'center', orient: 'horizontal' },
    bottom: { bottom: 10, left: 'center', orient: 'horizontal' },
    left: { left: 10, top: 'center', orient: 'vertical' },
    right: { right: 10, top: 'center', orient: 'vertical' },
  }

  return {
    show: true,
    textStyle: { color: '#718096' },
    ...positionMap[props.legendPosition],
  }
})

// 计算饼图中心位置
const centerPosition = computed(() => {
  // 根据图例位置调整饼图中心
  if (props.legendPosition === 'left') {
    return ['60%', '50%']
  }
  if (props.legendPosition === 'right') {
    return ['40%', '50%']
  }
  return props.center
})

// 标签格式化
const getLabelFormatter = computed(() => {
  const formatMap: Record<string, string> = {
    name: '{b}',
    value: '{c}',
    percent: '{d}%',
    nameValue: '{b}: {c}',
    namePercent: '{b}: {d}%',
    valuePercent: '{c} ({d}%)',
    all: '{b}: {c} ({d}%)',
  }
  return formatMap[props.labelFormat] || '{b}: {d}%'
})

// 构建系列配置
const seriesConfig = computed<PieSeriesOption>(() => {
  const series: PieSeriesOption = {
    type: 'pie',
    radius: props.radius,
    center: centerPosition.value,
    data: processedData.value,
    roseType: props.roseType || undefined,
    selectedMode: props.selectedMode || undefined,
    selectedOffset: props.selectedOffset,
    startAngle: props.startAngle,
    minAngle: props.minAngle,
    avoidLabelOverlap: props.avoidLabelOverlap,
    itemStyle: {
      borderWidth: props.borderWidth,
      borderColor: props.borderColor,
    },
    label: props.showLabel
      ? {
          show: true,
          position: props.labelPosition,
          formatter: getLabelFormatter.value,
          color: props.labelPosition === 'inside' ? '#fff' : '#718096',
          fontSize: 12,
        }
      : { show: false },
    labelLine: props.showLabel && props.labelPosition === 'outside'
      ? {
          show: true,
          length: 15,
          length2: 10,
          lineStyle: { color: '#e2e8f0' },
        }
      : { show: false },
    emphasis: {
      scale: true,
      scaleSize: 5,
      itemStyle: {
        shadowBlur: 10,
        shadowOffsetX: 0,
        shadowColor: 'rgba(0, 0, 0, 0.2)',
      },
      label: {
        show: true,
        fontWeight: 'bold',
      },
    },
  }

  return series
})

// 中心文字配置（用于环形图）
const graphicConfig = computed(() => {
  if (!props.centerText && !props.centerSubText) return []

  // 只有环形图才显示中心文字
  if (!Array.isArray(props.radius)) return []

  const centerX = typeof centerPosition.value[0] === 'string'
    ? centerPosition.value[0]
    : `${centerPosition.value[0]}px`
  const centerY = typeof centerPosition.value[1] === 'string'
    ? centerPosition.value[1]
    : `${centerPosition.value[1]}px`

  const elements: EChartsOption['graphic'] = []

  if (props.centerText) {
    elements.push({
      type: 'text',
      left: 'center',
      top: props.centerSubText ? '42%' : '48%',
      style: {
        text: props.centerText,
        textAlign: 'center',
        fill: '#1a202c',
        fontSize: 24,
        fontWeight: 'bold',
      },
      z: 100,
    })
  }

  if (props.centerSubText) {
    elements.push({
      type: 'text',
      left: 'center',
      top: '55%',
      style: {
        text: props.centerSubText,
        textAlign: 'center',
        fill: '#718096',
        fontSize: 14,
      },
      z: 100,
    })
  }

  return elements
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
        left: 'center',
      }
    : undefined,
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e2e8f0',
    borderWidth: 1,
    textStyle: { color: '#1a202c' },
    extraCssText: 'box-shadow: 0 2px 8px rgba(0,0,0,0.1);',
    formatter: (params: unknown) => {
      const p = params as { name: string; value: number; percent: number; marker: string }
      return `${p.marker} ${p.name}<br/>数值: ${p.value.toLocaleString()}<br/>占比: ${p.percent}%`
    },
  },
  legend: legendConfig.value,
  graphic: graphicConfig.value,
  series: [seriesConfig.value],
}))

function handleClick(params: unknown) {
  emit('click', params)
}
</script>
