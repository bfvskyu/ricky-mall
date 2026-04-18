import { createApp } from 'vue'
import { createPinia } from 'pinia'

// 💡 引入 Element Plus 的核心组件和全局 CSS 样式
// 如果不引这句 CSS，你的按钮和弹窗会极其丑陋且变形！
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 引入根组件和交通警察
import App from './App.vue'
import router from './router'

// 1. 创建 Vue 应用实例 (造车架子)
const app = createApp(App)

// 2. 把各个核心部件装进车里
app.use(createPinia())    // 装入全局金库 (Store)
app.use(router)           // 装入交通警察 (Router)
app.use(ElementPlus)      // 装入 UI 组件库，这样所有页面都能直接用 <el-button>

// 3. 把这辆造好的车，开进 index.html 里那个 id="app" 的空地上
app.mount('#app')