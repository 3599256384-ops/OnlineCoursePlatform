<script setup>
// 根组件：顶部导航 + 路由出口（RouterView 按当前路径渲染对应页面）
</script>

<template>
  <header class="nav">
    <span class="logo">在线课程学习平台</span>
    <nav>
      <RouterLink to="/courses">课程列表</RouterLink>
      <RouterLink to="/login">登录</RouterLink>
    </nav>
  </header>
  <main>
    <RouterView />
  </main>
</template>

<style scoped>
.nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 24px;
  border-bottom: 1px solid #eee;
}
.nav nav a {
  margin-left: 16px;
  text-decoration: none;
  color: #333;
}
main {
  padding: 24px;
}
</style>
