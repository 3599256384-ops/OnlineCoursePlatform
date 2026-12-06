<template>
  <div class="container">
    <div v-if="loading" class="tip">加载中...</div>
    <div v-else-if="error" class="tip error">获取课件失败</div>
    <div v-else-if="!courseware" class="tip">暂无课件</div>
    <div v-else class="card">
      <h2>{{ courseware.title }}</h2>
      <p>{{ courseware.content }}</p>
      <button @click="goBack">返回</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseware } from '../api/course'

const route = useRoute()
const router = useRouter()
const courseware = ref(null)
const loading = ref(true)
const error = ref(false)

const loadData = async () => {
  const courseId = route.params.courseId
  console.log('课件页面 courseId：', courseId)
  loading.value = true
  error.value = false
  try {
    const res = await getCourseware(courseId)
    courseware.value = res.data
  } catch (err) {
    console.error(err)
    error.value = true
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/courseList')
}

onMounted(() => loadData())
</script>

<style scoped>
.container {
  width: 1100px;
  margin: 30px auto;
  padding: 0 12px;
}
.tip {
  text-align: center;
  padding: 40px;
  font-size: 18px;
}
.error {
  color: red;
}
.card {
  padding: 30px;
  border: 1px solid #eee;
  border-radius: 10px;
}
button {
  margin-top: 20px;
  padding: 6px 12px;
  cursor: pointer;
}
</style>