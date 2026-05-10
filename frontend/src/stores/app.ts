import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const title = ref('Isekai')
  /** 占位：接入关卡系统后由后端/状态同步 */
  const stageId = ref('1-1')

  function setTitle(next: string) {
    title.value = next
  }
  function setStageId(next: string) {
    stageId.value = next
  }
  return { title, stageId, setTitle, setStageId }
})
