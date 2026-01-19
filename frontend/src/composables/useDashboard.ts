/**
 * FE-304 & FE-305: Dashboard Save & Load
 * Manages dashboard persistence and data refresh
 */

import { ref, watch } from 'vue'
import { dashboardApi } from '@/api'
import { useGridLayout } from './useGridLayout'
import type {
  DashboardLayout,
  DashboardComponentConfig,
  SerializedDashboard,
} from '@/types/dashboard'
import { ElMessage, ElMessageBox } from 'element-plus'

export interface UseDashboardOptions {
  autoSave?: boolean
  autoSaveInterval?: number // milliseconds
  autoRefresh?: boolean
  autoRefreshInterval?: number // milliseconds
}

const DEFAULT_OPTIONS: UseDashboardOptions = {
  autoSave: false,
  autoSaveInterval: 30000, // 30 seconds
  autoRefresh: false,
  autoRefreshInterval: 60000, // 1 minute
}

export function useDashboard(options: UseDashboardOptions = {}) {
  const opts = { ...DEFAULT_OPTIONS, ...options }

  // Grid layout composable
  const gridLayout = useGridLayout()

  // Dashboard state
  const currentDashboard = ref<DashboardLayout | null>(null)
  const dashboardList = ref<DashboardLayout[]>([])
  const isLoading = ref(false)
  const isSaving = ref(false)
  const hasUnsavedChanges = ref(false)
  const lastSavedAt = ref<Date | null>(null)
  const lastRefreshedAt = ref<Date | null>(null)

  // Auto-save timer
  let autoSaveTimer: ReturnType<typeof setInterval> | null = null

  // Auto-refresh timer
  let autoRefreshTimer: ReturnType<typeof setInterval> | null = null

  // Watch for layout changes to track unsaved changes
  watch(
    () => gridLayout.layout.value,
    () => {
      if (currentDashboard.value) {
        hasUnsavedChanges.value = true
      }
    },
    { deep: true }
  )

  /**
   * FE-305: Load dashboard list from backend
   */
  async function loadDashboardList(): Promise<DashboardLayout[]> {
    isLoading.value = true
    try {
      const response = await dashboardApi.getList()
      const dashboards = response.data || []

      // Transform API response to DashboardLayout format
      dashboardList.value = dashboards.map(transformApiDashboard)
      return dashboardList.value
    } catch (error) {
      console.error('Failed to load dashboard list:', error)
      ElMessage.error('加载看板列表失败')
      throw error
    } finally {
      isLoading.value = false
    }
  }

  /**
   * FE-305: Load single dashboard by ID
   */
  async function loadDashboard(id: string | number): Promise<DashboardLayout | null> {
    isLoading.value = true
    try {
      const response = await dashboardApi.getById(Number(id))
      const dashboard = response.data

      if (!dashboard) {
        ElMessage.warning('看板不存在')
        return null
      }

      // Transform and set current dashboard
      currentDashboard.value = transformApiDashboard(dashboard)

      // Set layout to grid layout composable
      gridLayout.setLayout(currentDashboard.value.components)

      hasUnsavedChanges.value = false
      lastRefreshedAt.value = new Date()

      // Start auto-refresh if enabled
      if (opts.autoRefresh) {
        startAutoRefresh()
      }

      ElMessage.success('看板加载成功')
      return currentDashboard.value
    } catch (error) {
      console.error('Failed to load dashboard:', error)
      ElMessage.error('加载看板失败')
      throw error
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Transform API dashboard to DashboardLayout
   */
  function transformApiDashboard(apiDashboard: any): DashboardLayout {
    let components: DashboardComponentConfig[] = []

    // Parse layout if it's a string
    if (typeof apiDashboard.layout === 'string') {
      try {
        components = JSON.parse(apiDashboard.layout)
      } catch (e) {
        console.error('Failed to parse layout:', e)
        components = []
      }
    } else if (Array.isArray(apiDashboard.widgets)) {
      // Transform from Widget[] format
      components = apiDashboard.widgets.map((widget: any) => ({
        i: widget.id,
        x: widget.x,
        y: widget.y,
        w: widget.width,
        h: widget.height,
        type: widget.type,
        config: {
          title: widget.title,
          ...widget.config,
        },
      }))
    } else if (Array.isArray(apiDashboard.components)) {
      components = apiDashboard.components
    }

    return {
      id: String(apiDashboard.id),
      name: apiDashboard.name,
      description: apiDashboard.description,
      components,
      createdAt: apiDashboard.createdAt,
      updatedAt: apiDashboard.updatedAt,
      version: apiDashboard.version,
    }
  }

  /**
   * FE-304: Serialize layout to JSON
   */
  function serializeLayout(): string {
    const components = gridLayout.serializeLayout()
    return JSON.stringify(components)
  }

  /**
   * FE-304: Save current dashboard
   */
  async function saveDashboard(): Promise<boolean> {
    if (!currentDashboard.value) {
      ElMessage.warning('没有可保存的看板')
      return false
    }

    isSaving.value = true
    try {
      const serializedLayout = serializeLayout()

      const data: SerializedDashboard = {
        id: currentDashboard.value.id,
        name: currentDashboard.value.name,
        description: currentDashboard.value.description,
        layout: serializedLayout,
        version: (currentDashboard.value.version || 0) + 1,
      }

      // Call API to save
      await dashboardApi.update(Number(currentDashboard.value.id), {
        ...data,
        widgets: gridLayout.layout.value.map(item => ({
          id: item.i,
          type: item.type,
          title: item.config.title || '',
          x: item.x,
          y: item.y,
          width: item.w,
          height: item.h,
          config: item.config,
        })),
      } as any)

      // Update local state
      currentDashboard.value.components = gridLayout.serializeLayout()
      currentDashboard.value.version = data.version
      currentDashboard.value.updatedAt = new Date().toISOString()

      hasUnsavedChanges.value = false
      lastSavedAt.value = new Date()

      ElMessage.success('看板保存成功')
      return true
    } catch (error) {
      console.error('Failed to save dashboard:', error)
      ElMessage.error('保存看板失败')
      throw error
    } finally {
      isSaving.value = false
    }
  }

  /**
   * FE-304: Create new dashboard
   */
  async function createDashboard(name: string, description?: string): Promise<DashboardLayout | null> {
    isSaving.value = true
    try {
      const data: Partial<SerializedDashboard> = {
        name,
        description,
        layout: '[]',
        version: 1,
      }

      const response = await dashboardApi.create(data as any)
      const newDashboard = transformApiDashboard(response.data)

      // Add to list and set as current
      dashboardList.value.push(newDashboard)
      currentDashboard.value = newDashboard
      gridLayout.clearLayout()

      hasUnsavedChanges.value = false
      ElMessage.success('看板创建成功')
      return newDashboard
    } catch (error) {
      console.error('Failed to create dashboard:', error)
      ElMessage.error('创建看板失败')
      throw error
    } finally {
      isSaving.value = false
    }
  }

  /**
   * Delete dashboard
   */
  async function deleteDashboard(id: string): Promise<boolean> {
    try {
      await ElMessageBox.confirm('确定要删除该看板吗？此操作不可恢复。', '删除看板', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      })

      await dashboardApi.delete(Number(id))

      // Remove from list
      dashboardList.value = dashboardList.value.filter(d => d.id !== id)

      // Clear current if deleted
      if (currentDashboard.value?.id === id) {
        currentDashboard.value = null
        gridLayout.clearLayout()
      }

      ElMessage.success('看板删除成功')
      return true
    } catch (error) {
      if (error !== 'cancel') {
        console.error('Failed to delete dashboard:', error)
        ElMessage.error('删除看板失败')
      }
      return false
    }
  }

  /**
   * FE-305: Refresh dashboard data
   */
  async function refreshDashboard(): Promise<void> {
    if (!currentDashboard.value) return

    isLoading.value = true
    try {
      // Reload dashboard from API
      await loadDashboard(currentDashboard.value.id)
      lastRefreshedAt.value = new Date()
      ElMessage.success('数据刷新成功')
    } catch (error) {
      console.error('Failed to refresh dashboard:', error)
      ElMessage.error('刷新失败')
    } finally {
      isLoading.value = false
    }
  }

  /**
   * Start auto-save timer
   */
  function startAutoSave(): void {
    if (autoSaveTimer) {
      clearInterval(autoSaveTimer)
    }

    autoSaveTimer = setInterval(async () => {
      if (hasUnsavedChanges.value && currentDashboard.value) {
        try {
          await saveDashboard()
        } catch (error) {
          console.error('Auto-save failed:', error)
        }
      }
    }, opts.autoSaveInterval)
  }

  /**
   * Stop auto-save timer
   */
  function stopAutoSave(): void {
    if (autoSaveTimer) {
      clearInterval(autoSaveTimer)
      autoSaveTimer = null
    }
  }

  /**
   * Start auto-refresh timer
   */
  function startAutoRefresh(): void {
    if (autoRefreshTimer) {
      clearInterval(autoRefreshTimer)
    }

    autoRefreshTimer = setInterval(async () => {
      if (currentDashboard.value) {
        try {
          await refreshDashboard()
        } catch (error) {
          console.error('Auto-refresh failed:', error)
        }
      }
    }, opts.autoRefreshInterval)
  }

  /**
   * Stop auto-refresh timer
   */
  function stopAutoRefresh(): void {
    if (autoRefreshTimer) {
      clearInterval(autoRefreshTimer)
      autoRefreshTimer = null
    }
  }

  /**
   * Update dashboard name
   */
  function updateDashboardName(name: string): void {
    if (currentDashboard.value) {
      currentDashboard.value.name = name
      hasUnsavedChanges.value = true
    }
  }

  /**
   * Update dashboard description
   */
  function updateDashboardDescription(description: string): void {
    if (currentDashboard.value) {
      currentDashboard.value.description = description
      hasUnsavedChanges.value = true
    }
  }

  /**
   * Export dashboard configuration
   */
  function exportDashboard(): string {
    if (!currentDashboard.value) return ''

    return JSON.stringify({
      name: currentDashboard.value.name,
      description: currentDashboard.value.description,
      components: gridLayout.serializeLayout(),
      exportedAt: new Date().toISOString(),
    }, null, 2)
  }

  /**
   * Import dashboard configuration
   */
  function importDashboard(jsonString: string): boolean {
    try {
      const data = JSON.parse(jsonString)

      if (!data.components || !Array.isArray(data.components)) {
        throw new Error('Invalid dashboard format')
      }

      gridLayout.setLayout(data.components)

      if (currentDashboard.value) {
        currentDashboard.value.components = data.components
        hasUnsavedChanges.value = true
      }

      ElMessage.success('导入成功')
      return true
    } catch (error) {
      console.error('Failed to import dashboard:', error)
      ElMessage.error('导入失败：无效的配置格式')
      return false
    }
  }

  /**
   * Cleanup function
   */
  function cleanup(): void {
    stopAutoSave()
    stopAutoRefresh()
  }

  // Start auto-save if enabled
  if (opts.autoSave) {
    startAutoSave()
  }

  return {
    // State
    currentDashboard,
    dashboardList,
    isLoading,
    isSaving,
    hasUnsavedChanges,
    lastSavedAt,
    lastRefreshedAt,

    // Grid layout
    gridLayout,

    // Actions
    loadDashboardList,
    loadDashboard,
    saveDashboard,
    createDashboard,
    deleteDashboard,
    refreshDashboard,
    updateDashboardName,
    updateDashboardDescription,
    exportDashboard,
    importDashboard,

    // Auto-save/refresh control
    startAutoSave,
    stopAutoSave,
    startAutoRefresh,
    stopAutoRefresh,

    // Cleanup
    cleanup,
  }
}

export type UseDashboardReturn = ReturnType<typeof useDashboard>
