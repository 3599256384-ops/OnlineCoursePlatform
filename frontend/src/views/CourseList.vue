<template>
  <div class="course-list">
    <h2>可选课程</h2>
    <div class="item" v-for="item in courseList" :key="item.id">
      <h3>{{item.name}}</h3>
      <p>授课老师：{{item.teacher}}</p>
      <button @click="goDetail(item.id)">查看详情</button>
    </div>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const courseList = ref([
  {id:1,name:"Java面向对象",teacher:"张老师"},
  {id:2,name:"软件工程",teacher:"李老师"}
])
const goDetail = (id)=>{
  router.push('/detail/'+id)
}
</script>
<style scoped>
.item{border:1px solid #ccc;padding:12px;margin:8px 0;border-radius:6px;}
</style>