<script setup>
// 课程列表页：挂载时拉取课程列表，点“查看详情”进详情页
import { ref, onMounted } from 'vue'
import { listCourses } from '../api/course'

const courses = ref([])
const error = ref('')

onMounted(async () => {
  try {
    courses.value = await listCourses()
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <h2>课程列表</h2>
  <p v-if="error" class="error">{{ error }}</p>
  <table v-if="courses.length">
    <thead>
      <tr>
        <th>课程</th>
        <th>教师</th>
        <th>剩余名额</th>
        <th>操作</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="c in courses" :key="c.courseId">
        <td>{{ c.courseName }}</td>
        <td>{{ c.teacherName }}</td>
        <td>{{ c.remainNum }} / {{ c.maxNum }}</td>
        <td><RouterLink :to="`/courses/${c.courseId}`">查看详情</RouterLink></td>
      </tr>
    </tbody>
  </table>
  <p v-else>暂无课程</p>
</template>

<style scoped>
table {
  border-collapse: collapse;
  width: 100%;
}
th,
td {
  border: 1px solid #eee;
  padding: 8px;
}
.error {
  color: #c0392b;
}
</style>
