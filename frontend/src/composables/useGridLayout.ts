/**
 * FE-301: Grid Layout Engine
 * Encapsulates grid-layout-plus for dashboard drag-and-drop layout
 */

import { ref, computed, watch, type Ref } from 'vue'
import type {
  DashboardComponentConfig,
  DashboardComponentType,
  GridLayoutOptions,
  LayoutChangeEvent,
  DragEvent,
  ResizeEvent,
  DEFAULT_COMPONENT_SIZES,
} from '@/types/dashboard'

// Default grid layout options
const DEFAULT_GRID_OPTIONS: GridLayoutOptions = {
  colNum: 12,
  rowHeight: 80,
  margin: [16, 16],
  isDraggable: true,
  isResizable: true,
  isMirrored: false,
  autoSize: true,
  verticalCompact: true,
  useCssTransforms: true,
  responsive: true,
  preventCollision: false,
}

// Component size defaults
const COMPONENT_SIZES: Record<DashboardComponentType, { w: number; h: number; minW: number; minH: number }> = {
  card: { w: 3, h: 2, minW: 2, minH: 2 },
  table: { w: 6, h: 4, minW: 4, minH: 3 },
  line: { w: 6, h: 4, minW: 4, minH: 3 },
  bar: { w: 6, h: 4, minW: 4, minH: 3 },
  mixed: { w: 8, h: 5, minW: 6, minH: 4 },
  pie: { w: 4, h: 4, minW: 3, minH: 3 },
}

export interface UseGridLayoutOptions {
  initialLayout?: DashboardComponentConfig[]
  options?: Partial<GridLayoutOptions>
}

export function useGridLayout(opts: UseGridLayoutOptions = {}) {
  // Layout state
  const layout = ref<DashboardComponentConfig[]>(opts.initialLayout || [])

  // Grid options
  const gridOptions = ref<GridLayoutOptions>({
    ...DEFAULT_GRID_OPTIONS,
    ...opts.options,
  })

  // Edit mode state
  const isEditMode = ref(true)

  // Dragging state
  const isDragging = ref(false)
  const draggedItemId = ref<string | null>(null)

  // Resizing state
  const isResizing = ref(false)
  const resizingItemId = ref<string | null>(null)

  // Selected item
  const selectedItemId = ref<string | null>(null)

  // Computed: Get layout items for grid-layout-plus
  const layoutItems = computed(() => {
    return layout.value.map(item => ({
      i: item.i,
      x: item.x,
      y: item.y,
      w: item.w,
      h: item.h,
      minW: item.minW,
      minH: item.minH,
      maxW: item.maxW,
      maxH: item.maxH,
      static: !isEditMode.value || item.static,
      isDraggable: isEditMode.value && item.isDraggable !== false,
      isResizable: isEditMode.value && item.isResizable !== false,
    }))
  })

  // Generate unique ID for new component
  function generateId(): string {
    return `widget_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  }

  // Find next available position for a new component
  function findNextPosition(width: number, height: number): { x: number; y: number } {
    const colNum = gridOptions.value.colNum
    const occupiedCells = new Set<string>()

    // Mark all occupied cells
    layout.value.forEach(item => {
      for (let x = item.x; x < item.x + item.w; x++) {
        for (let y = item.y; y < item.y + item.h; y++) {
          occupiedCells.add(`${x},${y}`)
        }
      }
    })

    // Find first available position
    let maxY = 0
    layout.value.forEach(item => {
      maxY = Math.max(maxY, item.y + item.h)
    })

    // Try to find a spot row by row
    for (let y = 0; y <= maxY + 1; y++) {
      for (let x = 0; x <= colNum - width; x++) {
        let canPlace = true

        // Check if all required cells are free
        for (let dx = 0; dx < width && canPlace; dx++) {
          for (let dy = 0; dy < height && canPlace; dy++) {
            if (occupiedCells.has(`${x + dx},${y + dy}`)) {
              canPlace = false
            }
          }
        }

        if (canPlace) {
          return { x, y }
        }
      }
    }

    // If no space found, place at the bottom
    return { x: 0, y: maxY }
  }

  // Add new component to layout
  function addComponent(
    type: DashboardComponentType,
    config: DashboardComponentConfig['config'] = {},
    position?: { x: number; y: number }
  ): DashboardComponentConfig {
    const sizeDefaults = COMPONENT_SIZES[type]
    const pos = position || findNextPosition(sizeDefaults.w, sizeDefaults.h)

    const newComponent: DashboardComponentConfig = {
      i: generateId(),
      x: pos.x,
      y: pos.y,
      w: sizeDefaults.w,
      h: sizeDefaults.h,
      minW: sizeDefaults.minW,
      minH: sizeDefaults.minH,
      type,
      config: {
        title: getDefaultTitle(type),
        ...config,
      },
    }

    layout.value.push(newComponent)
    return newComponent
  }

  // Get default title for component type
  function getDefaultTitle(type: DashboardComponentType): string {
    const titles: Record<DashboardComponentType, string> = {
      card: '指标卡片',
      table: '数据表格',
      line: '折线图',
      bar: '柱状图',
      mixed: '混合图表',
      pie: '饼图',
    }
    return titles[type] || '组件'
  }

  // Remove component from layout
  function removeComponent(id: string): void {
    const index = layout.value.findIndex(item => item.i === id)
    if (index !== -1) {
      layout.value.splice(index, 1)
      if (selectedItemId.value === id) {
        selectedItemId.value = null
      }
    }
  }

  // Update component config
  function updateComponent(id: string, updates: Partial<DashboardComponentConfig>): void {
    const item = layout.value.find(item => item.i === id)
    if (item) {
      Object.assign(item, updates)
    }
  }

  // Update component position
  function updatePosition(id: string, x: number, y: number): void {
    const item = layout.value.find(item => item.i === id)
    if (item) {
      item.x = x
      item.y = y
    }
  }

  // Update component size
  function updateSize(id: string, w: number, h: number): void {
    const item = layout.value.find(item => item.i === id)
    if (item) {
      item.w = w
      item.h = h
    }
  }

  // Handle layout change event from grid-layout-plus
  function handleLayoutUpdate(newLayout: LayoutChangeEvent[]): void {
    newLayout.forEach(change => {
      const item = layout.value.find(item => item.i === change.i)
      if (item) {
        item.x = change.x
        item.y = change.y
        item.w = change.w
        item.h = change.h
      }
    })
  }

  // Handle drag start
  function handleDragStart(event: DragEvent): void {
    isDragging.value = true
    draggedItemId.value = event.i
  }

  // Handle drag end
  function handleDragEnd(event: DragEvent): void {
    isDragging.value = false
    draggedItemId.value = null
    updatePosition(event.i, event.x, event.y)
  }

  // Handle resize start
  function handleResizeStart(event: ResizeEvent): void {
    isResizing.value = true
    resizingItemId.value = event.i
  }

  // Handle resize end
  function handleResizeEnd(event: ResizeEvent): void {
    isResizing.value = false
    resizingItemId.value = null
    updateSize(event.i, event.w, event.h)
  }

  // Handle item moved
  function handleMoved(event: DragEvent): void {
    updatePosition(event.i, event.x, event.y)
  }

  // Handle item resized
  function handleResized(event: ResizeEvent): void {
    updateSize(event.i, event.w, event.h)
  }

  // Select a component
  function selectComponent(id: string | null): void {
    selectedItemId.value = id
  }

  // Get component by ID
  function getComponent(id: string): DashboardComponentConfig | undefined {
    return layout.value.find(item => item.i === id)
  }

  // Toggle edit mode
  function toggleEditMode(): void {
    isEditMode.value = !isEditMode.value
  }

  // Set layout (for loading from API)
  function setLayout(newLayout: DashboardComponentConfig[]): void {
    layout.value = newLayout.map(item => ({
      ...item,
      minW: item.minW || COMPONENT_SIZES[item.type]?.minW || 2,
      minH: item.minH || COMPONENT_SIZES[item.type]?.minH || 2,
    }))
  }

  // Clear layout
  function clearLayout(): void {
    layout.value = []
    selectedItemId.value = null
  }

  // Get serialized layout (for saving)
  function serializeLayout(): DashboardComponentConfig[] {
    return layout.value.map(item => ({
      i: item.i,
      x: item.x,
      y: item.y,
      w: item.w,
      h: item.h,
      minW: item.minW,
      minH: item.minH,
      type: item.type,
      config: item.config,
    }))
  }

  // Update grid options
  function updateGridOptions(options: Partial<GridLayoutOptions>): void {
    Object.assign(gridOptions.value, options)
  }

  return {
    // State
    layout,
    layoutItems,
    gridOptions,
    isEditMode,
    isDragging,
    isResizing,
    draggedItemId,
    resizingItemId,
    selectedItemId,

    // Actions
    addComponent,
    removeComponent,
    updateComponent,
    updatePosition,
    updateSize,
    selectComponent,
    getComponent,
    toggleEditMode,
    setLayout,
    clearLayout,
    serializeLayout,
    updateGridOptions,

    // Event handlers
    handleLayoutUpdate,
    handleDragStart,
    handleDragEnd,
    handleResizeStart,
    handleResizeEnd,
    handleMoved,
    handleResized,

    // Constants
    COMPONENT_SIZES,
  }
}

export type UseGridLayoutReturn = ReturnType<typeof useGridLayout>
