<!-- 刘陈宇 UI界面，在线课程平台前端 -->
<template>
  <div>
    <Nav v-if="showNav" />
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Nav from './components/Nav.vue'

const route = useRoute()
const showNav = computed(() => route.path !== '/login')
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: sans-serif;
}
</style>