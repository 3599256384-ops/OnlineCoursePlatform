<template>
  <div class="login">
    <h2>在线课程平台登录</h2>
    <div>
      <input v-model="username" placeholder="账号">
      <input v-model="pwd" type="password" placeholder="密码">
      <button @click="login">登录</button>
    </div>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const username = ref('')
const pwd = ref('')
const login = () => {
  // 对接后端接口的位置，这里先做演示跳转
  router.push('/course')
}
</script>
<style scoped>
.login{width:400px;margin:100px auto;}
input{display:block;margin:10px 0;padding:6px;width:100%;}
button{width:100%;padding:8px;background:#42b983;color:#fff;border:none;}
</style>