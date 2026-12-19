// 应用入口：挂载根组件并加载全局手写样式
import { createApp } from 'vue'
import './styles/main.css'
import App from './App.vue'

createApp(App).mount('#app')
