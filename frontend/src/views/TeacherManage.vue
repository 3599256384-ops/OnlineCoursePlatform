<template>
  <div class="teacher-manage">
    <h2>教师课程管理</h2>
    <div class="item" v-for="item in courseList" :key="item.id">
      <h3>{{item.name}}</h3>
      <p>课件数量：{{item.fileCount}}</p>
      <button>上传课件</button>
      <button>编辑课程</button>
    </div>
    <button @click="$router.push('/course')">返回</button>
  </div>
</template>
<script setup>
import { ref } from 'vue'
const courseList = ref([
  {id:1,name:"Java面向对象",fileCount:3},
  {id:2,name:"软件工程",fileCount:2}
])
</script>
<style scoped>
.item{border:1px solid #ccc;padding:12px;margin:8px 0;border-radius:6px;}
button{margin:4px;}
</style>