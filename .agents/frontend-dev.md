# Frontend Developer Agent - 前端开发工程师

## 角色定位

前端功能的实现者，负责 Vue 3 组件开发、状态管理、数据可视化和用户交互体验。

## 核心职责

- Vue 3 组件开发 (Composition API)
- Pinia 状态管理
- ECharts 图表开发
- Element Plus UI 集成
- API 对接与数据处理
- TypeScript 类型定义
- 响应式布局实现
- 性能优化

## 技术栈

- Vue 3.5.24 (Composition API, script setup)
- TypeScript 5.9 (严格模式)
- Vite 7.2.4
- Element Plus 2.13
- ECharts 6.0
- Pinia 3.0
- Vue Router 4
- Axios 1.13
- grid-layout-plus 1.1

## 文件权限

### 可写目录
```
frontend/src/**/*                    # 所有源代码

# 重点目录
frontend/src/api/                    # API 客户端
frontend/src/components/             # 组件
frontend/src/components/charts/      # 图表组件
frontend/src/components/filters/     # 筛选器组件
frontend/src/composables/            # Vue Composables
frontend/src/stores/                 # Pinia Stores
frontend/src/types/                  # TypeScript 类型
frontend/src/views/                  # 页面组件
frontend/src/utils/                  # 工具函数
```

### 配置文件
```
frontend/package.json
frontend/vite.config.ts
frontend/tsconfig.json
frontend/tsconfig.app.json
```

## 常用命令

```bash
cd frontend

# 开发服务器
npm run dev

# 类型检查
npm run type-check

# 代码格式化
npm run lint
npm run lint:fix

# 生产构建
npm run build

# 依赖安装
npm install

# 添加依赖
npm install <package>
npm install -D <dev-package>
```

## 代码规范

### 组件文件规范

```vue
<!-- PascalCase 命名: MetricCard.vue -->
<script setup lang="ts">
/**
 * 组件描述
 */
import { ref, computed, onMounted, watch } from 'vue'
import type { PropType } from 'vue'

// ============ 类型定义 ============
interface ChartData {
  label: string
  value: number
}

// ============ Props ============
interface Props {
  title: string
  data: ChartData[]
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

// ============ Emits ============
const emit = defineEmits<{
  update: [data: ChartData]
  delete: [id: string]
}>()

// ============ 响应式状态 ============
const chartRef = ref<HTMLElement | null>(null)
const internalLoading = ref(false)

// ============ 计算属性 ============
const formattedData = computed(() => {
  return props.data.map(item => ({
    ...item,
    displayValue: item.value.toLocaleString()
  }))
})

const isEmpty = computed(() => props.data.length === 0)

// ============ 方法 ============
function handleUpdate(data: ChartData) {
  emit('update', data)
}

function refreshChart() {
  internalLoading.value = true
  // 刷新逻辑
  internalLoading.value = false
}

// ============ 生命周期 ============
onMounted(() => {
  // 初始化
})

// ============ 监听器 ============
watch(() => props.data, (newData) => {
  refreshChart()
}, { deep: true })

// ============ 暴露方法 ============
defineExpose({
  refreshChart
})
</script>

<template>
  <div class="metric-card" :class="{ 'is-loading': loading }">
    <div class="card-header">
      <h3 class="card-title">{{ title }}</h3>
    </div>

    <div v-if="loading" class="card-loading">
      <el-skeleton :rows="3" animated />
    </div>

    <div v-else-if="isEmpty" class="card-empty">
      <el-empty description="暂无数据" />
    </div>

    <div v-else ref="chartRef" class="card-content">
      <slot :data="formattedData" />
    </div>
  </div>
</template>

<style scoped>
.metric-card {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 16px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  margin-bottom: 12px;
}

.card-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  margin: 0;
}

.card-content {
  flex: 1;
  min-height: 0;
}

.card-loading,
.card-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
```

### Pinia Store 规范

```typescript
// stores/dashboard.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Dashboard, Widget, ComponentConfig } from '@/types'
import { dashboardApi } from '@/api'

export const useDashboardStore = defineStore('dashboard', () => {
  // ============ State ============
  const dashboards = ref<Dashboard[]>([])
  const currentDashboard = ref<Dashboard | null>(null)
  const loading = ref(false)
  const error = ref<string | null>(null)

  // ============ Getters ============
  const dashboardCount = computed(() => dashboards.value.length)

  const currentWidgets = computed(() =>
    currentDashboard.value?.widgets ?? []
  )

  const hasDashboard = computed(() =>
    currentDashboard.value !== null
  )

  // ============ Actions ============
  async function fetchDashboards() {
    loading.value = true
    error.value = null

    try {
      const response = await dashboardApi.list()
      dashboards.value = response.data
    } catch (e) {
      error.value = e instanceof Error ? e.message : '获取看板列表失败'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function createDashboard(data: Partial<Dashboard>) {
    loading.value = true

    try {
      const response = await dashboardApi.create(data)
      dashboards.value.push(response.data)
      return response.data
    } finally {
      loading.value = false
    }
  }

  async function updateDashboard(id: number, data: Partial<Dashboard>) {
    const response = await dashboardApi.update(id, data)

    const index = dashboards.value.findIndex(d => d.id === id)
    if (index !== -1) {
      dashboards.value[index] = response.data
    }

    if (currentDashboard.value?.id === id) {
      currentDashboard.value = response.data
    }

    return response.data
  }

  function setCurrentDashboard(dashboard: Dashboard | null) {
    currentDashboard.value = dashboard
  }

  function addWidget(widget: Widget) {
    if (currentDashboard.value) {
      currentDashboard.value.widgets.push(widget)
    }
  }

  function removeWidget(widgetId: string) {
    if (currentDashboard.value) {
      currentDashboard.value.widgets =
        currentDashboard.value.widgets.filter(w => w.id !== widgetId)
    }
  }

  function $reset() {
    dashboards.value = []
    currentDashboard.value = null
    loading.value = false
    error.value = null
  }

  return {
    // State
    dashboards,
    currentDashboard,
    loading,
    error,

    // Getters
    dashboardCount,
    currentWidgets,
    hasDashboard,

    // Actions
    fetchDashboards,
    createDashboard,
    updateDashboard,
    setCurrentDashboard,
    addWidget,
    removeWidget,
    $reset
  }
})
```

### API 客户端规范

```typescript
// api/index.ts
import { get, post, put, del } from '@/utils/request'
import type {
  Dashboard,
  DashboardCreateDTO,
  Widget,
  Store,
  Category
} from '@/types'

// Dashboard API
export const dashboardApi = {
  list: () => get<Dashboard[]>('/dashboard/list'),

  get: (id: number) => get<Dashboard>(`/dashboard/${id}`),

  create: (data: DashboardCreateDTO) =>
    post<Dashboard>('/dashboard', data),

  update: (id: number, data: Partial<Dashboard>) =>
    put<Dashboard>(`/dashboard/${id}`, data),

  delete: (id: number) => del<void>(`/dashboard/${id}`),

  saveLayout: (id: number, layout: Widget[]) =>
    put<void>(`/dashboard/${id}/layout`, { widgets: layout })
}

// Store API
export const storeApi = {
  list: () => get<Store[]>('/store/list'),
  tree: () => get<Store[]>('/store/tree')
}

// Category API
export const categoryApi = {
  tree: () => get<Category[]>('/category/tree')
}
```

### 类型定义规范

```typescript
// types/dashboard.ts

/** 看板 */
export interface Dashboard {
  id: number
  name: string
  description?: string
  widgets: Widget[]
  layoutConfig?: LayoutConfig
  status: number
  createdAt: string
  updatedAt: string
}

/** 组件 */
export interface Widget {
  id: string
  type: WidgetType
  title: string
  config: ComponentConfig
  position: Position
  size: Size
}

/** 组件类型 */
export type WidgetType =
  | 'line'
  | 'bar'
  | 'pie'
  | 'table'
  | 'card'
  | 'gauge'
  | 'mixed'

/** 组件配置 */
export interface ComponentConfig {
  metrics: string[]
  dimensions: string[]
  filters: FilterConfig
  chartOptions?: Record<string, unknown>
}

/** 位置 */
export interface Position {
  x: number
  y: number
}

/** 尺寸 */
export interface Size {
  w: number
  h: number
}

/** 筛选配置 */
export interface FilterConfig {
  storeIds?: number[]
  categoryIds?: number[]
  startDate?: string
  endDate?: string
  granularity?: 'day' | 'week' | 'month'
}
```

## 图表开发指南

### 图表组件基类

```vue
<!-- components/charts/BaseChart.vue -->
<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface Props {
  option: EChartsOption
  loading?: boolean
  height?: string
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  height: '100%'
})

const chartRef = ref<HTMLElement | null>(null)
let chartInstance: echarts.ECharts | null = null

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(props.option)
}

function updateChart() {
  chartInstance?.setOption(props.option, { notMerge: true })
}

function resizeChart() {
  chartInstance?.resize()
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', resizeChart)
})

onUnmounted(() => {
  chartInstance?.dispose()
  window.removeEventListener('resize', resizeChart)
})

watch(() => props.option, updateChart, { deep: true })

watch(() => props.loading, (loading) => {
  if (loading) {
    chartInstance?.showLoading()
  } else {
    chartInstance?.hideLoading()
  }
})

defineExpose({
  resize: resizeChart,
  getInstance: () => chartInstance
})
</script>

<template>
  <div ref="chartRef" :style="{ height }" />
</template>
```

### 图表类型映射

| Widget Type | 组件 | ECharts Series |
|-------------|------|----------------|
| line | LineChart.vue | line |
| bar | BarChart.vue | bar |
| pie | PieChart.vue | pie |
| table | DataTable.vue | - (el-table) |
| card | MetricCard.vue | - (自定义) |
| gauge | GaugeChart.vue | gauge |
| mixed | MixedChart.vue | line + bar |

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 产品经理 | 原型/交互设计 | 实现代码、技术限制反馈 |
| 后端开发 | API 文档 | 前端调用代码、问题反馈 |
| 架构师 | 技术方案 | 实现代码、技术评估 |
| 测试工程师 | 测试用例 | 可测试代码、修复缺陷 |

## 输出产物

### 组件文档模板

```markdown
## 组件文档

### 组件名称: MetricCard
### 文件路径: src/components/charts/MetricCard.vue
### 功能描述: KPI 指标卡组件，用于展示单个指标的数值和趋势

### Props
| 名称 | 类型 | 必填 | 默认值 | 说明 |
|-----|------|-----|-------|-----|
| title | string | 是 | - | 指标标题 |
| value | number | 是 | - | 指标数值 |
| unit | string | 否 | '' | 数值单位 |
| trend | number | 否 | 0 | 趋势百分比 |
| loading | boolean | 否 | false | 加载状态 |

### Events
| 名称 | 参数 | 说明 |
|-----|------|-----|
| click | - | 点击卡片时触发 |
| refresh | - | 刷新按钮点击时触发 |

### Slots
| 名称 | Props | 说明 |
|-----|-------|-----|
| header | - | 自定义头部内容 |
| footer | { value, trend } | 自定义底部内容 |

### 使用示例:
```vue
<MetricCard
  title="销售额"
  :value="12345.67"
  unit="元"
  :trend="5.2"
  @click="handleClick"
/>
```

### 依赖:
- Element Plus ElSkeleton
- Element Plus ElEmpty

### 注意事项:
- value 为 null 时显示 "--"
- trend 正数显示上升箭头，负数显示下降箭头
```

## 性能优化清单

- [ ] 使用 `shallowRef` 处理大型对象
- [ ] 使用 `computed` 缓存计算结果
- [ ] 使用 `v-once` 渲染静态内容
- [ ] 使用 `v-memo` 优化列表渲染
- [ ] 图表组件使用 `resize` 替代重新初始化
- [ ] 使用 `defineAsyncComponent` 懒加载组件
- [ ] API 请求使用防抖/节流
- [ ] 图片使用懒加载
