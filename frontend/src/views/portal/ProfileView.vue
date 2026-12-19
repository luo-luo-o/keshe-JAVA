<template>
  <el-card v-loading="loading" shadow="never">
    <template v-if="profile">
      <header>
        <el-avatar :size="54">{{ profile.nickname?.slice(0, 1) }}</el-avatar>
        <div>
          <h1>{{ profile.nickname }}</h1>
          <small>{{ profile.role === 'ADMIN' ? '管理员' : '用户' }}</small>
        </div>
        <div v-if="profile.own" class="actions">
          <el-button @click="$router.push('/my-comments')">我的评论</el-button>
          <el-button type="primary" @click="$router.push('/submit')">写文章</el-button>
        </div>
      </header>
      <el-tabs v-model="tab">
        <el-tab-pane name="articles" :label="profile.own ? '我的文章' : '已发布文章'" />
        <el-tab-pane v-if="profile.own" name="views" label="最近浏览" />
        <el-tab-pane v-if="profile.own" name="likes" label="最近点赞" />
      </el-tabs>
      <small v-if="tab !== 'articles'">仅自己可见 · 最多显示最近 30 篇</small>
      <el-empty v-if="!profile[tab]?.length" description="暂无记录" />
      <router-link v-for="item in profile[tab]" :key="item.id"
        :to="(item.status === 1 ? '/articles/' : '/preview/') + item.id">
        <el-tag v-if="tab === 'articles'" :type="['info','success','warning','danger'][item.status]">
          {{ ['草稿','已发布','待审核','已驳回'][item.status] }}
        </el-tag>
        <b>{{ item.title }}</b>
        <small>{{ item.eventTime?.replace('T', ' ').slice(0, 16) }}</small>
      </router-link>
    </template>
    <el-empty v-else-if="!loading" description="无法查看该用户" />
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const tab = ref('articles')
const profile = ref(null)
const loading = ref(true)
onMounted(async () => {
  try {
    profile.value = await request.get('/v1/users/' + route.params.id)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
header, a { display: flex; align-items: center; gap: 16px; flex-wrap: wrap; padding: 16px 0; }
.el-avatar { background: #245edb; font-weight: bold; font-size: 22px; }
h1 { font-size: 21px; margin: 0 0 4px; }
small { color: #61718a; }
.actions, a small { margin-left: auto; }
a { color: #183253; text-decoration: none; border-bottom: 1px solid #edf1f7; }
a:hover { color: #245edb; }
b { flex: 1; min-width: 145px; overflow-wrap: anywhere; }
</style>
