<template>
  <div class="nav">
    <router-link to="/course">课程列表</router-link>
    <router-link to="/teacher">教师管理</router-link>
    <router-link to="/ware">课件查看</router-link>
  </div>
</template>

<script setup>
</script>

<style scoped>
.nav {
  background: #222;
  padding: 14px;
  display: flex;
  gap: 28px;
}
.nav a {
  color: #fff;
  text-decoration: none;
}
.nav a:hover {
  color: #42b983;
}
</style>