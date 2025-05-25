<template>
  <div class="orders-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <div class="header-operations">
            <el-input
              v-model="searchQuery"
              placeholder="搜索订单号"
              class="search-input"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="statusFilter" placeholder="订单状态" @change="handleSearch">
              <el-option label="全部" value="" />
              <el-option label="待付款" value="pending" />
              <el-option label="待发货" value="paid" />
              <el-option label="已发货" value="shipped" />
              <el-option label="已完成" value="completed" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="orders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额">
          <template #default="scope">
            ¥{{ scope.row.totalAmount.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button
              size="small"
              @click="handleViewDetails(scope.row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.status === 'pending'"
              size="small"
              type="primary"
              @click="handlePay(scope.row)"
            >
              立即付款
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="订单详情"
      width="50%"
    >
      <div v-if="currentOrder" class="order-details">
        <div class="detail-item">
          <span class="label">订单号：</span>
          <span>{{ currentOrder.orderNo }}</span>
        </div>
        <div class="detail-item">
          <span class="label">下单时间：</span>
          <span>{{ formatDate(currentOrder.createTime) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">订单状态：</span>
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="label">订单金额：</span>
          <span>¥{{ currentOrder.totalAmount.toFixed(2) }}</span>
        </div>
        <!-- 订单商品列表 -->
        <el-table :data="currentOrder.items" style="width: 100%">
          <el-table-column prop="productName" label="商品名称" />
          <el-table-column prop="price" label="单价">
            <template #default="scope">
              ¥{{ scope.row.price.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" />
          <el-table-column label="小计">
            <template #default="scope">
              ¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button
                v-if="currentOrder.status === 'completed' && !scope.row.hasReview"
                size="small"
                type="primary"
                @click="handleReview(scope.row)"
              >
                评价
              </el-button>
              <el-tag v-else-if="scope.row.hasReview" type="success">已评价</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <!-- 评价表单对话框 -->
    <ReviewForm
      v-model:visible="showReviewForm"
      :order-entry-id="selectedOrderEntryId"
      @review-submitted="handleReviewSubmitted"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import ReviewForm from '@/components/ReviewForm.vue'

// 数据定义
const orders = ref([])
const loading = ref(false)
const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const currentOrder = ref(null)
const showReviewForm = ref(false)
const selectedOrderEntryId = ref(null)

// 获取订单列表
const fetchOrders = async () => {
  loading.value = true
  try {
    // TODO: 替换为实际的API调用
    const response = await fetch('/api/orders', {
      method: 'GET',
      params: {
        page: currentPage.value,
        pageSize: pageSize.value,
        search: searchQuery.value,
        status: statusFilter.value
      }
    })
    const data = await response.json()
    orders.value = data.items
    total.value = data.total
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

// 日期格式化
const formatDate = (date) => {
  return new Date(date).toLocaleString()
}

// 获取状态类型
const getStatusType = (status) => {
  const statusMap = {
    pending: 'warning',
    paid: 'primary',
    shipped: 'success',
    completed: 'success',
    cancelled: 'info'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    pending: '待付款',
    paid: '待发货',
    shipped: '已发货',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

// 查看订单详情
const handleViewDetails = (order) => {
  currentOrder.value = order
  dialogVisible.value = true
}

// 处理支付
const handlePay = async (order) => {
  try {
    // TODO: 实现支付逻辑
    ElMessage.success('跳转到支付页面')
  } catch (error) {
    ElMessage.error('支付失败')
  }
}

// 处理评价
const handleReview = (orderItem) => {
  selectedOrderEntryId.value = orderItem.id
  showReviewForm.value = true
}

// 处理评价提交
const handleReviewSubmitted = () => {
  // 更新订单项的评价状态
  if (currentOrder.value) {
    const item = currentOrder.value.items.find(item => item.id === selectedOrderEntryId.value)
    if (item) {
      item.hasReview = true
    }
  }
  ElMessage.success('评价提交成功')
}

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
  fetchOrders()
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchOrders()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchOrders()
}

// 初始化
onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-operations {
  display: flex;
  gap: 16px;
}

.search-input {
  width: 200px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.order-details {
  padding: 20px;
}

.detail-item {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.detail-item .label {
  font-weight: bold;
  margin-right: 8px;
  min-width: 80px;
}
</style> 