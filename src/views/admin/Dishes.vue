<template>
  <div class="dishes-container">
    <div class="header">
      <h2>菜品管理</h2>
      <el-button type="primary" @click="showAddDialog">添加菜品</el-button>
    </div>

    <el-table :data="dishes" style="width: 100%">
      <el-table-column prop="id" label="ID" width="100" />
      <el-table-column prop="title" label="菜品名称" />
      <el-table-column prop="daily_price" label="价格">
        <template #default="scope">
          ¥{{ scope.row.daily_price }}
        </template>
      </el-table-column>
      <el-table-column prop="inventory" label="库存" width="100" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" link @click="handleEdit(scope.row)">
            编辑
          </el-button>
          <el-button type="danger" link @click="handleDelete(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑菜品对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '编辑菜品' : '添加菜品'" 
      width="50%"
    >
      <el-form :model="dishForm" :rules="rules" ref="dishFormRef" label-width="100px">
        <el-form-item label="菜品名称" prop="title">
          <el-input v-model="dishForm.title" />
        </el-form-item>
        <el-form-item label="价格" prop="daily_price">
          <el-input-number 
            v-model="dishForm.daily_price" 
            :precision="2" 
            :step="0.1" 
            :min="0"
          />
        </el-form-item>
        <el-form-item label="库存" prop="inventory">
          <el-input-number 
            v-model="dishForm.inventory" 
            :min="0" 
            :precision="0"
          />
        </el-form-item>
        <el-form-item label="图片" prop="image_url">
          <el-input v-model="dishForm.image_url" placeholder="请输入图片URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllDishes, addDish, deleteDish } from '../../api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const dishes = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const dishFormRef = ref(null)

const dishForm = ref({
  title: '',
  daily_price: 0,
  inventory: 0,
  image_url: ''
})

const rules = {
  title: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  daily_price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  inventory: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const loadDishes = async () => {
  try {
    const data = await getAllDishes()
    dishes.value = data
  } catch (error) {
    ElMessage.error('获取菜品列表失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  dishForm.value = {
    title: '',
    daily_price: 0,
    inventory: 0,
    image_url: ''
  }
  dialogVisible.value = true
}

const handleEdit = (dish) => {
  isEdit.value = true
  dishForm.value = { ...dish }
  dialogVisible.value = true
}

const handleDelete = async (dish) => {
  try {
    await ElMessageBox.confirm('确定要删除这个菜品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDish(dish.id)
    ElMessage.success('删除成功')
    loadDishes()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!dishFormRef.value) return

  await dishFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await addDish(dishForm.value)
        ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
        dialogVisible.value = false
        loadDishes()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  loadDishes()
})
</script>

<style scoped>
.dishes-container {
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