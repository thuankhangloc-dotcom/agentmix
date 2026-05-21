<template>
  <div class="detail-page" v-loading="loading">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
      <div class="header-actions" v-if="detail">
        <el-tag :type="detail.status === 2 ? 'success' : 'warning'" style="margin-right:12px">
          {{ detail.status === 2 ? '已提交' : '草稿' }}
        </el-tag>
        <el-button @click="$router.push(`/edit/${detail.id}`)">
          <el-icon><EditPen /></el-icon> 编辑
        </el-button>
      </div>
    </div>

    <template v-if="detail">
      <el-row :gutter="24">
        <el-col :span="16">
          <!-- 主卡片 -->
          <el-card shadow="never" class="main-card">
            <div class="project-title">{{ detail.projectName }}</div>

            <div class="tags-row" v-if="detail.agentType">
              <el-tag
                v-for="t in detail.agentType.split(',')"
                :key="t"
                style="margin-right:8px;margin-bottom:4px"
              >{{ t }}</el-tag>
            </div>

            <el-divider />

            <div class="section">
              <div class="section-label">
                <span class="num">01</span> 核心痛点
              </div>
              <div class="section-content">{{ detail.painPoint }}</div>
            </div>

            <div class="section">
              <div class="section-label">
                <span class="num">02</span> 核心逻辑
              </div>
              <div class="section-content">{{ detail.coreLogic }}</div>
            </div>

            <div class="section">
              <div class="section-label">
                <span class="num">03</span> 完整介绍内容
              </div>
              <div class="section-content content-full">{{ detail.content }}</div>
              <div class="word-count-info">
                <el-icon><DocumentCopy /></el-icon>
                共 {{ detail.wordCount }} 字
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <!-- 关键指标 -->
          <el-card shadow="never" class="meta-card">
            <template #header><div class="card-title">关键指标</div></template>
            <div class="meta-item" v-if="detail.efficiency">
              <span class="meta-label">效率提升</span>
              <span class="meta-value success">{{ detail.efficiency }}%</span>
            </div>
            <div class="meta-item" v-if="detail.teamSize">
              <span class="meta-label">团队规模</span>
              <span class="meta-value">{{ detail.teamSize }} 人</span>
            </div>
            <div class="meta-item" v-if="detail.tokenUsage">
              <span class="meta-label">日均 Token</span>
              <span class="meta-value">{{ (detail.tokenUsage / 10000).toFixed(0) }} 万</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">字数统计</span>
              <span class="meta-value">{{ detail.wordCount }} 字</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">创建时间</span>
              <span class="meta-value sm">{{ detail.createTime }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">更新时间</span>
              <span class="meta-value sm">{{ detail.updateTime }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <el-empty v-else-if="!loading" description="未找到该记录" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSubmission } from '@/api/submission'

const route = useRoute()
const detail = ref(null)
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getSubmission(route.params.id)
    detail.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.header-actions { display: flex; align-items: center; }

.main-card { border-radius: 8px; margin-bottom: 16px; }

.project-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 12px;
}

.tags-row { margin-bottom: 4px; }

.section { margin-bottom: 28px; }

.section-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 700;
}

.section-content {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 16px 20px;
}

.content-full {
  white-space: pre-wrap;
  min-height: 80px;
}

.word-count-info {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.meta-card { border-radius: 8px; }
.card-title { font-size: 15px; font-weight: 600; }

.meta-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
  font-size: 14px;
}
.meta-item:last-child { border-bottom: none; }

.meta-label { color: #909399; }
.meta-value { font-weight: 600; color: #303133; }
.meta-value.success { color: #67c23a; font-size: 18px; }
.meta-value.sm { font-size: 12px; font-weight: 400; color: #606266; }
</style>
