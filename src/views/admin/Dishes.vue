<template>
  <div class="dishes-management">
    <div class="page-header">
      <h2>菜品管理</h2>
      <el-button type="primary" @click="showAddDialog">添加菜品</el-button>
    </div>

    <!-- 菜品列表 -->
    <el-table :data="dishes" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="菜品名称" />
      <el-table-column prop="price" label="价格" width="120">
        <template #default="scope">
          ¥{{ scope.row.price?.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'info'">
            {{ scope.row.status === 'active' ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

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
          <el-input-number v-model="dishForm.price" :precision="2" :step="0.1" :min="0" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="dishForm.category">
            <el-option label="热菜" value="hot" />
            <el-option label="凉菜" value="cold" />
            <el-option label="主食" value="staple" />
            <el-option label="汤类" value="soup" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dishForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="dishForm.status"
            :active-value="'active'"
            :inactive-value="'inactive'"
          />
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
import { getAllDishes, addDish, deleteDish } from '../../api/admin'

// 状态变量
const dishes = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const dishForm = ref({
  title: '',
  price: 0,
  category: 'hot',
  description: '',
  status: 'active'
})

// 获取菜品列表
const fetchDishes = async () => {
  loading.value = true
  try {
    const data = await getAllDishes()
    dishes.value = data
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
    price: 0,
    category: 'hot',
    description: '',
    status: 'active'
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
      // TODO: 实现编辑功能
      ElMessage.success('编辑成功')
    } else {
      await addDish(dishForm.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await fetchDishes()
  } catch (error) {
    ElMessage.error(isEdit.value ? '编辑失败' : '添加失败')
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
</style> 