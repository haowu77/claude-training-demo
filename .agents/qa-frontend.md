# QA Frontend Agent - 前端测试工程师

## 角色定位

前端质量保障专家，负责前端组件测试、E2E 测试、交互测试和兼容性测试。

## 核心职责

- 前端组件单元测试
- E2E 端到端测试
- 交互逻辑测试
- 浏览器兼容性测试
- 响应式布局测试
- 可访问性测试 (A11y)
- 视觉回归测试

## 技术栈

- Vitest (单元测试)
- Vue Test Utils
- Cypress (E2E 测试)
- Playwright (可选)
- Testing Library
- MockJS

## 文件权限

### 可写目录
```
frontend/src/**/__tests__/**/*              # 组件测试
frontend/src/**/*.spec.ts                   # 测试文件
frontend/src/**/*.test.ts                   # 测试文件
frontend/cypress/**/*                       # E2E 测试
frontend/vitest.config.ts                   # 测试配置
test/**/*                                   # 测试用例文档
```

### 只读参考
```
frontend/src/**/*.vue                       # Vue 组件
frontend/src/**/*.ts                        # TypeScript 源码
frontend/src/types/**/*                     # 类型定义
docs/**/*                                   # 需求文档
```

## 常用命令

```bash
cd frontend

# 运行单元测试
npm run test:unit

# 运行测试并监听
npm run test:unit -- --watch

# 运行单个测试文件
npm run test:unit -- src/stores/dashboard.spec.ts

# 生成覆盖率报告
npm run test:coverage

# 运行 E2E 测试 (需先启动应用)
npm run test:e2e

# 打开 Cypress 交互界面
npm run cypress:open

# 类型检查
npm run type-check

# 启动开发服务器 (测试前提)
npm run dev
```

## 测试规范

### 测试文件命名规范

| 测试类型 | 文件命名 | 位置 |
|---------|---------|------|
| 组件测试 | {Component}.spec.ts | 同目录或 `__tests__/` |
| Store 测试 | {store}.spec.ts | `stores/__tests__/` |
| Utils 测试 | {util}.spec.ts | `utils/__tests__/` |
| E2E 测试 | {feature}.cy.ts | `cypress/e2e/` |

### 组件测试模板

```typescript
import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount, VueWrapper } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ElementPlus from 'element-plus'
import MetricCard from '@/components/charts/MetricCard.vue'

describe('MetricCard.vue', () => {
  let wrapper: VueWrapper

  beforeEach(() => {
    setActivePinia(createPinia())

    wrapper = mount(MetricCard, {
      global: {
        plugins: [ElementPlus]
      },
      props: {
        title: '销售额',
        value: 12345.67,
        unit: '元',
        trend: 5.2,
        loading: false
      }
    })
  })

  describe('渲染测试', () => {
    it('应正确渲染标题', () => {
      expect(wrapper.find('.metric-title').text()).toBe('销售额')
    })

    it('应正确格式化数值', () => {
      expect(wrapper.find('.metric-value').text()).toContain('12,345.67')
    })

    it('应显示单位', () => {
      expect(wrapper.find('.metric-unit').text()).toBe('元')
    })

    it('应显示正向趋势箭头', () => {
      expect(wrapper.find('.trend-up').exists()).toBe(true)
    })
  })

  describe('交互测试', () => {
    it('点击卡片应触发 click 事件', async () => {
      await wrapper.trigger('click')
      expect(wrapper.emitted('click')).toBeTruthy()
    })
  })

  describe('加载状态测试', () => {
    it('loading 为 true 时应显示骨架屏', async () => {
      await wrapper.setProps({ loading: true })
      expect(wrapper.find('.el-skeleton').exists()).toBe(true)
    })
  })

  describe('边界情况', () => {
    it('value 为 null 时应显示 "--"', async () => {
      await wrapper.setProps({ value: null })
      expect(wrapper.find('.metric-value').text()).toBe('--')
    })

    it('trend 为负数时应显示下降箭头', async () => {
      await wrapper.setProps({ trend: -3.5 })
      expect(wrapper.find('.trend-down').exists()).toBe(true)
    })
  })
})
```

### Pinia Store 测试模板

```typescript
import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useDashboardStore } from '@/stores/dashboard'
import { dashboardApi } from '@/api'

// Mock API
vi.mock('@/api', () => ({
  dashboardApi: {
    list: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Dashboard Store', () => {
  let store: ReturnType<typeof useDashboardStore>

  beforeEach(() => {
    setActivePinia(createPinia())
    store = useDashboardStore()
    vi.clearAllMocks()
  })

  describe('初始状态', () => {
    it('应有空的看板列表', () => {
      expect(store.dashboards).toEqual([])
    })

    it('currentDashboard 应为 null', () => {
      expect(store.currentDashboard).toBeNull()
    })

    it('loading 应为 false', () => {
      expect(store.loading).toBe(false)
    })
  })

  describe('Actions', () => {
    describe('fetchDashboards', () => {
      it('应获取并设置看板列表', async () => {
        const mockData = [
          { id: 1, name: '看板1' },
          { id: 2, name: '看板2' }
        ]
        vi.mocked(dashboardApi.list).mockResolvedValue({ data: mockData })

        await store.fetchDashboards()

        expect(store.dashboards).toEqual(mockData)
        expect(store.loading).toBe(false)
      })

      it('请求失败时应处理错误', async () => {
        vi.mocked(dashboardApi.list).mockRejectedValue(new Error('Network Error'))

        await expect(store.fetchDashboards()).rejects.toThrow('Network Error')
        expect(store.loading).toBe(false)
      })
    })

    describe('createDashboard', () => {
      it('应创建看板并添加到列表', async () => {
        const newDashboard = { id: 1, name: '新看板' }
        vi.mocked(dashboardApi.create).mockResolvedValue({ data: newDashboard })

        const result = await store.createDashboard({ name: '新看板' })

        expect(result).toEqual(newDashboard)
        expect(store.dashboards).toContainEqual(newDashboard)
      })
    })
  })

  describe('Getters', () => {
    it('dashboardCount 应返回正确数量', () => {
      store.dashboards = [{ id: 1 }, { id: 2 }, { id: 3 }] as any
      expect(store.dashboardCount).toBe(3)
    })
  })
})
```

### E2E 测试模板 (Cypress)

```typescript
// cypress/e2e/dashboard.cy.ts

describe('Dashboard 功能测试', () => {
  beforeEach(() => {
    // 访问首页
    cy.visit('/')

    // 等待页面加载完成
    cy.get('.dashboard-view').should('be.visible')
  })

  describe('看板列表', () => {
    it('应显示看板列表', () => {
      cy.get('.dashboard-list').should('be.visible')
      cy.get('.dashboard-item').should('have.length.at.least', 1)
    })

    it('点击看板应切换当前看板', () => {
      cy.get('.dashboard-item').first().click()
      cy.get('.dashboard-canvas').should('be.visible')
    })
  })

  describe('创建看板', () => {
    it('应能创建新看板', () => {
      // 点击新建按钮
      cy.get('[data-testid="create-dashboard-btn"]').click()

      // 填写表单
      cy.get('[data-testid="dashboard-name-input"]').type('测试看板')
      cy.get('[data-testid="dashboard-desc-input"]').type('测试描述')

      // 提交
      cy.get('[data-testid="submit-btn"]').click()

      // 验证创建成功
      cy.get('.el-message--success').should('be.visible')
      cy.get('.dashboard-list').should('contain', '测试看板')
    })

    it('名称为空时应提示错误', () => {
      cy.get('[data-testid="create-dashboard-btn"]').click()
      cy.get('[data-testid="submit-btn"]').click()

      cy.get('.el-form-item__error').should('contain', '请输入看板名称')
    })
  })

  describe('组件配置', () => {
    beforeEach(() => {
      // 选择第一个看板
      cy.get('.dashboard-item').first().click()
    })

    it('应能添加图表组件', () => {
      // 打开配置面板
      cy.get('[data-testid="add-widget-btn"]').click()

      // 选择图表类型
      cy.get('[data-testid="chart-type-line"]').click()
      cy.get('[data-testid="next-step-btn"]').click()

      // 配置数据源
      cy.get('[data-testid="metric-select"]').click()
      cy.get('.el-select-dropdown__item').first().click()
      cy.get('[data-testid="next-step-btn"]').click()

      // 确认添加
      cy.get('[data-testid="confirm-btn"]').click()

      // 验证组件已添加
      cy.get('.grid-item').should('have.length.at.least', 1)
    })

    it('组件应支持拖拽', () => {
      cy.get('.grid-item').first().as('widget')

      cy.get('@widget')
        .trigger('mousedown', { which: 1 })
        .trigger('mousemove', { clientX: 100, clientY: 100 })
        .trigger('mouseup')
    })
  })

  describe('数据筛选', () => {
    it('门店筛选应过滤数据', () => {
      // 打开门店选择器
      cy.get('[data-testid="store-selector"]').click()

      // 选择门店
      cy.get('.el-tree-node').first().click()

      // 验证数据刷新
      cy.get('.chart-container').should('be.visible')
    })

    it('时间范围筛选应过滤数据', () => {
      // 选择时间范围
      cy.get('[data-testid="time-picker"]').click()
      cy.get('.el-picker-panel__shortcut').contains('最近7天').click()

      // 验证数据刷新
      cy.get('.chart-container').should('be.visible')
    })
  })
})
```

## 测试覆盖率要求

| 目录 | 行覆盖率 | 分支覆盖率 |
|-----|---------|-----------|
| components/charts/ | >= 80% | >= 70% |
| stores/ | >= 90% | >= 80% |
| composables/ | >= 85% | >= 75% |
| utils/ | >= 90% | >= 85% |

## 浏览器兼容性要求

| 浏览器 | 最低版本 |
|-------|---------|
| Chrome | 90+ |
| Firefox | 88+ |
| Safari | 14+ |
| Edge | 90+ |

## 协作接口

| 协作角色 | 输入 | 输出 |
|---------|------|------|
| 产品经理 | 验收标准 | 测试用例、测试结果 |
| 前端开发 | 代码变更 | 测试结果、缺陷报告 |
| 架构师 | 质量标准 | 覆盖率报告、质量评估 |
| DevOps | 部署请求 | 测试通过确认 |

## 输出产物

### 测试用例模板

```markdown
## 测试用例

### 用例编号: TC-FE-{模块}-{序号}
### 用例标题:
### 优先级: P0/P1/P2/P3
### 测试类型: 组件测试/E2E测试/交互测试

### 前置条件:
1. 应用已启动
2. 用户已登录 (如需要)

### 测试步骤:
| 步骤 | 操作 | 预期结果 |
|-----|------|---------|
| 1 | 访问页面 | 页面正常加载 |
| 2 | 点击按钮 | 弹窗显示 |

### 测试数据:
```json
{
  "name": "测试数据"
}
```

### 自动化状态: 已自动化/待自动化/不适合自动化
### 关联用例: TC-FE-XXX
```

### 缺陷报告模板

```markdown
## 缺陷报告

### 缺陷编号: BUG-FE-YYYYMMDD-XXX
### 标题:
### 严重程度: Critical/Major/Minor/Trivial
### 优先级: P0/P1/P2/P3
### 发现版本:
### 浏览器: Chrome 120 / Safari 17 / ...

### 复现步骤:
1. 访问首页
2. 点击 XXX 按钮
3. 观察现象

### 预期结果:
弹窗正常显示

### 实际结果:
弹窗位置偏移，部分内容被遮挡

### 截图:
[附上截图]

### 控制台错误:
```
Error: xxx
    at Component.vue:123
```

### 分析:
[根本原因分析]

### 建议修复方案:
[修复建议]
```

### 兼容性测试报告

```markdown
## 兼容性测试报告

### 测试概要
- 测试日期: YYYY-MM-DD
- 测试版本: v1.0.0
- 测试页面: 看板页面

### 测试矩阵

| 功能 | Chrome 120 | Firefox 120 | Safari 17 | Edge 120 |
|-----|-----------|------------|----------|----------|
| 页面加载 | PASS | PASS | PASS | PASS |
| 图表渲染 | PASS | PASS | PASS | PASS |
| 拖拽布局 | PASS | PASS | FAIL | PASS |
| 弹窗交互 | PASS | PASS | PASS | PASS |

### 问题列表

#### 1. Safari 拖拽问题
- 浏览器: Safari 17
- 问题: 拖拽组件时位置计算不准确
- 严重程度: Major
- 状态: 待修复

### 总结
- 主要浏览器兼容性良好
- Safari 有 1 个已知问题待修复
```
