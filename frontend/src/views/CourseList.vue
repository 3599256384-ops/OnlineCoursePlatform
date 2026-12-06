<template>
  <Nav />
  <div class="container">
    <h2>可选课程</h2>
    <div v-if="loading">加载中...</div>
    <div v-if="errMsg" class="err">{{ errMsg }}</div>
    <div v-if="list.length === 0 && !loading" class="empty">暂无课程</div>
    <div class="card" v-for="item in list" :key="item.courseId">
      <h3>{{ item.courseName }}</h3>
      <p>授课教师：{{ item.teacherName }}</p>
      <p>余量：{{ item.remainNum }} / {{ item.maxNum }}</p>
      <button @click="$router.push('/detail/' + item.courseId)">查看详情</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Nav from '../components/Nav.vue'
import { getCourseList } from '../api/course'

const list = ref([])
const loading = ref(false)
const errMsg = ref('')

const loadList = async () => {
  loading.value = true
  try {
    const res = await getCourseList()
    list.value = res.data
  } catch (e) {
    errMsg.value = '课程列表加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadList()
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
  padding: 16px;
  margin-bottom: 12px;
}
.err {
  color: red;
}
.empty {
  color: #666;
}
button {
  padding: 6px 12px;
  cursor: pointer;
}
</style>