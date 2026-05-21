<template>
  <div class="dashboard">
    <div class="page-title">
      <h2>数据概览</h2>
      <p class="subtitle">AgentHub 项目成果提交情况统计</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="8" v-for="card in statCards" :key="card.key">
        <div class="stat-card" :style="{ borderTopColor: card.color }">
          <div class="stat-icon" :style="{ background: card.bg }">
            <el-icon :size="24" :color="card.color">
              <component :is="card.icon" />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats[card.key] ?? '-' }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 最近提交 -->
    <el-card class="recent-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>最近提交</span>
          <el-button type="primary" text @click="$router.push('/create')">
            <el-icon><Plus /></el-icon> 新建提交
          </el-button>
        </div>
      </template>

      <el-table :data="recentList" v-loading="loading" stripe>
        <el-table-column prop="projectName" label="项目名称" min-width="180" />
        <el-table-column label="Agent类型" min-width="160">
          <template #default="{ row }">
            <el-tag
              v-for="t in (row.agentType || '').split(',')"
              :key="t"
              size="small"
              style="margin-right:4px;margin-bottom:2px"
              type="primary"
            >{{ t }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="efficiency" label="效率提升" width="100">
          <template #default="{ row }">
            <el-tag type="success" v-if="row.efficiency">{{ row.efficiency }}%</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : 'warning'" size="small">
              {{ row.status === 2 ? '已提交' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/detail/${row.id}`)">查看</el-button>
            <el-button type="warning" link @click="$router.push(`/edit/${row.id}`)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="view-all">
        <el-button text type="primary" @click="$router.push('/list')">查看全部 →</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStatistics, getSubmissions } from '@/api/submission'

const stats = ref({ total: 0, submitted: 0, draft: 0 })
const recentList = ref([])
const loading = ref(false)

const statCards = [
  { key: 'total', label: '总提交数', icon: 'Document', color: '#409eff', bg: '#ecf5ff' },
  { key: 'submitted', label: '已正式提交', icon: 'CircleCheck', color: '#67c23a', bg: '#f0f9eb' },
  { key: 'draft', label: '草稿中', icon: 'EditPen', color: '#e6a23c', bg: '#fdf6ec' },
]

onMounted(async () => {
  loading.value = true
  try {
    const [sRes, lRes] = await Promise.all([
      getStatistics(),
      getSubmissions({ pageNum: 1, pageSize: 5 }),
    ])
    stats.value = sRes.data
    recentList.value = lRes.data.records
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page-title { margin-bottom: 24px; }
.page-title h2 { font-size: 22px; font-weight: 600; color: #303133; }
.subtitle { font-size: 14px; color: #909399; margin-top: 4px; }

.stat-row { margin-bottom: 24px; }

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border-top: 3px solid #409eff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.1);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 6px;
}

.recent-card { box-shadow: 0 2px 8px rgba(0,0,0,0.06) !important; }

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.view-all {
  text-align: right;
  padding-top: 12px;
}
</style>
