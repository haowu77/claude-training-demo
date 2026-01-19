<template>
  <div class="dashboard-canvas">
    <div class="canvas-toolbar">
      <h1 class="canvas-title">{{ title }}</h1>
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
          v-for="item in layoutItems"
          :key="item.i"
          :i="item.i"
          :x="item.x"
          :y="item.y"
          :w="item.w"
          :h="item.h"
          :min-w="item.minW"
          :min-h="item.minH"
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
                <span class="widget-title">{{ getComponentConfig(item.i)?.config?.title || '组件' }}</span>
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
                <div class="card-value">{{ mockCardValue }}</div>
                <div class="card-label">今日销售额</div>
                <div class="card-trend positive">
                  <el-icon><Top /></el-icon>
                  <span>12.5%</span>
                </div>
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
      <el-empty description="暂无组件，请从左侧配置面板添加组件">
        <el-button type="primary" @click="$emit('addComponent')">添加组件</el-button>
      </el-empty>
    </div>

    <!-- Position preview tooltip -->
    <div v-if="isDragging" class="position-preview">
      拖拽中...
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { GridLayout, GridItem } from 'grid-layout-plus'
import {
  Refresh,
  Setting,
  MoreFilled,
  Top,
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
  LayoutChangeEvent,
} from '@/types/dashboard'

interface LayoutItem {
  i: string
  x: number
  y: number
  w: number
  h: number
  minW?: number
  minH?: number
  maxW?: number
  maxH?: number
  static?: boolean
  isDraggable?: boolean
  isResizable?: boolean
}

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
})

const emit = defineEmits<{
  selectWidget: [id: string]
  deleteWidget: [id: string]
  refresh: []
  save: []
  toggleEditMode: []
  addComponent: []
  layoutUpdate: [layout: LayoutChangeEvent[]]
  move: [id: string, x: number, y: number]
  moved: [id: string, x: number, y: number]
  resize: [id: string, w: number, h: number]
  resized: [id: string, w: number, h: number]
}>()

// Internal layout state for v-model binding
const internalLayout = ref<LayoutItem[]>([])

// Sync internal layout with props
watch(
  () => props.layoutItems,
  (newLayout) => {
    internalLayout.value = [...newLayout]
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
  { prop: 'name', label: '商品名称', width: 150 },
  { prop: 'category', label: '分类', width: 100 },
  { prop: 'sales', label: '销量', width: 100 },
  { prop: 'amount', label: '销售额', width: 120 },
]
const mockTableData = [
  { name: '可口可乐', category: '饮料', sales: 1234, amount: '¥2,468' },
  { name: '农夫山泉', category: '饮料', sales: 2345, amount: '¥4,690' },
  { name: '奥利奥', category: '零食', sales: 876, amount: '¥1,752' },
  { name: '乐事薯片', category: '零食', sales: 654, amount: '¥1,308' },
]
const mockCardValue = '¥128,456'

// Get component config by ID
function getComponentConfig(id: string): DashboardComponentConfig | undefined {
  return props.components.find(c => c.i === id)
}

// Get component type by ID
function getComponentType(id: string): DashboardComponentType | undefined {
  return props.components.find(c => c.i === id)?.type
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
  const changes: LayoutChangeEvent[] = newLayout.map(item => ({
    i: item.i,
    x: item.x,
    y: item.y,
    w: item.w,
    h: item.h,
  }))
  emit('layoutUpdate', changes)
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

.canvas-title {
  font-size: 20px;
  font-weight: 600;
  color: #2d3748;
  margin: 0;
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
  overflow: hidden;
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
