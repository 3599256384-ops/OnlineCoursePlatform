<template>
  <div class="login-box">
    <h2>登录</h2>
    <div>
      <label>账号</label>
      <input v-model="form.username" placeholder="输入账号" />
    </div>
    <div>
      <label>密码</label>
      <input v-model="form.password" type="password" placeholder="输入密码" />
    </div>
    <button @click="handleLogin" :disabled="loading">
      {{ loading ? '登录中...' : '登录' }}
    </button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/course'

const router = useRouter()
const form = ref({
  username: '',
  password: ''
})
const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await login(form.value)
    // 重点：按你们后端返回结构拿 token
    // 如果后端是 res.data.data.token 就改成这个
    const token = res.data.token
    localStorage.setItem('token', token)
    localStorage.setItem('user', JSON.stringify(res.data.user || {}))
    alert('登录成功')
    router.push('/courseList')
  } catch (err) {
    alert('登录失败：' + err.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-box {
  width: 320px;
  margin: 80px auto;
  padding: 24px;
  border: 1px solid #eee;
  border-radius: 8px;
}
div {
  margin: 10px 0;
}
input {
  width: 100%;
  padding: 6px;
  box-sizing: border-box;
}
button {
  width: 100%;
  padding: 8px;
  cursor: pointer;
}
</style>