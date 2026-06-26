<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getDoctorAppointments } from '@/api/appointment'
import { createRecord } from '@/api/record'
import { getAppointmentStatus } from '@/constants'
import type { Appointment } from '@/types'

interface RecordForm {
  diagnosis: string
  prescription: string
  doctorAdvice: string
}

const loading = ref(false)
const list = ref<Appointment[]>([])
const statusFilter = ref('')

const filteredList = computed(() =>
  statusFilter.value ? list.value.filter((a) => a.status === statusFilter.value) : list.value,
)
const pendingCount = computed(() => list.value.filter((a) => a.status === 'pending').length)

const dialogVisible = ref(false)
const submitting = ref(false)
const currentAppointmentId = ref<number | null>(null)
const currentPatient = ref('')
const form = reactive<RecordForm>({ diagnosis: '', prescription: '', doctorAdvice: '' })

async function loadData() {
  loading.value = true
  try {
    list.value = (await getDoctorAppointments()) ?? []
  } finally {
    loading.value = false
  }
}

function openRecord(row: Appointment) {
  currentAppointmentId.value = row.id
  currentPatient.value = row.patientName ?? ''
  Object.assign(form, { diagnosis: '', prescription: '', doctorAdvice: '' })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (currentAppointmentId.value == null) return
  submitting.value = true
  try {
    await createRecord({ appointmentId: currentAppointmentId.value, ...form })
    ElMessage.success('病历填写成功')
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <div class="panel">
      <div class="panel-head">
        <div class="panel-title">
          患者预约
          <el-tag round type="info" effect="plain">共 {{ list.length }} 条</el-tag>
          <el-tag round type="warning" effect="plain">待就诊 {{ pendingCount }}</el-tag>
        </div>
        <div class="toolbar-row">
          <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 130px">
            <el-option label="待就诊" value="pending" />
            <el-option label="已就诊" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
          <el-button :icon="'Refresh'" @click="loadData">刷新</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredList" border stripe empty-text="暂无预约">
        <el-table-column label="患者" min-width="150">
          <template #default="{ row }">
            <div class="p-cell">
              <span class="p-avatar">{{ (row.patientName || '?').charAt(0) }}</span>
              <span>{{ row.patientName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" label="科室" width="120" />
        <el-table-column prop="scheduleDate" label="就诊日期" width="130" />
        <el-table-column label="时段" width="150">
          <template #default="{ row }">{{ row.startTime?.slice(0, 5) }} ~ {{ row.endTime?.slice(0, 5) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getAppointmentStatus(row.status).type" effect="light">
              {{ getAppointmentStatus(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              type="primary"
              size="small"
              :icon="'EditPen'"
              @click="openRecord(row)"
            >
              填写病历
            </el-button>
            <span v-else style="color: #c0c4cc">—</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" title="填写就诊病历" width="540px">
      <el-alert
        v-if="currentPatient"
        :title="`患者：${currentPatient}`"
        type="info"
        :closable="false"
        style="margin-bottom: 12px"
      />
      <el-form :model="form" label-width="80px">
        <el-form-item label="诊断结果">
          <el-input v-model="form.diagnosis" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="处方">
          <el-input v-model="form.prescription" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="医生建议">
          <el-input v-model="form.doctorAdvice" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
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
  background: linear-gradient(135deg, #06b6d4, #22d3ee);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
</style>
