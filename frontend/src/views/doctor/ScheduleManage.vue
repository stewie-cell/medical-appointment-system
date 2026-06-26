<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  createSchedule,
  getSchedulesByDoctor,
  querySchedules,
} from '@/api/schedule'
import { listDoctors } from '@/api/doctor'
import { useUserStore } from '@/stores/user'
import type { Doctor, Schedule, ScheduleParams } from '@/types'

interface ScheduleForm {
  doctorId: number | undefined
  scheduleDate: string
  startTime: string
  endTime: string
  totalNumber: number
}

const userStore = useUserStore()
const doctors = ref<Doctor[]>([])
const list = ref<Schedule[]>([])
const loading = ref(false)

const queryDoctorId = ref<number | undefined>(undefined)
const queryDate = ref('')

const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<ScheduleForm>({
  doctorId: undefined,
  scheduleDate: '',
  startTime: '',
  endTime: '',
  totalNumber: 20,
})

const rules: FormRules<ScheduleForm> = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  scheduleDate: [{ required: true, message: '请选择排班日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  totalNumber: [{ required: true, message: '请输入号源数', trigger: 'blur' }],
}

const totalSlots = computed(() => list.value.reduce((s, x) => s + (x.totalNumber || 0), 0))
const leftSlots = computed(() => list.value.reduce((s, x) => s + (x.availableNumber || 0), 0))

function usagePercent(row: Schedule) {
  if (!row.totalNumber) return 0
  return Math.round(((row.totalNumber - row.availableNumber) / row.totalNumber) * 100)
}
function usageColor(p: number) {
  if (p >= 90) return '#ef4444'
  if (p >= 60) return '#f59e0b'
  return '#2563eb'
}

function doctorLabel(d: Doctor) {
  return `${d.realName || d.username}${d.departmentName ? ' · ' + d.departmentName : ''}${
    d.title ? ' · ' + d.title : ''
  }`
}

async function loadDoctors() {
  doctors.value = (await listDoctors()) ?? []
  if (userStore.role === 'doctor') {
    const me = doctors.value.find((d) => d.username === userStore.userInfo?.username)
    if (me) {
      queryDoctorId.value = me.id
      await handleQuery()
    }
  }
}

async function handleQuery() {
  if (!queryDoctorId.value) {
    ElMessage.warning('请先选择医生')
    return
  }
  loading.value = true
  try {
    list.value = queryDate.value
      ? (await querySchedules(queryDoctorId.value, queryDate.value)) ?? []
      : (await getSchedulesByDoctor(queryDoctorId.value)) ?? []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, {
    doctorId: queryDoctorId.value,
    scheduleDate: '',
    startTime: '',
    endTime: '',
    totalNumber: 20,
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload: ScheduleParams = { ...form, doctorId: form.doctorId as number }
    await createSchedule(payload)
    ElMessage.success('排班创建成功')
    dialogVisible.value = false
    queryDoctorId.value = payload.doctorId
    await handleQuery()
  } finally {
    submitting.value = false
  }
}

onMounted(loadDoctors)
</script>

<template>
  <div class="page">
    <div class="panel">
      <div class="panel-head">
        <div class="panel-title">
          排班管理
          <el-tag round type="info" effect="plain">{{ list.length }} 个排班</el-tag>
          <el-tag round type="success" effect="plain">余号 {{ leftSlots }} / {{ totalSlots }}</el-tag>
        </div>
        <div class="toolbar-row">
          <el-select
            v-model="queryDoctorId"
            placeholder="选择医生"
            filterable
            style="width: 240px"
            @change="handleQuery"
          >
            <el-option v-for="d in doctors" :key="d.id" :label="doctorLabel(d)" :value="d.id" />
          </el-select>
          <el-date-picker
            v-model="queryDate"
            type="date"
            placeholder="按日期筛选"
            value-format="YYYY-MM-DD"
            clearable
            @change="handleQuery"
          />
          <el-button :icon="'Search'" @click="handleQuery">查询</el-button>
          <el-button type="primary" :icon="'Plus'" @click="openCreate">新增排班</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe empty-text="请选择医生后查询排班">
        <el-table-column prop="scheduleDate" label="排班日期" width="130" />
        <el-table-column label="时段" width="160">
          <template #default="{ row }">{{ row.startTime?.slice(0, 5) }} ~ {{ row.endTime?.slice(0, 5) }}</template>
        </el-table-column>
        <el-table-column prop="doctorName" label="医生" width="110" />
        <el-table-column prop="departmentName" label="科室" width="120" />
        <el-table-column prop="totalNumber" label="总号源" width="90" align="center" />
        <el-table-column label="号源使用" min-width="180">
          <template #default="{ row }">
            <el-progress
              :percentage="usagePercent(row)"
              :stroke-width="10"
              :color="usageColor(usagePercent(row))"
            />
          </template>
        </el-table-column>
        <el-table-column label="可预约" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.availableNumber > 0 ? 'success' : 'danger'" effect="light">
              {{ row.availableNumber > 0 ? `余 ${row.availableNumber}` : '约满' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" title="新增排班" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" placeholder="请选择医生" filterable style="width: 100%">
            <el-option v-for="d in doctors" :key="d.id" :label="doctorLabel(d)" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期" prop="scheduleDate">
          <el-date-picker
            v-model="form.scheduleDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="form.startTime"
            placeholder="开始时间"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="form.endTime"
            placeholder="结束时间"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总号源数" prop="totalNumber">
          <el-input-number v-model="form.totalNumber" :min="1" :max="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
