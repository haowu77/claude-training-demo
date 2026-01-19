<template>
  <div class="dashboard-list">
    <el-menu
      :default-active="activeId"
      background-color="#1e1e2d"
      text-color="#a0aec0"
      active-text-color="#409EFF"
    >
      <el-menu-item
        v-for="item in dashboards"
        :key="item.id"
        :index="String(item.id)"
        @click="handleSelect(item)"
      >
        <el-icon><DataBoard /></el-icon>
        <span class="menu-title">{{ item.name }}</span>
      </el-menu-item>
    </el-menu>

    <div class="add-dashboard">
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新建看板
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { DataBoard, Plus } from '@element-plus/icons-vue'
import type { Dashboard } from '@/types'

interface Props {
  dashboards: Dashboard[]
  currentId?: number
}

const props = withDefaults(defineProps<Props>(), {
  dashboards: () => [],
  currentId: undefined,
})

const emit = defineEmits<{
  select: [dashboard: Dashboard]
  add: []
}>()

const activeId = computed(() => props.currentId ? String(props.currentId) : '')

function handleSelect(dashboard: Dashboard) {
  emit('select', dashboard)
}

function handleAdd() {
  emit('add')
}
</script>

<style scoped>
.dashboard-list {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.dashboard-list :deep(.el-menu) {
  border-right: none;
  flex: 1;
}

.dashboard-list :deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
  font-size: 13px;
}

.dashboard-list :deep(.el-menu-item:hover) {
  background-color: #2d2d3d !important;
}

.dashboard-list :deep(.el-menu-item.is-active) {
  background-color: #2d2d3d !important;
}

.menu-title {
  margin-left: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.add-dashboard {
  padding: 16px;
  border-top: 1px solid #2d2d3d;
}

.add-dashboard .el-button {
  width: 100%;
}
</style>
