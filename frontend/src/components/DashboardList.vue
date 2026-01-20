<template>
  <div class="dashboard-list">
    <!-- Header with search and actions -->
    <div class="list-header">
      <el-input
        v-model="searchQuery"
        placeholder="搜索看板..."
        :prefix-icon="Search"
        size="small"
        clearable
        class="search-input"
      />
      <el-dropdown trigger="click" @command="handleHeaderCommand">
        <el-button :icon="More" size="small" text />
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="newDashboard">
              <el-icon><Plus /></el-icon>新建看板
            </el-dropdown-item>
            <el-dropdown-item command="newGroup">
              <el-icon><FolderAdd /></el-icon>新建分组
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <!-- Dashboard groups and items -->
    <div class="list-content">
      <!-- Grouped dashboards -->
      <div
        v-for="group in filteredGroups"
        :key="group.id"
        class="dashboard-group"
      >
        <div
          class="group-header"
          @click="toggleGroup(group.id)"
          @contextmenu.prevent="showGroupMenu($event, group)"
        >
          <el-icon class="expand-icon" :class="{ expanded: expandedGroups.has(group.id) }">
            <ArrowRight />
          </el-icon>
          <el-icon class="folder-icon"><Folder /></el-icon>
          <span class="group-name">{{ group.name }}</span>
          <span class="group-count">{{ group.dashboards.length }}</span>
        </div>

        <div v-show="expandedGroups.has(group.id)" class="group-items">
          <div
            v-for="dashboard in group.dashboards"
            :key="dashboard.id"
            class="dashboard-item"
            :class="{ active: dashboard.id === currentId }"
            @click="handleSelect(dashboard)"
            @contextmenu.prevent="showDashboardMenu($event, dashboard, group.id)"
          >
            <el-icon><DataBoard /></el-icon>
            <span class="dashboard-name">{{ dashboard.name }}</span>
          </div>
        </div>
      </div>

      <!-- Ungrouped dashboards -->
      <div v-if="filteredUngrouped.length > 0" class="ungrouped-section">
        <div class="section-divider" v-if="filteredGroups.length > 0">
          <span>未分组</span>
        </div>
        <div
          v-for="dashboard in filteredUngrouped"
          :key="dashboard.id"
          class="dashboard-item"
          :class="{ active: dashboard.id === currentId }"
          @click="handleSelect(dashboard)"
          @contextmenu.prevent="showDashboardMenu($event, dashboard, null)"
        >
          <el-icon><DataBoard /></el-icon>
          <span class="dashboard-name">{{ dashboard.name }}</span>
        </div>
      </div>

      <!-- Empty state -->
      <div v-if="filteredGroups.length === 0 && filteredUngrouped.length === 0" class="empty-state">
        <el-icon :size="48"><DataBoard /></el-icon>
        <p v-if="searchQuery">未找到匹配的看板</p>
        <p v-else>暂无看板</p>
        <el-button type="primary" size="small" @click="showNewDashboardDialog">
          创建第一个看板
        </el-button>
      </div>
    </div>

    <!-- Add dashboard button -->
    <div class="add-dashboard">
      <el-button type="primary" :icon="Plus" @click="showNewDashboardDialog">
        新建看板
      </el-button>
    </div>

    <!-- Context menu for dashboard -->
    <div
      v-show="contextMenu.visible"
      class="context-menu"
      :style="{ left: contextMenu.x + 'px', top: contextMenu.y + 'px' }"
    >
      <div class="menu-item" @click="handleRename">
        <el-icon><Edit /></el-icon>
        <span>重命名</span>
      </div>
      <div class="menu-item" @click="handleMoveToGroup">
        <el-icon><FolderOpened /></el-icon>
        <span>移动到分组</span>
      </div>
      <div class="menu-item" @click="handleDuplicate">
        <el-icon><CopyDocument /></el-icon>
        <span>复制</span>
      </div>
      <div class="menu-divider"></div>
      <div class="menu-item danger" @click="handleDelete">
        <el-icon><Delete /></el-icon>
        <span>删除</span>
      </div>
    </div>

    <!-- Context menu for group -->
    <div
      v-show="groupContextMenu.visible"
      class="context-menu"
      :style="{ left: groupContextMenu.x + 'px', top: groupContextMenu.y + 'px' }"
    >
      <div class="menu-item" @click="handleRenameGroup">
        <el-icon><Edit /></el-icon>
        <span>重命名分组</span>
      </div>
      <div class="menu-divider"></div>
      <div class="menu-item danger" @click="handleDeleteGroup">
        <el-icon><Delete /></el-icon>
        <span>删除分组</span>
      </div>
    </div>

    <!-- New dashboard dialog -->
    <el-dialog
      v-model="newDashboardDialogVisible"
      title="新建看板"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="newDashboardForm" label-width="80px">
        <el-form-item label="看板名称" required>
          <el-input
            v-model="newDashboardForm.name"
            placeholder="请输入看板名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="newDashboardForm.description"
            type="textarea"
            placeholder="可选：添加看板描述"
            :rows="3"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="所属分组">
          <el-select
            v-model="newDashboardForm.groupId"
            placeholder="选择分组（可选）"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="group in groups"
              :key="group.id"
              :label="group.name"
              :value="group.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newDashboardDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmNewDashboard" :disabled="!newDashboardForm.name.trim()">
          创建
        </el-button>
      </template>
    </el-dialog>

    <!-- New group dialog -->
    <el-dialog
      v-model="newGroupDialogVisible"
      title="新建分组"
      width="350px"
      :close-on-click-modal="false"
    >
      <el-form :model="newGroupForm" label-width="80px">
        <el-form-item label="分组名称" required>
          <el-input
            v-model="newGroupForm.name"
            placeholder="请输入分组名称"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newGroupDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmNewGroup" :disabled="!newGroupForm.name.trim()">
          创建
        </el-button>
      </template>
    </el-dialog>

    <!-- Rename dialog -->
    <el-dialog
      v-model="renameDialogVisible"
      :title="renameTarget.type === 'dashboard' ? '重命名看板' : '重命名分组'"
      width="350px"
      :close-on-click-modal="false"
    >
      <el-input
        v-model="renameTarget.name"
        placeholder="请输入新名称"
        maxlength="50"
        show-word-limit
      />
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRename" :disabled="!renameTarget.name.trim()">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- Move to group dialog -->
    <el-dialog
      v-model="moveToGroupDialogVisible"
      title="移动到分组"
      width="350px"
      :close-on-click-modal="false"
    >
      <el-select
        v-model="moveTargetGroupId"
        placeholder="选择目标分组"
        style="width: 100%"
        clearable
      >
        <el-option label="不分组" :value="null" />
        <el-option
          v-for="group in groups"
          :key="group.id"
          :label="group.name"
          :value="group.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="moveToGroupDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmMoveToGroup">
          移动
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import {
  DataBoard,
  Plus,
  Search,
  More,
  Folder,
  FolderAdd,
  FolderOpened,
  ArrowRight,
  Edit,
  Delete,
  CopyDocument
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Dashboard } from '@/types'
import type { DashboardGroup } from '@/stores/dashboard'

interface Props {
  dashboards: Dashboard[]
  groups: DashboardGroup[]
  currentId?: number
}

const props = withDefaults(defineProps<Props>(), {
  dashboards: () => [],
  groups: () => [],
  currentId: undefined,
})

const emit = defineEmits<{
  select: [dashboard: Dashboard]
  create: [name: string, description: string, groupId: number | null]
  update: [id: number, name: string]
  delete: [id: number]
  duplicate: [dashboard: Dashboard]
  createGroup: [name: string]
  updateGroup: [id: number, name: string]
  deleteGroup: [id: number]
  moveToGroup: [dashboardId: number, groupId: number | null]
}>()

// Search and filter
const searchQuery = ref('')

// Expanded groups state
const expandedGroups = ref<Set<number>>(new Set())

// Context menus
const contextMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  dashboard: null as Dashboard | null,
  currentGroupId: null as number | null
})

const groupContextMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  group: null as DashboardGroup | null
})

// Dialogs
const newDashboardDialogVisible = ref(false)
const newGroupDialogVisible = ref(false)
const renameDialogVisible = ref(false)
const moveToGroupDialogVisible = ref(false)

// Form data
const newDashboardForm = reactive({
  name: '',
  description: '',
  groupId: null as number | null
})

const newGroupForm = reactive({
  name: ''
})

const renameTarget = reactive({
  type: 'dashboard' as 'dashboard' | 'group',
  id: 0,
  name: ''
})

const moveTargetGroupId = ref<number | null>(null)

// Computed: filtered groups
const filteredGroups = computed(() => {
  if (!searchQuery.value) return props.groups

  const query = searchQuery.value.toLowerCase()
  return props.groups
    .map(group => ({
      ...group,
      dashboards: group.dashboards.filter(d =>
        d.name.toLowerCase().includes(query)
      )
    }))
    .filter(group => group.dashboards.length > 0)
})

// Computed: filtered ungrouped dashboards
const filteredUngrouped = computed(() => {
  // Get all dashboard IDs that are in groups
  const groupedIds = new Set(
    props.groups.flatMap(g => g.dashboards.map(d => d.id))
  )

  // Filter ungrouped dashboards
  let ungrouped = props.dashboards.filter(d => !groupedIds.has(d.id))

  // Apply search filter
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    ungrouped = ungrouped.filter(d => d.name.toLowerCase().includes(query))
  }

  return ungrouped
})

// Toggle group expansion
function toggleGroup(groupId: number) {
  if (expandedGroups.value.has(groupId)) {
    expandedGroups.value.delete(groupId)
  } else {
    expandedGroups.value.add(groupId)
  }
}

// Expand all groups on mount
onMounted(() => {
  props.groups.forEach(g => expandedGroups.value.add(g.id))

  // Close context menus on click outside
  document.addEventListener('click', closeAllMenus)
})

onUnmounted(() => {
  document.removeEventListener('click', closeAllMenus)
})

function closeAllMenus() {
  contextMenu.visible = false
  groupContextMenu.visible = false
}

// Select dashboard
function handleSelect(dashboard: Dashboard) {
  emit('select', dashboard)
}

// Header dropdown commands
function handleHeaderCommand(command: string) {
  if (command === 'newDashboard') {
    showNewDashboardDialog()
  } else if (command === 'newGroup') {
    showNewGroupDialog()
  }
}

// Show context menu for dashboard
function showDashboardMenu(event: MouseEvent, dashboard: Dashboard, groupId: number | null) {
  event.stopPropagation()
  contextMenu.visible = true
  contextMenu.x = event.clientX
  contextMenu.y = event.clientY
  contextMenu.dashboard = dashboard
  contextMenu.currentGroupId = groupId
  groupContextMenu.visible = false
}

// Show context menu for group
function showGroupMenu(event: MouseEvent, group: DashboardGroup) {
  event.stopPropagation()
  groupContextMenu.visible = true
  groupContextMenu.x = event.clientX
  groupContextMenu.y = event.clientY
  groupContextMenu.group = group
  contextMenu.visible = false
}

// Dashboard actions
function handleRename() {
  if (!contextMenu.dashboard) return
  renameTarget.type = 'dashboard'
  renameTarget.id = contextMenu.dashboard.id
  renameTarget.name = contextMenu.dashboard.name
  renameDialogVisible.value = true
  contextMenu.visible = false
}

function handleMoveToGroup() {
  if (!contextMenu.dashboard) return
  moveTargetGroupId.value = contextMenu.currentGroupId
  moveToGroupDialogVisible.value = true
  contextMenu.visible = false
}

function handleDuplicate() {
  if (!contextMenu.dashboard) return
  emit('duplicate', contextMenu.dashboard)
  contextMenu.visible = false
}

function handleDelete() {
  if (!contextMenu.dashboard) return
  const dashboard = contextMenu.dashboard
  contextMenu.visible = false

  ElMessageBox.confirm(
    `确定要删除看板 "${dashboard.name}" 吗？此操作不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    emit('delete', dashboard.id)
    ElMessage.success('看板已删除')
  }).catch(() => {})
}

// Group actions
function handleRenameGroup() {
  if (!groupContextMenu.group) return
  renameTarget.type = 'group'
  renameTarget.id = groupContextMenu.group.id
  renameTarget.name = groupContextMenu.group.name
  renameDialogVisible.value = true
  groupContextMenu.visible = false
}

function handleDeleteGroup() {
  if (!groupContextMenu.group) return
  const group = groupContextMenu.group
  groupContextMenu.visible = false

  ElMessageBox.confirm(
    `确定要删除分组 "${group.name}" 吗？分组内的看板将移至未分组。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    emit('deleteGroup', group.id)
    ElMessage.success('分组已删除')
  }).catch(() => {})
}

// Dialog actions
function showNewDashboardDialog() {
  newDashboardForm.name = ''
  newDashboardForm.description = ''
  newDashboardForm.groupId = null
  newDashboardDialogVisible.value = true
}

function showNewGroupDialog() {
  newGroupForm.name = ''
  newGroupDialogVisible.value = true
}

function confirmNewDashboard() {
  if (!newDashboardForm.name.trim()) return
  emit('create', newDashboardForm.name.trim(), newDashboardForm.description.trim(), newDashboardForm.groupId)
  newDashboardDialogVisible.value = false
  ElMessage.success('看板创建成功')
}

function confirmNewGroup() {
  if (!newGroupForm.name.trim()) return
  emit('createGroup', newGroupForm.name.trim())
  newGroupDialogVisible.value = false
  ElMessage.success('分组创建成功')
}

function confirmRename() {
  if (!renameTarget.name.trim()) return
  if (renameTarget.type === 'dashboard') {
    emit('update', renameTarget.id, renameTarget.name.trim())
  } else {
    emit('updateGroup', renameTarget.id, renameTarget.name.trim())
  }
  renameDialogVisible.value = false
  ElMessage.success('重命名成功')
}

function confirmMoveToGroup() {
  if (!contextMenu.dashboard) return
  emit('moveToGroup', contextMenu.dashboard.id, moveTargetGroupId.value)
  moveToGroupDialogVisible.value = false
  ElMessage.success('移动成功')
}
</script>

<style scoped>
.dashboard-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: #1e1e2d;
}

/* Header */
.list-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border-bottom: 1px solid #2d2d3d;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  background-color: #2d2d3d;
  border-color: transparent;
}

.search-input :deep(.el-input__inner) {
  color: #a0aec0;
}

/* Content */
.list-content {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

/* Group */
.dashboard-group {
  margin-bottom: 4px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  cursor: pointer;
  color: #a0aec0;
  transition: background-color 0.2s;
}

.group-header:hover {
  background-color: #2d2d3d;
}

.expand-icon {
  font-size: 12px;
  transition: transform 0.2s;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

.folder-icon {
  font-size: 16px;
  color: #f6ad55;
}

.group-name {
  flex: 1;
  font-size: 13px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.group-count {
  font-size: 11px;
  color: #718096;
  background-color: #2d2d3d;
  padding: 2px 6px;
  border-radius: 10px;
}

.group-items {
  padding-left: 16px;
}

/* Dashboard item */
.dashboard-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  color: #a0aec0;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
}

.dashboard-item:hover {
  background-color: #2d2d3d;
}

.dashboard-item.active {
  background-color: #2d2d3d;
  color: #409EFF;
}

.dashboard-item .el-icon {
  font-size: 16px;
}

.dashboard-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Section divider */
.section-divider {
  display: flex;
  align-items: center;
  padding: 12px 16px 8px;
  color: #718096;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.section-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background-color: #2d2d3d;
  margin-left: 8px;
}

/* Empty state */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #718096;
}

.empty-state .el-icon {
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  margin-bottom: 16px;
  font-size: 14px;
}

/* Add dashboard button */
.add-dashboard {
  padding: 12px;
  border-top: 1px solid #2d2d3d;
}

.add-dashboard .el-button {
  width: 100%;
}

/* Context menu */
.context-menu {
  position: fixed;
  z-index: 3000;
  min-width: 140px;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 4px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  font-size: 13px;
  color: #2d3748;
  cursor: pointer;
  transition: background-color 0.15s;
}

.menu-item:hover {
  background-color: #f7fafc;
}

.menu-item.danger {
  color: #e53e3e;
}

.menu-item.danger:hover {
  background-color: #fff5f5;
}

.menu-divider {
  height: 1px;
  background-color: #e2e8f0;
  margin: 4px 0;
}

/* Scrollbar */
.list-content::-webkit-scrollbar {
  width: 6px;
}

.list-content::-webkit-scrollbar-track {
  background: transparent;
}

.list-content::-webkit-scrollbar-thumb {
  background-color: #4a5568;
  border-radius: 3px;
}

.list-content::-webkit-scrollbar-thumb:hover {
  background-color: #718096;
}
</style>
