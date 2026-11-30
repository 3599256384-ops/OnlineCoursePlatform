<script setup>
// 课程详情页：按路由参数 :id 拉取课程详情、课件、作业
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getCourseDetail } from '../api/course'

const route = useRoute()
const detail = ref(null)
const error = ref('')

onMounted(async () => {
  try {
    detail.value = await getCourseDetail(route.params.id)
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <div v-if="detail">
    <h2>{{ detail.course.courseName }}</h2>
    <p>{{ detail.course.intro }}</p>

    <h3>课件</h3>
    <ul>
      <li v-for="w in detail.coursewares" :key="w.wareId">
        {{ w.fileName }}（{{ w.uploadTime }}）
      </li>
      <li v-if="!detail.coursewares.length">暂无课件</li>
    </ul>

    <h3>作业</h3>
    <ul>
      <li v-for="a in detail.assignments" :key="a.assignmentId">
        {{ a.title }}　截止 {{ a.deadline }}　状态：{{ a.status }}
      </li>
      <li v-if="!detail.assignments.length">暂无作业</li>
    </ul>
  </div>
  <p v-if="error" class="error">{{ error }}</p>
</template>

<style scoped>
.error {
  color: #c0392b;
}
</style>
