/**
 * Dashboard Layout Types
 * FE-301~305: Dashboard drag-and-drop layout type definitions
 */

// Component type supported in dashboard
export type DashboardComponentType = 'card' | 'table' | 'line' | 'bar' | 'mixed' | 'pie'

// Dashboard component configuration (vue-grid-layout compatible)
export interface DashboardComponentConfig {
  i: string          // Unique identifier
  x: number          // X position in grid (0-11)
  y: number          // Y position in grid
  w: number          // Width in grid units (1-12)
  h: number          // Height in grid units
  type: DashboardComponentType
  config: ComponentDetailConfig
  minW?: number      // Minimum width
  minH?: number      // Minimum height
  maxW?: number      // Maximum width
  maxH?: number      // Maximum height
  static?: boolean   // Whether the component is static (not draggable)
  isDraggable?: boolean
  isResizable?: boolean
}

// Component detail configuration
export interface ComponentDetailConfig {
  title?: string
  dataSource?: string
  refreshInterval?: number
  chartOptions?: Record<string, unknown>
  filters?: Record<string, unknown>
  // Card specific
  metric?: string
  unit?: string
  trend?: {
    value: number
    direction: 'up' | 'down'
  }
  // Table specific
  columns?: TableColumn[]
  pagination?: boolean
  pageSize?: number
  // Chart specific
  xAxis?: string
  yAxis?: string | string[]
  legend?: boolean
}

export interface TableColumn {
  key: string
  label: string
  width?: number
  sortable?: boolean
  formatter?: string
}

// Dashboard layout
export interface DashboardLayout {
  id: string
  name: string
  description?: string
  components: DashboardComponentConfig[]
  createdAt?: string
  updatedAt?: string
  version?: number
}

// Layout change event
export interface LayoutChangeEvent {
  i: string
  x: number
  y: number
  w: number
  h: number
}

// Drag event
export interface DragEvent {
  i: string
  x: number
  y: number
  h: number
  w: number
}

// Resize event
export interface ResizeEvent {
  i: string
  h: number
  w: number
  newHeight: number
  newWidth: number
}

// Grid layout options
export interface GridLayoutOptions {
  colNum: number           // Number of columns (default: 12)
  rowHeight: number        // Height of each row in pixels
  margin: [number, number] // Margin between items [x, y]
  isDraggable: boolean
  isResizable: boolean
  isMirrored: boolean
  autoSize: boolean
  verticalCompact: boolean
  useCssTransforms: boolean
  responsive: boolean
  preventCollision: boolean
}

// Default component sizes by type
export const DEFAULT_COMPONENT_SIZES: Record<DashboardComponentType, { w: number; h: number; minW: number; minH: number }> = {
  card: { w: 3, h: 2, minW: 2, minH: 2 },
  table: { w: 6, h: 4, minW: 4, minH: 3 },
  line: { w: 6, h: 4, minW: 4, minH: 3 },
  bar: { w: 6, h: 4, minW: 4, minH: 3 },
  mixed: { w: 8, h: 5, minW: 6, minH: 4 },
  pie: { w: 4, h: 4, minW: 3, minH: 3 },
}

// Serialized dashboard for API
export interface SerializedDashboard {
  id?: string
  name: string
  description?: string
  layout: string // JSON stringified DashboardComponentConfig[]
  version?: number
}
