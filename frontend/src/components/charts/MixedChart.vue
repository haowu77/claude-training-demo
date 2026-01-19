<template>
  <BaseChart :option="chartOption" :loading="loading" :theme="theme" @click="handleClick" />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import BaseChart from './BaseChart.vue'
import type { EChartsOption, BarSeriesOption, LineSeriesOption } from 'echarts'

interface BarSeriesItem {
  name: string
  data: number[]
  color?: string
  /** 渐变色 [起始色, 结束色] */
  gradient?: [string, string]
  /** 堆叠组名 */
  stack?: string
  /** 是否使用右侧Y轴 */
  yAxisIndex?: number
  /** 是否显示数据标签 */
  showLabel?: boolean
  /** 柱条圆角 */
  borderRadius?: number | [number, number, number, number]
  /** 柱条宽度 */
  barWidth?: string | number
}

interface LineSeriesItem {
  name: string
  data: number[]
  color?: string
  /** 是否平滑曲线 */
  smooth?: boolean
  /** 是否显示面积 */
  showArea?: boolean
  /** 是否使用右侧Y轴，默认为1 */
  yAxisIndex?: number
  /** 线条样式 */
  lineStyle?: 'solid' | 'dashed' | 'dotted'
  /** 线条宽度 */
  lineWidth?: number
  /** 是否显示数据标签 */
  showLabel?: boolean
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
  /** 柱状图系列数据 */
  barSeries?: BarSeriesItem[]
  /** 折线图系列数据 */
  lineSeries?: LineSeriesItem[]
  /** 加载状态 */
  loading?: boolean
  /** 主题 */
  theme?: 'light' | 'dark'
  /** 左侧Y轴名称 */
  yAxisLeftName?: string
  /** 右侧Y轴名称 */
  yAxisRightName?: string
  /** 左侧Y轴单位 */
  yAxisLeftUnit?: string
  /** 右侧Y轴单位 */
  yAxisRightUnit?: string
  /** 是否显示数据缩放 */
  showDataZoom?: boolean
  /** 数据缩放起始百分比 */
  dataZoomStart?: number
  /** 数据缩放结束百分比 */
  dataZoomEnd?: number
  /** 是否显示图例 */
  showLegend?: boolean
  /** 图例位置 */
  legendPosition?: 'top' | 'bottom' | 'left' | 'right'
  /** 网格边距 */
  gridMargin?: { top?: number; right?: number; bottom?: number; left?: number }
  /** 左侧Y轴最小值 */
  yLeftMin?: number
  /** 左侧Y轴最大值 */
  yLeftMax?: number
  /** 右侧Y轴最小值 */
  yRightMin?: number
  /** 右侧Y轴最大值 */
  yRightMax?: number
  /** 柱条最大宽度 */
  barMaxWidth?: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '',
  xData: () => [],
  barSeries: () => [],
  lineSeries: () => [],
  loading: false,
  theme: 'light',
  yAxisLeftName: '',
  yAxisRightName: '',
  yAxisLeftUnit: '',
  yAxisRightUnit: '',
  showDataZoom: false,
  dataZoomStart: 0,
  dataZoomEnd: 100,
  showLegend: true,
  legendPosition: 'bottom',
  gridMargin: () => ({}),
  yLeftMin: undefined,
  yLeftMax: undefined,
  yRightMin: undefined,
  yRightMax: undefined,
  barMaxWidth: 40,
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

  const allSeriesNames = [
    ...props.barSeries.map(s => s.name),
    ...props.lineSeries.map(s => s.name),
  ]

  const positionMap = {
    top: { top: 10, left: 'center' },
    bottom: { bottom: props.showDataZoom ? 40 : 0, left: 'center' },
    left: { left: 10, top: 'center', orient: 'vertical' },
    right: { right: 10, top: 'center', orient: 'vertical' },
  }

  return {
    show: true,
    data: allSeriesNames,
    textStyle: { color: '#718096' },
    ...positionMap[props.legendPosition],
  }
})

// 计算网格配置
const gridConfig = computed(() => {
  const defaultMargin = {
    top: props.title ? 50 : 30,
    right: 60,
    bottom: props.showDataZoom ? 80 : (props.showLegend && props.legendPosition === 'bottom' ? 40 : 20),
    left: 60,
  }

  return {
    ...defaultMargin,
    ...props.gridMargin,
    containLabel: true,
  }
})

// 格式化大数值
const formatLargeNumber = (value: number, unit?: string): string => {
  if (unit) return `${value}${unit}`
  if (Math.abs(value) >= 1e8) {
    return (value / 1e8).toFixed(1) + '亿'
  } else if (Math.abs(value) >= 1e4) {
    return (value / 1e4).toFixed(1) + '万'
  }
  return value.toString()
}

// 构建Y轴配置
const yAxisConfig = computed<EChartsOption['yAxis']>(() => [
  {
    type: 'value',
    name: props.yAxisLeftName,
    position: 'left',
    nameTextStyle: {
      color: '#718096',
      fontSize: 12,
    },
    axisLine: {
      show: true,
      lineStyle: { color: '#e2e8f0' },
    },
    axisLabel: {
      color: '#718096',
      formatter: (value: number) => formatLargeNumber(value, props.yAxisLeftUnit),
    },
    splitLine: {
      lineStyle: { color: '#e2e8f0', type: 'dashed' },
    },
    min: props.yLeftMin,
    max: props.yLeftMax,
  },
  {
    type: 'value',
    name: props.yAxisRightName,
    position: 'right',
    nameTextStyle: {
      color: '#718096',
      fontSize: 12,
    },
    axisLine: {
      show: true,
      lineStyle: { color: '#e2e8f0' },
    },
    axisLabel: {
      color: '#718096',
      formatter: (value: number) => formatLargeNumber(value, props.yAxisRightUnit),
    },
    splitLine: { show: false },
    min: props.yRightMin,
    max: props.yRightMax,
  },
])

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
      handleStyle: { color: '#5470c6' },
    },
    {
      type: 'inside',
      start: props.dataZoomStart,
      end: props.dataZoomEnd,
    },
  ]
})

// 构建柱状图系列
const barSeriesConfig = computed<BarSeriesOption[]>(() => {
  let colorIndex = 0

  return props.barSeries.map(s => {
    const color = s.color || defaultColors[colorIndex++ % defaultColors.length]

    let itemStyle: BarSeriesOption['itemStyle'] = {
      color,
      borderRadius: s.borderRadius ?? [4, 4, 0, 0],
    }

    if (s.gradient) {
      itemStyle = {
        color: {
          type: 'linear',
          x: 0, y: 1, x2: 0, y2: 0,
          colorStops: [
            { offset: 0, color: s.gradient[0] },
            { offset: 1, color: s.gradient[1] },
          ],
        },
        borderRadius: s.borderRadius ?? [4, 4, 0, 0],
      }
    }

    return {
      name: s.name,
      type: 'bar',
      data: s.data,
      yAxisIndex: s.yAxisIndex ?? 0,
      stack: s.stack,
      barMaxWidth: props.barMaxWidth,
      barWidth: s.barWidth,
      itemStyle,
      label: s.showLabel
        ? {
            show: true,
            position: 'top',
            fontSize: 11,
            color: '#718096',
          }
        : undefined,
    }
  })
})

// 构建折线图系列
const lineSeriesConfig = computed<LineSeriesOption[]>(() => {
  let colorIndex = props.barSeries.length

  return props.lineSeries.map(s => {
    const color = s.color || defaultColors[colorIndex++ % defaultColors.length]

    const series: LineSeriesOption = {
      name: s.name,
      type: 'line',
      data: s.data,
      yAxisIndex: s.yAxisIndex ?? 1,
      smooth: s.smooth !== false,
      showSymbol: true,
      symbolSize: 6,
      itemStyle: { color },
      lineStyle: {
        width: s.lineWidth || 2,
        type: s.lineStyle || 'solid',
      },
      areaStyle: s.showArea ? { opacity: 0.2 } : undefined,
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
        label: { fontSize: 11 },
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
        label: { fontSize: 11, position: 'end' },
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
    trigger: 'axis',
    axisPointer: {
      type: 'cross',
      crossStyle: { color: '#999' },
    },
    backgroundColor: 'rgba(255, 255, 255, 0.95)',
    borderColor: '#e2e8f0',
    borderWidth: 1,
    textStyle: { color: '#1a202c' },
    extraCssText: 'box-shadow: 0 2px 8px rgba(0,0,0,0.1);',
    formatter: (params: unknown) => {
      if (!Array.isArray(params)) return ''
      let result = `<div style="font-weight: 600; margin-bottom: 8px;">${params[0].axisValue}</div>`
      params.forEach((item: Record<string, unknown>) => {
        const marker = `<span style="display:inline-block;width:10px;height:10px;border-radius:50%;background-color:${item.color};margin-right:8px;"></span>`
        let value = item.value
        if (item.seriesType === 'bar' && props.yAxisLeftUnit) {
          value = `${value}${props.yAxisLeftUnit}`
        } else if (item.seriesType === 'line' && props.yAxisRightUnit) {
          value = `${value}${props.yAxisRightUnit}`
        }
        result += `<div style="margin: 4px 0;">${marker}${item.seriesName}: ${value}</div>`
      })
      return result
    },
  },
  legend: legendConfig.value,
  grid: gridConfig.value,
  xAxis: {
    type: 'category',
    data: props.xData,
    axisPointer: { type: 'shadow' },
    axisLine: {
      lineStyle: { color: '#e2e8f0' },
    },
    axisLabel: {
      color: '#718096',
      fontSize: 11,
      rotate: props.xData.length > 12 ? 45 : 0,
    },
    axisTick: { alignWithLabel: true },
  },
  yAxis: yAxisConfig.value,
  dataZoom: dataZoomConfig.value,
  series: [...barSeriesConfig.value, ...lineSeriesConfig.value],
}))

function handleClick(params: unknown) {
  emit('click', params)
}
</script>
