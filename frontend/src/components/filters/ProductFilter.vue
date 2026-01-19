<template>
  <div class="product-filter">
    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="product-filter__tabs" @tab-change="handleTabChange">
      <el-tab-pane
        v-for="tab in tabConfigs"
        :key="tab.key"
        :label="tab.label"
        :name="tab.key"
      >
        <template #label>
          <span class="product-filter__tab-label">
            <el-icon v-if="tab.icon" class="product-filter__tab-icon">
              <component :is="tab.icon" />
            </el-icon>
            {{ tab.label }}
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <!-- 筛选内容区域 -->
    <div class="product-filter__content">
      <!-- 按渠道 -->
      <template v-if="activeTab === 'channel'">
        <el-checkbox-group v-model="selectedChannels" class="product-filter__checkbox-group">
          <el-checkbox
            v-for="channel in channels"
            :key="channel.id"
            :label="channel.id"
            :value="channel.id"
          >
            {{ channel.name }}
          </el-checkbox>
        </el-checkbox-group>
      </template>

      <!-- 按品类 -->
      <template v-else-if="activeTab === 'category'">
        <el-tree
          ref="categoryTreeRef"
          :data="categories"
          :props="treeProps"
          show-checkbox
          node-key="id"
          :default-expanded-keys="defaultExpandedKeys"
          :default-checked-keys="selectedCategories"
          class="product-filter__tree"
          @check="handleCategoryCheck"
        />
      </template>

      <!-- 按货架 -->
      <template v-else-if="activeTab === 'shelf'">
        <el-checkbox-group v-model="selectedShelves" class="product-filter__checkbox-group">
          <el-checkbox
            v-for="shelf in shelves"
            :key="shelf.id"
            :label="shelf.id"
            :value="shelf.id"
          >
            {{ shelf.name }}
          </el-checkbox>
        </el-checkbox-group>
      </template>

      <!-- 按温层 -->
      <template v-else-if="activeTab === 'temperature'">
        <el-checkbox-group v-model="selectedTemperatures" class="product-filter__checkbox-group">
          <el-checkbox
            v-for="temp in temperatureLayers"
            :key="temp.id"
            :label="temp.id"
            :value="temp.id"
          >
            <span class="product-filter__temp-item">
              {{ temp.name }}
              <span v-if="temp.minTemp !== undefined && temp.maxTemp !== undefined" class="product-filter__temp-range">
                ({{ temp.minTemp }}~{{ temp.maxTemp }})
              </span>
            </span>
          </el-checkbox>
        </el-checkbox-group>
      </template>

      <!-- 按保质期 -->
      <template v-else-if="activeTab === 'shelfLife'">
        <el-checkbox-group v-model="selectedShelfLifes" class="product-filter__checkbox-group">
          <el-checkbox
            v-for="life in shelfLifeRanges"
            :key="life.id"
            :label="life.id"
            :value="life.id"
          >
            {{ life.name }}
          </el-checkbox>
        </el-checkbox-group>
      </template>
    </div>

    <!-- 已选择统计 -->
    <div class="product-filter__footer">
      <span class="product-filter__selected-count">
        已选择: {{ selectedCount }} 项
      </span>
      <el-button type="primary" link size="small" @click="handleClear">
        清空选择
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import type { ElTree } from 'element-plus'
import type {
  ProductFilterTab,
  ProductFilterTabConfig,
  ProductFilterValue,
  ChannelInfo,
  CategoryInfo,
  ShelfInfo,
  TemperatureLayerInfo,
  ShelfLifeInfo
} from '@/types/filter'

// Props 定义
interface Props {
  modelValue: ProductFilterValue
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: () => ({
    tab: 'channel' as ProductFilterTab,
    channels: [],
    categories: [],
    shelves: [],
    temperatureLayers: [],
    shelfLifeRanges: []
  })
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: ProductFilterValue]
}>()

// Tab 配置
const tabConfigs: ProductFilterTabConfig[] = [
  { key: 'channel', label: '按渠道', icon: 'Shop' },
  { key: 'category', label: '按品类', icon: 'Menu' },
  { key: 'shelf', label: '按货架', icon: 'Grid' },
  { key: 'temperature', label: '按温层', icon: 'Sunrise' },
  { key: 'shelfLife', label: '按保质期', icon: 'Timer' }
]

// 树形配置
const treeProps = {
  children: 'children',
  label: 'name'
}

// 当前激活的Tab
const activeTab = ref<ProductFilterTab>(props.modelValue.tab || 'channel')

// 各维度选中值
const selectedChannels = ref<(string | number)[]>(props.modelValue.channels || [])
const selectedCategories = ref<(string | number)[]>(props.modelValue.categories || [])
const selectedShelves = ref<(string | number)[]>(props.modelValue.shelves || [])
const selectedTemperatures = ref<(string | number)[]>(props.modelValue.temperatureLayers || [])
const selectedShelfLifes = ref<(string | number)[]>(props.modelValue.shelfLifeRanges || [])

// 品类树引用
const categoryTreeRef = ref<InstanceType<typeof ElTree>>()

// 默认展开的节点
const defaultExpandedKeys = ref<(string | number)[]>([])

// 数据源
const channels = ref<ChannelInfo[]>([])
const categories = ref<CategoryInfo[]>([])
const shelves = ref<ShelfInfo[]>([])
const temperatureLayers = ref<TemperatureLayerInfo[]>([])
const shelfLifeRanges = ref<ShelfLifeInfo[]>([])

// 已选择数量
const selectedCount = computed(() => {
  switch (activeTab.value) {
    case 'channel':
      return selectedChannels.value.length
    case 'category':
      return selectedCategories.value.length
    case 'shelf':
      return selectedShelves.value.length
    case 'temperature':
      return selectedTemperatures.value.length
    case 'shelfLife':
      return selectedShelfLifes.value.length
    default:
      return 0
  }
})

// 处理Tab切换
const handleTabChange = (tab: ProductFilterTab) => {
  activeTab.value = tab
  emitValue()
}

// 处理品类树选择
const handleCategoryCheck = () => {
  if (categoryTreeRef.value) {
    selectedCategories.value = categoryTreeRef.value.getCheckedKeys(false) as (string | number)[]
    emitValue()
  }
}

// 清空选择
const handleClear = () => {
  switch (activeTab.value) {
    case 'channel':
      selectedChannels.value = []
      break
    case 'category':
      selectedCategories.value = []
      categoryTreeRef.value?.setCheckedKeys([])
      break
    case 'shelf':
      selectedShelves.value = []
      break
    case 'temperature':
      selectedTemperatures.value = []
      break
    case 'shelfLife':
      selectedShelfLifes.value = []
      break
  }
  emitValue()
}

// 发送更新事件
const emitValue = () => {
  const value: ProductFilterValue = {
    tab: activeTab.value,
    channels: selectedChannels.value,
    categories: selectedCategories.value,
    shelves: selectedShelves.value,
    temperatureLayers: selectedTemperatures.value,
    shelfLifeRanges: selectedShelfLifes.value
  }
  emit('update:modelValue', value)
}

// 加载数据
const loadData = async () => {
  // 模拟API数据加载
  // 实际项目中应替换为真实API调用

  // 渠道数据
  channels.value = [
    { id: '1', name: '线上渠道', code: 'online' },
    { id: '2', name: '线下门店', code: 'offline' },
    { id: '3', name: '社区团购', code: 'community' },
    { id: '4', name: '外卖平台', code: 'delivery' }
  ]

  // 品类数据
  categories.value = [
    {
      id: '1',
      name: '生鲜食品',
      code: 'fresh',
      level: 1,
      children: [
        { id: '1-1', name: '蔬菜', code: 'vegetable', level: 2, parentId: '1' },
        { id: '1-2', name: '水果', code: 'fruit', level: 2, parentId: '1' },
        { id: '1-3', name: '肉禽蛋', code: 'meat', level: 2, parentId: '1' },
        { id: '1-4', name: '水产', code: 'seafood', level: 2, parentId: '1' }
      ]
    },
    {
      id: '2',
      name: '乳制品',
      code: 'dairy',
      level: 1,
      children: [
        { id: '2-1', name: '牛奶', code: 'milk', level: 2, parentId: '2' },
        { id: '2-2', name: '酸奶', code: 'yogurt', level: 2, parentId: '2' },
        { id: '2-3', name: '奶酪', code: 'cheese', level: 2, parentId: '2' }
      ]
    },
    {
      id: '3',
      name: '休闲零食',
      code: 'snacks',
      level: 1,
      children: [
        { id: '3-1', name: '饼干', code: 'biscuit', level: 2, parentId: '3' },
        { id: '3-2', name: '糖果', code: 'candy', level: 2, parentId: '3' },
        { id: '3-3', name: '坚果', code: 'nuts', level: 2, parentId: '3' }
      ]
    },
    {
      id: '4',
      name: '饮料',
      code: 'beverage',
      level: 1,
      children: [
        { id: '4-1', name: '碳酸饮料', code: 'soda', level: 2, parentId: '4' },
        { id: '4-2', name: '果汁', code: 'juice', level: 2, parentId: '4' },
        { id: '4-3', name: '茶饮', code: 'tea', level: 2, parentId: '4' }
      ]
    }
  ]
  defaultExpandedKeys.value = ['1', '2']

  // 货架数据
  shelves.value = [
    { id: '1', name: 'A区货架', code: 'A' },
    { id: '2', name: 'B区货架', code: 'B' },
    { id: '3', name: 'C区货架', code: 'C' },
    { id: '4', name: 'D区货架', code: 'D' },
    { id: '5', name: '收银台货架', code: 'cashier' },
    { id: '6', name: '冷藏区货架', code: 'cold' }
  ]

  // 温层数据
  temperatureLayers.value = [
    { id: '1', name: '常温', code: 'normal', minTemp: 15, maxTemp: 25 },
    { id: '2', name: '冷藏', code: 'cold', minTemp: 2, maxTemp: 8 },
    { id: '3', name: '冷冻', code: 'frozen', minTemp: -18, maxTemp: -15 },
    { id: '4', name: '深冷', code: 'deep_frozen', minTemp: -30, maxTemp: -18 }
  ]

  // 保质期数据
  shelfLifeRanges.value = [
    { id: '1', name: '1-3天', minDays: 1, maxDays: 3 },
    { id: '2', name: '4-7天', minDays: 4, maxDays: 7 },
    { id: '3', name: '8-15天', minDays: 8, maxDays: 15 },
    { id: '4', name: '15-30天', minDays: 15, maxDays: 30 },
    { id: '5', name: '1-3个月', minDays: 31, maxDays: 90 },
    { id: '6', name: '3-6个月', minDays: 91, maxDays: 180 },
    { id: '7', name: '6个月以上', minDays: 181, maxDays: 999 }
  ]
}

// 监听各选择值变化
watch(selectedChannels, () => emitValue(), { deep: true })
watch(selectedShelves, () => emitValue(), { deep: true })
watch(selectedTemperatures, () => emitValue(), { deep: true })
watch(selectedShelfLifes, () => emitValue(), { deep: true })

// 监听外部值变化
watch(
  () => props.modelValue,
  newValue => {
    activeTab.value = newValue.tab || 'channel'
    selectedChannels.value = newValue.channels || []
    selectedCategories.value = newValue.categories || []
    selectedShelves.value = newValue.shelves || []
    selectedTemperatures.value = newValue.temperatureLayers || []
    selectedShelfLifes.value = newValue.shelfLifeRanges || []
  },
  { deep: true }
)

// 组件挂载时加载数据
onMounted(() => {
  loadData()
})

// 暴露方法
defineExpose({
  refresh: loadData,
  clear: handleClear
})
</script>

<style scoped>
.product-filter {
  width: 100%;
}

.product-filter__tabs {
  margin-bottom: 16px;
}

.product-filter__tab-label {
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-filter__tab-icon {
  font-size: 16px;
}

.product-filter__content {
  min-height: 200px;
  max-height: 400px;
  overflow-y: auto;
  padding: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.product-filter__checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-filter__tree {
  background: transparent;
}

.product-filter__temp-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.product-filter__temp-range {
  font-size: 12px;
  color: #909399;
}

.product-filter__footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.product-filter__selected-count {
  font-size: 14px;
  color: #606266;
}
</style>
