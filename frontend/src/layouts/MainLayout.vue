<template>
  <div class="main-layout">
    <!-- Left Sidebar - Dashboard List (10%) -->
    <aside class="sidebar-left">
      <div class="sidebar-header">
        <h2>看板列表</h2>
      </div>
      <div class="sidebar-content">
        <slot name="sidebar"></slot>
      </div>
    </aside>

    <!-- Middle Panel - Config (20%) - 仅在有内容时显示 -->
    <aside v-if="$slots.panel" class="panel-middle">
      <div class="panel-header">
        <h2>配置面板</h2>
      </div>
      <div class="panel-content">
        <slot name="panel"></slot>
      </div>
    </aside>

    <!-- Right Main Area - Canvas (70%) -->
    <main class="main-content">
      <div class="content-header">
        <slot name="header"></slot>
      </div>
      <div class="content-body">
        <slot></slot>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
// Layout component - no specific logic needed
</script>

<style scoped>
.main-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* Left Sidebar - 10% */
.sidebar-left {
  width: 10%;
  min-width: 160px;
  max-width: 200px;
  background-color: #1e1e2d;
  color: #fff;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #2d2d3d;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #2d2d3d;
}

.sidebar-header h2 {
  font-size: 14px;
  font-weight: 600;
  margin: 0;
  color: #a0aec0;
}

.sidebar-content {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

/* Middle Panel - 20% */
.panel-middle {
  width: 20%;
  min-width: 280px;
  max-width: 360px;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e2e8f0;
}

.panel-header {
  padding: 16px;
  border-bottom: 1px solid #e2e8f0;
  background-color: #fff;
}

.panel-header h2 {
  font-size: 14px;
  font-weight: 600;
  margin: 0;
  color: #2d3748;
}

.panel-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

/* Main Content Area - 70% */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f0f2f5;
  overflow: hidden;
}

.content-header {
  padding: 16px 24px;
  background-color: #fff;
  border-bottom: 1px solid #e2e8f0;
}

.content-body {
  flex: 1;
  overflow: auto;
  padding: 24px;
}

/* Custom scrollbar */
.sidebar-content::-webkit-scrollbar,
.panel-content::-webkit-scrollbar,
.content-body::-webkit-scrollbar {
  width: 6px;
}

.sidebar-content::-webkit-scrollbar-thumb {
  background-color: #4a5568;
  border-radius: 3px;
}

.panel-content::-webkit-scrollbar-thumb,
.content-body::-webkit-scrollbar-thumb {
  background-color: #cbd5e0;
  border-radius: 3px;
}
</style>
