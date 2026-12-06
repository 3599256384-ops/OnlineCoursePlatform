<template>
  <div class="container">
    <h2>在线课程平台登录</h2>
    <div class="login-box">
      <div>
        <label>账号</label>
        <input v-model="form.username" type="text" placeholder="输入账号">
      </div>
      <div>
        <label>密码</label>
        <input v-model="form.password" type="password" placeholder="输入密码">
      </div>
      <button @click="handleLogin" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
      <div class="err" v-if="errMsg">{{ errMsg }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/course'

const router = useRouter()
const form = ref({ username: '', password: '' })
const loading = ref(false)
const errMsg = ref('')

const handleLogin = async () => {
  loading.value = true
  errMsg.value = ''
  try {
    const res = await login(form.value)
    const { token, userId, username } = res.data
    localStorage.setItem('token', token)
    localStorage.setItem('userId', userId)
    localStorage.setItem('username', username)
    router.push('/course')
  } catch (e) {
    errMsg.value = '登录失败，请检查账号密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 30px;
}
.login-box {
  width: 320px;
  margin: 0 auto;
  border: 1px solid #eee;
  padding: 24px;
  border-radius: 8px;
}
div {
  margin-bottom: 12px;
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
.err {
  color: red;
  margin-top: 8px;
}
</style>