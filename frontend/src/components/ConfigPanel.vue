<template>
  <div class="config-panel">
    <el-collapse v-model="activeNames">
      <!-- Widget Type Selection -->
      <el-collapse-item title="添加组件" name="widgets">
        <div class="widget-grid">
          <div
            v-for="widget in widgetTypes"
            :key="widget.type"
            class="widget-item"
            @click="handleAddWidget(widget.type)"
          >
            <el-icon :size="24">
              <component :is="widget.icon" />
            </el-icon>
            <span>{{ widget.label }}</span>
          </div>
        </div>
      </el-collapse-item>

      <!-- Data Source -->
      <el-collapse-item title="数据源" name="datasource">
        <el-form label-position="top" size="small">
          <el-form-item label="选择门店">
            <el-select
              v-model="selectedStore"
              placeholder="请选择门店"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="store in stores"
                :key="store.id"
                :label="store.name"
                :value="store.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="商品品类">
            <el-tree-select
              v-model="selectedCategory"
              :data="categories"
              :props="{ label: 'name', value: 'id', children: 'children' }"
              placeholder="请选择品类"
              clearable
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 100%"
            />
          </el-form-item>
        </el-form>
      </el-collapse-item>

      <!-- Widget Properties -->
      <el-collapse-item title="组件属性" name="properties" v-if="selectedWidget">
        <el-form label-position="top" size="small">
          <el-form-item label="标题">
            <el-input v-model="widgetTitle" placeholder="请输入标题" />
          </el-form-item>
          <el-form-item label="宽度">
            <el-slider v-model="widgetWidth" :min="2" :max="12" :step="1" />
          </el-form-item>
          <el-form-item label="高度">
            <el-slider v-model="widgetHeight" :min="2" :max="8" :step="1" />
          </el-form-item>
          <el-form-item>
            <el-button type="danger" @click="handleDeleteWidget">
              删除组件
            </el-button>
          </el-form-item>
        </el-form>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import {
  DataLine,
  Histogram,
  PieChart,
  DataBoard,
  Odometer,
  Grid,
} from '@element-plus/icons-vue'
import type { Store, Category, Widget, WidgetType } from '@/types'

interface Props {
  stores: Store[]
  categories: Category[]
  selectedWidget?: Widget | null
}

const props = withDefaults(defineProps<Props>(), {
  stores: () => [],
  categories: () => [],
  selectedWidget: null,
})

const emit = defineEmits<{
  addWidget: [type: WidgetType]
  updateWidget: [updates: Partial<Widget>]
  deleteWidget: []
  filterChange: [filters: { storeId?: number; categoryId?: number; dateRange?: [string, string] }]
}>()

const activeNames = ref(['widgets', 'datasource'])

// Widget types configuration
const widgetTypes = [
  { type: 'line' as WidgetType, label: '折线图', icon: DataLine },
  { type: 'bar' as WidgetType, label: '柱状图', icon: Histogram },
  { type: 'pie' as WidgetType, label: '饼图', icon: PieChart },
  { type: 'card' as WidgetType, label: '指标卡', icon: DataBoard },
  { type: 'gauge' as WidgetType, label: '仪表盘', icon: Odometer },
  { type: 'table' as WidgetType, label: '表格', icon: Grid },
]

// Filter values
const selectedStore = ref<number | undefined>()
const selectedCategory = ref<number | undefined>()
const dateRange = ref<[string, string] | undefined>()

// Widget properties
const widgetTitle = ref('')
const widgetWidth = ref(6)
const widgetHeight = ref(4)

// Watch for selected widget changes
watch(
  () => props.selectedWidget,
  (widget) => {
    if (widget) {
      widgetTitle.value = widget.title
      widgetWidth.value = widget.width
      widgetHeight.value = widget.height
    }
  },
  { immediate: true }
)

// Watch for property changes
watch([widgetTitle, widgetWidth, widgetHeight], () => {
  if (props.selectedWidget) {
    emit('updateWidget', {
      title: widgetTitle.value,
      width: widgetWidth.value,
      height: widgetHeight.value,
    })
  }
})

// Watch for filter changes
watch([selectedStore, selectedCategory, dateRange], () => {
  emit('filterChange', {
    storeId: selectedStore.value,
    categoryId: selectedCategory.value,
    dateRange: dateRange.value,
  })
})

function handleAddWidget(type: WidgetType) {
  emit('addWidget', type)
}

function handleDeleteWidget() {
  emit('deleteWidget')
}
</script>

<style scoped>
.config-panel {
  height: 100%;
}

.config-panel :deep(.el-collapse) {
  border: none;
}

.config-panel :deep(.el-collapse-item__header) {
  font-weight: 600;
  color: #2d3748;
  background-color: transparent;
}

.config-panel :deep(.el-collapse-item__content) {
  padding-bottom: 16px;
}

.widget-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.widget-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 8px;
  background-color: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.widget-item:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.widget-item span {
  margin-top: 8px;
  font-size: 12px;
  color: #4a5568;
}

.widget-item .el-icon {
  color: #409EFF;
}
</style>
