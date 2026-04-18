<script setup>


</script>

<template>
  <router-view></router-view>
</template>

<style>
/* 💡 全局样式重置 */
/* 浏览器默认会给网页四周留一圈白边，大厂极其讨厌这个白边，咱们把它干掉 */
body, html {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  background-color: #f5f7fa; /* 给整个网站垫一个极度护眼、高级的大厂灰背景 */
}

/* 让最外层的盒子撑满屏幕 */
#app {
  width: 100vw;
  min-height: 100vh;
}
/* 覆盖 Element Plus 的默认主题色（把蓝色洗成深灰色） */
:root {
  /* 主色调：极深灰（用于按钮、激活的菜单栏） */
  --el-color-primary: #2C2E33; 
  /* 鼠标悬浮时的颜色：稍微浅一点的深灰 */
  --el-color-primary-light-3: #4A4D54; 
  /* 按钮按下去的颜色：纯黑或接近纯黑 */
  --el-color-primary-dark-2: #1A1C1F; 
  
  /* 页面全局背景色：非常非常淡的浅灰，为了反衬出白色卡片 */
  --el-bg-color-page: #F5F7FA;
  
  /* 卡片背景色：纯白 */
  --el-bg-color: #FFFFFF;
  
  /* 边框颜色：非常淡的灰色，避免干扰视觉 */
  --el-border-color-light: #E4E7ED;
}
</style>
