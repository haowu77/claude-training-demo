<template>
  <div class="store-selector">
    <el-select
      v-model="selectedValue"
      :multiple="multiple"
      :placeholder="placeholder"
      :disabled="disabled"
      filterable
      clearable
      :collapse-tags="multiple"
      :collapse-tags-tooltip="multiple"
      :max-collapse-tags="maxTagCount"
      class="store-selector__select"
      @change="handleChange"
    >
      <!-- 全选选项 (仅多选模式) -->
      <template v-if="multiple">
        <el-option
          value="__select_all__"
          :label="isAllSelected ? '取消全选' : '全选'"
          class="store-selector__select-all"
        >
          <div class="store-selector__select-all-content">
            <el-checkbox
              :model-value="isAllSelected"
              :indeterminate="isIndeterminate"
              @click.stop
              @change="handleSelectAll"
            />
            <span>{{ isAllSelected ? '取消全选' : '全选' }}</span>
          </div>
        </el-option>
        <el-divider style="margin: 4px 0" />
      </template>

      <!-- 按区域分组显示 -->
      <template v-if="groupByRegion">
        <el-option-group
          v-for="group in groupedStores"
          :key="group.region"
          :label="group.region"
        >
          <template #default>
            <!-- 组级全选 (仅多选模式) -->
            <div v-if="multiple" class="store-selector__group-header" @click.stop>
              <el-checkbox
                :model-value="isGroupAllSelected(group.region)"
                :indeterminate="isGroupIndeterminate(group.region)"
                size="small"
                @change="(checked: boolean) => handleGroupSelectAll(group.region, checked)"
              >
                <span class="store-selector__group-label">{{ group.region }} ({{ group.stores.length }}家)</span>
              </el-checkbox>
            </div>
            <el-option
              v-for="store in group.stores"
              :key="store.id"
              :label="store.name"
              :value="store.id"
            >
              <div class="store-selector__option">
                <span class="store-selector__option-name">{{ store.name }}</span>
                <span class="store-selector__option-code">{{ store.code }}</span>
              </div>
            </el-option>
          </template>
        </el-option-group>
      </template>

      <!-- 平铺列表 (不分组) -->
      <template v-else>
        <el-option
          v-for="store in filteredStores"
          :key="store.id"
          :label="store.name"
          :value="store.id"
        >
          <div class="store-selector__option">
            <span class="store-selector__option-name">{{ store.name }}</span>
            <span class="store-selector__option-code">{{ store.code }}</span>
            <span v-if="store.region" class="store-selector__option-region">{{ store.region }}</span>
          </div>
        </el-option>
      </template>
    </el-select>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import type { StoreInfo, StoreSelectorValue } from '@/types/filter'

// 分组数据结构
interface StoreGroup {
  region: string
  stores: StoreInfo[]
}

// Props 定义
interface Props {
  modelValue: StoreSelectorValue
  /** 外部传入的门店数据，如果不传则使用内部模拟数据 */
  storeData?: StoreInfo[]
  multiple?: boolean
  placeholder?: string
  disabled?: boolean
  maxTagCount?: number
  /** 是否按区域分组 */
  groupByRegion?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  storeData: undefined,
  multiple: false,
  placeholder: '请选择门店',
  disabled: false,
  maxTagCount: 3,
  groupByRegion: true
})

// Emits 定义
const emit = defineEmits<{
  'update:modelValue': [value: StoreSelectorValue]
}>()

// 门店数据 (实际项目中应从API获取)
const stores = ref<StoreInfo[]>([])
const loading = ref(false)

// 内部选中值
const selectedValue = ref<StoreSelectorValue>(props.modelValue)

// 搜索关键词
const searchKeyword = ref('')

// 过滤后的门店列表
const filteredStores = computed(() => {
  if (!searchKeyword.value) {
    return stores.value
  }
  const keyword = searchKeyword.value.toLowerCase()
  return stores.value.filter(
    store =>
      store.name.toLowerCase().includes(keyword) ||
      store.code.toLowerCase().includes(keyword)
  )
})

// 按区域分组的门店列表
const groupedStores = computed<StoreGroup[]>(() => {
  const groups: Record<string, StoreInfo[]> = {}

  // 按区域分组
  stores.value.forEach(store => {
    const region = store.region || '其他'
    if (!groups[region]) {
      groups[region] = []
    }
    groups[region].push(store)
  })

  // 转换为数组
  return Object.entries(groups).map(([region, storeList]) => ({
    region,
    stores: storeList
  }))
})

// 判断某个区域是否全部选中
const isGroupAllSelected = (region: string): boolean => {
  if (!props.multiple || !Array.isArray(selectedValue.value)) {
    return false
  }
  const group = groupedStores.value.find(g => g.region === region)
  if (!group || group.stores.length === 0) return false
  return group.stores.every(store => selectedValue.value.includes(store.id))
}

// 判断某个区域是否部分选中
const isGroupIndeterminate = (region: string): boolean => {
  if (!props.multiple || !Array.isArray(selectedValue.value)) {
    return false
  }
  const group = groupedStores.value.find(g => g.region === region)
  if (!group || group.stores.length === 0) return false
  const selectedCount = group.stores.filter(store => selectedValue.value.includes(store.id)).length
  return selectedCount > 0 && selectedCount < group.stores.length
}

// 处理区域级别的全选/取消全选
const handleGroupSelectAll = (region: string, checked: boolean) => {
  if (!props.multiple || !Array.isArray(selectedValue.value)) return

  const group = groupedStores.value.find(g => g.region === region)
  if (!group) return

  const groupIds = group.stores.map(store => store.id)
  let newValue = [...selectedValue.value].filter(v => v !== '__select_all__')

  if (checked) {
    // 添加该区域所有门店
    groupIds.forEach(id => {
      if (!newValue.includes(id)) {
        newValue.push(id)
      }
    })
  } else {
    // 移除该区域所有门店
    newValue = newValue.filter(id => !groupIds.includes(id))
  }

  selectedValue.value = newValue
  emit('update:modelValue', newValue)
}

// 是否全选
const isAllSelected = computed(() => {
  if (!props.multiple || !Array.isArray(selectedValue.value)) {
    return false
  }
  return selectedValue.value.length === stores.value.length && stores.value.length > 0
})

// 是否部分选中
const isIndeterminate = computed(() => {
  if (!props.multiple || !Array.isArray(selectedValue.value)) {
    return false
  }
  const len = selectedValue.value.length
  return len > 0 && len < stores.value.length
})

// 处理选择变化
const handleChange = (value: StoreSelectorValue) => {
  // 过滤掉全选标记
  if (props.multiple && Array.isArray(value)) {
    const filteredValue = value.filter(v => v !== '__select_all__')
    selectedValue.value = filteredValue
    emit('update:modelValue', filteredValue)
  } else {
    emit('update:modelValue', value)
  }
}

// 处理全选/取消全选
const handleSelectAll = (checked: boolean) => {
  if (!props.multiple) return

  if (checked) {
    const allIds = stores.value.map(store => store.id)
    selectedValue.value = allIds
    emit('update:modelValue', allIds)
  } else {
    selectedValue.value = []
    emit('update:modelValue', [])
  }
}

// 默认的模拟门店数据
const defaultStores: StoreInfo[] = [
  { id: '1', name: '北京朝阳店', code: 'BJ001', region: '北京', status: 'active' },
  { id: '2', name: '北京海淀店', code: 'BJ002', region: '北京', status: 'active' },
  { id: '3', name: '上海浦东店', code: 'SH001', region: '上海', status: 'active' },
  { id: '4', name: '上海静安店', code: 'SH002', region: '上海', status: 'active' },
  { id: '5', name: '广州天河店', code: 'GZ001', region: '广州', status: 'active' },
  { id: '6', name: '广州越秀店', code: 'GZ002', region: '广州', status: 'inactive' },
  { id: '7', name: '深圳南山店', code: 'SZ001', region: '深圳', status: 'active' },
  { id: '8', name: '深圳福田店', code: 'SZ002', region: '深圳', status: 'active' },
  { id: '9', name: '杭州西湖店', code: 'HZ001', region: '杭州', status: 'active' },
  { id: '10', name: '杭州滨江店', code: 'HZ002', region: '杭州', status: 'active' }
]

// 加载门店数据
const loadStores = async () => {
  // 如果外部传入了门店数据，优先使用
  if (props.storeData && props.storeData.length > 0) {
    stores.value = props.storeData
    return
  }

  loading.value = true
  try {
    // 使用默认的模拟数据
    stores.value = defaultStores
  } catch (error) {
    console.error('Failed to load stores:', error)
  } finally {
    loading.value = false
  }
}

// 监听外部值变化
watch(
  () => props.modelValue,
  newValue => {
    selectedValue.value = newValue
  }
)

// 监听外部门店数据变化
watch(
  () => props.storeData,
  (newData) => {
    if (newData && newData.length > 0) {
      stores.value = newData
    }
  },
  { immediate: true }
)

// 组件挂载时加载数据
onMounted(() => {
  loadStores()
})

// 暴露方法供父组件调用
defineExpose({
  refresh: loadStores
})
</script>

<style scoped>
.store-selector {
  width: 100%;
}

.store-selector__select {
  width: 100%;
}

.store-selector__select-all {
  font-weight: 500;
}

.store-selector__select-all-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.store-selector__option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.store-selector__option-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.store-selector__option-code {
  flex-shrink: 0;
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

.store-selector__option-region {
  flex-shrink: 0;
  margin-left: 8px;
  padding: 2px 6px;
  font-size: 11px;
  color: #909399;
  background-color: #f4f4f5;
  border-radius: 2px;
}

.store-selector__group-header {
  padding: 4px 16px;
  background-color: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

.store-selector__group-label {
  font-size: 13px;
  color: #606266;
}
</style>
