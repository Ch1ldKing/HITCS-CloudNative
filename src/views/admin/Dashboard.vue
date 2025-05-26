<template>
  <div class="admin-dashboard">
    <el-container>
      <el-aside width="200px">
        <el-menu :default-active="activeMenu" class="admin-menu" router>
          <el-menu-item index="/admin/dashboard">
            <el-icon>
              <DataLine />
            </el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/dishes">
            <el-icon>
              <Food />
            </el-icon>
            <span>菜品管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon>
              <List />
            </el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/reviews">
            <el-icon>
              <ChatDotRound />
            </el-icon>
            <span>评价管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <router-view></router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { DataLine, Food, List, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.admin-dashboard {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
  color: #fff;
}

.admin-menu {
  border-right: none;
}

.el-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style> 