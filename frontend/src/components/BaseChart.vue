<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

// 图表配置由调用方以 EChartsOption 构建并保证类型；
// 此处放宽为 any，规避 vue-tsc 对 echarts 复杂类型在 defineProps 中的类型摩擦
const props = defineProps<{
  option: any
  height?: string
  loading?: boolean
}>()

const el = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

function render() {
  if (chart && props.option) {
    chart.setOption(props.option, true)
  }
}

function resize() {
  chart?.resize()
}

onMounted(() => {
  if (el.value) {
    chart = echarts.init(el.value)
    render()
    window.addEventListener('resize', resize)
  }
})

watch(
  () => props.option,
  () => render(),
  { deep: true },
)

watch(
  () => props.loading,
  (v) => {
    if (!chart) return
    if (v) chart.showLoading('default', { maskColor: 'rgba(255,255,255,0.6)' })
    else chart.hideLoading()
  },
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
  chart = null
})
</script>

<template>
  <div ref="el" :style="{ width: '100%', height: height || '320px' }" />
</template>
