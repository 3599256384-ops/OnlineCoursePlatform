<script setup>
// 登录页：提交账号密码，成功后跳课程列表
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/course'

const router = useRouter()
const form = ref({ username: '', password: '' })
const error = ref('')

async function onSubmit() {
  error.value = ''
  try {
    const res = await login(form.value)
    // 演示阶段把用户信息存 localStorage；正式项目应存 token 并加路由守卫
    localStorage.setItem('user', JSON.stringify(res.user))
    router.push('/courses')
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <form class="login" @submit.prevent="onSubmit">
    <h2>登录</h2>
    <label>
      账号
      <input v-model="form.username" placeholder="stu01 / tea01" />
    </label>
    <label>
      密码
      <input v-model="form.password" type="password" placeholder="123456" />
    </label>
    <p v-if="error" class="error">{{ error }}</p>
    <button type="submit">登录</button>
  </form>
</template>

<style scoped>
.login {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 320px;
}
label {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
input {
  padding: 6px 8px;
}
.error {
  color: #c0392b;
}
</style>
