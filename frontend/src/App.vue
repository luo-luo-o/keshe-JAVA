<template>
  <router-view />
</template>

<style>
html:root {
  --el-color-primary: #245edb;
  --el-color-primary-light-3: #477ae4;
  --el-color-primary-dark-2: #194ab5;
  --el-color-primary-light-9: #edf4ff;
  --el-border-radius-base: 8px;
  --el-text-color-secondary: #63738b;
}
.el-card { --el-card-border-radius: 14px; }
.admin-layout a { color: #245edb; text-decoration: none; }
.admin-layout a:hover { text-decoration: underline; }
.el-dialog { max-width: 94vw; }
.el-pagination { flex-wrap: wrap; }
a:focus-visible, button:focus-visible { outline: 3px solid #60a5fa; outline-offset: 2px; }
* {
  box-sizing: border-box;
}
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  background-color: #f4f7fc;
  color: #303133;
}
</style>
