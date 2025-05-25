<template>
  <div class="reviews-container">
    <div class="header">
      <h2>评价管理</h2>
    </div>

    <el-table :data="reviews" style="width: 100%">
      <el-table-column prop="id" label="ID" width="100" />
      <el-table-column prop="dish_title" label="菜品名称" />
      <el-table-column prop="rating" label="评分" width="100">
        <template #default="scope">
          <el-rate v-model="scope.row.rating" disabled />
        </template>
      </el-table-column>
      <el-table-column prop="comment" label="评价内容" show-overflow-tooltip />
      <el-table-column prop="created_at" label="评价时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.created_at) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button 
            type="success" 
            link 
            @click="handleApprove(scope.row)"
            :disabled="scope.row.is_approved"
          >
            {{ scope.row.is_approved ? '已审核' : '通过' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPendingReviews, approveReview } from '../../api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const reviews = ref([])

const loadReviews = async () => {
  try {
    const data = await getPendingReviews()
    reviews.value = data
  } catch (error) {
    ElMessage.error('获取评价列表失败')
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString()
}

const handleApprove = async (review) => {
  try {
    await ElMessageBox.confirm('确定要通过这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveReview(review.id)
    ElMessage.success('审核通过成功')
    loadReviews()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('审核失败')
    }
  }
}

onMounted(() => {
  loadReviews()
})
</script>

<style scoped>
.reviews-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
}
</style> 