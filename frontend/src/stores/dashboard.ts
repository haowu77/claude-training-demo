import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type {
  Dashboard,
  Widget,
  ComponentConfig,
  ProductFilterValue,
  TimeRangeValue,
  MetricSelectorValue,
  PieChartRule
} from '@/types'

// Dashboard group interface
export interface DashboardGroup {
  id: number
  name: string
  dashboards: Dashboard[]
  sortOrder: number
}

// Filter state interface
export interface FilterState {
  storeIds: number[]
  products: ProductFilterValue
  timeRange: TimeRangeValue
}

export const useDashboardStore = defineStore('dashboard', () => {
  // ========== Core State ==========
  const dashboards = ref<Dashboard[]>([])
  const dashboardGroups = ref<DashboardGroup[]>([])
  const currentDashboard = ref<Dashboard | null>(null)
  const loading = ref(false)
  const selectedWidget = ref<Widget | null>(null)

  // ========== Component Configuration State ==========
  const componentDraft = ref<ComponentConfig | null>(null)
  const currentStep = ref(0)
  const isEditMode = ref(false)
  const editingWidgetId = ref<string | null>(null)

  // Current filters during configuration
  const currentFilters = ref<FilterState>({
    storeIds: [],
    products: {
      channels: [],
      categories: [],
      shelves: [],
      temperatures: [],
      shelfLifes: []
    },
    timeRange: {
      periodType: 'day',
      quickOption: 'today'
    }
  })

  // Current metric selection during configuration
  const currentMetrics = ref<MetricSelectorValue>({
    selected: [],
    calculationType: 'sum'
  })

  // Pie chart rule (only for pie charts)
  const currentPieRule = ref<PieChartRule | undefined>()

  // ========== Getters ==========
  const dashboardList = computed(() => dashboards.value)
  const currentWidgets = computed(() => currentDashboard.value?.widgets || [])
  const hasUnsavedChanges = computed(() => componentDraft.value !== null)
  const groupedDashboards = computed(() => {
    const grouped = new Map<number, Dashboard[]>()
    const ungrouped: Dashboard[] = []

    dashboards.value.forEach(d => {
      // Find group containing this dashboard
      const group = dashboardGroups.value.find(g =>
        g.dashboards.some(gd => gd.id === d.id)
      )
      if (group) {
        if (!grouped.has(group.id)) {
          grouped.set(group.id, [])
        }
        grouped.get(group.id)!.push(d)
      } else {
        ungrouped.push(d)
      }
    })

    return { grouped, ungrouped }
  })

  // ========== Core Actions ==========
  function setDashboards(list: Dashboard[]) {
    dashboards.value = list
  }

  function setDashboardGroups(groups: DashboardGroup[]) {
    dashboardGroups.value = groups
  }

  function setCurrentDashboard(dashboard: Dashboard | null) {
    currentDashboard.value = dashboard
    // Clear selected widget when switching dashboards
    selectedWidget.value = null
    resetConfiguration()
  }

  function addWidget(widget: Widget) {
    if (currentDashboard.value) {
      // Ensure widgets array exists
      if (!currentDashboard.value.widgets) {
        currentDashboard.value.widgets = []
      }
      currentDashboard.value.widgets.push(widget)
    }
  }

  function updateWidget(widgetId: string, updates: Partial<Widget>) {
    if (currentDashboard.value) {
      const index = currentDashboard.value.widgets.findIndex(w => w.id === widgetId)
      if (index !== -1) {
        const existingWidget = currentDashboard.value.widgets[index]
        if (existingWidget) {
          currentDashboard.value.widgets[index] = {
            ...existingWidget,
            ...updates,
          } as Widget
        }
      }
    }
  }

  function removeWidget(widgetId: string) {
    if (currentDashboard.value) {
      currentDashboard.value.widgets = currentDashboard.value.widgets.filter(
        w => w.id !== widgetId
      )
    }
    if (selectedWidget.value?.id === widgetId) {
      selectedWidget.value = null
    }
  }

  function selectWidget(widget: Widget | null) {
    selectedWidget.value = widget
    // If editing a widget, load its config
    if (widget?.config?.componentConfig) {
      loadFromComponentConfig(widget.config.componentConfig)
      isEditMode.value = true
      editingWidgetId.value = widget.id
    }
  }

  function setLoading(value: boolean) {
    loading.value = value
  }

  // ========== Dashboard CRUD Actions ==========
  function createDashboard(name: string, description = ''): Dashboard {
    const newDashboard: Dashboard = {
      id: Date.now(),
      name,
      description,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      widgets: []
    }
    dashboards.value.push(newDashboard)
    return newDashboard
  }

  function updateDashboard(id: number, updates: Partial<Dashboard>) {
    const index = dashboards.value.findIndex(d => d.id === id)
    if (index !== -1) {
      dashboards.value[index] = {
        ...dashboards.value[index],
        ...updates,
        updatedAt: new Date().toISOString()
      } as Dashboard
    }
  }

  function deleteDashboard(id: number) {
    dashboards.value = dashboards.value.filter(d => d.id !== id)
    if (currentDashboard.value?.id === id) {
      currentDashboard.value = null
    }
  }

  // ========== Component Configuration Actions ==========
  function setComponentDraft(config: ComponentConfig | null) {
    componentDraft.value = config
  }

  function setCurrentStep(step: number) {
    currentStep.value = step
  }

  function updateFilters(filters: Partial<FilterState>) {
    currentFilters.value = {
      ...currentFilters.value,
      ...filters
    }
  }

  function updateMetrics(metrics: Partial<MetricSelectorValue>) {
    currentMetrics.value = {
      ...currentMetrics.value,
      ...metrics
    }
  }

  function setPieRule(rule: PieChartRule | undefined) {
    currentPieRule.value = rule
  }

  function loadFromComponentConfig(config: ComponentConfig) {
    // 安全检查：确保 config 和 filters 存在
    if (!config || !config.filters) {
      console.warn('Invalid component config:', config)
      return
    }
    currentFilters.value = {
      storeIds: config.filters.storeIds || [],
      products: config.filters.products || {
        channels: [],
        categories: [],
        shelves: [],
        temperatures: [],
        shelfLifes: []
      },
      timeRange: config.filters.timeRange || {
        periodType: 'day',
        quickOption: 'today'
      }
    }
    currentMetrics.value = config.metrics || { selected: [], calculationType: 'sum' }
    currentPieRule.value = config.pieRule
  }

  function buildComponentConfig(type: string, title?: string): ComponentConfig {
    return {
      type: type as ComponentConfig['type'],
      title: title || `${type} - ${new Date().toLocaleString()}`,
      filters: {
        storeIds: currentFilters.value.storeIds,
        products: currentFilters.value.products,
        timeRange: currentFilters.value.timeRange
      },
      metrics: currentMetrics.value,
      pieRule: type === 'pie' ? currentPieRule.value : undefined
    }
  }

  function resetConfiguration() {
    componentDraft.value = null
    currentStep.value = 0
    isEditMode.value = false
    editingWidgetId.value = null
    currentFilters.value = {
      storeIds: [],
      products: {
        channels: [],
        categories: [],
        shelves: [],
        temperatures: [],
        shelfLifes: []
      },
      timeRange: {
        periodType: 'day',
        quickOption: 'today'
      }
    }
    currentMetrics.value = {
      selected: [],
      calculationType: 'sum'
    }
    currentPieRule.value = undefined
  }

  // ========== Widget Creation from Config ==========
  function addWidgetFromConfig(config: ComponentConfig) {
    if (!currentDashboard.value) return

    // Ensure widgets array exists
    if (!currentDashboard.value.widgets) {
      currentDashboard.value.widgets = []
    }

    // Calculate position for new widget
    const existingWidgets = currentDashboard.value.widgets
    let maxY = 0
    existingWidgets.forEach(w => {
      const bottomY = w.y + w.height
      if (bottomY > maxY) maxY = bottomY
    })

    const newWidget: Widget = {
      id: `widget_${Date.now()}`,
      type: config.type,
      title: config.title,
      x: 0,
      y: maxY,
      width: getDefaultWidth(config.type),
      height: getDefaultHeight(config.type),
      config: {
        componentConfig: config
      }
    }

    addWidget(newWidget)
    resetConfiguration()
  }

  function updateWidgetFromConfig(widgetId: string, config: ComponentConfig) {
    if (!currentDashboard.value) return

    updateWidget(widgetId, {
      type: config.type,
      title: config.title,
      config: {
        componentConfig: config
      }
    })

    resetConfiguration()
  }

  // Helper: get default widget dimensions based on type
  function getDefaultWidth(type: string): number {
    switch (type) {
      case 'card':
        return 3
      case 'table':
        return 12
      default:
        return 6
    }
  }

  function getDefaultHeight(type: string): number {
    switch (type) {
      case 'card':
        return 2
      case 'table':
        return 4
      default:
        return 4
    }
  }

  // ========== Group Actions ==========
  function createGroup(name: string): DashboardGroup {
    const newGroup: DashboardGroup = {
      id: Date.now(),
      name,
      dashboards: [],
      sortOrder: dashboardGroups.value.length
    }
    dashboardGroups.value.push(newGroup)
    return newGroup
  }

  function addDashboardToGroup(dashboardId: number, groupId: number) {
    const group = dashboardGroups.value.find(g => g.id === groupId)
    const dashboard = dashboards.value.find(d => d.id === dashboardId)
    if (group && dashboard) {
      // Remove from other groups first
      dashboardGroups.value.forEach(g => {
        g.dashboards = g.dashboards.filter(d => d.id !== dashboardId)
      })
      group.dashboards.push(dashboard)
    }
  }

  function removeDashboardFromGroup(dashboardId: number) {
    dashboardGroups.value.forEach(g => {
      g.dashboards = g.dashboards.filter(d => d.id !== dashboardId)
    })
  }

  return {
    // Core State
    dashboards,
    dashboardGroups,
    currentDashboard,
    loading,
    selectedWidget,

    // Configuration State
    componentDraft,
    currentStep,
    isEditMode,
    editingWidgetId,
    currentFilters,
    currentMetrics,
    currentPieRule,

    // Getters
    dashboardList,
    currentWidgets,
    hasUnsavedChanges,
    groupedDashboards,

    // Core Actions
    setDashboards,
    setDashboardGroups,
    setCurrentDashboard,
    addWidget,
    updateWidget,
    removeWidget,
    selectWidget,
    setLoading,

    // Dashboard CRUD
    createDashboard,
    updateDashboard,
    deleteDashboard,

    // Configuration Actions
    setComponentDraft,
    setCurrentStep,
    updateFilters,
    updateMetrics,
    setPieRule,
    loadFromComponentConfig,
    buildComponentConfig,
    resetConfiguration,
    addWidgetFromConfig,
    updateWidgetFromConfig,

    // Group Actions
    createGroup,
    addDashboardToGroup,
    removeDashboardFromGroup,
  }
})
