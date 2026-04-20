import { grantReward } from '@/modules/reward/api.js'

const REWARD_CONFIG = {
  query: { points: 10, event: 'query' },
  pronunciation: { points: 20, event: 'pronunciation' },
  favorite: { points: 5, event: 'favorite' },
  picture_book: { points: 50, event: 'picture_book' },
  daily_login: { points: 5, event: 'daily_login' },
  srs_review: { points: 15, event: 'srs_review' },
  batch_import: { points: 30, event: 'batch_import' }
}

export async function grantUserReward(type, eventId) {
  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (!userInfoStr) return null
    
    const userInfo = JSON.parse(userInfoStr)
    if (!userInfo || !userInfo.id) return null
    
    const config = REWARD_CONFIG[type]
    if (!config) return null
    
    const res = await grantReward(
      userInfo.id,
      config.event,
      eventId || `${type}_${Date.now()}`,
      config.points
    )
    
    return res
  } catch (e) {
    console.error('发放奖励失败:', e)
    return null
  }
}

export function refreshPoints() {
  window.dispatchEvent(new CustomEvent('refresh-points'))
}
