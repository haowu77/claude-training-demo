import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type {
  Store,
  Category,
  ChannelInfo,
  ShelfInfo,
  TempLayerInfo,
  ShelfLifeInfo,
  MetricCategory
} from '@/types'

// Base data interface
interface BaseData {
  channels: ChannelInfo[]
  shelves: ShelfInfo[]
  tempLayers: TempLayerInfo[]
  shelfLifeRanges: ShelfLifeInfo[]
  metricsConfig: MetricCategory[]
}

export const useAppStore = defineStore('app', () => {
  // State - Core data
  const stores = ref<Store[]>([])
  const categories = ref<Category[]>([])

  // State - Base data for filters
  const channels = ref<ChannelInfo[]>([])
  const shelves = ref<ShelfInfo[]>([])
  const tempLayers = ref<TempLayerInfo[]>([])
  const shelfLifeRanges = ref<ShelfLifeInfo[]>([])
  const metricsConfig = ref<MetricCategory[]>([])

  // State - UI
  const sidebarCollapsed = ref(false)
  const theme = ref<'light' | 'dark'>('light')
  const baseDataLoaded = ref(false)

  // Getters
  const storeList = computed(() => stores.value)
  const categoryTree = computed(() => buildCategoryTree(categories.value))
  const channelList = computed(() => channels.value)
  const shelfList = computed(() => shelves.value)
  const tempLayerList = computed(() => tempLayers.value)
  const shelfLifeList = computed(() => shelfLifeRanges.value)
  const metricsConfigList = computed(() => metricsConfig.value)

  // Get flat list of all metrics
  const allMetrics = computed(() => {
    return metricsConfig.value.flatMap(cat => cat.metrics)
  })

  // Get metric by ID
  function getMetricById(metricId: string) {
    return allMetrics.value.find(m => m.id === metricId)
  }

  // Get metric name by ID
  function getMetricName(metricId: string): string {
    const metric = getMetricById(metricId)
    return metric?.name || metricId
  }

  // Build category tree from flat list
  function buildCategoryTree(list: Category[]): Category[] {
    const map = new Map<number, Category>()
    const roots: Category[] = []

    list.forEach(item => {
      map.set(item.id, { ...item, children: [] })
    })

    list.forEach(item => {
      const node = map.get(item.id)!
      if (item.parentId === null) {
        roots.push(node)
      } else {
        const parent = map.get(item.parentId)
        if (parent) {
          parent.children = parent.children || []
          parent.children.push(node)
        }
      }
    })

    return roots
  }

  // Actions - Core data
  function setStores(list: Store[]) {
    stores.value = list
  }

  function setCategories(list: Category[]) {
    categories.value = list
  }

  // Actions - Base data
  function setBaseData(data: BaseData) {
    channels.value = data.channels || []
    shelves.value = data.shelves || []
    tempLayers.value = data.tempLayers || []
    shelfLifeRanges.value = data.shelfLifeRanges || []
    metricsConfig.value = data.metricsConfig || []
    baseDataLoaded.value = true
  }

  function setChannels(list: ChannelInfo[]) {
    channels.value = list
  }

  function setShelves(list: ShelfInfo[]) {
    shelves.value = list
  }

  function setTempLayers(list: TempLayerInfo[]) {
    tempLayers.value = list
  }

  function setShelfLifeRanges(list: ShelfLifeInfo[]) {
    shelfLifeRanges.value = list
  }

  function setMetricsConfig(list: MetricCategory[]) {
    metricsConfig.value = list
  }

  // Actions - UI
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setTheme(newTheme: 'light' | 'dark') {
    theme.value = newTheme
  }

  return {
    // State - Core data
    stores,
    categories,

    // State - Base data
    channels,
    shelves,
    tempLayers,
    shelfLifeRanges,
    metricsConfig,

    // State - UI
    sidebarCollapsed,
    theme,
    baseDataLoaded,

    // Getters
    storeList,
    categoryTree,
    channelList,
    shelfList,
    tempLayerList,
    shelfLifeList,
    metricsConfigList,
    allMetrics,

    // Helper functions
    getMetricById,
    getMetricName,

    // Actions - Core data
    setStores,
    setCategories,

    // Actions - Base data
    setBaseData,
    setChannels,
    setShelves,
    setTempLayers,
    setShelfLifeRanges,
    setMetricsConfig,

    // Actions - UI
    toggleSidebar,
    setTheme,
  }
})
