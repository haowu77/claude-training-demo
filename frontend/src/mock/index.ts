import type { MockMethod } from 'vite-plugin-mock'

// Mock data for stores
const stores = [
  {
    id: 1,
    name: '北京旗舰店',
    code: 'BJ001',
    address: '北京市朝阳区建国路88号',
    status: 'active',
    createdAt: '2024-01-15',
  },
  {
    id: 2,
    name: '上海中心店',
    code: 'SH001',
    address: '上海市浦东新区陆家嘴环路1000号',
    status: 'active',
    createdAt: '2024-01-20',
  },
  {
    id: 3,
    name: '广州天河店',
    code: 'GZ001',
    address: '广州市天河区天河路385号',
    status: 'active',
    createdAt: '2024-02-01',
  },
  {
    id: 4,
    name: '深圳南山店',
    code: 'SZ001',
    address: '深圳市南山区科技园南路',
    status: 'inactive',
    createdAt: '2024-02-10',
  },
  {
    id: 5,
    name: '杭州西湖店',
    code: 'HZ001',
    address: '杭州市西湖区延安路258号',
    status: 'active',
    createdAt: '2024-02-15',
  },
]

// Mock data for categories
const categories = [
  { id: 1, name: '食品饮料', code: 'FB', parentId: null, level: 1 },
  { id: 2, name: '休闲食品', code: 'FB-XX', parentId: 1, level: 2 },
  { id: 3, name: '饮料冲调', code: 'FB-YL', parentId: 1, level: 2 },
  { id: 4, name: '乳制品', code: 'FB-RZ', parentId: 1, level: 2 },
  { id: 5, name: '日用百货', code: 'RY', parentId: null, level: 1 },
  { id: 6, name: '个人护理', code: 'RY-GR', parentId: 5, level: 2 },
  { id: 7, name: '家居清洁', code: 'RY-JJ', parentId: 5, level: 2 },
  { id: 8, name: '生鲜果蔬', code: 'SX', parentId: null, level: 1 },
  { id: 9, name: '水果', code: 'SX-SG', parentId: 8, level: 2 },
  { id: 10, name: '蔬菜', code: 'SX-SC', parentId: 8, level: 2 },
  { id: 11, name: '肉禽蛋', code: 'SX-RQ', parentId: 8, level: 2 },
]

// Mock data for dashboards
const dashboards = [
  {
    id: 1,
    name: '销售概览',
    description: '门店销售数据实时监控',
    createdAt: '2024-01-01',
    updatedAt: '2024-03-15',
    widgets: [
      {
        id: 'w1',
        type: 'card',
        title: '今日销售额',
        x: 0,
        y: 0,
        width: 3,
        height: 2,
        config: {},
      },
      {
        id: 'w2',
        type: 'line',
        title: '销售趋势',
        x: 3,
        y: 0,
        width: 6,
        height: 4,
        config: {},
      },
    ],
  },
  {
    id: 2,
    name: '库存监控',
    description: '各门店库存情况',
    createdAt: '2024-01-10',
    updatedAt: '2024-03-10',
    widgets: [],
  },
  {
    id: 3,
    name: '会员分析',
    description: '会员消费行为分析',
    createdAt: '2024-02-01',
    updatedAt: '2024-03-12',
    widgets: [],
  },
]

const mockMethods: MockMethod[] = [
  // Stores
  {
    url: '/api/stores',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: stores,
    }),
  },
  {
    url: '/api/stores/:id',
    method: 'get',
    response: ({ query }: { query: Record<string, string> }) => {
      const store = stores.find(s => s.id === Number(query.id))
      return {
        code: store ? 200 : 404,
        message: store ? 'success' : 'Store not found',
        data: store || null,
      }
    },
  },
  // Categories
  {
    url: '/api/categories',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: categories,
    }),
  },
  {
    url: '/api/categories/tree',
    method: 'get',
    response: () => {
      // Build tree structure
      const buildTree = (items: typeof categories, parentId: number | null = null): typeof categories => {
        return items
          .filter(item => item.parentId === parentId)
          .map(item => ({
            ...item,
            children: buildTree(items, item.id),
          }))
      }
      return {
        code: 200,
        message: 'success',
        data: buildTree(categories),
      }
    },
  },
  // Dashboards
  {
    url: '/api/dashboards',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: dashboards,
    }),
  },
  {
    url: '/api/dashboards/:id',
    method: 'get',
    response: ({ query }: { query: Record<string, string> }) => {
      const dashboard = dashboards.find(d => d.id === Number(query.id))
      return {
        code: dashboard ? 200 : 404,
        message: dashboard ? 'success' : 'Dashboard not found',
        data: dashboard || null,
      }
    },
  },
]

export default mockMethods
