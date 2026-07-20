<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #409EFF;">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">用户总数</div>
            <div class="stat-value">{{ stats.userCount }}</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #67C23A;">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">文章总数</div>
            <div class="stat-value">{{ stats.articleCount }}</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #E6A23C;">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">评论总数</div>
            <div class="stat-value">{{ stats.commentCount }}</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #F56C6C;">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-title">未读消息</div>
            <div class="stat-value">{{ stats.notificationCount }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎使用 CodingHome 管理后台</span>
        </div>
      </template>
      <div class="welcome-content">
        <p>这是一个面向互联网开发者的技术分享平台，采用 Spring Boot + Vue 3 前后端分离架构。</p>
        <p>左侧导航可以进入各个功能模块，目前已完成：</p>
        <ul>
          <li>用户管理 — 用户列表、新增、删除</li>
          <li>（后续阶段实现：登录认证、文章管理、消息通知、活跃度排行、ES 搜索、多级缓存）</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listUsers } from '@/api/user'

const stats = ref({
  userCount: 0,
  articleCount: 0,
  commentCount: 0,
  notificationCount: 0
})

onMounted(async () => {
  try {
    const res = await listUsers({ page: 1, size: 1 })
    stats.value.userCount = res?.total ?? 0
  } catch (e) {
    stats.value.userCount = 0
  }
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 0;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  padding: 20px;
  width: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
  margin-right: 16px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.welcome-card {
  margin-top: 4px;
}

.welcome-content {
  line-height: 1.8;
  color: #606266;
}

.welcome-content ul {
  margin: 8px 0;
  padding-left: 24px;
}
</style>
