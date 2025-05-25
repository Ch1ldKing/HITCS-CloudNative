import api from './http'

// 获取所有菜品
export const getAllDishes = async () => {
  const response = await api.get('/dish/all')
  return response.data
}

// 添加菜品
export const addDish = async (dishData) => {
  const response = await api.post('/admin/dish/add', dishData)
  return response.data
}

// 删除菜品
export const deleteDish = async (id) => {
  const response = await api.delete(`/dish/${id}`)
  return response.data
}

// 获取所有未审核的评价
export const getPendingReviews = async () => {
  const response = await api.get('/admin/reviews/pending')
  return response.data
}

// 审核通过评价
export const approveReview = async (id) => {
  const response = await api.put(`/admin/reviews/${id}/approve`)
  return response.data
}

// 获取所有订单
export const getUserOrders = async () => {
  const response = await api.get('/admin/orders')
  return response.data
}

// 更新订单状态
export const updateOrderStatus = async (orderId, status) => {
  const response = await api.post(`/admin/orders/${orderId}/status`, { status })
  return response.data
} 

