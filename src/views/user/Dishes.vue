<template>
  <div class="dishes-container">
    <!-- 菜品列表 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="dish in dishes" :key="dish.id">
        <el-card class="dish-card" :body-style="{ padding: '0px' }">
          <div class="dish-image">
            <el-image :src="dish.image_url || 'https://via.placeholder.com/300x200'" fit="cover" />
          </div>
          <div class="dish-info">
            <h3>{{ dish.title }}</h3>
            <p class="price">¥{{ dish.daily_price }}</p>
            <p class="inventory">库存: {{ dish.inventory }}</p>
            <el-button type="primary" @click="showDishDetail(dish)">查看详情</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 菜品详情对话框 -->
    <el-dialog v-model="dialogVisible" title="菜品详情" width="50%">
      <div v-if="currentDish" class="dish-detail">
        <el-image :src="currentDish.image_url || 'https://via.placeholder.com/300x200'" fit="cover" />
        <div class="detail-info">
          <h2>{{ currentDish.title }}</h2>
          <p class="price">¥{{ currentDish.daily_price }}</p>
          <p class="inventory">库存: {{ currentDish.inventory }}</p>
          <div class="quantity-selector">
            <el-input-number v-model="orderQuantity" :min="1" :max="currentDish.inventory" />
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="addToCart">加入购物车</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 购物车悬浮按钮 -->
    <div class="cart-button" @click="showCart">
      <el-badge :value="cartItemCount" :hidden="cartItemCount === 0">
        <el-button type="primary" circle>
          <el-icon><ShoppingCart /></el-icon>
        </el-button>
      </el-badge>
    </div>

    <!-- 购物车对话框 -->
    <el-dialog v-model="cartVisible" title="购物车" width="50%">
      <div v-if="cartItems.length > 0">
        <el-table :data="cartItems" style="width: 100%">
          <el-table-column prop="title" label="菜品名称" />
          <el-table-column prop="price" label="单价">
            <template #default="scope">
              ¥{{ scope.row.price }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="150">
            <template #default="scope">
              <el-input-number 
                v-model="scope.row.quantity" 
                :min="1" 
                :max="scope.row.inventory"
                @change="updateCartItem(scope.row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button type="danger" link @click="removeFromCart(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="cart-footer">
          <div class="total">总计: ¥{{ totalPrice }}</div>
          <el-button type="primary" @click="showCheckout">去结算</el-button>
        </div>
      </div>
      <div v-else class="empty-cart">购物车是空的</div>
    </el-dialog>

    <!-- 结算对话框 -->
    <el-dialog v-model="checkoutVisible" title="确认订单" width="50%">
      <div v-if="addresses.length > 0">
        <el-form label-width="100px">
          <el-form-item label="选择地址">
            <el-select v-model="selectedAddress" placeholder="请选择收货地址">
              <el-option
                v-for="address in addresses"
                :key="address.id"
                :label="`${address.recipient_name} - ${address.detailed_address}`"
                :value="address.id"
              />
            </el-select>
            <el-button type="primary" link @click="goToAddresses">
              管理地址
            </el-button>
          </el-form-item>
          <el-form-item label="订单明细">
            <el-table :data="cartItems" style="width: 100%">
              <el-table-column prop="title" label="菜品名称" />
              <el-table-column prop="price" label="单价">
                <template #default="scope">
                  ¥{{ scope.row.price }}
                </template>
              </el-table-column>
              <el-table-column prop="quantity" label="数量" width="100" />
            </el-table>
            <div class="order-total">总计: ¥{{ totalPrice }}</div>
          </el-form-item>
        </el-form>
      </div>
      <div v-else class="no-address">
        <p>您还没有添加收货地址</p>
        <el-button type="primary" @click="goToAddresses">去添加地址</el-button>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="checkoutVisible = false">取消</el-button>
          <el-button v-if="addresses.length > 0" type="primary" @click="submitOrder" :loading="submitting">
            提交订单
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'
import { getAllDishes, getDishDetail } from '../../api/dishes'
import { getUserAddresses } from '../../api/addresses'
import { createOrder } from '../../api/orders'
import { useAuthStore } from '../../store/auth'

const router = useRouter()
const dishes = ref([])
const dialogVisible = ref(false)
const cartVisible = ref(false)
const checkoutVisible = ref(false)
const currentDish = ref(null)
const orderQuantity = ref(1)
const cartItems = ref([])
const addresses = ref([])
const selectedAddress = ref('')
const submitting = ref(false)
const authStore = useAuthStore()

// 计算购物车商品总数
const cartItemCount = computed(() => {
  return cartItems.value.reduce((total, item) => total + item.quantity, 0)
})

// 计算总价
const totalPrice = computed(() => {
  return cartItems.value.reduce((total, item) => total + item.price * item.quantity, 0)
})

// 加载菜品列表
const loadDishes = async () => {
  try {
    const data = await getAllDishes()
    dishes.value = data
  } catch (error) {
    ElMessage.error('获取菜品列表失败')
  }
}

// 加载地址列表
const loadAddresses = async () => {
  try {
    const userId = authStore.userId
    const data = await getUserAddresses(userId)
    addresses.value = data
  } catch (error) {
    ElMessage.error('获取地址列表失败')
  }
}

// 显示菜品详情
const showDishDetail = async (dish) => {
  try {
    const detail = await getDishDetail(dish.id)
    currentDish.value = detail
    orderQuantity.value = 1
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取菜品详情失败')
  }
}

// 添加到购物车
const addToCart = () => {
  const existingItem = cartItems.value.find(item => item.id === currentDish.value.id)
  if (existingItem) {
    existingItem.quantity += orderQuantity.value
  } else {
    cartItems.value.push({
      id: currentDish.value.id,
      title: currentDish.value.title,
      price: currentDish.value.daily_price,
      quantity: orderQuantity.value,
      inventory: currentDish.value.inventory
    })
  }
  dialogVisible.value = false
  ElMessage.success('已添加到购物车')
}

// 更新购物车商品数量
const updateCartItem = (item) => {
  const index = cartItems.value.findIndex(i => i.id === item.id)
  if (index !== -1) {
    cartItems.value[index] = { ...item }
  }
}

// 从购物车移除商品
const removeFromCart = (item) => {
  const index = cartItems.value.findIndex(i => i.id === item.id)
  if (index !== -1) {
    cartItems.value.splice(index, 1)
  }
}

// 显示购物车
const showCart = () => {
  cartVisible.value = true
}

// 显示结算页面
const showCheckout = () => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车是空的')
    return
  }
  loadAddresses()
  checkoutVisible.value = true
  cartVisible.value = false
}

// 跳转到地址管理
const goToAddresses = () => {
  router.push('/addresses')
}

// 提交订单
const submitOrder = async () => {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }

  submitting.value = true
  try {
    const orderData = {
      customer_id: authStore.userId,
      address_id: selectedAddress.value,
      items: cartItems.value.map(item => ({
        dish_id: item.id,
        quantity: item.quantity
      }))
    }
    await createOrder(orderData)
    ElMessage.success('订单提交成功')
    cartItems.value = []
    checkoutVisible.value = false
  } catch (error) {
    ElMessage.error('订单提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadDishes()
})
</script>

<style scoped>
.dishes-container {
  padding: 20px;
}

.dish-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.dish-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.dish-image {
  height: 200px;
  overflow: hidden;
}

.dish-info {
  padding: 15px;
}

.dish-info h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
  margin: 10px 0;
}

.inventory {
  color: #909399;
  margin: 10px 0;
}

.dish-detail {
  display: flex;
  gap: 20px;
}

.detail-info {
  flex: 1;
}

.quantity-selector {
  margin-top: 20px;
}

.cart-button {
  position: fixed;
  right: 30px;
  bottom: 30px;
  z-index: 1000;
}

.cart-footer {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.empty-cart {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.no-address {
  text-align: center;
  padding: 40px;
}

.order-total {
  margin-top: 20px;
  text-align: right;
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
</style> 