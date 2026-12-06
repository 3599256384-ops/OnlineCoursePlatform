<template>
  <div class="container">
    <h2>教师课程管理</h2>
    <div v-if="loading" class="tip">加载中...</div>
    <div v-else-if="error" class="tip error">获取教师课程失败</div>
    <div v-else-if="teacherCourses.length === 0" class="tip">暂无管理课程</div>
    <div v-else class="course-list">
      <div class="course-item" v-for="item in teacherCourses" :key="item.courseId">
        <div>
          <strong>{{ item.courseName }}</strong>
          <p>授课教师：{{ item.teacherName }}</p>
          <p>名额：{{ item.remainNum }} / {{ item.maxNum }}</p>
        </div>
        <div class="btn-group">
          <button class="btn" @click="handleEdit(item)">编辑</button>
          <button class="btn" @click="handleUpload(item)">上传课件</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyCourses } from '../api/course'

const teacherCourses = ref([])
const loading = ref(true)
const error = ref(false)

const fetchTeacherCourses = async () => {
  loading.value = true
  error.value = false
  try {
    // 后端区分角色，教师登录后 getMyCourses 返回自己负责的课程
    const res = await getMyCourses()
    teacherCourses.value = res.data
  } catch (err) {
    console.error(err)
    error.value = true
  } finally {
    loading.value = false
  }
}

const handleEdit = (course) => {
  alert(`编辑【${course.courseName}】：演示版暂未实现编辑功能`)
}
const handleUpload = (course) => {
  alert(`给【${course.courseName}】上传课件：演示版暂未实现上传功能`)
}

onMounted(fetchTeacherCourses)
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
.course-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
}
.btn-group .btn {
  margin-left: 8px;
  padding: 5px 10px;
  cursor: pointer;
}
</style>