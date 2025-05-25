import api from './http'

// 获取菜品推荐
export const getRecommendations = async (query) => {
  try {
    const response = await api.post('/consumer/recommendations', { 
      user_prompt: query 
    })
    return response.data
  } catch (error) {
    console.error('获取推荐失败:', error)
    throw error
  }
} 