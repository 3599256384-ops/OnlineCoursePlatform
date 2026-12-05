<template>
  <div class="detail">
    <h2>{{course.name}}</h2>
    <p>授课教师：{{course.teacher}}</p>
    <p>课程简介：{{course.desc}}</p>
    <button @click="selectCourse">选修这门课</button>
    <button @click="$router.push('/course')">返回课程列表</button>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
const course = ref({})
const courseAll = [
  {id:1,name:"Java面向对象",teacher:"张老师",desc:"学习类、继承、多态、接口等面向对象知识"},
  {id:2,name:"软件工程",teacher:"李老师",desc:"学习需求分析、UML建模、架构设计"}
]
onMounted(()=>{
  const id = route.params.id
  course.value = courseAll.find(item=>item.id == id)
})
const selectCourse = ()=>{
  alert("选课成功！（对接后端选课接口位置）")
}
</script>
<style scoped>
.detail{width:600px;margin:80px auto;}
button{margin:6px;padding:6px 12px;}
</style>