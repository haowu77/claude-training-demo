<template>
  <MainLayout>
    <!-- Left Sidebar - Dashboard List -->
    <template #sidebar>
      <DashboardList
        :dashboards="dashboardList"
        :current-id="currentDashboard?.id"
        @select="handleSelectDashboard"
        @add="handleAddDashboard"
      />
    </template>

    <!-- Middle Panel - Config -->
    <template #panel>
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
      :widgets="currentWidgets"
      :selected-widget-id="selectedWidget?.id"
      @select-widget="handleSelectWidget"
      @delete-widget="handleDeleteWidgetById"
      @refresh="handleRefresh"
    />
  </MainLayout>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { ElMessage } from 'element-plus'
import MainLayout from '@/layouts/MainLayout.vue'
import DashboardList from '@/components/DashboardList.vue'
import ConfigPanel from '@/components/ConfigPanel.vue'
import DashboardCanvas from '@/components/DashboardCanvas.vue'
import { useDashboardStore, useAppStore } from '@/stores'
import { dashboardApi, storeApi, categoryApi } from '@/api'
import type { Dashboard, Widget, WidgetType } from '@/types'

// Stores
const dashboardStore = useDashboardStore()
const appStore = useAppStore()

// State refs
const { dashboardList, currentDashboard, currentWidgets, selectedWidget } = storeToRefs(dashboardStore)
const { storeList, categoryTree } = storeToRefs(appStore)

// Load initial data
onMounted(async () => {
  try {
    // Load dashboards
    const dashboardRes = await dashboardApi.getList()
    dashboardStore.setDashboards(dashboardRes.data)

    // Load stores
    const storeRes = await storeApi.getList()
    appStore.setStores(storeRes.data)

    // Load categories
    const categoryRes = await categoryApi.getList()
    appStore.setCategories(categoryRes.data)

    // Select first dashboard if available
    if (dashboardRes.data.length > 0) {
      dashboardStore.setCurrentDashboard(dashboardRes.data[0] ?? null)
    }
  } catch (error) {
    console.error('Failed to load initial data:', error)
    ElMessage.error('Failed to load data')
  }
})

// Dashboard handlers
function handleSelectDashboard(dashboard: Dashboard) {
  dashboardStore.setCurrentDashboard(dashboard)
  dashboardStore.selectWidget(null)
}

function handleAddDashboard() {
  ElMessage.info('Add new dashboard - feature coming soon')
}

// Widget handlers
function handleAddWidget(type: WidgetType) {
  if (!currentDashboard.value) {
    ElMessage.warning('Please select a dashboard first')
    return
  }

  const newWidget: Widget = {
    id: `widget_${Date.now()}`,
    type,
    title: getWidgetDefaultTitle(type),
    x: 0,
    y: 0,
    width: 6,
    height: 4,
    config: {},
  }

  dashboardStore.addWidget(newWidget)
  dashboardStore.selectWidget(newWidget)
  ElMessage.success('Widget added successfully')
}

function getWidgetDefaultTitle(type: WidgetType): string {
  const titles: Record<WidgetType, string> = {
    line: '折线图',
    bar: '柱状图',
    pie: '饼图',
    card: '指标卡',
    gauge: '仪表盘',
    table: '数据表格',
  }
  return titles[type] || '未命名组件'
}

function handleSelectWidget(widget: Widget) {
  dashboardStore.selectWidget(widget)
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
    ElMessage.success('Widget deleted')
  }
}

function handleDeleteWidgetById(widgetId: string) {
  dashboardStore.removeWidget(widgetId)
  if (selectedWidget.value?.id === widgetId) {
    dashboardStore.selectWidget(null)
  }
  ElMessage.success('Widget deleted')
}

// Filter handler
function handleFilterChange(filters: { storeId?: number; categoryId?: number; dateRange?: [string, string] }) {
  console.log('Filter changed:', filters)
  // TODO: Apply filters to data
}

// Refresh handler
function handleRefresh() {
  ElMessage.info('Refreshing data...')
  // TODO: Reload data
}
</script>

<style scoped>
.dashboard-header {
  display: flex;
  align-items: center;
}
</style>
