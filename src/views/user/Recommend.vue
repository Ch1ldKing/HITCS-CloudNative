<template>
  <div class="recommend-container">
    <div class="header">
      <h2>智能推荐</h2>
      <p class="subtitle">告诉我您想要什么，我来为您推荐美食</p>
    </div>

    <!-- 输入区域 -->
    <div class="input-section">
      <el-input
        v-model="userInput"
        type="textarea"
        :rows="3"
        placeholder="例如：'我想吃辣的'、'今天想吃点清淡的'、'推荐一些下饭的菜'..."
        :maxlength="200"
        show-word-limit
        resize="none"
      />
      <div class="input-tips">
        <el-tag size="small" type="info" class="tip-tag">提示：</el-tag>
        <span class="tip-text">您可以描述口味偏好、心情、场合等，AI会为您推荐合适的菜品</span>
      </div>
      <el-button 
        type="primary" 
        :loading="loading"
        :disabled="!userInput.trim()"
        @click="handleGetRecommendations"
      >
        <el-icon><Food /></el-icon>
        开始推荐
      </el-button>
    </div>

    <!-- 推荐结果 -->
    <div v-if="recommendations.length > 0" class="recommendations-section">
      <h3>为您推荐</h3>
      <div class="dishes-grid">
        <el-card 
          v-for="dish in recommendations" 
          :key="dish.id" 
          class="dish-card"
          @click="showDishDetails(dish)"
        >
          <div class="dish-image">
            <el-image 
              :src="dish.image || 'https://via.placeholder.com/200x150'" 
              fit="cover"
            >
              <template #error>
                <div class="image-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="dish-info">
            <h4 class="dish-name">{{ dish.title }}</h4>
            <div class="dish-rating">
              <el-rate
                :model-value="averageRatings[dish.id] || 0"
                disabled
                show-score
                text-color="#ff9900"
              />
              <span class="rating-count">({{ (dishReviews[dish.id] || []).length }}条评价)</span>
            </div>
            <div class="dish-price">¥{{ dish.daily_price.toFixed(2) }}</div>
            <div class="dish-tags">
              <el-tag 
                v-for="tag in dish.tags || []" 
                :key="tag"
                size="small"
                class="dish-tag"
              >
                {{ tag }}
              </el-tag>
            </div>
            <div class="dish-inventory">
              <el-tag type="info" size="small">库存: {{ dish.inventory }}</el-tag>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-else-if="loading" class="loading-section">
      <el-skeleton :rows="3" animated />
      <p class="loading-text">正在为您精心挑选美食...</p>
    </div>

    <!-- 空状态 -->
    <div v-else-if="hasSearched" class="empty-section">
      <el-empty description="暂无推荐，请尝试其他描述" />
    </div>

    <!-- 菜品详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentDish?.name"
      width="50%"
    >
      <div v-if="currentDish" class="dish-details">
        <div class="dish-header">
          <el-image 
            :src="currentDish.image || 'https://via.placeholder.com/400x300'" 
            fit="cover"
            class="dish-detail-image"
          >
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          <div class="dish-detail-info">
            <div class="detail-item">
              <span class="label">价格：</span>
              <span class="price">¥{{ currentDish.daily_price?.toFixed(2) || '0.00' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">评分：</span>
              <el-rate
                :model-value="averageRatings[currentDish.id] || 0"
                disabled
                show-score
                text-color="#ff9900"
              />
            </div>
          </div>
        </div>

        <!-- 评价列表 -->
        <div class="reviews-section">
          <h3>用户评价 ({{ (dishReviews[currentDish?.id] || []).length }})</h3>
          <div v-if="(dishReviews[currentDish?.id] || []).length > 0" class="reviews-list">
            <div v-for="review in (dishReviews[currentDish?.id] || [])" :key="review.id" class="review-item">
              <div class="review-header">
                <el-rate
                  :model-value="review.rating"
                  disabled
                  size="small"
                />
                <span class="review-time">{{ formatDate(review.created_at) }}</span>
              </div>
              <div class="review-content">{{ review.comment }}</div>
            </div>
          </div>
          <div v-else class="no-reviews">
            <p>暂无评价</p>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getRecommendations as getRecommendationsApi } from '../../api/recommendations'
import { getDishReviews } from '../../api/reviews'
import { getDishDetail } from '../../api/dishes'

const userInput = ref('')
const loading = ref(false)
const hasSearched = ref(false)
const recommendations = ref([])
const dialogVisible = ref(false)
const currentDish = ref(null)
const orderQuantity = ref(1)
const dishReviews = ref({})
const averageRatings = ref({})

// 获取推荐
const handleGetRecommendations = async () => {
  if (!userInput.value.trim()) {
    ElMessage.warning('请输入您的需求')
    return
  }

  loading.value = true
  hasSearched.value = true
  try {
    const data = await getRecommendationsApi(userInput.value)
    recommendations.value = data
    // 为每个推荐菜品加载评价数据
    await Promise.all(data.map(async (dish) => {
      try {
        const reviewData = await getDishReviews(dish.id)
        dishReviews.value[dish.id] = reviewData.reviews || []
        averageRatings.value[dish.id] = reviewData.average_ranking || 0
      } catch (error) {
        console.error(`获取菜品 ${dish.id} 的评价失败:`, error)
        dishReviews.value[dish.id] = []
        averageRatings.value[dish.id] = 0
      }
    }))
    if (data.length === 0) {
      ElMessage.info('没有找到完全匹配的菜品，请尝试其他描述')
    }
  } catch (error) {
    ElMessage.error('获取推荐失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 显示菜品详情
const showDishDetails = async (dish) => {
  try {
    const detail = await getDishDetail(dish.id)
    currentDish.value = detail
    orderQuantity.value = 1
    dialogVisible.value = true
  } catch (error) {
    console.error('获取菜品详情失败:', error)
    ElMessage.error('获取菜品详情失败')
  }
}

// 格式化日期
const formatDate = (date) => {
  return new Date(date).toLocaleString()
}
</script>

<style scoped>
.recommend-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  color: #909399;
  font-size: 16px;
}

.input-section {
  max-width: 600px;
  margin: 0 auto 40px;
  text-align: center;
}

.input-tips {
  margin: 12px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.tip-text {
  color: #909399;
  font-size: 14px;
}

.recommendations-section {
  margin-top: 40px;
}

.recommendations-section h3 {
  margin-bottom: 20px;
  color: #303133;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.dish-card {
  cursor: pointer;
  transition: all 0.3s;
}

.dish-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.dish-image {
  height: 200px;
  overflow: hidden;
}

.dish-image .el-image {
  width: 100%;
  height: 100%;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 24px;
}

.dish-info {
  padding: 15px;
}

.dish-name {
  margin: 0 0 10px;
  font-size: 18px;
  color: #303133;
}

.dish-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.rating-count {
  color: #909399;
  font-size: 14px;
}

.dish-price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
}

.dish-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.dish-tag {
  margin-right: 0;
}

.loading-section {
  text-align: center;
  padding: 40px;
}

.loading-text {
  margin-top: 20px;
  color: #909399;
}

.empty-section {
  padding: 40px;
}

.dish-details {
  padding: 20px;
}

.dish-header {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.dish-detail-image {
  width: 300px;
  height: 225px;
  border-radius: 8px;
}

.dish-detail-info {
  flex: 1;
}

.detail-item {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.detail-item .label {
  font-weight: bold;
  margin-right: 8px;
  min-width: 60px;
}

.detail-item .price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-tag {
  margin-right: 0;
}

.reviews-section {
  margin-top: 30px;
}

.reviews-section h3 {
  margin-bottom: 20px;
  color: #303133;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-item {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.review-time {
  color: #909399;
  font-size: 14px;
}

.review-content {
  color: #606266;
  line-height: 1.6;
}

.no-reviews {
  text-align: center;
  color: #909399;
}
</style> 