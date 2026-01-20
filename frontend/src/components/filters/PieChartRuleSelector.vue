<template>
  <div class="pie-rule-selector">
    <div class="selector-header">
      <span class="required">*</span>
      <span class="label">占比规则</span>
      <el-tooltip content="设置饼图各扇区的占比计算方式" placement="top">
        <el-icon class="help-icon"><QuestionFilled /></el-icon>
      </el-tooltip>
    </div>

    <el-radio-group v-model="selectedRule" class="rule-group">
      <div class="rule-category">
        <div class="category-title">门店维度</div>
        <el-radio value="store_vs_all" class="rule-item">
          <span class="rule-name">单店占全店</span>
          <span class="rule-desc">各门店销售额占所有门店总额的比例</span>
        </el-radio>
      </div>

      <div class="rule-category">
        <div class="category-title">渠道维度</div>
        <el-radio value="delivery_vs_all" class="rule-item">
          <span class="rule-name">外卖占全店</span>
          <span class="rule-desc">外卖渠道销售额占总销售额的比例</span>
        </el-radio>
        <el-radio value="offline_vs_all" class="rule-item">
          <span class="rule-name">线下占全店</span>
          <span class="rule-desc">线下渠道销售额占总销售额的比例</span>
        </el-radio>
        <el-radio value="channel_breakdown" class="rule-item">
          <span class="rule-name">渠道构成</span>
          <span class="rule-desc">各渠道销售额占比分布</span>
        </el-radio>
      </div>

      <div class="rule-category">
        <div class="category-title">品类维度</div>
        <el-radio value="category_vs_all" class="rule-item">
          <span class="rule-name">品类占全店</span>
          <span class="rule-desc">各品类销售额占总销售额的比例</span>
        </el-radio>
      </div>

      <div class="rule-category">
        <div class="category-title">陈列维度</div>
        <el-radio value="shelf_vs_all" class="rule-item">
          <span class="rule-name">陈列分类占比</span>
          <span class="rule-desc">各货架/陈列位销售额占比</span>
        </el-radio>
      </div>

      <div class="rule-category">
        <div class="category-title">商品属性</div>
        <el-radio value="temp_vs_all" class="rule-item">
          <span class="rule-name">温层占比</span>
          <span class="rule-desc">常温/冷链商品销售额占比</span>
        </el-radio>
        <el-radio value="shelflife_vs_all" class="rule-item">
          <span class="rule-name">保质期占比</span>
          <span class="rule-desc">长保/短保商品销售额占比</span>
        </el-radio>
      </div>
    </el-radio-group>

    <div v-if="selectedRule" class="selected-preview">
      <el-tag type="info" size="small">
        已选: {{ getRuleName(selectedRule) }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { QuestionFilled } from '@element-plus/icons-vue'
import type { PieChartRule } from '@/types'

interface Props {
  modelValue?: PieChartRule
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: undefined
})

const emit = defineEmits<{
  'update:modelValue': [value: PieChartRule]
}>()

const selectedRule = computed({
  get: () => props.modelValue,
  set: (value) => {
    if (value) {
      emit('update:modelValue', value)
    }
  }
})

const ruleNames: Record<PieChartRule, string> = {
  store_vs_all: '单店占全店',
  delivery_vs_all: '外卖占全店',
  offline_vs_all: '线下占全店',
  channel_breakdown: '渠道构成',
  category_vs_all: '品类占全店',
  shelf_vs_all: '陈列分类占比',
  temp_vs_all: '温层占比',
  shelflife_vs_all: '保质期占比'
}

function getRuleName(rule: PieChartRule): string {
  return ruleNames[rule] || rule
}
</script>

<style scoped>
.pie-rule-selector {
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
}

.selector-header {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
  font-weight: 500;
  color: #2d3748;
}

.selector-header .required {
  color: #f56c6c;
  margin-right: 4px;
}

.selector-header .label {
  margin-right: 8px;
}

.help-icon {
  color: #909399;
  cursor: help;
}

.rule-group {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rule-category {
  background: #fff;
  border-radius: 6px;
  padding: 12px;
  border: 1px solid #e2e8f0;
}

.category-title {
  font-size: 12px;
  font-weight: 600;
  color: #718096;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e2e8f0;
}

.rule-item {
  display: flex !important;
  flex-direction: column;
  align-items: flex-start !important;
  padding: 8px;
  margin: 4px 0 !important;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.rule-item:hover {
  background-color: #f0f7ff;
}

.rule-item :deep(.el-radio__label) {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding-left: 8px;
}

.rule-name {
  font-size: 14px;
  font-weight: 500;
  color: #2d3748;
}

.rule-desc {
  font-size: 12px;
  color: #718096;
  margin-top: 2px;
}

.selected-preview {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #e2e8f0;
}
</style>
