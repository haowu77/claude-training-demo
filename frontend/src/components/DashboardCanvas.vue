<template>
  <div class="dashboard-canvas">
    <div class="canvas-toolbar">
      <!-- Editable title -->
      <div class="title-wrapper">
        <h1
          v-if="!isEditingTitle"
          class="canvas-title"
          @dblclick="startEditTitle"
          :title="isEditMode ? '双击编辑标题' : ''"
        >
          {{ title }}
          <el-icon v-if="isEditMode" class="edit-icon"><Edit /></el-icon>
        </h1>
        <div v-else class="title-edit">
          <el-input
            ref="titleInputRef"
            v-model="editingTitle"
            size="large"
            @blur="finishEditTitle"
            @keyup.enter="finishEditTitle"
            @keyup.escape="cancelEditTitle"
          />
        </div>
      </div>
      <div class="toolbar-actions">
        <el-button
          v-if="isEditMode"
          type="success"
          :icon="Check"
          @click="handleSave"
          :loading="isSaving"
        >
          保存
        </el-button>
        <el-button
          :type="isEditMode ? 'warning' : 'primary'"
          :icon="isEditMode ? Lock : Edit"
          @click="handleToggleEditMode"
        >
          {{ isEditMode ? '锁定' : '编辑' }}
        </el-button>
        <el-button type="primary" :icon="Refresh" @click="handleRefresh">
          刷新
        </el-button>
        <el-button :icon="Setting">设置</el-button>
      </div>
    </div>

    <!-- Edit mode indicator -->
    <div v-if="isEditMode" class="edit-mode-banner">
      <el-icon><EditPen /></el-icon>
      <span>编辑模式 - 拖拽组件调整位置，拖拽角落调整大小</span>
    </div>

    <div class="canvas-content" v-if="layoutItems.length > 0">
      <GridLayout
        v-model:layout="internalLayout"
        :col-num="gridOptions.colNum"
        :row-height="gridOptions.rowHeight"
        :margin="gridOptions.margin"
        :is-draggable="isEditMode && gridOptions.isDraggable"
        :is-resizable="isEditMode && gridOptions.isResizable"
        :vertical-compact="gridOptions.verticalCompact"
        :use-css-transforms="gridOptions.useCssTransforms"
        :responsive="gridOptions.responsive"
        :prevent-collision="gridOptions.preventCollision"
        @layout-updated="handleLayoutUpdate"
      >
        <GridItem
          v-for="item in internalLayout"
          :key="item.i"
          :i="item.i"
          :x="item.x"
          :y="item.y"
          :w="item.w"
          :h="item.h"
          :min-w="item.minW || 2"
          :min-h="item.minH || 2"
          :max-w="item.maxW"
          :max-h="item.maxH"
          :static="item.static"
          :is-draggable="item.isDraggable"
          :is-resizable="item.isResizable"
          :class="{
            'grid-item-selected': selectedItemId === item.i,
            'grid-item-dragging': isDragging && draggedItemId === item.i,
            'grid-item-resizing': isResizing && resizingItemId === item.i,
          }"
          drag-allow-from=".widget-drag-handle"
          drag-ignore-from=".widget-body, .widget-more"
          @move="handleMove"
          @moved="handleMoved"
          @resize="handleResize"
          @resized="handleResized"
        >
          <div
            class="widget-container"
            @click="handleSelectWidget(item.i)"
          >
            <!-- Drag handle -->
            <div class="widget-header" :class="{ 'widget-drag-handle': isEditMode }">
              <div class="header-left">
                <el-icon v-if="isEditMode" class="drag-icon"><Rank /></el-icon>
                <span class="widget-title">{{ getWidgetTitle(item.i) }}</span>
              </div>
              <el-dropdown @command="(cmd: string) => handleWidgetAction(cmd, item.i)">
                <el-icon class="widget-more"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="refresh">刷新</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
            <div class="widget-body">
              <!-- Render different chart types -->
              <LineChart
                v-if="getComponentType(item.i) === 'line'"
                :x-data="mockXData"
                :series="mockLineSeries"
              />
              <BarChart
                v-else-if="getComponentType(item.i) === 'bar'"
                :x-data="mockXData"
                :series="mockBarSeries"
              />
              <PieChart
                v-else-if="getComponentType(item.i) === 'pie'"
                :data="mockPieData"
              />
              <MixedChart
                v-else-if="getComponentType(item.i) === 'mixed'"
                :x-data="mockXData"
                :series="mockMixedSeries"
              />
              <DataTable
                v-else-if="getComponentType(item.i) === 'table'"
                :columns="mockTableColumns"
                :data="mockTableData"
              />
              <div v-else-if="getComponentType(item.i) === 'card'" class="widget-card">
                <div class="card-value">{{ getMockCardValue(item.i) }}</div>
                <div class="card-label">{{ getWidgetMetricLabel(item.i) }}</div>
                <div class="card-trend" :class="getMockCardTrend(item.i) >= 0 ? 'positive' : 'negative'">
                  <el-icon><component :is="getMockCardTrend(item.i) >= 0 ? Top : Bottom" /></el-icon>
                  <span>{{ Math.abs(getMockCardTrend(item.i)) }}%</span>
                </div>
              </div>
              <div v-else-if="getComponentType(item.i) === 'gauge'" class="widget-gauge">
                <el-progress
                  type="dashboard"
                  :percentage="75"
                  :stroke-width="10"
                  :color="gaugeColors"
                />
                <div class="gauge-label">完成率</div>
              </div>
              <div v-else class="widget-placeholder">
                {{ getComponentType(item.i) }} Chart
              </div>
            </div>

            <!-- Resize indicator (shown during resize) -->
            <div v-if="isResizing && resizingItemId === item.i" class="resize-indicator">
              {{ item.w }} x {{ item.h }}
            </div>

            <!-- Selection indicator -->
            <div v-if="isEditMode && selectedItemId === item.i" class="selection-indicator">
              <div class="selection-corner top-left"></div>
              <div class="selection-corner top-right"></div>
              <div class="selection-corner bottom-left"></div>
              <div class="selection-corner bottom-right"></div>
            </div>
          </div>
        </GridItem>
      </GridLayout>
    </div>

    <div class="canvas-empty" v-else>
      <!-- 没有看板 -->
      <el-empty v-if="!hasDashboard" description="请先选择或创建一个看板">
        <el-button type="primary" @click="$emit('createDashboard')">创建看板</el-button>
      </el-empty>
      <!-- 有看板但没有组件 -->
      <el-empty v-else description="暂无组件，点击下方按钮进入编辑模式添加组件">
        <el-button type="primary" @click="$emit('addComponent')">进入编辑模式</el-button>
      </el-empty>
    </div>

    <!-- Position preview tooltip -->
    <div v-if="isDragging" class="position-preview">
      拖拽中...
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick } from 'vue'
import { GridLayout, GridItem } from 'grid-layout-plus'
import {
  Refresh,
  Setting,
  MoreFilled,
  Top,
  Bottom,
  Edit,
  Lock,
  Check,
  Rank,
  EditPen,
} from '@element-plus/icons-vue'
import { LineChart, BarChart, PieChart, MixedChart, DataTable } from '@/components/charts'
import type {
  DashboardComponentConfig,
  DashboardComponentType,
  GridLayoutOptions,
  LayoutItem,
} from '@/types/dashboard'

interface Props {
  title: string
  layoutItems: LayoutItem[]
  components: DashboardComponentConfig[]
  gridOptions: GridLayoutOptions
  isEditMode?: boolean
  isSaving?: boolean
  selectedItemId?: string | null
  isDragging?: boolean
  isResizing?: boolean
  draggedItemId?: string | null
  resizingItemId?: string | null
  hasDashboard?: boolean  // 是否有选中的看板
}

const props = withDefaults(defineProps<Props>(), {
  title: '未命名看板',
  layoutItems: () => [],
  components: () => [],
  isEditMode: true,
  isSaving: false,
  selectedItemId: null,
  isDragging: false,
  isResizing: false,
  draggedItemId: null,
  resizingItemId: null,
  hasDashboard: false,
})

const emit = defineEmits<{
  selectWidget: [id: string]
  deleteWidget: [id: string]
  editWidget: [id: string]
  refresh: []
  save: []
  toggleEditMode: []
  addComponent: []
  createDashboard: []  // 创建看板事件
  layoutUpdated: [layout: LayoutItem[]]
  updateTitle: [title: string]
  move: [id: string, x: number, y: number]
  moved: [id: string, x: number, y: number]
  resize: [id: string, w: number, h: number]
  resized: [id: string, w: number, h: number]
}>()

// Title editing state
const isEditingTitle = ref(false)
const editingTitle = ref('')
const titleInputRef = ref<InstanceType<typeof import('element-plus')['ElInput']> | null>(null)

// Internal layout state for v-model binding
const internalLayout = ref<LayoutItem[]>([])

// Gauge colors
const gaugeColors = [
  { color: '#f56565', percentage: 30 },
  { color: '#ed8936', percentage: 70 },
  { color: '#48bb78', percentage: 100 },
]

// Sync internal layout with props - only on structural changes (add/remove items)
// Avoid syncing on position/size changes to prevent recursive updates
watch(
  () => props.layoutItems,
  (newLayout, oldLayout) => {
    // Get current item IDs
    const newIds = new Set(newLayout.map(item => item.i))
    const currentIds = new Set(internalLayout.value.map(item => item.i))

    // Check if items were added or removed
    const hasStructuralChange =
      newIds.size !== currentIds.size ||
      [...newIds].some(id => !currentIds.has(id)) ||
      [...currentIds].some(id => !newIds.has(id))

    if (hasStructuralChange || !oldLayout) {
      // Only sync on structural changes or initial load
      internalLayout.value = newLayout.map(item => ({ ...item }))
    }
  },
  { immediate: true, deep: true }
)

// Mock data for charts
const mockXData = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const mockLineSeries = [
  { name: '本周', data: [820, 932, 901, 934, 1290, 1330, 1320], color: '#409EFF' },
  { name: '上周', data: [620, 732, 801, 834, 1090, 1130, 1020], color: '#67C23A' },
]
const mockBarSeries = [
  { name: '销售额', data: [120, 200, 150, 80, 70, 110, 130], color: '#409EFF' },
]
const mockPieData = [
  { name: '食品饮料', value: 335 },
  { name: '日用百货', value: 310 },
  { name: '生鲜果蔬', value: 234 },
  { name: '服装鞋帽', value: 135 },
  { name: '其他', value: 148 },
]
const mockMixedSeries = [
  { name: '销售额', type: 'bar' as const, data: [120, 200, 150, 80, 70, 110, 130], color: '#409EFF' },
  { name: '增长率', type: 'line' as const, data: [10, 15, 12, 8, 5, 9, 11], color: '#E6A23C', yAxisIndex: 1 },
]
const mockTableColumns = [
  { prop: 'name', label: '商品名称', minWidth: 150 },
  { prop: 'category', label: '分类', minWidth: 100 },
  { prop: 'sales', label: '销量', minWidth: 100 },
  { prop: 'amount', label: '销售额', minWidth: 120 },
]
const mockTableData = [
  { name: '可口可乐', category: '饮料', sales: 1234, amount: '¥2,468' },
  { name: '农夫山泉', category: '饮料', sales: 2345, amount: '¥4,690' },
  { name: '奥利奥', category: '零食', sales: 876, amount: '¥1,752' },
  { name: '乐事薯片', category: '零食', sales: 654, amount: '¥1,308' },
]
// Metric code to Chinese name mapping
const metricLabelMap: Record<string, string> = {
  salesAmount: '销售额',
  sales_amount: '销售额',
  grossProfit: '毛利额',
  gross_profit: '毛利额',
  grossProfitRate: '毛利率',
  gross_profit_rate: '毛利率',
  netProfit: '净利润',
  net_profit: '净利润',
  salesQuantity: '销售数量',
  sales_quantity: '销售数量',
  orderCount: '订单数',
  order_count: '订单数',
  avgPrice: '客单价',
  avg_price: '客单价',
  wasteAmount: '废弃金额',
  waste_amount: '废弃金额',
  wasteQuantity: '废弃数量',
  waste_quantity: '废弃数量',
  wasteRate: '废弃率',
  waste_rate: '废弃率',
  inventoryCost: '库存成本',
  inventory_cost: '库存成本',
  inventoryTurnover: '周转率',
  inventory_turnover: '周转率',
  skuCount: 'SKU数',
  sku_count: 'SKU数',
}

// Generate different mock values for different cards
const mockCardValues: Record<string, { value: string; trend: number }> = {
  salesAmount: { value: '¥128,456', trend: 12.5 },
  sales_amount: { value: '¥128,456', trend: 12.5 },
  grossProfit: { value: '¥38,234', trend: 8.3 },
  gross_profit: { value: '¥38,234', trend: 8.3 },
  grossProfitRate: { value: '29.8%', trend: 2.1 },
  gross_profit_rate: { value: '29.8%', trend: 2.1 },
  netProfit: { value: '¥18,652', trend: 5.6 },
  net_profit: { value: '¥18,652', trend: 5.6 },
  salesQuantity: { value: '3,456', trend: 15.2 },
  sales_quantity: { value: '3,456', trend: 15.2 },
  orderCount: { value: '892', trend: 6.8 },
  order_count: { value: '892', trend: 6.8 },
  avgPrice: { value: '¥144.03', trend: 3.2 },
  avg_price: { value: '¥144.03', trend: 3.2 },
  wasteAmount: { value: '¥2,345', trend: -8.5 },
  waste_amount: { value: '¥2,345', trend: -8.5 },
  wasteRate: { value: '1.8%', trend: -12.3 },
  waste_rate: { value: '1.8%', trend: -12.3 },
  inventoryCost: { value: '¥456,789', trend: 4.2 },
  inventory_cost: { value: '¥456,789', trend: 4.2 },
  inventoryTurnover: { value: '6.2', trend: 9.1 },
  inventory_turnover: { value: '6.2', trend: 9.1 },
  skuCount: { value: '1,234', trend: 2.5 },
  sku_count: { value: '1,234', trend: 2.5 },
}

// Get component config by ID
function getComponentConfig(id: string): DashboardComponentConfig | undefined {
  return props.components.find(c => c.i === id)
}

// Get component type by ID
function getComponentType(id: string): DashboardComponentType | undefined {
  return props.components.find(c => c.i === id)?.type
}

// Get widget title
function getWidgetTitle(id: string): string {
  const config = getComponentConfig(id)
  return config?.config?.title || '未命名组件'
}

// Map component name/data_source to metric code
const componentMetricMap: Record<string, string> = {
  '今日销售额': 'salesAmount',
  '销售额': 'salesAmount',
  'sales_today': 'salesAmount',
  '今日订单数': 'orderCount',
  'orders_today': 'orderCount',
  '今日客流': 'salesQuantity',
  'customers_today': 'salesQuantity',
  '客单价': 'avgPrice',
  'avg_order_amount': 'avgPrice',
  '今日毛利额': 'grossProfit',
  '毛利额': 'grossProfit',
  'total_profit': 'grossProfit',
  '毛利率': 'grossProfitRate',
  'avg_profit_rate': 'grossProfitRate',
  '库存总量': 'skuCount',
  'inventory_total': 'inventoryCost',
  '废弃金额': 'wasteAmount',
  'waste_amount': 'wasteAmount',
  '废弃率': 'wasteRate',
  'waste_rate': 'wasteRate',
  '本周销售额': 'salesAmount',
  'week_sales': 'salesAmount',
  '周环比': 'grossProfitRate',
  '本月销售额': 'salesAmount',
  'month_sales': 'salesAmount',
  '月环比': 'grossProfitRate',
}

// Get widget metric code for card
function getWidgetMetricCode(id: string): string {
  const config = getComponentConfig(id)

  // First try from componentConfig metrics
  const componentConfig = config?.config?.componentConfig
  if (componentConfig?.metrics?.selected?.length) {
    return componentConfig.metrics.selected[0] || 'salesAmount'
  }

  // Then try from component name
  const componentName = config?.config?.title || ''
  if (componentMetricMap[componentName]) {
    return componentMetricMap[componentName]
  }

  // Finally try from data_source
  const dataSource = config?.config?.dataSource || ''
  if (componentMetricMap[dataSource]) {
    return componentMetricMap[dataSource]
  }

  return 'salesAmount'
}

// Get widget metric label for card (Chinese name)
function getWidgetMetricLabel(id: string): string {
  const metricCode = getWidgetMetricCode(id)
  return metricLabelMap[metricCode] || '今日销售额'
}

// Get mock card value based on metric type
function getMockCardValue(id: string): string {
  const metricCode = getWidgetMetricCode(id)
  return mockCardValues[metricCode]?.value || '¥128,456'
}

// Get mock card trend based on metric type
function getMockCardTrend(id: string): number {
  const metricCode = getWidgetMetricCode(id)
  return mockCardValues[metricCode]?.trend || 12.5
}

// Title editing functions
function startEditTitle() {
  if (!props.isEditMode) return
  editingTitle.value = props.title
  isEditingTitle.value = true
  nextTick(() => {
    titleInputRef.value?.focus()
  })
}

function finishEditTitle() {
  if (editingTitle.value.trim() && editingTitle.value !== props.title) {
    emit('updateTitle', editingTitle.value.trim())
  }
  isEditingTitle.value = false
}

function cancelEditTitle() {
  isEditingTitle.value = false
  editingTitle.value = ''
}

// Handle widget selection
function handleSelectWidget(id: string) {
  emit('selectWidget', id)
}

// Handle widget actions
function handleWidgetAction(action: string, id: string) {
  if (action === 'delete') {
    emit('deleteWidget', id)
  } else if (action === 'refresh') {
    emit('refresh')
  } else if (action === 'edit') {
    emit('editWidget', id)
    emit('selectWidget', id)
  }
}

// Handle refresh
function handleRefresh() {
  emit('refresh')
}

// Handle save
function handleSave() {
  emit('save')
}

// Handle toggle edit mode
function handleToggleEditMode() {
  emit('toggleEditMode')
}

// Handle layout update
function handleLayoutUpdate(newLayout: LayoutItem[]) {
  emit('layoutUpdated', newLayout)
}

// Handle move event (during drag)
function handleMove(i: string, newX: number, newY: number) {
  emit('move', i, newX, newY)
}

// Handle moved event (after drag)
function handleMoved(i: string, newX: number, newY: number) {
  emit('moved', i, newX, newY)
}

// Handle resize event (during resize)
function handleResize(i: string, newH: number, newW: number, newHPx: number, newWPx: number) {
  emit('resize', i, newW, newH)
}

// Handle resized event (after resize)
function handleResized(i: string, newH: number, newW: number, newHPx: number, newWPx: number) {
  emit('resized', i, newW, newH)
}
</script>

<style scoped>
.dashboard-canvas {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.canvas-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.title-wrapper {
  flex: 1;
}

.canvas-title {
  font-size: 20px;
  font-weight: 600;
  color: #2d3748;
  margin: 0;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: default;
}

.canvas-title .edit-icon {
  font-size: 14px;
  color: #a0aec0;
  opacity: 0;
  transition: opacity 0.2s;
}

.canvas-title:hover .edit-icon {
  opacity: 1;
  cursor: pointer;
}

.title-edit {
  width: 300px;
}

.title-edit :deep(.el-input__inner) {
  font-size: 20px;
  font-weight: 600;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

.edit-mode-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  color: white;
  border-radius: 8px;
  margin-bottom: 16px;
  font-size: 14px;
}

.canvas-content {
  flex: 1;
  overflow: auto;
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 8px;
  min-height: 500px;
}

/* Grid item styles */
:deep(.vue-grid-item) {
  transition: transform 0.2s, box-shadow 0.2s;
}

:deep(.vue-grid-item.vue-grid-placeholder) {
  background: #409EFF !important;
  opacity: 0.3;
  border-radius: 8px;
}

:deep(.vue-grid-item > .vue-resizable-handle) {
  background: none;
  width: 20px;
  height: 20px;
  bottom: 0;
  right: 0;
}

:deep(.vue-grid-item > .vue-resizable-handle::after) {
  content: '';
  position: absolute;
  right: 4px;
  bottom: 4px;
  width: 12px;
  height: 12px;
  border-right: 3px solid #409EFF;
  border-bottom: 3px solid #409EFF;
  border-radius: 0 0 4px 0;
}

.grid-item-selected {
  z-index: 10;
}

.grid-item-dragging {
  opacity: 0.8;
  z-index: 100;
}

.grid-item-resizing {
  z-index: 100;
}

.widget-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100%;
  transition: all 0.2s;
  position: relative;
}

.widget-container:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.grid-item-selected .widget-container {
  border: 2px solid #409EFF;
}

.widget-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e2e8f0;
  background-color: #fafafa;
}

.widget-header.widget-drag-handle {
  cursor: move;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.drag-icon {
  color: #a0aec0;
  cursor: grab;
}

.drag-icon:active {
  cursor: grabbing;
}

.widget-title {
  font-size: 14px;
  font-weight: 600;
  color: #2d3748;
}

.widget-more {
  cursor: pointer;
  color: #718096;
  transition: color 0.2s;
  padding: 4px;
}

.widget-more:hover {
  color: #409EFF;
}

.widget-body {
  flex: 1;
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: auto;
}

.widget-placeholder {
  color: #a0aec0;
  font-size: 14px;
}

.widget-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.card-value {
  font-size: 32px;
  font-weight: 700;
  color: #2d3748;
}

.card-label {
  font-size: 14px;
  color: #718096;
  margin-top: 8px;
}

.card-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 14px;
}

.card-trend.positive {
  color: #48bb78;
}

.card-trend.negative {
  color: #f56565;
}

/* Gauge widget */
.widget-gauge {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.gauge-label {
  font-size: 14px;
  color: #718096;
  margin-top: 8px;
}

/* Resize indicator */
.resize-indicator {
  position: absolute;
  bottom: 30px;
  right: 30px;
  background: rgba(64, 158, 255, 0.9);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  z-index: 100;
}

/* Selection indicator */
.selection-indicator {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.selection-corner {
  position: absolute;
  width: 10px;
  height: 10px;
  border: 2px solid #409EFF;
  background-color: white;
}

.selection-corner.top-left {
  top: -2px;
  left: -2px;
  border-right: none;
  border-bottom: none;
}

.selection-corner.top-right {
  top: -2px;
  right: -2px;
  border-left: none;
  border-bottom: none;
}

.selection-corner.bottom-left {
  bottom: -2px;
  left: -2px;
  border-right: none;
  border-top: none;
}

.selection-corner.bottom-right {
  bottom: -2px;
  right: -2px;
  border-left: none;
  border-top: none;
}

/* Position preview */
.position-preview {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  z-index: 1000;
}

.canvas-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
}
</style>
