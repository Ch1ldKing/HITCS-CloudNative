<template>
  <div class="reviews-management">
    <div class="page-header">
      <h2>评价管理</h2>
      <div class="header-operations">
        <el-select v-model="statusFilter" placeholder="评价状态" @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
      </div>
    </div>

    <!-- 评价列表 -->
    <el-table :data="filteredReviews" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="dish_title" label="菜品" />
      <el-table-column prop="rating" label="评分" width="120">
        <template #default="scope">
          <el-rate
            v-model="scope.row.rating"
            disabled
            show-score
            text-color="#ff9900"
          />
        </template>
      </el-table-column>
      <el-table-column prop="comment" label="评价内容" show-overflow-tooltip />
      <el-table-column prop="created_at" label="评价时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.created_at) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'pending'"
            type="success"
            link
            @click="handleApprove(scope.row)"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.status === 'pending'"
            type="danger"
            link
            @click="handleReject(scope.row)"
          >
            拒绝
          </el-button>
          <el-button
            type="primary"
            link
            @click="showReviewDetail(scope.row)"
          >
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 评价详情对话框 -->
    <el-dialog
      v-model="reviewDetailVisible"
      title="评价详情"
      width="500px"
    >
      <div v-if="currentReview" class="review-detail">
        <div class="detail-item">
          <span class="label">菜品：</span>
          <span>{{ currentReview.dish_title }}</span>
        </div>
        <div class="detail-item">
          <span class="label">评分：</span>
          <el-rate
            v-model="currentReview.rating"
            disabled
            show-score
            text-color="#ff9900"
          />
        </div>
        <div class="detail-item">
          <span class="label">评价内容：</span>
          <div class="comment-content">{{ currentReview.comment }}</div>
        </div>
        <div class="detail-item">
          <span class="label">评价时间：</span>
          <span>{{ formatDate(currentReview.created_at) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">状态：</span>
          <el-tag :type="getStatusType(currentReview.status)">
            {{ getStatusText(currentReview.status) }}
          </el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingReviews, approveReview } from '../../api/admin'

// 状态变量
const reviews = ref([])
const loading = ref(false)
const statusFilter = ref('')
const reviewDetailVisible = ref(false)
const currentReview = ref(null)

// 获取评价列表
const fetchReviews = async () => {
  loading.value = true
  try {
    const data = await getPendingReviews()
    reviews.value = data
  } catch (error) {
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

// 过滤评价
const filteredReviews = computed(() => {
  if (!statusFilter.value) return reviews.value
  return reviews.value.filter(review => 
    review.status === statusFilter.value
  )
})

// 显示评价详情
const showReviewDetail = (review) => {
  currentReview.value = review
  reviewDetailVisible.value = true
}

// 处理通过评价
const handleApprove = async (review) => {
  try {
    await ElMessageBox.confirm('确定要通过这条评价吗？', '提示', {
      type: 'warning'
    })
    await approveReview(review.id)
    ElMessage.success('评价已通过')
    await fetchReviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 处理拒绝评价
const handleReject = async (review) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这条评价吗？', '提示', {
      type: 'warning'
    })
    // TODO: 实现拒绝评价的API调用
    ElMessage.success('评价已拒绝')
    await fetchReviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 搜索处理
const handleSearch = () => {
  // 搜索逻辑已通过计算属性实现
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const texts = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝'
  }
  return texts[status] || status
}

onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
.reviews-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.header-operations {
  display: flex;
  gap: 10px;
}

.review-detail {
  padding: 20px;
}

.detail-item {
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
}

.detail-item .label {
  font-weight: bold;
  margin-right: 10px;
  min-width: 80px;
}

.comment-content {
  flex: 1;
  white-space: pre-wrap;
  line-height: 1.5;
}
</style> 