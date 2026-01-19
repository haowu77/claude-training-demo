import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Dashboard, Widget } from '@/types'

export const useDashboardStore = defineStore('dashboard', () => {
  // State
  const dashboards = ref<Dashboard[]>([])
  const currentDashboard = ref<Dashboard | null>(null)
  const loading = ref(false)
  const selectedWidget = ref<Widget | null>(null)

  // Getters
  const dashboardList = computed(() => dashboards.value)
  const currentWidgets = computed(() => currentDashboard.value?.widgets || [])

  // Actions
  function setDashboards(list: Dashboard[]) {
    dashboards.value = list
  }

  function setCurrentDashboard(dashboard: Dashboard | null) {
    currentDashboard.value = dashboard
  }

  function addWidget(widget: Widget) {
    if (currentDashboard.value) {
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
  }

  function selectWidget(widget: Widget | null) {
    selectedWidget.value = widget
  }

  function setLoading(value: boolean) {
    loading.value = value
  }

  return {
    // State
    dashboards,
    currentDashboard,
    loading,
    selectedWidget,
    // Getters
    dashboardList,
    currentWidgets,
    // Actions
    setDashboards,
    setCurrentDashboard,
    addWidget,
    updateWidget,
    removeWidget,
    selectWidget,
    setLoading,
  }
})
