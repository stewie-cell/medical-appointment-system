<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { createDoctor, deleteDoctor, listDoctors, updateDoctor } from '@/api/doctor'
import { listDepartments } from '@/api/department'
import { DOCTOR_TITLES } from '@/constants'
import type { Department, Doctor, DoctorParams, DoctorUpdateParams } from '@/types'

interface DoctorForm {
  username: string
  password: string
  realName: string
  idCard: string
  phone: string
  departmentId: number | undefined
  title: string
  intro: string
}

const loading = ref(false)
const list = ref<Doctor[]>([])
const departments = ref<Department[]>([])
const keyword = ref('')
const deptFilter = ref<number | undefined>(undefined)

const filteredList = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  return list.value.filter((d) => {
    const matchK =
      !k ||
      (d.realName ?? '').toLowerCase().includes(k) ||
      (d.username ?? '').toLowerCase().includes(k)
    const matchD = !deptFilter.value || d.departmentId === deptFilter.value
    return matchK && matchD
  })
})

const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const isEdit = computed(() => editingId.value !== null)
const dialogTitle = computed(() => (isEdit.value ? '编辑医生' : '新增医生'))
const formRef = ref<FormInstance>()
const form = reactive<DoctorForm>({
  username: '',
  password: '',
  realName: '',
  idCard: '',
  phone: '',
  departmentId: undefined,
  title: '',
  intro: '',
})

const rules = computed<FormRules<DoctorForm>>(() => ({
  username: isEdit.value ? [] : [{ required: true, message: '请输入登录用户名', trigger: 'blur' }],
  password: isEdit.value ? [] : [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属科室', trigger: 'change' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
}))

function titleTagType(title?: string) {
  if (title === '主任医师') return 'danger'
  if (title === '副主任医师') return 'warning'
  if (title === '主治医师') return 'success'
  return 'info'
}

function resetForm() {
  Object.assign(form, {
    username: '',
    password: '',
    realName: '',
    idCard: '',
    phone: '',
    departmentId: undefined,
    title: '',
    intro: '',
  })
}

async function loadData() {
  loading.value = true
  try {
    const [docs, depts] = await Promise.all([listDoctors(), listDepartments()])
    list.value = docs ?? []
    departments.value = depts ?? []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: Doctor) {
  editingId.value = row.id
  resetForm()
  Object.assign(form, {
    username: row.username ?? '',
    realName: row.realName ?? '',
    departmentId: row.departmentId,
    title: row.title ?? '',
    intro: row.intro ?? '',
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value && editingId.value != null) {
      const payload: DoctorUpdateParams = {
        realName: form.realName,
        idCard: form.idCard,
        phone: form.phone,
        departmentId: form.departmentId as number,
        title: form.title,
        intro: form.intro,
      }
      await updateDoctor(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      const payload: DoctorParams = { ...form, departmentId: form.departmentId as number }
      await createDoctor(payload)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

function handleDelete(row: Doctor) {
  ElMessageBox.confirm(`确定删除医生「${row.realName || row.username}」吗？`, '提示', {
    type: 'warning',
  })
    .then(async () => {
      await deleteDoctor(row.id)
      ElMessage.success('删除成功')
      await loadData()
    })
    .catch(() => {})
}

onMounted(loadData)
</script>

<template>
  <div class="page">
    <div class="panel">
      <div class="panel-head">
        <div class="panel-title">
          医生管理
          <el-tag round type="info" effect="plain">共 {{ filteredList.length }} 人</el-tag>
        </div>
        <div class="toolbar-row">
          <el-select
            v-model="deptFilter"
            placeholder="全部科室"
            clearable
            style="width: 150px"
          >
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
          <el-input
            v-model="keyword"
            placeholder="搜索姓名 / 登录名"
            :prefix-icon="'Search'"
            clearable
            style="width: 200px"
          />
          <el-button type="primary" :icon="'Plus'" @click="openCreate">新增医生</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredList" border stripe empty-text="暂无医生数据">
        <el-table-column label="医生" min-width="160">
          <template #default="{ row }">
            <div class="doc-cell">
              <span class="doc-avatar">{{ (row.realName || row.username || '?').charAt(0) }}</span>
              <div class="doc-meta">
                <span class="doc-name">{{ row.realName || '-' }}</span>
                <span class="doc-login">@{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" label="所属科室" width="140" />
        <el-table-column label="职称" width="130">
          <template #default="{ row }">
            <el-tag v-if="row.title" :type="titleTagType(row.title)" effect="light">{{ row.title }}</el-tag>
            <span v-else style="color: #c0c4cc">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="intro" label="简介" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="'Edit'" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="'Delete'" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="540px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="登录用户名" prop="username">
          <el-input v-model="form.username" placeholder="用于医生登录" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="初始登录密码" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="所属科室" prop="departmentId">
          <el-select v-model="form.departmentId" placeholder="请选择科室" style="width: 100%">
            <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" placeholder="请选择职称" clearable style="width: 100%">
            <el-option v-for="t in DOCTOR_TITLES" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.intro" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.doc-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.doc-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--brand-grad);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.doc-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}
.doc-name {
  font-weight: 600;
  color: var(--text-strong);
}
.doc-login {
  font-size: 12px;
  color: var(--text-muted);
}
</style>
