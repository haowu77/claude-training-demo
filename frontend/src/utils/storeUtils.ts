/**
 * 门店工具函数
 * 用于处理门店数据，包括从门店名称解析区域信息
 */

import type { Store } from '@/types'
import type { StoreInfo } from '@/types/filter'

// 常见城市/区域关键词列表
const REGION_KEYWORDS = [
  '北京', '上海', '广州', '深圳', '杭州',
  '南京', '成都', '武汉', '西安', '重庆',
  '天津', '苏州', '东莞', '宁波', '青岛',
  '长沙', '郑州', '沈阳', '合肥', '佛山'
]

/**
 * 从门店名称中提取区域信息
 * @param storeName 门店名称，如 "北京朝阳店"
 * @returns 区域名称，如 "北京"，未匹配时返回 "其他"
 */
export function extractRegionFromStoreName(storeName: string | undefined | null): string {
  if (!storeName) {
    return '其他'
  }
  for (const region of REGION_KEYWORDS) {
    if (storeName.includes(region)) {
      return region
    }
  }
  return '其他'
}

/**
 * 为门店数据添加区域信息
 * 将 Store[] 转换为 StoreInfo[]，并根据门店名称自动填充 region 字段
 * @param stores 原始门店数据
 * @returns 带有区域信息的门店数据
 */
export function enrichStoresWithRegion(stores: Store[] | undefined | null): StoreInfo[] {
  if (!stores || !Array.isArray(stores)) {
    return []
  }
  return stores.map(store => {
    // 兼容后端字段名 (storeName/storeCode) 和前端字段名 (name/code)
    const name = (store as any).storeName || store.name || ''
    const code = (store as any).storeCode || store.code || ''
    return {
      id: store.id,
      name,
      code,
      address: store.address,
      status: store.status,
      region: extractRegionFromStoreName(name)
    }
  })
}
