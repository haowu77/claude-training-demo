<template>
  <MainLayout>
    <!-- Left Sidebar - Dashboard List -->
    <template #sidebar>
      <DashboardList
        :dashboards="dashboardList"
        :groups="dashboardGroups"
        :current-id="currentDashboard?.id"
        @select="handleSelectDashboard"
        @create="handleCreateDashboard"
        @update="handleUpdateDashboardName"
        @delete="handleDeleteDashboard"
        @duplicate="handleDuplicateDashboard"
        @create-group="handleCreateGroup"
        @update-group="handleUpdateGroup"
        @delete-group="handleDeleteGroup"
        @move-to-group="handleMoveToGroup"
      />
    </template>

    <!-- Middle Panel - Config (仅编辑模式显示) -->
    <template v-if="isEditMode" #panel>
      <ConfigPanel
        :stores="storeList"
        :categories="categoryTree"
        :selected-widget="selectedWidget"
        @add-widget="handleAddWidget"
        @update-widget="handleUpdateWidget"
        @delete-widget="handleDeleteWidget"
        @filter-change="handleFilterChange"
      />
    </template>

    <!-- Header -->
    <template #header>
      <div class="dashboard-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentDashboard?.name || '看板' }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </template>

    <!-- Main Content - Dashboard Canvas -->
    <DashboardCanvas
      :title="currentDashboard?.name || '请选择看板'"
      :layout-items="layoutItems"
      :components="componentConfigs"
      :grid-options="gridOptions"
      :selected-item-id="selectedWidget?.id ?? null"
      :is-edit-mode="isEditMode"
      :has-dashboard="!!currentDashboard"
      @select-widget="handleSelectWidgetById"
      @delete-widget="handleDeleteWidgetById"
      @refresh="handleRefresh"
      @add-component="handleAddDefaultWidget"
      @create-dashboard="handleQuickCreateDashboard"
      @layout-updated="handleLayoutUpdated"
      @save="handleSaveDashboard"
      @toggle-edit-mode="handleToggleEditMode"
    />
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { storeToRefs } from 'pinia'
import { ElMessage, ElMessageBox } from 'element-plus'
// Check icon removed - save button is in DashboardCanvas toolbar
import MainLayout from '@/layouts/MainLayout.vue'
import DashboardList from '@/components/DashboardList.vue'
import ConfigPanel from '@/components/ConfigPanel.vue'
import DashboardCanvas from '@/components/DashboardCanvas.vue'
import { useDashboardStore, useAppStore } from '@/stores'
import { dashboardApi, dashboardGroupApi, storeApi, categoryApi, baseDataApi } from '@/api'
import type { Dashboard, Widget, WidgetType, ComponentConfig } from '@/types'
import type { DashboardComponentConfig, GridLayoutOptions, LayoutItem } from '@/types/dashboard'

// Stores
const dashboardStore = useDashboardStore()
const appStore = useAppStore()

// State refs
const {
  dashboardList,
  dashboardGroups,
  currentDashboard,
  currentWidgets,
  selectedWidget
} = storeToRefs(dashboardStore)
const { storeList, categoryTree } = storeToRefs(appStore)

// Local state
const saving = ref(false)
const isEditMode = ref(false)  // 默认查看模式
const hasUnsavedChanges = ref(false)  // 追踪未保存修改

// Grid 配置
const gridOptions: GridLayoutOptions = {
  colNum: 12,
  rowHeight: 80,
  margin: [16, 16],
  isDraggable: true,
  isResizable: true,
  verticalCompact: true,
  useCssTransforms: true,
  responsive: false,
  preventCollision: false,
}

// 转换 Widget[] → LayoutItem[]
const layoutItems = computed(() =>
  currentWidgets.value.map(w => ({
    i: w.id,
    x: w.x,
    y: w.y,
    w: w.width,
    h: w.height,
    minW: 2,
    minH: 2,
  }))
)

// 转换 Widget[] → DashboardComponentConfig[]
const componentConfigs = computed<DashboardComponentConfig[]>(() =>
  currentWidgets.value.map(w => ({
    i: w.id,
    type: w.type as DashboardComponentConfig['type'],
    config: { title: w.title, ...w.config },
  }))
)

// Load initial data with graceful error handling
onMounted(async () => {
  const errors: string[] = []

  // Load base data (channels, shelves, etc.)
  try {
    const baseDataRes = await baseDataApi.getAll()
    appStore.setBaseData(baseDataRes.data)
  } catch (error) {
    console.warn('Failed to load base data:', error)
    // Non-critical, continue loading
  }

  // Load dashboards (critical)
  try {
    const dashboardRes = await dashboardApi.getList()
    dashboardStore.setDashboards(dashboardRes.data)

    // Select first dashboard if available
    if (dashboardRes.data.length > 0) {
      dashboardStore.setCurrentDashboard(dashboardRes.data[0] ?? null)
    }
  } catch (error) {
    console.error('Failed to load dashboards:', error)
    errors.push('看板数据')
  }

  // Load dashboard groups
  try {
    const groupsRes = await dashboardGroupApi.getList()
    dashboardStore.setDashboardGroups(groupsRes.data)
  } catch (error) {
    console.warn('Failed to load dashboard groups:', error)
    // Non-critical, continue loading
  }

  // Load stores
  try {
    const storeRes = await storeApi.getList()
    // 字段映射：后端返回 storeName/storeCode，前端期望 name/code
    const mappedStores = storeRes.data.map((s: any) => ({
      id: s.id,
      name: s.storeName || s.name || '',
      code: s.storeCode || s.code || '',
      address: s.address,
      status: s.status === 1 ? 'active' : 'inactive',
      createdAt: s.createTime
    }))
    appStore.setStores(mappedStores)
  } catch (error) {
    console.warn('Failed to load stores:', error)
    // Non-critical, continue loading
  }

  // Load categories
  try {
    const categoryRes = await categoryApi.getList()
    appStore.setCategories(categoryRes.data)
  } catch (error) {
    console.warn('Failed to load categories:', error)
    // Non-critical, continue loading
  }

  // Only show error for critical failures
  if (errors.length > 0) {
    ElMessage.error(`加载失败: ${errors.join(', ')}`)
  }
})

// Dashboard handlers
function handleSelectDashboard(dashboard: Dashboard) {
  dashboardStore.setCurrentDashboard(dashboard)
  dashboardStore.selectWidget(null)
}

async function handleCreateDashboard(name: string, description: string, groupId: number | null) {
  try {
    const res = await dashboardApi.create({ name, description })
    const newDashboard = res.data
    dashboardStore.setDashboards([...dashboardList.value, newDashboard])

    // Add to group if specified
    if (groupId) {
      dashboardStore.addDashboardToGroup(newDashboard.id, groupId)
    }

    // Select the new dashboard
    dashboardStore.setCurrentDashboard(newDashboard)
  } catch (error) {
    console.error('Failed to create dashboard:', error)
    ElMessage.error('看板创建失败')
  }
}

async function handleUpdateDashboardName(id: number, name: string) {
  try {
    await dashboardApi.update(id, { name })
    dashboardStore.updateDashboard(id, { name })
  } catch (error) {
    console.error('Failed to update dashboard:', error)
    ElMessage.error('重命名失败')
  }
}

async function handleDeleteDashboard(id: number) {
  try {
    await dashboardApi.delete(id)
    dashboardStore.deleteDashboard(id)
    dashboardStore.removeDashboardFromGroup(id)
  } catch (error) {
    console.error('Failed to delete dashboard:', error)
    ElMessage.error('删除失败')
  }
}

function handleDuplicateDashboard(dashboard: Dashboard) {
  // Create a copy of the dashboard
  const copyName = `${dashboard.name} (副本)`
  handleCreateDashboard(copyName, dashboard.description || '', null)
  ElMessage.success('看板已复制')
}

async function handleCreateGroup(name: string) {
  try {
    const res = await dashboardGroupApi.create(name)
    const groups = [...dashboardGroups.value, res.data]
    dashboardStore.setDashboardGroups(groups)
  } catch (error) {
    console.error('Failed to create group:', error)
    ElMessage.error('分组创建失败')
  }
}

async function handleUpdateGroup(id: number, name: string) {
  try {
    await dashboardGroupApi.update(id, name)
    const groups = dashboardGroups.value.map(g =>
      g.id === id ? { ...g, name } : g
    )
    dashboardStore.setDashboardGroups(groups)
  } catch (error) {
    console.error('Failed to update group:', error)
    ElMessage.error('分组重命名失败')
  }
}

async function handleDeleteGroup(id: number) {
  try {
    await dashboardGroupApi.delete(id)
    const groups = dashboardGroups.value.filter(g => g.id !== id)
    dashboardStore.setDashboardGroups(groups)
  } catch (error) {
    console.error('Failed to delete group:', error)
    ElMessage.error('分组删除失败')
  }
}

function handleMoveToGroup(dashboardId: number, groupId: number | null) {
  // Remove from all groups first
  dashboardStore.removeDashboardFromGroup(dashboardId)

  // Add to new group if specified
  if (groupId) {
    dashboardStore.addDashboardToGroup(dashboardId, groupId)
  }
}

// Widget handlers
function handleAddWidget(config: ComponentConfig) {
  if (!currentDashboard.value) {
    ElMessage.warning('请先选择一个看板')
    return
  }

  dashboardStore.addWidgetFromConfig(config)
  ElMessage.success('组件已添加')
}

function getWidgetDefaultTitle(type: WidgetType): string {
  const titles: Record<WidgetType, string> = {
    line: '折线图',
    bar: '柱状图',
    pie: '饼图',
    card: '指标卡',
    gauge: '仪表盘',
    table: '数据表格',
    mixed: '线柱组合图',
  }
  return titles[type] || '未命名组件'
}

function getWidgetDefaultWidth(type: WidgetType): number {
  const widths: Record<WidgetType, number> = {
    card: 3,
    table: 12,
    line: 6,
    bar: 6,
    pie: 4,
    gauge: 3,
    mixed: 8,
  }
  return widths[type] || 6
}

function getWidgetDefaultHeight(type: WidgetType): number {
  const heights: Record<WidgetType, number> = {
    card: 2,
    table: 5,
    line: 4,
    bar: 4,
    pie: 4,
    gauge: 3,
    mixed: 4,
  }
  return heights[type] || 4
}

// 根据 ID 选择 widget（从 DashboardCanvas 事件）
function handleSelectWidgetById(widgetId: string) {
  const widget = currentWidgets.value.find(w => w.id === widgetId)
  if (widget) {
    dashboardStore.selectWidget(widget)
  }
}

// 添加默认 widget（从画布空状态按钮）
// 改为进入编辑模式，让用户通过配置面板添加组件
function handleAddDefaultWidget() {
  if (!currentDashboard.value) {
    ElMessage.warning('请先选择一个看板')
    return
  }
  // 进入编辑模式，配置面板会自动显示
  isEditMode.value = true
  ElMessage.info('请从左侧配置面板选择组件类型并配置')
}

// 快速创建看板（从画布空状态按钮）
async function handleQuickCreateDashboard() {
  const defaultName = `新建看板 ${new Date().toLocaleDateString('zh-CN')}`
  await handleCreateDashboard(defaultName, '', null)
  // 创建后自动进入编辑模式
  isEditMode.value = true
}

function handleUpdateWidget(updates: Partial<Widget>) {
  if (selectedWidget.value) {
    dashboardStore.updateWidget(selectedWidget.value.id, updates)
  }
}

function handleDeleteWidget() {
  if (selectedWidget.value) {
    dashboardStore.removeWidget(selectedWidget.value.id)
    dashboardStore.selectWidget(null)
    ElMessage.success('组件已删除')
  }
}

function handleDeleteWidgetById(widgetId: string) {
  dashboardStore.removeWidget(widgetId)
  if (selectedWidget.value?.id === widgetId) {
    dashboardStore.selectWidget(null)
  }
  ElMessage.success('组件已删除')
}

// Layout updated handler
function handleLayoutUpdated(newLayout: LayoutItem[]) {
  // Update widget positions in store
  newLayout.forEach(item => {
    dashboardStore.updateWidget(item.i, {
      x: item.x,
      y: item.y,
      width: item.w,
      height: item.h,
    })
  })
  // 标记有未保存的修改
  hasUnsavedChanges.value = true
}

// Save dashboard
async function handleSaveDashboard() {
  if (!currentDashboard.value) return

  saving.value = true
  try {
    const layoutConfig = {
      widgets: currentWidgets.value.map(w => ({
        id: w.id,
        x: w.x,
        y: w.y,
        width: w.width,
        height: w.height,
      }))
    }
    await dashboardApi.saveLayout(currentDashboard.value.id, layoutConfig)
    ElMessage.success('看板保存成功')
    // 保存成功后退出编辑模式
    isEditMode.value = false
    hasUnsavedChanges.value = false
  } catch (error) {
    console.error('Failed to save dashboard:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 切换编辑模式
function handleToggleEditMode() {
  if (isEditMode.value && hasUnsavedChanges.value) {
    // 退出编辑模式时有未保存的修改，提示用户
    ElMessageBox.confirm('有未保存的修改，是否保存？', '提示', {
      confirmButtonText: '保存',
      cancelButtonText: '放弃修改',
      distinguishCancelAndClose: true,
      type: 'warning'
    }).then(() => {
      // 用户选择保存
      handleSaveDashboard()
    }).catch((action) => {
      if (action === 'cancel') {
        // 用户选择放弃修改
        hasUnsavedChanges.value = false
        isEditMode.value = false
      }
      // close 则什么都不做
    })
  } else {
    isEditMode.value = !isEditMode.value
  }
}

// Filter handler
function handleFilterChange(filters: { storeId?: number; categoryId?: number; dateRange?: [string, string] }) {
  console.log('Filter changed:', filters)
  // TODO: Apply filters to data
}

// Refresh handler
async function handleRefresh() {
  if (!currentDashboard.value) {
    ElMessage.warning('请先选择一个看板')
    return
  }

  try {
    ElMessage.info('正在刷新数据...')

    // 重新加载当前看板数据
    const res = await dashboardApi.getDetail(currentDashboard.value.id)
    dashboardStore.setCurrentDashboard(res.data)

    ElMessage.success('数据已刷新')
  } catch (error) {
    console.error('Failed to refresh dashboard:', error)
    ElMessage.error('刷新失败')
  }
}
</script>

<style scoped>
.dashboard-header {
  display: flex;
  align-items: center;
  width: 100%;
}
</style>
