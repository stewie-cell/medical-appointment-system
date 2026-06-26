<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  createDepartment,
  deleteDepartment,
  listDepartments,
  updateDepartment,
} from '@/api/department'
import type { Department, DepartmentParams } from '@/types'

const loading = ref(false)
const list = ref<Department[]>([])
const keyword = ref('')

const filteredList = computed(() => {
  const k = keyword.value.trim().toLowerCase()
  if (!k) return list.value
  return list.value.filter(
    (d) => d.name.toLowerCase().includes(k) || (d.description ?? '').toLowerCase().includes(k),
  )
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<DepartmentParams>({ name: '', description: '' })

const rules: FormRules<DepartmentParams> = {
  name: [{ required: true, message: '请输入科室名称', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    list.value = (await listDepartments()) ?? []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  dialogTitle.value = '新增科室'
  form.name = ''
  form.description = ''
  dialogVisible.value = true
}

function openEdit(row: Department) {
  editingId.value = row.id
  dialogTitle.value = '编辑科室'
  form.name = row.name
  form.description = row.description ?? ''
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value == null) {
      await createDepartment({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateDepartment(editingId.value, { ...form })
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    await loadData()
  } finally {
    submitting.value = false
  }
}

function handleDelete(row: Department) {
  ElMessageBox.confirm(`确定删除科室「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteDepartment(row.id)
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
          科室管理
          <el-tag round type="info" effect="plain">共 {{ filteredList.length }} 个</el-tag>
        </div>
        <div class="toolbar-row">
          <el-input
            v-model="keyword"
            placeholder="搜索科室名称 / 描述"
            :prefix-icon="'Search'"
            clearable
            style="width: 220px"
          />
          <el-button type="primary" :icon="'Plus'" @click="openCreate">新增科室</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredList" border stripe empty-text="暂无科室数据">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="科室名称" width="180" />
        <el-table-column prop="description" label="科室描述" show-overflow-tooltip />
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ (row.createTime || '').replace('T', ' ').slice(0, 19) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="'Edit'" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="'Delete'" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="科室名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="科室描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入科室描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
