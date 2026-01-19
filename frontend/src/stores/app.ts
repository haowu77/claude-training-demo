import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Store, Category } from '@/types'

export const useAppStore = defineStore('app', () => {
  // State
  const stores = ref<Store[]>([])
  const categories = ref<Category[]>([])
  const sidebarCollapsed = ref(false)
  const theme = ref<'light' | 'dark'>('light')

  // Getters
  const storeList = computed(() => stores.value)
  const categoryTree = computed(() => buildCategoryTree(categories.value))

  // Build category tree from flat list
  function buildCategoryTree(list: Category[]): Category[] {
    const map = new Map<number, Category>()
    const roots: Category[] = []

    list.forEach(item => {
      map.set(item.id, { ...item, children: [] })
    })

    list.forEach(item => {
      const node = map.get(item.id)!
      if (item.parentId === null) {
        roots.push(node)
      } else {
        const parent = map.get(item.parentId)
        if (parent) {
          parent.children = parent.children || []
          parent.children.push(node)
        }
      }
    })

    return roots
  }

  // Actions
  function setStores(list: Store[]) {
    stores.value = list
  }

  function setCategories(list: Category[]) {
    categories.value = list
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setTheme(newTheme: 'light' | 'dark') {
    theme.value = newTheme
  }

  return {
    // State
    stores,
    categories,
    sidebarCollapsed,
    theme,
    // Getters
    storeList,
    categoryTree,
    // Actions
    setStores,
    setCategories,
    toggleSidebar,
    setTheme,
  }
})
