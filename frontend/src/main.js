// 应用入口：创建 Vue 实例，挂载路由，渲染到 #app
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

createApp(App).use(router).mount('#app')
