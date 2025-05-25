<template>
  <div class="home-container">
    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <template #header>
        <div class="card-header">
          <h2>欢迎回来</h2>
        </div>
      </template>
      <div class="user-info">
        <el-avatar :size="64" icon="UserFilled" />
        <div class="info-content">
          <h3>{{ userInfo.nickname || '用户' }}</h3>
          <p>用户ID: {{ userInfo.userId }}</p>
        </div>
      </div>
    </el-card>

    <!-- 功能导航卡片 -->
    <el-row :gutter="20" class="feature-cards">
      <el-col :span="8">
        <el-card class="feature-card" @click="$router.push('/dishes')">
          <el-icon :size="32"><Food /></el-icon>
          <h3>浏览菜品</h3>
          <p>查看所有可用菜品</p>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="feature-card" @click="$router.push('/orders')">
          <el-icon :size="32"><List /></el-icon>
          <h3>我的订单</h3>
          <p>查看订单历史</p>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="feature-card" @click="$router.push('/addresses')">
          <el-icon :size="32"><Location /></el-icon>
          <h3>地址管理</h3>
          <p>管理收货地址</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近订单 -->
    <el-card class="recent-orders">
      <template #header>
        <div class="card-header">
          <h2>最近订单</h2>
          <el-button type="primary" link @click="$router.push('/orders')">
            查看全部
          </el-button>
        </div>
      </template>
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="id" label="订单号" width="180" />
        <el-table-column prop="created_at" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column prop="total_price" label="总价">
          <template #default="scope">
            ¥{{ scope.row.total_price }}
          </template>
        </el-table-column>
        <el-table-column prop="is_paid" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.is_paid ? 'success' : 'warning'">
              {{ scope.row.is_paid ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '../../store/auth'
import { getUserOrders } from '../../api/orders'
import { ElMessage } from 'element-plus'
import { Food, List, Location } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const recentOrders = ref([])

// 用户信息
const userInfo = ref({
  userId: authStore.userId,
  nickname: '用户' // 这里可以根据需要从后端获取用户昵称
})

// 加载最近订单
const loadRecentOrders = async () => {
  try {
    const userId = authStore.userId
    const orders = await getUserOrders(userId)
    console.log(orders)
    recentOrders.value = orders.slice(0, 5) // 只显示最近5条订单
  } catch (error) {
    ElMessage.error('获取订单信息失败')
  }
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString()
}

// 获取订单状态类型
const getStatusType = (status) => {
  const statusMap = {
    'pending': 'warning',
    'completed': 'success',
    'cancelled': 'info'
  }
  return statusMap[status] || 'info'
}

// 获取订单状态文本
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusMap[status] || status
}

onMounted(() => {
  loadRecentOrders()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.user-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.info-content h3 {
  margin: 0 0 8px 0;
  color: #303133;
}

.info-content p {
  margin: 0;
  color: #909399;
}

.feature-cards {
  margin-bottom: 20px;
}

.feature-card {
  text-align: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.feature-card .el-icon {
  color: #409EFF;
  margin-bottom: 10px;
}

.feature-card h3 {
  margin: 10px 0;
  color: #303133;
}

.feature-card p {
  margin: 0;
  color: #909399;
}

.recent-orders {
  margin-bottom: 20px;
}

:deep(.el-card__header) {
  padding: 15px 20px;
}

:deep(.el-table) {
  margin-top: 10px;
}
</style> 