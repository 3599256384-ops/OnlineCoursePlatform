<template>
  <Nav />
  <div class="container">
    <div v-if="loading">加载中...</div>
    <div v-if="errMsg" class="err">{{ errMsg }}</div>
    <div v-if="info" class="card">
      <h2>{{ info.courseName }}</h2>
      <p>教师：{{ info.teacherName }}</p>
      <p>余量：{{ info.remainNum }} / {{ info.maxNum }}</p>
      <p>简介：{{ info.desc }}</p>
      <button @click="handleSelect">选课</button>
      <button @click="$router.push('/course')">返回列表</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Nav from '../components/Nav.vue'
import { getCourseDetail, selectCourse } from '../api/course'

const route = useRoute()
const info = ref(null)
const loading = ref(false)
const errMsg = ref('')

const loadDetail = async () => {
  loading.value = true
  try {
    const cid = route.params.courseId
    const res = await getCourseDetail(cid)
    info.value = res.data
  } catch (e) {
    errMsg.value = '课程详情加载失败'
  } finally {
    loading.value = false
  }
}

const handleSelect = async () => {
  const userId = localStorage.getItem('userId')
  const cid = route.params.courseId
  await selectCourse(cid, userId)
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 20px;
}
.card {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
}
.err {
  color: red;
}
button {
  margin: 6px;
  padding: 6px 12px;
  cursor: pointer;
}
</style>