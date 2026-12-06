<template>
  <Nav />
  <div class="container">
    <h2>课件查看</h2>
    <div v-if="loading">加载中...</div>
    <div v-if="errMsg" class="err">{{ errMsg }}</div>
    <div class="card" v-for="item in wareList" :key="item.id">
      <p>{{ item.name }}</p>
      <button @click="tip">预览</button>
      <button @click="$router.push('/teacher')">返回</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Nav from '../components/Nav.vue'
import { getCoursewares } from '../api/course'

const wareList = ref([])
const loading = ref(false)
const errMsg = ref('')

const loadWare = async () => {
  loading.value = true
  try {
    const res = await getCoursewares(1)
    wareList.value = res.data
  } catch (e) {
    errMsg.value = '课件加载失败'
  } finally {
    loading.value = false
  }
}

const tip = () => {
  alert('演示版，预览功能暂未实现')
}

onMounted(() => {
  loadWare()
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
button {
  margin: 4px;
  padding: 6px 12px;
  cursor: pointer;
}
</style>