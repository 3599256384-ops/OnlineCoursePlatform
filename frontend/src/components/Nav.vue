<template>
  <nav class="nav">
    <div class="container">
      <div class="logo">在线课程平台</div>
      <div class="links">
        <router-link to="/courseList">课程列表</router-link>
        <router-link to="/teacher">教师管理</router-link>
        <button @click="logoutClick">退出登录</button>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
const logoutClick = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>

<style scoped>
.nav {
  background: #222;
  color: #fff;
  padding: 12px 0;
}
.container {
  width: 1100px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.links a {
  color: #fff;
  margin: 0 10px;
  text-decoration: none;
}
button {
  padding: 4px 8px;
  cursor: pointer;
}
</style>