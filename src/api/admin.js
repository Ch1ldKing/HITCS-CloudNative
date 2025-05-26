import api from './http'
import { mockDishes, mockOrders, mockReviews, mockDelay, mockResponse, mockError } from '../mock/admin'

// 获取所有菜品
export const getAllDishes = async () => {
  await mockDelay()
  return mockResponse(mockDishes)
}

// 添加菜品
export const addDish = async (dishData) => {
  await mockDelay()
  const newDish = {
    id: mockDishes.length + 1,
    ...dishData
  }
  mockDishes.push(newDish)
  return mockResponse(newDish)
}

// 删除菜品
export const deleteDish = async (id) => {
  await mockDelay()
  const index = mockDishes.findIndex(dish => dish.id === id)
  if (index === -1) {
    return mockError('菜品不存在')
  }
  mockDishes.splice(index, 1)
  return mockResponse({ id })
}

// 获取所有未审核的评价
export const getPendingReviews = async () => {
  await mockDelay()
  return mockResponse(mockReviews)
}

// 审核通过评价
export const approveReview = async (id) => {
  await mockDelay()
  const review = mockReviews.find(r => r.id === id)
  if (!review) {
    return mockError('评价不存在')
  }
  review.status = 'approved'
  return mockResponse(review)
}

// 获取所有订单
export const getUserOrders = async () => {
  await mockDelay()
  return mockResponse(mockOrders)
}

// 更新订单状态
export const updateOrderStatus = async (orderId, status) => {
  await mockDelay()
  const order = mockOrders.find(o => o.id === orderId)
  if (!order) {
    return mockError('订单不存在')
  }
  order.status = status
  return mockResponse(order)
} 

