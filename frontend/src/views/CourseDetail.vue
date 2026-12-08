<template>
  <div class="container">
    <div v-if="loading" class="tip">加载中...</div>
    <div v-else-if="error" class="tip error">获取课程详情失败</div>
    <div v-else-if="!course" class="tip">课程不存在</div>
    <div v-else class="detail-card">
      <h2>{{ course.courseName }}</h2>
      <p>授课教师：{{ course.teacherName }}</p>
      <p>名额：{{ course.remainNum }} / {{ course.maxNum }}</p>
      <p class="intro">{{ course.intro }}</p>
      <div class="btn-group">
        <button @click="handleSelect" class="btn-primary">选课</button>
        <button @click="goBack" class="btn-default">返回列表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseDetail, selectCourse } from '../api/course'

const route = useRoute()
const router = useRouter()
const course = ref(null)
const loading = ref(true)
const error = ref(false)

const getDetail = async () => {
  const courseId = route.params.courseId
  console.log("courseId：", courseId)
  loading.value = true
  error.value = false
  try {
    const res = await getCourseDetail(courseId)
    course.value = res.data.course
  } catch (err) {
    console.error(err)
    error.value = true
  } finally {
    loading.value = false
  }
}

const handleSelect = async () => {
  try {
    const courseId = route.params.courseId
    await selectCourse(courseId)
    alert('选课成功')
    await getDetail()
  } catch (err) {
    console.error(err)
    alert('选课失败：' + err.message)
  }
}

const goBack = () => {
  router.push('/courseList')
}

onMounted(() => {
  getDetail()
})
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
.detail-card {
  padding: 30px;
  border: 1px solid #eee;
  border-radius: 10px;
}
.intro {
  margin: 20px 0;
  line-height: 1.7;
}
.btn-group {
  margin-top: 25px;
}
.btn-primary {
  background: #2563eb;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  margin-right: 12px;
  cursor: pointer;
}
.btn-default {
  border: 1px solid #ccc;
  padding: 8px 16px;
  border-radius: 6px;
  background: white;
  cursor: pointer;
}
</style>