<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { EChartsOption } from 'echarts'
import { useUserStore } from '@/stores/user'
import { ROLE_LABELS } from '@/constants'
import { listDepartments } from '@/api/department'
import { listDoctors } from '@/api/doctor'
import { getDoctorAppointments } from '@/api/appointment'
import { getDoctorRecords } from '@/api/record'
import { getSchedulesByDoctor } from '@/api/schedule'
import BaseChart from '@/components/BaseChart.vue'

const router = useRouter()
const userStore = useUserStore()

const roleLabel = computed(() => ROLE_LABELS[userStore.role] ?? userStore.role)
const isAdmin = computed(() => userStore.role === 'admin')
const isDoctor = computed(() => userStore.role === 'doctor')

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const today = computed(() =>
  new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long',
  }).format(new Date()),
)

interface StatCard {
  label: string
  value: number
  icon: string
  grad: string
}
const stats = ref<StatCard[]>([])
const barOption = ref<EChartsOption>({})
const pieOption = ref<EChartsOption>({})
const barTitle = ref('')
const pieTitle = ref('')
const loading = ref(false)

const palette = ['#2563eb', '#06b6d4', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444', '#ec4899']

const quickLinks = computed(() =>
  isAdmin.value
    ? [
        { title: '科室管理', path: '/departments', icon: 'OfficeBuilding' },
        { title: '医生管理', path: '/doctors', icon: 'UserFilled' },
        { title: '排班管理', path: '/schedules', icon: 'Calendar' },
      ]
    : [
        { title: '排班管理', path: '/schedules', icon: 'Calendar' },
        { title: '患者预约', path: '/appointments', icon: 'Tickets' },
        { title: '诊疗记录', path: '/records', icon: 'Document' },
      ],
)

function barBase(categories: string[], data: number[], color: string): EChartsOption {
  return {
    grid: { left: 10, right: 16, top: 24, bottom: 10, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category',
      data: categories,
      axisLine: { lineStyle: { color: '#e5e9f2' } },
      axisLabel: { color: '#8a94a6', interval: 0 },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f0f2f7' } },
      axisLabel: { color: '#8a94a6' },
    },
    series: [
      {
        type: 'bar',
        data,
        barWidth: '46%',
        itemStyle: { color, borderRadius: [8, 8, 0, 0] },
      },
    ],
  }
}

function pieBase(data: { name: string; value: number }[]): EChartsOption {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, icon: 'circle', textStyle: { color: '#56607a' } },
    color: palette,
    series: [
      {
        type: 'pie',
        radius: ['46%', '70%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data,
      },
    ],
  }
}

async function loadAdmin() {
  const [depts, docs] = await Promise.all([listDepartments(), listDoctors()])
  const deptList = depts ?? []
  const docList = docs ?? []

  const seniorTitles = ['主任医师', '副主任医师']
  const seniorCount = docList.filter((d) => d.title && seniorTitles.includes(d.title)).length
  const coveredDepts = new Set(docList.map((d) => d.departmentId)).size

  stats.value = [
    { label: '科室总数', value: deptList.length, icon: 'OfficeBuilding', grad: 'linear-gradient(135deg,#2563eb,#3b82f6)' },
    { label: '医生总数', value: docList.length, icon: 'UserFilled', grad: 'linear-gradient(135deg,#06b6d4,#22d3ee)' },
    { label: '高级职称', value: seniorCount, icon: 'Medal', grad: 'linear-gradient(135deg,#10b981,#34d399)' },
    { label: '已配医生科室', value: coveredDepts, icon: 'Connection', grad: 'linear-gradient(135deg,#f59e0b,#fbbf24)' },
  ]

  // 各科室医生人数
  const byDept = new Map<string, number>()
  deptList.forEach((d) => byDept.set(d.name, 0))
  docList.forEach((d) => {
    const k = d.departmentName ?? '未分配'
    byDept.set(k, (byDept.get(k) ?? 0) + 1)
  })
  barTitle.value = '各科室医生人数'
  barOption.value = barBase([...byDept.keys()], [...byDept.values()], '#2563eb')

  // 职称分布
  const byTitle = new Map<string, number>()
  docList.forEach((d) => {
    const k = d.title || '未填写'
    byTitle.set(k, (byTitle.get(k) ?? 0) + 1)
  })
  pieTitle.value = '医生职称分布'
  pieOption.value = pieBase([...byTitle.entries()].map(([name, value]) => ({ name, value })))
}

async function loadDoctor() {
  const docs = await listDoctors()
  const me = (docs ?? []).find((d) => d.username === userStore.userInfo?.username)

  const [appts, records] = await Promise.all([
    getDoctorAppointments().catch(() => []),
    getDoctorRecords().catch(() => []),
  ])
  const apptList = appts ?? []
  const pending = apptList.filter((a) => a.status === 'pending').length
  const completed = apptList.filter((a) => a.status === 'completed').length
  const cancelled = apptList.filter((a) => a.status === 'cancelled').length

  stats.value = [
    { label: '预约总数', value: apptList.length, icon: 'Tickets', grad: 'linear-gradient(135deg,#2563eb,#3b82f6)' },
    { label: '待就诊', value: pending, icon: 'Clock', grad: 'linear-gradient(135deg,#f59e0b,#fbbf24)' },
    { label: '已就诊', value: completed, icon: 'CircleCheck', grad: 'linear-gradient(135deg,#10b981,#34d399)' },
    { label: '诊疗记录', value: (records ?? []).length, icon: 'Document', grad: 'linear-gradient(135deg,#06b6d4,#22d3ee)' },
  ]

  pieTitle.value = '预约状态分布'
  pieOption.value = pieBase(
    [
      { name: '待就诊', value: pending },
      { name: '已就诊', value: completed },
      { name: '已取消', value: cancelled },
    ].filter((x) => x.value > 0),
  )

  // 近期排班号源使用
  if (me) {
    const schedules = (await getSchedulesByDoctor(me.id).catch(() => [])) ?? []
    const recent = schedules.slice(0, 8)
    const cats = recent.map((s) => `${(s.scheduleDate || '').slice(5)} ${s.startTime?.slice(0, 5) ?? ''}`)
    const used = recent.map((s) => s.totalNumber - s.availableNumber)
    const left = recent.map((s) => s.availableNumber)
    barTitle.value = '近期排班号源使用'
    barOption.value = {
      grid: { left: 10, right: 16, top: 30, bottom: 10, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      legend: { right: 0, top: 0, textStyle: { color: '#56607a' } },
      xAxis: {
        type: 'category',
        data: cats,
        axisLabel: { color: '#8a94a6', interval: 0, rotate: cats.length > 5 ? 30 : 0 },
        axisLine: { lineStyle: { color: '#e5e9f2' } },
        axisTick: { show: false },
      },
      yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f2f7' } }, axisLabel: { color: '#8a94a6' } },
      series: [
        { name: '已约', type: 'bar', stack: 't', data: used, itemStyle: { color: '#2563eb', borderRadius: [0, 0, 0, 0] }, barWidth: '46%' },
        { name: '余号', type: 'bar', stack: 't', data: left, itemStyle: { color: '#d6e2fb', borderRadius: [6, 6, 0, 0] }, barWidth: '46%' },
      ],
    }
  } else {
    barTitle.value = '近期排班号源使用'
    barOption.value = barBase([], [], '#2563eb')
  }
}

onMounted(async () => {
  loading.value = true
  try {
    if (isAdmin.value) await loadAdmin()
    else if (isDoctor.value) await loadDoctor()
  } catch {
    /* 降级：不阻断页面 */
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page">
    <!-- 欢迎横幅 -->
    <div class="banner">
      <div class="banner-blob" />
      <div class="banner-text">
        <h2>{{ greeting }}，{{ userStore.realName || userStore.userInfo?.username }}！</h2>
        <p>{{ today }} · 当前身份「{{ roleLabel }}」，祝你工作顺利</p>
      </div>
      <div class="banner-quick">
        <button v-for="link in quickLinks" :key="link.path" class="qbtn" @click="router.push(link.path)">
          <el-icon :size="18"><component :is="link.icon" /></el-icon>
          <span>{{ link.title }}</span>
        </button>
      </div>
    </div>

    <!-- 指标卡 -->
    <div class="stat-grid">
      <div v-for="s in stats" :key="s.label" class="stat-card" :style="{ background: s.grad }">
        <div class="stat-icon"><el-icon :size="24"><component :is="s.icon" /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <div class="panel">
          <div class="panel-title">{{ barTitle }}</div>
          <BaseChart :option="barOption" :loading="loading" height="320px" />
        </div>
      </el-col>
      <el-col :xs="24" :lg="10">
        <div class="panel">
          <div class="panel-title">{{ pieTitle }}</div>
          <BaseChart :option="pieOption" :loading="loading" height="320px" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.banner {
  position: relative;
  overflow: hidden;
  border-radius: var(--card-radius);
  background: var(--brand-grad);
  color: #fff;
  padding: 26px 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  box-shadow: 0 10px 30px rgba(37, 99, 235, 0.28);
}
.banner-blob {
  position: absolute;
  width: 260px;
  height: 260px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  top: -120px;
  right: -40px;
}
.banner-text {
  z-index: 1;
}
.banner-text h2 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 800;
}
.banner-text p {
  margin: 0;
  opacity: 0.92;
  font-size: 14px;
}
.banner-quick {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  z-index: 1;
}
.qbtn {
  display: flex;
  align-items: center;
  gap: 6px;
  border: none;
  cursor: pointer;
  padding: 8px 14px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.16);
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  transition: background 0.2s;
}
.qbtn:hover {
  background: rgba(255, 255, 255, 0.28);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.stat-card {
  border-radius: var(--card-radius);
  padding: 20px;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--card-shadow);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--card-shadow-hover);
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.22);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-value {
  font-size: 28px;
  font-weight: 800;
  line-height: 1;
}
.stat-label {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.92;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
