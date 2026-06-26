<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { login } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { BACKEND_ROLES } from '@/constants'
import type { LoginParams } from '@/types'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive<LoginParams>({ username: '', password: '' })

const rules: FormRules<LoginParams> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const features = [
  { icon: 'OfficeBuilding', title: '科室与医生管理', desc: '集中维护科室、医生与排班' },
  { icon: 'DataLine', title: '数据可视化看板', desc: '号源使用与预约趋势一目了然' },
  { icon: 'Tickets', title: '预约与诊疗闭环', desc: '从挂号到病历的完整流程' },
  { icon: 'Lock', title: 'JWT 安全鉴权', desc: '按角色精细化权限控制' },
]

function quickFill(u: string, p: string) {
  form.username = u
  form.password = p
}

async function handleLogin() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = await login({ ...form })
    if (!BACKEND_ROLES.includes(data.role)) {
      ElMessage.warning('该后台仅向管理员 / 医生开放，患者请使用预约端')
      return
    }
    userStore.setLoginData(data)
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.replace(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-shell">
      <!-- 左侧品牌区 -->
      <aside class="brand-panel">
        <div class="blob blob-1" />
        <div class="blob blob-2" />
        <div class="brand-top">
          <div class="logo-badge"><el-icon :size="26"><FirstAidKit /></el-icon></div>
          <div>
            <div class="brand-name">社区门诊预约挂号</div>
            <div class="brand-sub">Medical Appointment Platform</div>
          </div>
        </div>

        <div class="brand-hero">
          <h1>让社区诊疗<br />更高效、更有序</h1>
          <p>一体化的科室、医生、排班与预约管理后台</p>
        </div>

        <ul class="feature-list">
          <li v-for="f in features" :key="f.title">
            <span class="feat-icon"><el-icon :size="18"><component :is="f.icon" /></el-icon></span>
            <span class="feat-text">
              <b>{{ f.title }}</b>
              <small>{{ f.desc }}</small>
            </span>
          </li>
        </ul>

        <div class="brand-foot">© 2026 Medical Appointment System</div>
      </aside>

      <!-- 右侧登录表单 -->
      <section class="form-panel">
        <div class="form-inner">
          <h2 class="welcome-title">欢迎回来 👋</h2>
          <p class="welcome-sub">请登录你的管理后台账号</p>

          <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" :prefix-icon="'User'" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                :prefix-icon="'Lock'"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="submit" :loading="loading" @click="handleLogin">
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="quick-accounts">
            <span class="qa-label">快速体验</span>
            <el-button text bg size="small" @click="quickFill('admin', 'admin123')">
              管理员 admin
            </el-button>
            <el-button text bg size="small" @click="quickFill('zhangsan', '123456')">
              医生 zhangsan
            </el-button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(1200px 600px at 10% 10%, #e8eefc 0%, #f3f5fb 45%, #eef6fb 100%);
  padding: 24px;
}
.login-shell {
  width: 980px;
  max-width: 100%;
  min-height: 580px;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  background: #fff;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(20, 40, 90, 0.18);
}

/* 品牌区 */
.brand-panel {
  position: relative;
  padding: 40px 38px;
  color: #fff;
  background: var(--brand-grad);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.35;
}
.blob-1 {
  width: 220px;
  height: 220px;
  background: #ffffff;
  top: -60px;
  right: -50px;
  opacity: 0.18;
}
.blob-2 {
  width: 160px;
  height: 160px;
  background: #7dd3fc;
  bottom: 40px;
  left: -40px;
  opacity: 0.25;
}
.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 1;
}
.logo-badge {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(6px);
}
.brand-name {
  font-size: 18px;
  font-weight: 700;
}
.brand-sub {
  font-size: 12px;
  opacity: 0.8;
  letter-spacing: 0.5px;
}
.brand-hero {
  margin: 38px 0 30px;
  z-index: 1;
}
.brand-hero h1 {
  font-size: 30px;
  line-height: 1.3;
  margin: 0 0 12px;
  font-weight: 800;
}
.brand-hero p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}
.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  z-index: 1;
}
.feature-list li {
  display: flex;
  align-items: center;
  gap: 12px;
}
.feat-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.feat-text {
  display: flex;
  flex-direction: column;
}
.feat-text b {
  font-size: 14px;
  font-weight: 600;
}
.feat-text small {
  font-size: 12px;
  opacity: 0.82;
}
.brand-foot {
  margin-top: auto;
  padding-top: 24px;
  font-size: 12px;
  opacity: 0.7;
  z-index: 1;
}

/* 表单区 */
.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}
.form-inner {
  width: 100%;
  max-width: 320px;
}
.welcome-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 800;
  color: var(--text-strong);
}
.welcome-sub {
  margin: 0 0 26px;
  color: var(--text-muted);
  font-size: 14px;
}
.submit {
  width: 100%;
  font-weight: 600;
  letter-spacing: 4px;
  background: var(--brand-grad);
  border: none;
}
.quick-accounts {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.qa-label {
  font-size: 12px;
  color: var(--text-muted);
}

@media (max-width: 880px) {
  .login-shell {
    grid-template-columns: 1fr;
    width: 420px;
    min-height: auto;
  }
  .brand-panel {
    display: none;
  }
}
</style>
