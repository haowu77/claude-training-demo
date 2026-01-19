<template>
  <div class="data-table-container">
    <!-- Toolbar -->
    <div v-if="showToolbar" class="table-toolbar">
      <div class="toolbar-left">
        <slot name="toolbar-left">
          <!-- Search input -->
          <el-input
            v-if="showSearch"
            v-model="searchKeyword"
            :placeholder="searchPlaceholder"
            clearable
            style="width: 240px"
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </slot>
      </div>
      <div class="toolbar-right">
        <slot name="toolbar-right">
          <!-- Column visibility toggle -->
          <el-popover
            v-if="showColumnToggle"
            placement="bottom-end"
            :width="200"
            trigger="click"
          >
            <template #reference>
              <el-button :icon="Setting">列设置</el-button>
            </template>
            <div class="column-toggle-list">
              <el-checkbox
                v-for="col in columns"
                :key="col.prop"
                v-model="visibleColumns[col.prop]"
                :label="col.label"
              />
            </div>
          </el-popover>
          <!-- Export button -->
          <el-button v-if="showExport" :icon="Download" @click="handleExport">
            导出
          </el-button>
          <!-- Refresh button -->
          <el-button v-if="showRefresh" :icon="Refresh" @click="handleRefresh">
            刷新
          </el-button>
        </slot>
      </div>
    </div>

    <!-- Summary row -->
    <div v-if="showSummary && summaryData" class="table-summary">
      <span v-for="(item, key) in summaryData" :key="key" class="summary-item">
        <span class="summary-label">{{ item.label }}:</span>
        <span class="summary-value">{{ item.value }}</span>
      </span>
    </div>

    <el-table
      ref="tableRef"
      v-loading="loading"
      :data="displayData"
      :border="border"
      :stripe="stripe"
      :highlight-current-row="highlightCurrentRow"
      :default-sort="defaultSort"
      :max-height="maxHeight"
      :empty-text="emptyText"
      :row-class-name="rowClassName"
      :cell-class-name="cellClassName"
      :show-summary="showTableSummary"
      :summary-method="summaryMethod"
      @sort-change="handleSortChange"
      @current-change="handleCurrentChange"
      @selection-change="handleSelectionChange"
      @row-click="handleRowClick"
    >
      <!-- Selection column -->
      <el-table-column
        v-if="showSelection"
        type="selection"
        width="55"
        align="center"
        :selectable="selectable"
      />

      <!-- Index column -->
      <el-table-column
        v-if="showIndex"
        type="index"
        :label="indexLabel"
        width="60"
        align="center"
        :index="getRowIndex"
      />

      <!-- Data columns -->
      <template v-for="column in visibleColumnsList" :key="column.prop">
        <el-table-column
          :prop="column.prop"
          :label="column.label"
          :width="column.width"
          :min-width="column.minWidth"
          :sortable="column.sortable ? 'custom' : false"
          :align="column.align || 'left'"
          :fixed="column.fixed"
          :show-overflow-tooltip="column.showOverflowTooltip !== false"
          :class-name="column.className"
          :header-align="column.headerAlign"
          :resizable="column.resizable !== false"
        >
          <!-- Column header with filter -->
          <template v-if="column.filterable" #header>
            <div class="column-header-filter">
              <span>{{ column.label }}</span>
              <el-popover placement="bottom" :width="200" trigger="click">
                <template #reference>
                  <el-icon
                    class="filter-icon"
                    :class="{ active: columnFilters[column.prop] }"
                  >
                    <Filter />
                  </el-icon>
                </template>
                <div class="filter-content">
                  <el-input
                    v-if="column.filterType !== 'select'"
                    v-model="columnFilters[column.prop]"
                    :placeholder="`筛选${column.label}`"
                    clearable
                    size="small"
                  />
                  <el-select
                    v-else
                    v-model="columnFilters[column.prop]"
                    :placeholder="`选择${column.label}`"
                    clearable
                    size="small"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="opt in column.filterOptions"
                      :key="opt.value"
                      :label="opt.label"
                      :value="opt.value"
                    />
                  </el-select>
                  <div class="filter-actions">
                    <el-button size="small" @click="clearColumnFilter(column.prop)">
                      清除
                    </el-button>
                    <el-button type="primary" size="small" @click="applyColumnFilter">
                      确定
                    </el-button>
                  </div>
                </div>
              </el-popover>
            </div>
          </template>

          <template #default="{ row, $index }">
            <!-- Custom slot for column -->
            <slot
              v-if="$slots[`column-${column.prop}`]"
              :name="`column-${column.prop}`"
              :row="row"
              :column="column"
              :index="$index"
            />
            <!-- Tag renderer -->
            <template v-else-if="column.type === 'tag'">
              <el-tag
                :type="getTagType(row[column.prop], column)"
                :size="column.tagSize || 'default'"
              >
                {{ column.formatter ? column.formatter(row[column.prop], row, column, $index) : row[column.prop] }}
              </el-tag>
            </template>
            <!-- Progress renderer -->
            <template v-else-if="column.type === 'progress'">
              <el-progress
                :percentage="Number(row[column.prop]) || 0"
                :color="column.progressColor"
                :stroke-width="column.progressWidth || 6"
                :show-text="column.showProgressText !== false"
              />
            </template>
            <!-- Image renderer -->
            <template v-else-if="column.type === 'image'">
              <el-image
                :src="row[column.prop]"
                :style="{ width: column.imageWidth || '40px', height: column.imageHeight || '40px' }"
                fit="cover"
                :preview-src-list="[row[column.prop]]"
              />
            </template>
            <!-- Link renderer -->
            <template v-else-if="column.type === 'link'">
              <el-link
                type="primary"
                :underline="false"
                @click="handleLinkClick(row, column)"
              >
                {{ column.formatter ? column.formatter(row[column.prop], row, column, $index) : row[column.prop] }}
              </el-link>
            </template>
            <!-- Default renderer -->
            <template v-else>
              <span
                v-if="column.formatter"
                :class="column.valueClass ? column.valueClass(row[column.prop], row) : ''"
              >
                {{ column.formatter(row[column.prop], row, column, $index) }}
              </span>
              <span v-else>{{ row[column.prop] }}</span>
            </template>
          </template>
        </el-table-column>
      </template>

      <!-- Operations column -->
      <el-table-column
        v-if="showOperations"
        :label="operationsLabel"
        :width="operationsWidth"
        :fixed="operationsFixed"
        align="center"
      >
        <template #default="{ row, $index }">
          <slot name="operations" :row="row" :index="$index">
            <el-button
              v-if="showViewButton"
              type="primary"
              link
              size="small"
              @click.stop="handleView(row, $index)"
            >
              查看
            </el-button>
            <el-button
              v-if="showEditButton"
              type="primary"
              link
              size="small"
              @click.stop="handleEdit(row, $index)"
            >
              编辑
            </el-button>
            <el-popconfirm
              v-if="showDeleteButton"
              title="确定删除该记录吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row, $index)"
            >
              <template #reference>
                <el-button type="danger" link size="small" @click.stop>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </slot>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
    <div v-if="showPagination" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :layout="paginationLayout"
        :total="total"
        :background="true"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, reactive } from 'vue'
import { Search, Setting, Download, Refresh, Filter } from '@element-plus/icons-vue'
import type { TableInstance } from 'element-plus'

// Column definition interface
export interface TableColumn {
  /** Field property name */
  prop: string
  /** Column header label */
  label: string
  /** Column width */
  width?: number | string
  /** Minimum column width */
  minWidth?: number | string
  /** Enable sorting */
  sortable?: boolean
  /** Text alignment */
  align?: 'left' | 'center' | 'right'
  /** Header alignment */
  headerAlign?: 'left' | 'center' | 'right'
  /** Fixed column position */
  fixed?: boolean | 'left' | 'right'
  /** Show tooltip on overflow */
  showOverflowTooltip?: boolean
  /** Custom formatter function */
  formatter?: (value: unknown, row: Record<string, unknown>, column: TableColumn, index: number) => string
  /** Column type: tag, progress, image, link */
  type?: 'tag' | 'progress' | 'image' | 'link'
  /** Tag type mapping */
  tagTypeMap?: Record<string, 'success' | 'warning' | 'danger' | 'info' | ''>
  /** Tag size */
  tagSize?: 'large' | 'default' | 'small'
  /** Progress color */
  progressColor?: string
  /** Progress stroke width */
  progressWidth?: number
  /** Show progress text */
  showProgressText?: boolean
  /** Image width */
  imageWidth?: string
  /** Image height */
  imageHeight?: string
  /** Column class name */
  className?: string
  /** Value class function */
  valueClass?: (value: unknown, row: Record<string, unknown>) => string
  /** Enable filtering */
  filterable?: boolean
  /** Filter type */
  filterType?: 'input' | 'select'
  /** Filter options for select type */
  filterOptions?: { label: string; value: unknown }[]
  /** Allow column resize */
  resizable?: boolean
  /** Default visibility */
  visible?: boolean
}

interface SummaryItem {
  label: string
  value: string | number
}

interface Props {
  /** Table columns configuration */
  columns: TableColumn[]
  /** Table data */
  data: Record<string, unknown>[]
  /** Loading state */
  loading?: boolean
  /** Show table border */
  border?: boolean
  /** Show stripe rows */
  stripe?: boolean
  /** Highlight current row */
  highlightCurrentRow?: boolean
  /** Default sort configuration */
  defaultSort?: { prop: string; order: 'ascending' | 'descending' }
  /** Max table height */
  maxHeight?: number | string
  /** Empty text */
  emptyText?: string
  /** Show selection column */
  showSelection?: boolean
  /** Selection selectable function */
  selectable?: (row: Record<string, unknown>, index: number) => boolean
  /** Show index column */
  showIndex?: boolean
  /** Index column label */
  indexLabel?: string
  /** Show operations column */
  showOperations?: boolean
  /** Operations column label */
  operationsLabel?: string
  /** Operations column width */
  operationsWidth?: number | string
  /** Operations column fixed position */
  operationsFixed?: boolean | 'left' | 'right'
  /** Show view button */
  showViewButton?: boolean
  /** Show edit button */
  showEditButton?: boolean
  /** Show delete button */
  showDeleteButton?: boolean
  /** Show pagination */
  showPagination?: boolean
  /** Total items count (for server-side pagination) */
  totalCount?: number
  /** Initial page size */
  initialPageSize?: number
  /** Page size options */
  pageSizes?: number[]
  /** Pagination layout */
  paginationLayout?: string
  /** Server-side pagination */
  serverSide?: boolean
  /** Show toolbar */
  showToolbar?: boolean
  /** Show search input */
  showSearch?: boolean
  /** Search placeholder */
  searchPlaceholder?: string
  /** Searchable columns */
  searchableColumns?: string[]
  /** Show column toggle */
  showColumnToggle?: boolean
  /** Show export button */
  showExport?: boolean
  /** Show refresh button */
  showRefresh?: boolean
  /** Show summary row */
  showSummary?: boolean
  /** Summary data */
  summaryData?: Record<string, SummaryItem>
  /** Show table footer summary */
  showTableSummary?: boolean
  /** Custom summary method */
  summaryMethod?: (params: { columns: unknown[]; data: Record<string, unknown>[] }) => string[]
  /** Row class name function */
  rowClassName?: string | ((params: { row: Record<string, unknown>; rowIndex: number }) => string)
  /** Cell class name function */
  cellClassName?: string | ((params: { row: Record<string, unknown>; column: unknown; rowIndex: number; columnIndex: number }) => string)
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  border: true,
  stripe: true,
  highlightCurrentRow: true,
  defaultSort: undefined,
  maxHeight: undefined,
  emptyText: '暂无数据',
  showSelection: false,
  selectable: undefined,
  showIndex: true,
  indexLabel: '序号',
  showOperations: false,
  operationsLabel: '操作',
  operationsWidth: 150,
  operationsFixed: 'right',
  showViewButton: true,
  showEditButton: true,
  showDeleteButton: true,
  showPagination: true,
  totalCount: undefined,
  initialPageSize: 10,
  pageSizes: () => [10, 20, 50, 100],
  paginationLayout: 'total, sizes, prev, pager, next, jumper',
  serverSide: false,
  showToolbar: false,
  showSearch: false,
  searchPlaceholder: '搜索...',
  searchableColumns: () => [],
  showColumnToggle: false,
  showExport: false,
  showRefresh: false,
  showSummary: false,
  summaryData: undefined,
  showTableSummary: false,
  summaryMethod: undefined,
  rowClassName: undefined,
  cellClassName: undefined,
})

const emit = defineEmits<{
  'sort-change': [{ prop: string; order: 'ascending' | 'descending' | null }]
  'current-change': [row: Record<string, unknown> | null]
  'selection-change': [selection: Record<string, unknown>[]]
  'row-click': [row: Record<string, unknown>, column: unknown, event: Event]
  'page-change': [page: number]
  'size-change': [size: number]
  'view': [row: Record<string, unknown>, index: number]
  'edit': [row: Record<string, unknown>, index: number]
  'delete': [row: Record<string, unknown>, index: number]
  'search': [keyword: string]
  'refresh': []
  'export': [data: Record<string, unknown>[]]
  'link-click': [row: Record<string, unknown>, column: TableColumn]
}>()

// Refs
const tableRef = ref<TableInstance>()

// Pagination state
const currentPage = ref(1)
const pageSize = ref(props.initialPageSize)

// Sort state for client-side sorting
const sortProp = ref<string | null>(props.defaultSort?.prop || null)
const sortOrder = ref<'ascending' | 'descending' | null>(props.defaultSort?.order || null)

// Search state
const searchKeyword = ref('')

// Column filters
const columnFilters = reactive<Record<string, unknown>>({})

// Column visibility
const visibleColumns = reactive<Record<string, boolean>>({})

// Initialize column visibility
props.columns.forEach(col => {
  visibleColumns[col.prop] = col.visible !== false
})

// Visible columns list
const visibleColumnsList = computed(() => {
  return props.columns.filter(col => visibleColumns[col.prop])
})

// Computed total count
const total = computed(() => {
  return props.totalCount ?? filteredData.value.length
})

// Filtered data by search and column filters
const filteredData = computed(() => {
  let result = [...props.data]

  // Apply search filter
  if (searchKeyword.value && props.searchableColumns.length > 0) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(row => {
      return props.searchableColumns.some(col => {
        const value = row[col]
        return value != null && String(value).toLowerCase().includes(keyword)
      })
    })
  }

  // Apply column filters
  Object.entries(columnFilters).forEach(([prop, filterValue]) => {
    if (filterValue != null && filterValue !== '') {
      result = result.filter(row => {
        const value = row[prop]
        if (value == null) return false
        return String(value).toLowerCase().includes(String(filterValue).toLowerCase())
      })
    }
  })

  return result
})

// Sorted data (client-side)
const sortedData = computed(() => {
  if (props.serverSide || !sortProp.value || !sortOrder.value) {
    return filteredData.value
  }

  const prop = sortProp.value
  const order = sortOrder.value

  return [...filteredData.value].sort((a, b) => {
    const aVal = a[prop]
    const bVal = b[prop]

    if (aVal === bVal) return 0

    // Handle different types
    if (typeof aVal === 'number' && typeof bVal === 'number') {
      return order === 'ascending' ? aVal - bVal : bVal - aVal
    }

    const aStr = String(aVal ?? '')
    const bStr = String(bVal ?? '')
    const comparison = aStr.localeCompare(bStr, 'zh-CN')

    return order === 'ascending' ? comparison : -comparison
  })
})

// Paginated data
const paginatedData = computed(() => {
  if (props.serverSide || !props.showPagination) {
    return sortedData.value
  }

  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return sortedData.value.slice(start, end)
})

// Display data
const displayData = computed(() => paginatedData.value)

// Get row index for pagination
function getRowIndex(index: number) {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// Get tag type based on value
function getTagType(value: unknown, column: TableColumn): 'success' | 'warning' | 'danger' | 'info' | '' {
  if (column.tagTypeMap && value != null) {
    return column.tagTypeMap[String(value)] || ''
  }
  return ''
}

// Handle search
function handleSearch(value: string) {
  searchKeyword.value = value
  currentPage.value = 1
  emit('search', value)
}

// Clear column filter
function clearColumnFilter(prop: string) {
  columnFilters[prop] = ''
}

// Apply column filter
function applyColumnFilter() {
  currentPage.value = 1
}

// Handle sort change
function handleSortChange({ prop, order }: { prop: string; order: 'ascending' | 'descending' | null }) {
  sortProp.value = prop
  sortOrder.value = order
  emit('sort-change', { prop, order })
}

// Handle current row change
function handleCurrentChange(row: Record<string, unknown> | null) {
  emit('current-change', row)
}

// Handle selection change
function handleSelectionChange(selection: Record<string, unknown>[]) {
  emit('selection-change', selection)
}

// Handle row click
function handleRowClick(row: Record<string, unknown>, column: unknown, event: Event) {
  emit('row-click', row, column, event)
}

// Handle page change
function handlePageChange(page: number) {
  currentPage.value = page
  emit('page-change', page)
}

// Handle page size change
function handleSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  emit('size-change', size)
}

// Handle operation buttons
function handleView(row: Record<string, unknown>, index: number) {
  emit('view', row, index)
}

function handleEdit(row: Record<string, unknown>, index: number) {
  emit('edit', row, index)
}

function handleDelete(row: Record<string, unknown>, index: number) {
  emit('delete', row, index)
}

// Handle link click
function handleLinkClick(row: Record<string, unknown>, column: TableColumn) {
  emit('link-click', row, column)
}

// Handle export
function handleExport() {
  emit('export', sortedData.value)
}

// Handle refresh
function handleRefresh() {
  emit('refresh')
}

// Reset pagination when data changes
watch(
  () => props.data,
  () => {
    if (!props.serverSide) {
      currentPage.value = 1
    }
  }
)

// Expose methods
defineExpose({
  tableRef,
  currentPage,
  pageSize,
  searchKeyword,
  columnFilters,
  visibleColumns,
  resetPage: () => {
    currentPage.value = 1
  },
  clearSearch: () => {
    searchKeyword.value = ''
  },
  clearFilters: () => {
    Object.keys(columnFilters).forEach(key => {
      columnFilters[key] = ''
    })
  },
  toggleAllSelection: () => {
    tableRef.value?.toggleAllSelection()
  },
  clearSelection: () => {
    tableRef.value?.clearSelection()
  },
})
</script>

<style scoped>
.data-table-container {
  width: 100%;
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e2e8f0;
  gap: 16px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.column-toggle-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.table-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  padding: 12px 16px;
  background: #f7fafc;
  border-bottom: 1px solid #e2e8f0;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.summary-label {
  color: #718096;
  font-size: 13px;
}

.summary-value {
  color: #1a202c;
  font-weight: 600;
  font-size: 14px;
}

.column-header-filter {
  display: flex;
  align-items: center;
  gap: 4px;
}

.filter-icon {
  cursor: pointer;
  color: #a0aec0;
  transition: color 0.2s;
}

.filter-icon:hover,
.filter-icon.active {
  color: #409eff;
}

.filter-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.filter-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px;
  border-top: 1px solid #e2e8f0;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background-color: #f7fafc;
  color: #4a5568;
  font-weight: 600;
}

:deep(.el-table td) {
  color: #2d3748;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background-color: #f7fafc;
}

:deep(.el-table__empty-text) {
  color: #a0aec0;
}

:deep(.el-pagination) {
  --el-pagination-button-bg-color: #ffffff;
  --el-pagination-hover-color: #409eff;
}

/* Loading overlay */
:deep(.el-loading-mask) {
  background-color: rgba(255, 255, 255, 0.8);
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .table-toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-left,
  .toolbar-right {
    justify-content: center;
  }

  .pagination-container {
    justify-content: center;
    flex-wrap: wrap;
    gap: 8px;
  }

  :deep(.el-pagination) {
    --el-pagination-button-font-size: 12px;
  }
}
</style>
