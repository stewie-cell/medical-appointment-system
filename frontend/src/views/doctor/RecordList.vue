<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getDoctorRecords } from '@/api/record'
import type { MedicalRecord } from '@/types'

const loading = ref(false)
const list = ref<MedicalRecord[]>([])
const keyword = ref('')

const filteredList = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  if (!k) return list.value
  return list.value.filter(
    (r) =>
      (r.patientName ?? '').toLowerCase().includes(k) ||
      (r.diagnosis ?? '').toLowerCase().includes(k),
  )
})

async function loadData() {
  loading.value = true
  try {
    list.value = (await getDoctorRecords()) ?? []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <div class="panel">
      <div class="panel-head">
        <div class="panel-title">
          诊疗记录
          <el-tag round type="info" effect="plain">共 {{ filteredList.length }} 条</el-tag>
        </div>
        <div class="toolbar-row">
          <el-input
            v-model="keyword"
            placeholder="搜索患者 / 诊断"
            :prefix-icon="'Search'"
            clearable
            style="width: 220px"
          />
          <el-button :icon="'Refresh'" @click="loadData">刷新</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredList" border stripe empty-text="暂无诊疗记录">
        <el-table-column label="患者" min-width="140">
          <template #default="{ row }">
            <div class="p-cell">
              <span class="p-avatar">{{ (row.patientName || '?').charAt(0) }}</span>
              <span>{{ row.patientName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" label="科室" width="110" />
        <el-table-column prop="scheduleDate" label="就诊日期" width="130" />
        <el-table-column prop="diagnosis" label="诊断结果" show-overflow-tooltip />
        <el-table-column prop="prescription" label="处方" show-overflow-tooltip />
        <el-table-column prop="doctorAdvice" label="医生建议" show-overflow-tooltip />
        <el-table-column label="填写时间" width="180">
          <template #default="{ row }">
            {{ (row.createTime || '').replace('T', ' ').slice(0, 19) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.p-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.p-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #10b981, #34d399);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
</style>
