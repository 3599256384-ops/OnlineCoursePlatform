<template>
  <div class="ware">
    <h2>课件查看</h2>
    <div v-for="ware in wareList" :key="ware.id" class="ware-item">
      <p>📄 {{ware.title}}</p>
      <button>预览</button>
    </div>
    <button @click="$router.back()">返回上一页</button>
  </div>
</template>
<script setup>
import { ref } from 'vue'
const wareList = ref([
  {id:1,title:"第1章 类与对象.pdf"},
  {id:2,title:"第2章 继承与多态.pdf"}
])
</script>
<style scoped>
.ware{width:500px;margin:80px auto;}
.ware-item{padding:8px;border-bottom:1px solid #eee;}
</style>