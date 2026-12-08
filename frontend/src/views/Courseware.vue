<template>
  <div class="container">
    <div v-if="loading" class="tip">加载中...</div>
    <div v-else-if="error" class="tip error">获取课件失败</div>
    <div v-else-if="coursewareList.length === 0" class="tip">暂无课件</div>
    <div v-else>
      <div class="card" v-for="item in coursewareList" :key="item.wareId">
        <h3>{{ item.fileName }}</h3>
        <p>上传时间：{{ item.uploadTime }}</p>
      </div>
      <button @click="goBack">返回</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCoursewares } from '../api/course'

const route = useRoute()
const router = useRouter()
const coursewareList = ref([])
const loading = ref(true)
const error = ref(false)

const loadData = async () => {
  const courseId = route.params.courseId
  console.log('课件页面 courseId：', courseId)
  loading.value = true
  error.value = false
  try {
    const res = await getCoursewares(courseId)
    coursewareList.value = res.data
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
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 10px;
  margin-bottom: 16px;
}
button {
  margin-top: 20px;
  padding: 6px 12px;
  cursor: pointer;
}
</style>