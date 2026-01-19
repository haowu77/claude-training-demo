import { ref } from 'vue'

export function useLoading(initialState = false) {
  const loading = ref(initialState)

  function startLoading() {
    loading.value = true
  }

  function stopLoading() {
    loading.value = false
  }

  async function withLoading<T>(fn: () => Promise<T>): Promise<T> {
    try {
      startLoading()
      return await fn()
    } finally {
      stopLoading()
    }
  }

  return {
    loading,
    startLoading,
    stopLoading,
    withLoading,
  }
}
