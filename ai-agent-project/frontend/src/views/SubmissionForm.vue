<template>
  <div class="form-page">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <div>
        <h2>{{ isEdit ? '编辑提交' : '新建提交' }}</h2>
        <p class="subtitle">请认真填写，填写越详细评估通过率越高</p>
      </div>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      v-loading="loading"
    >
      <el-row :gutter="24">
        <!-- 左栏 -->
        <el-col :span="16">
          <!-- 项目基本信息 -->
          <el-card shadow="never" class="form-card">
            <template #header><div class="card-title"><span class="num">01</span> 项目基本信息</div></template>

            <el-form-item label="项目名称" prop="projectName">
              <el-input v-model="form.projectName" placeholder="请输入项目名称" maxlength="100" show-word-limit />
            </el-form-item>

            <el-form-item label="Agent 类型（可多选）" prop="agentTypeArr">
              <el-checkbox-group v-model="agentTypeArr">
                <el-checkbox label="多Agent协作" />
                <el-checkbox label="长链推理" />
                <el-checkbox label="工具调用" />
                <el-checkbox label="闭环验证" />
                <el-checkbox label="RAG检索增强" />
                <el-checkbox label="代码生成" />
                <el-checkbox label="自动化测试" />
                <el-checkbox label="数据分析" />
              </el-checkbox-group>
            </el-form-item>

            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="团队规模（人）">
                  <el-input-number v-model="form.teamSize" :min="1" :max="10000" style="width:100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="效率提升（%）">
                  <el-input-number v-model="form.efficiency" :min="0" :max="10000" style="width:100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="日均 Token 消耗">
                  <el-input-number v-model="form.tokenUsage" :min="0" :step="10000" style="width:100%" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <!-- 核心痛点 -->
          <el-card shadow="never" class="form-card">
            <template #header>
              <div class="card-title"><span class="num">02</span> 项目核心痛点</div>
            </template>
            <el-form-item prop="painPoint">
              <el-input
                v-model="form.painPoint"
                type="textarea"
                :rows="4"
                placeholder="描述项目解决的核心问题和业务痛点..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-card>

          <!-- 核心逻辑 -->
          <el-card shadow="never" class="form-card">
            <template #header>
              <div class="card-title">
                <span class="num">03</span> 核心逻辑（含长链推理、多Agent协作）
              </div>
            </template>
            <el-form-item prop="coreLogic">
              <el-input
                v-model="form.coreLogic"
                type="textarea"
                :rows="5"
                placeholder="详细描述系统的技术架构和核心逻辑，如 Agent 协作流程、推理方式..."
                maxlength="800"
                show-word-limit
              />
            </el-form-item>
          </el-card>

          <!-- 完整介绍内容 -->
          <el-card shadow="never" class="form-card">
            <template #header>
              <div class="card-title">
                <span class="num">04</span> 完整介绍内容
                <el-tag size="small" type="warning" style="margin-left:8px">100字以上帮助我们更快了解你</el-tag>
              </div>
            </template>

            <!-- 示例展示 -->
            <el-alert
              type="info"
              :closable="false"
              style="margin-bottom:16px"
            >
              <template #title>
                <strong>示例：</strong>
                "我构建了一个基于 OpenClaw 的自动化代码库重构 Agent。它能自动扫描存量代码中的技术债，根据最新的架构规范生成重构 PR，并自动运行单元测试进行闭环验证。目前已在公司 20 人的后端团队落地，每日消耗约 500 万 Token，将代码规范评估的效率提升了 80%。"
              </template>
            </el-alert>

            <el-form-item prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="8"
                placeholder="请输入不少于100字的完整介绍..."
                maxlength="1200"
                show-word-limit
                @input="onContentInput"
              />
            </el-form-item>

            <!-- 字数进度 -->
            <div class="word-count-bar">
              <el-progress
                :percentage="wordCountPercent"
                :status="wordCountStatus"
                :stroke-width="6"
              />
              <span class="wc-label">{{ form.content.length }} / 1200 字</span>
            </div>
          </el-card>
        </el-col>

        <!-- 右栏：预览 & 操作 -->
        <el-col :span="8">
          <!-- 操作按钮 -->
          <el-card shadow="never" class="form-card action-card">
            <template #header><div class="card-title">提交操作</div></template>

            <div class="action-tips">
              <el-icon color="#e6a23c"><Warning /></el-icon>
              <span>认真填写可提升评估通过率 / token plan 额度 / 赠金额度</span>
            </div>

            <div class="action-btns">
              <el-button style="width:100%;margin-bottom:12px" @click="submitForm(1)" :loading="saving">
                <el-icon><FolderOpened /></el-icon> 保存草稿
              </el-button>
              <el-button type="primary" style="width:100%" @click="submitForm(2)" :loading="saving">
                <el-icon><Promotion /></el-icon> 正式提交
              </el-button>
            </div>
          </el-card>

          <!-- 填写进度 -->
          <el-card shadow="never" class="form-card">
            <template #header><div class="card-title">填写进度</div></template>
            <div v-for="item in progressItems" :key="item.key" class="progress-item">
              <div class="progress-label">
                <el-icon :color="item.done ? '#67c23a' : '#c0c4cc'">
                  <component :is="item.done ? 'CircleCheck' : 'CircleClose'" />
                </el-icon>
                <span :style="{ color: item.done ? '#303133' : '#c0c4cc' }">{{ item.label }}</span>
              </div>
            </div>
          </el-card>

          <!-- 快捷预览 -->
          <el-card shadow="never" class="form-card" v-if="form.projectName">
            <template #header><div class="card-title">快捷预览</div></template>
            <div class="preview-block">
              <div class="preview-name">{{ form.projectName }}</div>
              <div v-if="agentTypeArr.length" class="preview-tags">
                <el-tag v-for="t in agentTypeArr" :key="t" size="small" style="margin-right:4px;margin-bottom:4px">{{ t }}</el-tag>
              </div>
              <div v-if="form.efficiency" class="preview-stat">
                效率提升：<strong style="color:#67c23a">{{ form.efficiency }}%</strong>
              </div>
              <div v-if="form.teamSize" class="preview-stat">
                团队规模：<strong>{{ form.teamSize }} 人</strong>
              </div>
              <div v-if="form.tokenUsage" class="preview-stat">
                日均消耗：<strong>{{ (form.tokenUsage / 10000).toFixed(0) }} 万 Token</strong>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createSubmission, updateSubmission, getSubmission } from '@/api/submission'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = ref({
  projectName: '',
  painPoint: '',
  coreLogic: '',
  agentType: '',
  tokenUsage: null,
  teamSize: null,
  efficiency: null,
  content: '',
  status: 1,
})

const agentTypeArr = ref([])

// 同步 agentTypeArr -> form.agentType
watch(agentTypeArr, (val) => {
  form.value.agentType = val.join(',')
})

const rules = {
  projectName: [{ required: true, message: '请填写项目名称', trigger: 'blur' }],
  painPoint: [{ required: true, message: '请填写核心痛点', trigger: 'blur' }],
  coreLogic: [{ required: true, message: '请填写核心逻辑', trigger: 'blur' }],
  content: [
    { required: true, message: '请填写完整介绍', trigger: 'blur' },
    { min: 100, message: '介绍内容不少于100字', trigger: 'blur' },
  ],
}

const wordCountPercent = computed(() => {
  const len = form.value.content.length
  return Math.min(Math.round((len / 1200) * 100), 100)
})

const wordCountStatus = computed(() => {
  const len = form.value.content.length
  if (len < 100) return 'exception'
  if (len >= 500) return 'success'
  return ''
})

const progressItems = computed(() => [
  { key: 'name', label: '项目名称', done: !!form.value.projectName },
  { key: 'pain', label: '核心痛点', done: form.value.painPoint.length >= 20 },
  { key: 'logic', label: '核心逻辑', done: form.value.coreLogic.length >= 20 },
  { key: 'agent', label: 'Agent类型', done: agentTypeArr.value.length > 0 },
  { key: 'content', label: '完整介绍（100+字）', done: form.value.content.length >= 100 },
])

const onContentInput = () => {
  // 字数实时统计（已通过 show-word-limit 实现）
}

const submitForm = async (status) => {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form.value, agentType: agentTypeArr.value.join(','), status }
    if (isEdit.value) {
      await updateSubmission(route.params.id, payload)
    } else {
      await createSubmission(payload)
    }
    ElMessage.success(status === 2 ? '提交成功！' : '草稿保存成功')
    router.push('/list')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (isEdit.value) {
    loading.value = true
    try {
      const res = await getSubmission(route.params.id)
      const data = res.data
      form.value = {
        projectName: data.projectName || '',
        painPoint: data.painPoint || '',
        coreLogic: data.coreLogic || '',
        agentType: data.agentType || '',
        tokenUsage: data.tokenUsage || null,
        teamSize: data.teamSize || null,
        efficiency: data.efficiency || null,
        content: data.content || '',
        status: data.status || 1,
      }
      if (data.agentType) {
        agentTypeArr.value = data.agentType.split(',').filter(Boolean)
      }
    } finally {
      loading.value = false
    }
  }
})
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 24px;
}
.page-header h2 { font-size: 22px; font-weight: 600; }
.subtitle { font-size: 14px; color: #909399; margin-top: 4px; }

.form-card {
  border-radius: 8px;
  margin-bottom: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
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
  flex-shrink: 0;
}

.word-count-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}
.word-count-bar .el-progress { flex: 1; }
.wc-label { font-size: 12px; color: #909399; white-space: nowrap; }

.action-card { position: sticky; top: 0; }

.action-tips {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #e6a23c;
  background: #fdf6ec;
  border-radius: 6px;
  padding: 10px 12px;
  margin-bottom: 16px;
  line-height: 1.5;
}

.action-btns { display: flex; flex-direction: column; }

.progress-item {
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}
.progress-item:last-child { border-bottom: none; }
.progress-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.preview-block { font-size: 14px; }
.preview-name { font-size: 16px; font-weight: 600; margin-bottom: 10px; color: #303133; }
.preview-tags { margin-bottom: 10px; }
.preview-stat { color: #606266; margin-bottom: 6px; }
</style>
