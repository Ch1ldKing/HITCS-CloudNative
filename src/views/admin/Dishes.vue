<template>
  <div class="dishes-management">
    <div class="page-header">
      <h2>菜品管理</h2>
      <el-button type="primary" @click="showAddDialog">添加菜品</el-button>
    </div>

    <!-- 菜品列表 -->
    <el-table 
      :data="dishes" 
      style="width: 100%" 
      v-loading="loading"
      @row-click="handleRowClick"
    >
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="菜品名称" />
      <el-table-column prop="daily_price" label="价格" width="120">
        <template #default="scope">
          ¥{{ scope.row.daily_price?.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="inventory" label="库存" width="100" />
      <el-table-column prop="created_at" label="创建时间" width="180">
        <template #default="scope">
          {{ new Date(scope.row.created_at).toLocaleString() }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" link @click.stop="handleEdit(scope.row)">编辑</el-button>
          <el-button type="danger" link @click.stop="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 菜品详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="菜品详情"
      width="500px"
    >
      <div v-if="currentDish" class="dish-detail">
        <div class="detail-item">
          <span class="label">菜品名称：</span>
          <span>{{ currentDish.title }}</span>
        </div>
        <div class="detail-item">
          <span class="label">价格：</span>
          <span>¥{{ currentDish.daily_price?.toFixed(2) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">库存：</span>
          <span>{{ currentDish.inventory }}</span>
        </div>
        <div class="detail-item">
          <span class="label">创建时间：</span>
          <span>{{ new Date(currentDish.created_at).toLocaleString() }}</span>
        </div>
        <div class="detail-item">
          <span class="label">更新时间：</span>
          <span>{{ new Date(currentDish.updated_at).toLocaleString() }}</span>
        </div>
      </div>
    </el-dialog>

    <!-- 添加/编辑菜品对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜品' : '添加菜品'"
      width="500px"
    >
      <el-form :model="dishForm" label-width="80px">
        <el-form-item label="菜品名称">
          <el-input v-model="dishForm.title" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="dishForm.daily_price" :precision="2" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="dishForm.inventory" :min="0" :step="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllDishes, addDish, deleteDish, updateDish, getDishById } from '../../api/admin'

// 状态变量
const dishes = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const currentDish = ref(null)
const dishForm = ref({
  title: '',
  daily_price: 0,
  inventory: 0
})

// 获取菜品列表
const fetchDishes = async () => {
  loading.value = true
  try {
    const response = await getAllDishes()
    console.log(response)
    dishes.value = response // 直接使用返回的数组
  } catch (error) {
    ElMessage.error('获取菜品列表失败')
  } finally {
    loading.value = false
  }
}

// 显示添加对话框
const showAddDialog = () => {
  isEdit.value = false
  dishForm.value = {
    title: '',
    daily_price: 0,
    inventory: 0
  }
  dialogVisible.value = true
}

// 处理编辑
const handleEdit = (row) => {
  isEdit.value = true
  dishForm.value = { ...row }
  dialogVisible.value = true
}

// 处理删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个菜品吗？', '提示', {
      type: 'warning'
    })
    await deleteDish(row.id)
    ElMessage.success('删除成功')
    await fetchDishes()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      const response = await updateDish(dishForm.value.id, dishForm.value)
      ElMessage.success('编辑成功')
      dialogVisible.value = false
      await fetchDishes()
    } else {
      const response = await addDish(dishForm.value)
      ElMessage.success('添加成功')
      dialogVisible.value = false
      await fetchDishes()
    }
  } catch (error) {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
  }
}

// 处理行点击
const handleRowClick = async (row) => {
  try {
    const response = await getDishById(row.id)
    currentDish.value = response
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取菜品详情失败')
  }
}

onMounted(() => {
  fetchDishes()
})
</script>

<style scoped>
.dishes-management {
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dish-detail {
  padding: 20px;
}

.detail-item {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
}

.detail-item .label {
  font-weight: bold;
  width: 100px;
  color: #606266;
}

.detail-item span:not(.label) {
  color: #303133;
}
</style> 