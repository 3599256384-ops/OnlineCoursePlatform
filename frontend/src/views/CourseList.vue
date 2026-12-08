<template>
  <div class="container">
    <h2>可选课程</h2>
    <div v-if="loading" class="tip">加载中...</div>
    <div v-else-if="error" class="tip error">获取课程失败</div>
    <div v-else-if="list.length === 0" class="tip">暂无课程</div>
    <div v-else class="course-grid">
      <div class="course-item" v-for="item in list" :key="item.courseId">
        <h3>{{ item.courseName }}</h3>
        <p>授课教师：{{ item.teacherName }}</p>
        <p>名额：{{ item.remainNum }} / {{ item.maxNum }}</p>
        <p>{{ item.intro }}</p>
        <button @click="goDetail(item.courseId)">查看详情</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCourseList } from '../api/course'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const error = ref(false)

const loadList = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getCourseList()
    list.value = res.data
  } catch (err) {
    error.value = true
  } finally {
    loading.value = false
  }
}

const goDetail = (courseId) => {
  router.push(`/detail/${courseId}`)
}

onMounted(() => loadList())
</script>

<style scoped>
.container {
  width: 1100px;
  margin: 20px auto;
  padding: 0 12px;
}
.tip {
  padding: 20px;
  text-align: center;
}
.error {
  color: red;
}
.course-grid {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
}
.course-item {
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
}
button {
  margin-top: 10px;
  padding: 6px 10px;
  cursor: pointer;
}
</style>