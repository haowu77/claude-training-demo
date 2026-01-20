import type { MockMethod } from 'vite-plugin-mock'

// ========== Store Data (50家门店，与后端data-h2.sql保持一致) ==========
const stores = [
  // 华北区 (15家)
  { id: 1, name: '北京朝阳店', code: 'BJ001', address: '北京市朝阳区建国路88号', status: 'active', region: '华北区', createdAt: '2020-01-15' },
  { id: 2, name: '北京海淀店', code: 'BJ002', address: '北京市海淀区中关村大街1号', status: 'active', region: '华北区', createdAt: '2020-03-20' },
  { id: 3, name: '北京西城店', code: 'BJ003', address: '北京市西城区金融街7号', status: 'active', region: '华北区', createdAt: '2021-06-01' },
  { id: 4, name: '北京东城店', code: 'BJ004', address: '北京市东城区王府井大街100号', status: 'active', region: '华北区', createdAt: '2021-08-15' },
  { id: 5, name: '北京丰台店', code: 'BJ005', address: '北京市丰台区方庄路18号', status: 'active', region: '华北区', createdAt: '2022-01-10' },
  { id: 6, name: '天津和平店', code: 'TJ001', address: '天津市和平区南京路189号', status: 'active', region: '华北区', createdAt: '2020-05-20' },
  { id: 7, name: '天津南开店', code: 'TJ002', address: '天津市南开区鞍山西道338号', status: 'active', region: '华北区', createdAt: '2021-03-15' },
  { id: 8, name: '天津河西店', code: 'TJ003', address: '天津市河西区友谊路50号', status: 'active', region: '华北区', createdAt: '2022-06-01' },
  { id: 9, name: '石家庄长安店', code: 'SJZ01', address: '石家庄市长安区中山东路218号', status: 'active', region: '华北区', createdAt: '2020-09-10' },
  { id: 10, name: '石家庄裕华店', code: 'SJZ02', address: '石家庄市裕华区槐安东路136号', status: 'active', region: '华北区', createdAt: '2021-11-20' },
  { id: 11, name: '太原小店', code: 'TY001', address: '太原市小店区长风街119号', status: 'active', region: '华北区', createdAt: '2021-04-15' },
  { id: 12, name: '太原杏花岭店', code: 'TY002', address: '太原市杏花岭区府西街18号', status: 'active', region: '华北区', createdAt: '2022-02-28' },
  { id: 13, name: '保定莲池店', code: 'BD001', address: '保定市莲池区东风中路1号', status: 'active', region: '华北区', createdAt: '2021-07-10' },
  { id: 14, name: '廊坊广阳店', code: 'LF001', address: '廊坊市广阳区新华路168号', status: 'active', region: '华北区', createdAt: '2022-04-20' },
  { id: 15, name: '秦皇岛海港店', code: 'QHD01', address: '秦皇岛市海港区文化路99号', status: 'inactive', region: '华北区', createdAt: '2020-12-01' },

  // 华东区 (15家)
  { id: 16, name: '上海浦东店', code: 'SH001', address: '上海市浦东新区陆家嘴环路100号', status: 'active', region: '华东区', createdAt: '2019-08-10' },
  { id: 17, name: '上海静安店', code: 'SH002', address: '上海市静安区南京西路1266号', status: 'active', region: '华东区', createdAt: '2020-11-25' },
  { id: 18, name: '上海徐汇店', code: 'SH003', address: '上海市徐汇区漕溪北路88号', status: 'active', region: '华东区', createdAt: '2021-02-18' },
  { id: 19, name: '上海杨浦店', code: 'SH004', address: '上海市杨浦区五角场789号', status: 'active', region: '华东区', createdAt: '2021-09-08' },
  { id: 20, name: '上海闵行店', code: 'SH005', address: '上海市闵行区莘庄镇沪闵路168号', status: 'active', region: '华东区', createdAt: '2022-03-15' },
  { id: 21, name: '杭州西湖店', code: 'HZ001', address: '杭州市西湖区文三路508号', status: 'active', region: '华东区', createdAt: '2020-04-12' },
  { id: 22, name: '杭州拱墅店', code: 'HZ002', address: '杭州市拱墅区莫干山路110号', status: 'active', region: '华东区', createdAt: '2021-06-20' },
  { id: 23, name: '杭州滨江店', code: 'HZ003', address: '杭州市滨江区江南大道588号', status: 'active', region: '华东区', createdAt: '2022-01-08' },
  { id: 24, name: '南京玄武店', code: 'NJ001', address: '南京市玄武区中山路18号', status: 'active', region: '华东区', createdAt: '2020-07-25' },
  { id: 25, name: '南京鼓楼店', code: 'NJ002', address: '南京市鼓楼区汉中路89号', status: 'active', region: '华东区', createdAt: '2021-05-10' },
  { id: 26, name: '苏州工业园店', code: 'SZ001', address: '苏州市工业园区苏州大道东198号', status: 'active', region: '华东区', createdAt: '2020-10-18' },
  { id: 27, name: '苏州姑苏店', code: 'SZ002', address: '苏州市姑苏区人民路538号', status: 'active', region: '华东区', createdAt: '2021-12-05' },
  { id: 28, name: '无锡滨湖店', code: 'WX001', address: '无锡市滨湖区太湖大道888号', status: 'active', region: '华东区', createdAt: '2021-03-22' },
  { id: 29, name: '宁波海曙店', code: 'NB001', address: '宁波市海曙区天一广场68号', status: 'active', region: '华东区', createdAt: '2022-05-15' },
  { id: 30, name: '金华婺城店', code: 'JH001', address: '金华市婺城区八一南街366号', status: 'inactive', region: '华东区', createdAt: '2021-08-28' },

  // 华南区 (12家)
  { id: 31, name: '广州天河店', code: 'GZ001', address: '广州市天河区体育西路103号', status: 'active', region: '华南区', createdAt: '2019-05-08' },
  { id: 32, name: '广州越秀店', code: 'GZ002', address: '广州市越秀区中山五路33号', status: 'active', region: '华南区', createdAt: '2021-02-14' },
  { id: 33, name: '广州番禺店', code: 'GZ003', address: '广州市番禺区万博CBD商业中心', status: 'active', region: '华南区', createdAt: '2021-10-20' },
  { id: 34, name: '广州白云店', code: 'GZ004', address: '广州市白云区云城西路888号', status: 'active', region: '华南区', createdAt: '2022-04-08' },
  { id: 35, name: '深圳南山店', code: 'SZN01', address: '深圳市南山区科技园南区', status: 'active', region: '华南区', createdAt: '2020-07-18' },
  { id: 36, name: '深圳福田店', code: 'SZN02', address: '深圳市福田区CBD中心', status: 'active', region: '华南区', createdAt: '2021-09-30' },
  { id: 37, name: '深圳罗湖店', code: 'SZN03', address: '深圳市罗湖区东门商业步行街', status: 'active', region: '华南区', createdAt: '2022-01-25' },
  { id: 38, name: '深圳龙岗店', code: 'SZN04', address: '深圳市龙岗区龙城广场', status: 'active', region: '华南区', createdAt: '2022-06-18' },
  { id: 39, name: '珠海香洲店', code: 'ZH001', address: '珠海市香洲区情侣中路168号', status: 'active', region: '华南区', createdAt: '2021-04-12' },
  { id: 40, name: '东莞南城店', code: 'DG001', address: '东莞市南城区鸿福路108号', status: 'active', region: '华南区', createdAt: '2021-11-08' },
  { id: 41, name: '佛山禅城店', code: 'FS001', address: '佛山市禅城区祖庙路46号', status: 'active', region: '华南区', createdAt: '2022-03-20' },
  { id: 42, name: '海口龙华店', code: 'HK001', address: '海口市龙华区国贸大道38号', status: 'inactive', region: '华南区', createdAt: '2020-11-15' },

  // 西南区 (8家)
  { id: 43, name: '成都锦江店', code: 'CD001', address: '成都市锦江区春熙路118号', status: 'active', region: '西南区', createdAt: '2020-02-20' },
  { id: 44, name: '成都武侯店', code: 'CD002', address: '成都市武侯区科华北路88号', status: 'active', region: '西南区', createdAt: '2021-05-15' },
  { id: 45, name: '成都高新店', code: 'CD003', address: '成都市高新区天府大道中段688号', status: 'active', region: '西南区', createdAt: '2022-02-10' },
  { id: 46, name: '重庆渝中店', code: 'CQ001', address: '重庆市渝中区解放碑步行街', status: 'active', region: '西南区', createdAt: '2020-08-28' },
  { id: 47, name: '重庆江北店', code: 'CQ002', address: '重庆市江北区观音桥商圈', status: 'active', region: '西南区', createdAt: '2021-07-18' },
  { id: 48, name: '昆明五华店', code: 'KM001', address: '昆明市五华区南屏街88号', status: 'active', region: '西南区', createdAt: '2021-01-22' },
  { id: 49, name: '贵阳云岩店', code: 'GY001', address: '贵阳市云岩区中华中路168号', status: 'active', region: '西南区', createdAt: '2021-09-10' },
  { id: 50, name: '南昌东湖店', code: 'NC001', address: '南昌市东湖区八一大道358号', status: 'active', region: '西南区', createdAt: '2022-05-28' },
]

// ========== Category Data (30个品类，三级结构) ==========
const categories = [
  // 一级品类 (5个)
  { id: 1, name: '食品饮料', code: 'C01', parentId: null, level: 1 },
  { id: 2, name: '日用百货', code: 'C02', parentId: null, level: 1 },
  { id: 3, name: '服装鞋帽', code: 'C03', parentId: null, level: 1 },
  { id: 4, name: '数码电器', code: 'C04', parentId: null, level: 1 },
  { id: 5, name: '美妆个护', code: 'C05', parentId: null, level: 1 },

  // 二级品类 - 食品饮料 (4个)
  { id: 6, name: '休闲零食', code: 'C0101', parentId: 1, level: 2 },
  { id: 7, name: '饮料冲调', code: 'C0102', parentId: 1, level: 2 },
  { id: 8, name: '粮油调味', code: 'C0103', parentId: 1, level: 2 },
  { id: 9, name: '生鲜果蔬', code: 'C0104', parentId: 1, level: 2 },

  // 二级品类 - 日用百货 (3个)
  { id: 10, name: '家居清洁', code: 'C0201', parentId: 2, level: 2 },
  { id: 11, name: '厨房用品', code: 'C0202', parentId: 2, level: 2 },
  { id: 12, name: '收纳整理', code: 'C0203', parentId: 2, level: 2 },

  // 二级品类 - 服装鞋帽 (3个)
  { id: 13, name: '男装', code: 'C0301', parentId: 3, level: 2 },
  { id: 14, name: '女装', code: 'C0302', parentId: 3, level: 2 },
  { id: 15, name: '童装', code: 'C0303', parentId: 3, level: 2 },

  // 二级品类 - 数码电器 (3个)
  { id: 16, name: '手机配件', code: 'C0401', parentId: 4, level: 2 },
  { id: 17, name: '电脑配件', code: 'C0402', parentId: 4, level: 2 },
  { id: 18, name: '小家电', code: 'C0403', parentId: 4, level: 2 },

  // 二级品类 - 美妆个护 (3个)
  { id: 19, name: '护肤品', code: 'C0501', parentId: 5, level: 2 },
  { id: 20, name: '彩妆', code: 'C0502', parentId: 5, level: 2 },
  { id: 21, name: '个人护理', code: 'C0503', parentId: 5, level: 2 },

  // 三级品类 - 休闲零食下 (4个)
  { id: 22, name: '坚果炒货', code: 'C010101', parentId: 6, level: 3 },
  { id: 23, name: '糖果巧克力', code: 'C010102', parentId: 6, level: 3 },
  { id: 24, name: '膨化食品', code: 'C010103', parentId: 6, level: 3 },
  { id: 25, name: '饼干糕点', code: 'C010104', parentId: 6, level: 3 },

  // 三级品类 - 饮料冲调下 (4个)
  { id: 26, name: '碳酸饮料', code: 'C010201', parentId: 7, level: 3 },
  { id: 27, name: '果汁饮料', code: 'C010202', parentId: 7, level: 3 },
  { id: 28, name: '茶饮料', code: 'C010203', parentId: 7, level: 3 },
  { id: 29, name: '咖啡冲调', code: 'C010204', parentId: 7, level: 3 },

  // 三级品类 - 生鲜果蔬下 (1个)
  { id: 30, name: '新鲜蔬菜', code: 'C010401', parentId: 9, level: 3 },
]

// ========== Channel Data ==========
const channels = [
  { id: 1, code: 'all', name: '全店商品' },
  { id: 2, code: 'delivery', name: '外卖渠道' },
  { id: 3, code: 'offline', name: '线下渠道' },
]

// ========== Shelf Data ==========
const shelves = [
  { id: 1, code: 'shelf_01', name: '收银台货架', sortOrder: 1 },
  { id: 2, code: 'shelf_02', name: '饮料冷柜', sortOrder: 2 },
  { id: 3, code: 'shelf_03', name: '鲜食展柜', sortOrder: 3 },
  { id: 4, code: 'shelf_04', name: '休闲食品区', sortOrder: 4 },
  { id: 5, code: 'shelf_05', name: '日用百货区', sortOrder: 5 },
  { id: 6, code: 'shelf_06', name: '生鲜冷藏柜', sortOrder: 6 },
  { id: 7, code: 'shelf_07', name: '酒水专区', sortOrder: 7 },
  { id: 8, code: 'shelf_08', name: '促销堆头', sortOrder: 8 },
]

// ========== Temperature Layer Data ==========
const tempLayers = [
  { id: 1, code: 'normal', name: '常温商品' },
  { id: 2, code: 'cold', name: '冷链商品' },
]

// ========== Shelf Life Data ==========
const shelfLifeRanges = [
  { id: 1, code: 'long', name: '长保商品', minDays: 21, maxDays: null },
  { id: 2, code: 'short', name: '短保商品', minDays: 0, maxDays: 20 },
]

// ========== Metrics Config ==========
const metricsConfig = [
  {
    category: '收入利润类',
    metrics: [
      { id: 'sales_amount', name: '销售额', unit: '元', category: '收入利润类', supportsCalculation: true },
      { id: 'gross_profit', name: '毛利额', unit: '元', category: '收入利润类', supportsCalculation: true },
      { id: 'gross_profit_rate', name: '毛利率', unit: '%', category: '收入利润类', supportsCalculation: false },
      { id: 'net_profit', name: '净毛额', unit: '元', category: '收入利润类', supportsCalculation: true },
      { id: 'sales_quantity', name: '销售量', unit: '件', category: '收入利润类', supportsCalculation: true },
    ]
  },
  {
    category: '收入构成类',
    metrics: [
      { id: 'order_count', name: '客单数', unit: '单', category: '收入构成类', supportsCalculation: true },
      { id: 'avg_price', name: '客单价', unit: '元', category: '收入构成类', supportsCalculation: false },
    ]
  },
  {
    category: '废弃类',
    metrics: [
      { id: 'waste_amount', name: '废弃额', unit: '元', category: '废弃类', supportsCalculation: true },
      { id: 'waste_quantity', name: '废弃量', unit: '件', category: '废弃类', supportsCalculation: true },
      { id: 'waste_rate', name: '废弃率', unit: '%', category: '废弃类', supportsCalculation: false },
    ]
  },
  {
    category: '库存类',
    metrics: [
      { id: 'inventory_cost', name: '库存成本额', unit: '元', category: '库存类', supportsCalculation: true },
      { id: 'inventory_turnover', name: '库存周转天数', unit: '天', category: '库存类', supportsCalculation: false },
    ]
  },
  {
    category: '品类表现类',
    metrics: [
      { id: 'penetration_rate', name: '渗透率', unit: '%', category: '品类表现类', supportsCalculation: false },
      { id: 'repurchase_rate', name: '复购率', unit: '%', category: '品类表现类', supportsCalculation: false },
      { id: 'attach_rate', name: '连带率', unit: '', category: '品类表现类', supportsCalculation: false },
    ]
  },
  {
    category: '品类丰富度',
    metrics: [
      { id: 'sku_count', name: '经营SKU数', unit: '个', category: '品类丰富度', supportsCalculation: true },
    ]
  },
]

// ========== Dashboard Data (10个看板) ==========
let dashboards = [
  {
    id: 1,
    name: '销售概览',
    description: '展示整体销售数据和趋势',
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
        config: {
          componentConfig: {
            type: 'card',
            title: '今日销售额',
            filters: {
              storeIds: [1, 2, 3],
              products: { channels: [], categories: [], shelves: [], temperatures: [], shelfLifes: [] },
              timeRange: { periodType: 'day', quickOption: 'today' }
            },
            metrics: { selected: ['sales_amount'], calculationType: 'sum' }
          }
        },
      },
      {
        id: 'w2',
        type: 'card',
        title: '今日毛利额',
        x: 3,
        y: 0,
        width: 3,
        height: 2,
        config: {},
      },
      {
        id: 'w3',
        type: 'line',
        title: '近7日销售趋势',
        x: 6,
        y: 0,
        width: 6,
        height: 4,
        config: {},
      },
      {
        id: 'w4',
        type: 'bar',
        title: '品类销售排行',
        x: 0,
        y: 2,
        width: 6,
        height: 4,
        config: {},
      },
    ],
  },
  {
    id: 2,
    name: '库存监控',
    description: '实时监控各门店库存状况',
    createdAt: '2024-01-10',
    updatedAt: '2024-03-10',
    widgets: [],
  },
  {
    id: 3,
    name: '会员分析',
    description: '会员消费行为分析看板',
    createdAt: '2024-02-01',
    updatedAt: '2024-03-12',
    widgets: [],
  },
  {
    id: 4,
    name: '门店排名',
    description: '各门店业绩排名对比',
    createdAt: '2024-02-15',
    updatedAt: '2024-03-18',
    widgets: [],
  },
  {
    id: 5,
    name: '品类分析',
    description: '商品品类销售结构分析',
    createdAt: '2024-02-20',
    updatedAt: '2024-03-20',
    widgets: [],
  },
  {
    id: 6,
    name: '毛利分析',
    description: '毛利率和毛利额趋势分析',
    createdAt: '2024-03-01',
    updatedAt: '2024-03-22',
    widgets: [],
  },
  {
    id: 7,
    name: '客流分析',
    description: '门店客流和转化率分析',
    createdAt: '2024-03-05',
    updatedAt: '2024-03-25',
    widgets: [],
  },
  {
    id: 8,
    name: '废弃分析',
    description: '商品废弃和损耗分析',
    createdAt: '2024-03-08',
    updatedAt: '2024-03-28',
    widgets: [],
  },
  {
    id: 9,
    name: '周报看板',
    description: '每周销售数据汇总报表',
    createdAt: '2024-03-10',
    updatedAt: '2024-03-30',
    widgets: [],
  },
  {
    id: 10,
    name: '月度总结',
    description: '月度经营数据总结看板',
    createdAt: '2024-03-12',
    updatedAt: '2024-04-01',
    widgets: [],
  },
]

// ========== Dashboard Groups (5个分组) ==========
let dashboardGroups = [
  {
    id: 1,
    name: '销售分析',
    dashboards: [dashboards[0], dashboards[3]],
    sortOrder: 0
  },
  {
    id: 2,
    name: '库存管理',
    dashboards: [dashboards[1]],
    sortOrder: 1
  },
  {
    id: 3,
    name: '会员运营',
    dashboards: [dashboards[2]],
    sortOrder: 2
  },
  {
    id: 4,
    name: '门店管理',
    dashboards: [dashboards[4], dashboards[5], dashboards[6]],
    sortOrder: 3
  },
  {
    id: 5,
    name: '数据报表',
    dashboards: [dashboards[7], dashboards[8], dashboards[9]],
    sortOrder: 4
  },
]

// ========== Component Data ==========
let componentIdCounter = 100

// Helper: Generate random metrics
function generateMetrics() {
  return {
    salesAmount: Math.round(Math.random() * 100000),
    grossProfit: Math.round(Math.random() * 30000),
    grossProfitRate: Math.round(Math.random() * 30 + 10),
    netProfit: Math.round(Math.random() * 20000),
    salesQuantity: Math.round(Math.random() * 5000),
    orderCount: Math.round(Math.random() * 1000),
    avgPrice: Math.round(Math.random() * 50 + 20),
    wasteAmount: Math.round(Math.random() * 5000),
    wasteQuantity: Math.round(Math.random() * 200),
    wasteRate: Math.round(Math.random() * 5 * 100) / 100,
    inventoryCost: Math.round(Math.random() * 200000),
    inventoryTurnover: Math.round(Math.random() * 15 + 5),
    penetrationRate: Math.round(Math.random() * 100),
    repurchaseRate: Math.round(Math.random() * 50),
    attachRate: Math.round(Math.random() * 3 * 100) / 100,
    skuCount: Math.round(Math.random() * 500 + 100),
  }
}

// Helper: Generate time series data
function generateTimeSeries(days: number) {
  const data = []
  const today = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    data.push({
      date: date.toISOString().split('T')[0],
      metrics: generateMetrics()
    })
  }
  return data
}

// Helper: Build category tree
function buildTree(items: typeof categories, parentId: number | null = null): typeof categories {
  return items
    .filter(item => item.parentId === parentId)
    .map(item => ({
      ...item,
      children: buildTree(items, item.id),
    }))
}

const mockMethods: MockMethod[] = [
  // ========== Store APIs ==========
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

  // ========== Category APIs ==========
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
    response: () => ({
      code: 200,
      message: 'success',
      data: buildTree(categories),
    }),
  },

  // ========== Dashboard APIs ==========
  {
    url: '/api/dashboard/list',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: dashboards,
    }),
  },
  {
    url: '/api/dashboard/:id',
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
  {
    url: '/api/dashboard/:id/detail',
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
  {
    url: '/api/dashboard',
    method: 'post',
    response: ({ body }: { body: { name: string; description?: string } }) => {
      const newDashboard = {
        id: Date.now(),
        name: body.name,
        description: body.description || '',
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        widgets: [],
      }
      dashboards.push(newDashboard)
      return {
        code: 200,
        message: 'success',
        data: newDashboard,
      }
    },
  },
  {
    url: '/api/dashboard/:id',
    method: 'put',
    response: ({ query, body }: { query: Record<string, string>; body: Partial<typeof dashboards[0]> }) => {
      const index = dashboards.findIndex(d => d.id === Number(query.id))
      if (index !== -1) {
        dashboards[index] = {
          ...dashboards[index],
          ...body,
          updatedAt: new Date().toISOString(),
        }
        return {
          code: 200,
          message: 'success',
          data: dashboards[index],
        }
      }
      return {
        code: 404,
        message: 'Dashboard not found',
        data: null,
      }
    },
  },
  {
    url: '/api/dashboard/:id',
    method: 'delete',
    response: ({ query }: { query: Record<string, string> }) => {
      const index = dashboards.findIndex(d => d.id === Number(query.id))
      if (index !== -1) {
        dashboards.splice(index, 1)
        return {
          code: 200,
          message: 'success',
          data: true,
        }
      }
      return {
        code: 404,
        message: 'Dashboard not found',
        data: false,
      }
    },
  },
  {
    url: '/api/dashboard/:id/layout',
    method: 'put',
    response: ({ query, body }: { query: Record<string, string>; body: { widgets: unknown[] } }) => {
      const index = dashboards.findIndex(d => d.id === Number(query.id))
      if (index !== -1) {
        // Update widget positions from layout
        dashboards[index].updatedAt = new Date().toISOString()
        return {
          code: 200,
          message: 'success',
          data: dashboards[index],
        }
      }
      return {
        code: 404,
        message: 'Dashboard not found',
        data: null,
      }
    },
  },
  {
    url: '/api/dashboard/count',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: dashboards.length,
    }),
  },

  // ========== Dashboard Group APIs ==========
  {
    url: '/api/dashboard/groups',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: dashboardGroups,
    }),
  },
  {
    url: '/api/dashboard/groups',
    method: 'post',
    response: ({ body }: { body: { name: string } }) => {
      const newGroup = {
        id: Date.now(),
        name: body.name,
        dashboards: [],
        sortOrder: dashboardGroups.length,
      }
      dashboardGroups.push(newGroup)
      return {
        code: 200,
        message: 'success',
        data: newGroup,
      }
    },
  },
  {
    url: '/api/dashboard/groups/:id',
    method: 'put',
    response: ({ query, body }: { query: Record<string, string>; body: { name: string } }) => {
      const index = dashboardGroups.findIndex(g => g.id === Number(query.id))
      if (index !== -1) {
        dashboardGroups[index].name = body.name
        return {
          code: 200,
          message: 'success',
          data: dashboardGroups[index],
        }
      }
      return {
        code: 404,
        message: 'Group not found',
        data: null,
      }
    },
  },
  {
    url: '/api/dashboard/groups/:id',
    method: 'delete',
    response: ({ query }: { query: Record<string, string> }) => {
      const index = dashboardGroups.findIndex(g => g.id === Number(query.id))
      if (index !== -1) {
        dashboardGroups.splice(index, 1)
        return {
          code: 200,
          message: 'success',
          data: true,
        }
      }
      return {
        code: 404,
        message: 'Group not found',
        data: false,
      }
    },
  },

  // ========== Component APIs ==========
  {
    url: '/api/component',
    method: 'post',
    response: ({ body }: { body: Record<string, unknown> }) => {
      const newComponent = {
        id: ++componentIdCounter,
        ...body,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      }
      return {
        code: 200,
        message: 'success',
        data: newComponent,
      }
    },
  },
  {
    url: '/api/component/:id',
    method: 'put',
    response: ({ query, body }: { query: Record<string, string>; body: Record<string, unknown> }) => {
      return {
        code: 200,
        message: 'success',
        data: {
          id: Number(query.id),
          ...body,
          updatedAt: new Date().toISOString(),
        },
      }
    },
  },
  {
    url: '/api/component/:id',
    method: 'delete',
    response: () => ({
      code: 200,
      message: 'success',
      data: true,
    }),
  },
  {
    url: '/api/component/:id/data',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: {
        metrics: generateMetrics(),
        timeSeries: generateTimeSeries(7),
        breakdown: [
          { name: '食品饮料', value: 35000, percentage: 35 },
          { name: '日用百货', value: 25000, percentage: 25 },
          { name: '服装鞋帽', value: 15000, percentage: 15 },
          { name: '数码电器', value: 13000, percentage: 13 },
          { name: '美妆个护', value: 12000, percentage: 12 },
        ],
      },
    }),
  },
  {
    url: '/api/component/positions',
    method: 'put',
    response: () => ({
      code: 200,
      message: 'success',
      data: true,
    }),
  },

  // ========== Base Data APIs ==========
  {
    url: '/api/base/channels',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: channels,
    }),
  },
  {
    url: '/api/base/shelves',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: shelves,
    }),
  },
  {
    url: '/api/base/temp-layers',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: tempLayers,
    }),
  },
  {
    url: '/api/base/shelf-life-ranges',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: shelfLifeRanges,
    }),
  },
  {
    url: '/api/base/metrics-config',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: metricsConfig,
    }),
  },
  {
    url: '/api/base/all',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: {
        channels,
        shelves,
        tempLayers,
        shelfLifeRanges,
        metricsConfig,
      },
    }),
  },

  // ========== Sales Data APIs ==========
  {
    url: '/api/sales/today',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: generateMetrics(),
    }),
  },
  {
    url: '/api/sales/period',
    method: 'get',
    response: () => ({
      code: 200,
      message: 'success',
      data: generateMetrics(),
    }),
  },
  {
    url: '/api/sales/time-series',
    method: 'get',
    response: ({ query }: { query: Record<string, string> }) => {
      const days = query.days ? parseInt(query.days) : 7
      return {
        code: 200,
        message: 'success',
        data: generateTimeSeries(days),
      }
    },
  },
  {
    url: '/api/sales/comparison',
    method: 'get',
    response: () => {
      const current = generateMetrics()
      const previous = generateMetrics()
      const change: Record<string, number> = {}
      for (const key of Object.keys(current)) {
        const currVal = current[key as keyof typeof current]
        const prevVal = previous[key as keyof typeof previous]
        if (typeof currVal === 'number' && typeof prevVal === 'number') {
          change[key] = prevVal > 0 ? Math.round((currVal - prevVal) / prevVal * 100) : 0
        }
      }
      return {
        code: 200,
        message: 'success',
        data: { current, previous, change },
      }
    },
  },
  {
    url: '/api/sales/breakdown',
    method: 'get',
    response: ({ query }: { query: Record<string, string> }) => {
      const groupBy = query.groupBy || 'category'
      let data: Array<{ name: string; value: number; percentage: number }> = []

      if (groupBy === 'category') {
        data = [
          { name: '食品饮料', value: 35000, percentage: 35 },
          { name: '日用百货', value: 25000, percentage: 25 },
          { name: '服装鞋帽', value: 15000, percentage: 15 },
          { name: '数码电器', value: 13000, percentage: 13 },
          { name: '美妆个护', value: 12000, percentage: 12 },
        ]
      } else if (groupBy === 'channel') {
        data = [
          { name: '线下渠道', value: 65000, percentage: 65 },
          { name: '外卖渠道', value: 35000, percentage: 35 },
        ]
      } else if (groupBy === 'store') {
        data = stores.slice(0, 10).map((s, i) => ({
          name: s.name,
          value: Math.round(Math.random() * 30000 + 10000),
          percentage: 10 - i,
        }))
      } else if (groupBy === 'temperature') {
        data = [
          { name: '常温商品', value: 60000, percentage: 60 },
          { name: '冷链商品', value: 40000, percentage: 40 },
        ]
      } else if (groupBy === 'shelfLife') {
        data = [
          { name: '长保商品', value: 70000, percentage: 70 },
          { name: '短保商品', value: 30000, percentage: 30 },
        ]
      }

      return {
        code: 200,
        message: 'success',
        data,
      }
    },
  },

  // ========== Legacy Dashboard API (backward compatibility) ==========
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
