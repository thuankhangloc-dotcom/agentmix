<template>
  <div class="list-page">
    <div class="page-header">
      <div>
        <h2>项目列表</h2>
        <p class="subtitle">管理所有 AgentHub 项目成果提交</p>
      </div>
      <el-button type="primary" @click="$router.push('/create')">
        <el-icon><Plus /></el-icon> 新建提交
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="12">
          <el-input
            v-model="keyword"
            placeholder="搜索项目名称、痛点、逻辑..."
            clearable
            @keyup.enter="fetchList"
            @clear="fetchList"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="fetchList">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="list" v-loading="loading" stripe row-key="id">
        <el-table-column type="index" width="60" label="序号" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="painPoint" label="核心痛点" min-width="220" show-overflow-tooltip />
        <el-table-column label="Agent类型" min-width="180">
          <template #default="{ row }">
            <template v-if="row.agentType">
              <el-tag
                v-for="t in row.agentType.split(',')"
                :key="t"
                size="small"
                style="margin-right:4px;margin-bottom:2px"
              >{{ t }}</el-tag>
            </template>
            <span v-else style="color:#c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="efficiency" label="效率提升" width="100">
          <template #default="{ row }">
            <span v-if="row.efficiency" style="color:#67c23a;font-weight:600">{{ row.efficiency }}%</span>
            <span v-else style="color:#c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="wordCount" label="字数" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : 'warning'" size="small">
              {{ row.status === 2 ? '已提交' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="165" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/detail/${row.id}`)">查看</el-button>
            <el-button type="warning" link @click="$router.push(`/edit/${row.id}`)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getSubmissions, deleteSubmission } from '@/api/submission'

const keyword = ref('')
const list = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getSubmissions({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    list.value = res.data.records
    total.value = Number(res.data.total)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  keyword.value = ''
  pageNum.value = 1
  fetchList()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除项目「${row.projectName}」？`, '删除确认', {
    type: 'warning',
    confirmButtonText: '确认删除',
    cancelButtonText: '取消',
  })
  await deleteSubmission(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}
.page-header h2 { font-size: 22px; font-weight: 600; }
.subtitle { font-size: 14px; color: #909399; margin-top: 4px; }

.search-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.table-card { border-radius: 8px; }

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
