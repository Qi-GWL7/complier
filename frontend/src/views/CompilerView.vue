<template>
  <div class="compiler-view">
    <!-- 顶部工具栏 -->
    <header class="h-12 flex items-center px-4 gap-3 relative z-10"
            style="background:#0d0d1a;border-bottom:1px solid rgba(255,255,255,0.06);">
      <router-link
        to="/"
        class="flex items-center gap-2 hover:opacity-80 transition-opacity no-underline"
      >
        <span class="text-lg">🥔</span>
        <span class="font-outfit font-medium text-sm text-white">薯言薯语</span>
      </router-link>
      <span class="text-xs font-mono" style="color:rgba(255,255,255,0.15);">/</span>
      <span class="font-outfit text-sm" style="color:rgba(255,255,255,0.35);">编译器工作区</span>

      <select
        class="text-xs font-mono rounded-md px-2.5 py-1 cursor-pointer border-0 outline-none appearance-none
               transition-all duration-200 hover:bg-white/10"
        style="background:rgba(255,255,255,0.06);color:rgba(255,255,255,0.5);"
        @change="loadExample($event.target.value)"
      >
        <option value="" selected>📂 载入示例 ▾</option>
        <option
          v-for="(ex, i) in examples"
          :key="i"
          :value="i"
          style="background:#1a1a2e;color:#e0e0e0;"
        >
          {{ ex.name }} — {{ ex.description }}
        </option>
      </select>

      <div class="ml-auto flex items-center gap-2">
        <span v-if="compileTime" class="text-xs font-mono mr-1" style="color:rgba(255,255,255,0.3);">
          {{ compileTime }}ms
        </span>
        <button
          class="px-5 py-1.5 text-white rounded-full font-outfit text-sm font-medium
                 transition-all duration-200
                 disabled:opacity-40 disabled:cursor-not-allowed
                 hover:-translate-y-px active:scale-[0.98]"
          :style="compiling
            ? 'background:#666;'
            : 'background:#ff6b8a;box-shadow:0 0 20px rgba(255,107,138,0.4),0 0 40px rgba(255,107,138,0.1);'"
          :disabled="compiling"
          @click="handleCompile"
        >
          <span v-if="compiling" class="flex items-center gap-1.5">
            <span class="inline-block w-3 h-3 border-2 border-white/30 border-t-white rounded-full animate-spin"></span>
            编译中
          </span>
          <span v-else>⚡ 编译</span>
        </button>
      </div>
    </header>

    <!-- 主工作区 -->
    <div class="flex relative z-10" style="height: calc(100vh - 48px);">
      <!-- 左侧：Monaco Editor -->
      <div class="w-[60%]" style="border-right:1px solid rgba(255,255,255,0.06); position:relative; background: linear-gradient(90deg, rgba(255,107,138,0.06) 0%, rgba(13,13,26,0) 45%, rgba(77,166,255,0.06) 55%, rgba(77,166,255,0.08) 100%);">
        <!-- LYJ 水印 — 编辑器左下 -->
        <div style="position:absolute;bottom:8px;left:12px;z-index:5;pointer-events:none;user-select:none;">
          <svg width="120" height="60" viewBox="0 0 80 40" style="position:absolute;bottom:-5px;left:-9px;">
            <path d="M 0 30 L 18 30 L 24 24 L 50 24" stroke="#ff6b8a" stroke-width="1" fill="none" opacity="0.12"/>
            <circle cx="18" cy="30" r="1.5" fill="#ff6b8a" opacity="0.12"/>
          </svg>
          <div class="circuit-text circuit-text-coral" style="font-size:32px;opacity:0.14;">LYJ</div>
        </div>
        <!-- WYQ 水印 — 编辑器右上 -->
        <div style="position:absolute;top:8px;right:12px;z-index:5;pointer-events:none;user-select:none;">
          <svg width="120" height="60" viewBox="0 0 80 40" style="position:absolute;top:-5px;right:-9px;">
            <path d="M 80 6 L 54 6 L 48 12 L 20 12" stroke="#4da6ff" stroke-width="1" fill="none" opacity="0.12"/>
            <circle cx="54" cy="6" r="1.5" fill="#4da6ff" opacity="0.12"/>
          </svg>
          <div class="circuit-text circuit-text-electric" style="font-size:32px;opacity:0.14;">WYQ</div>
        </div>
        <MonacoEditor v-model="sourceCode" />
      </div>

      <!-- 右侧：四张步骤卡片 -->
      <div class="w-[40%] overflow-y-auto p-4 space-y-3" style="background:rgba(13,13,26,0.5);">
        <StepCard title="词法分析" color="coral" :status="stepStatuses[0]" :error-message="stepErrors[0]">
          <TokenStream v-if="tokenData" :tokens="tokenData" />
        </StepCard>

        <StepCard title="语法分析" color="electric" :status="stepStatuses[1]" :error-message="stepErrors[1]">
          <AstTree v-if="astData" :ast="astData" />
        </StepCard>

        <StepCard title="语义分析" color="lemon" :status="stepStatuses[2]" :error-message="stepErrors[2]">
          <SymbolTableView v-if="symbolData" :symbols="symbolData" />
        </StepCard>

        <StepCard title="代码生成" color="mint" :status="stepStatuses[3]" :error-message="stepErrors[3]"
                  :show-copy-btn="stepStatuses[3] === 'done'" @copy="copyAssembly">
          <AssemblyView v-if="assemblyData" :code="assemblyData" />
        </StepCard>

        <div class="h-4"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import MonacoEditor from '@/components/MonacoEditor.vue'
import StepCard from '@/components/StepCard.vue'
import TokenStream from '@/components/TokenStream.vue'
import AstTree from '@/components/AstTree.vue'
import SymbolTableView from '@/components/SymbolTableView.vue'
import AssemblyView from '@/components/AssemblyView.vue'
import { ElMessage } from 'element-plus'
import { examples } from '@/examples'

const sourceCode = ref(`// 薯言薯语 — PotatoCC 编译器
// 请输入 C 子集代码，点击「编译」查看各阶段结果

int add(int a, int b) {
    return a + b;
}

int main() {
    int x;
    int y;
    x = 10;
    y = 20;
    return add(x, y);
}
`)

const compiling = ref(false)
const compileTime = ref(null)

const stepStatuses = ref(['waiting', 'waiting', 'waiting', 'waiting'])
const stepErrors = ref(['', '', '', ''])

// 原始数据（传递给可视化组件）
const tokenData = ref(null)
const astData = ref(null)
const symbolData = ref(null)
const assemblyData = ref(null)

let assemblyRef = ''

const handleCompile = async () => {
  const code = sourceCode.value.trim()
  if (!code) {
    ElMessage.warning('请先输入一些 C 代码')
    return
  }

  compiling.value = true
  compileTime.value = null
  stepStatuses.value = ['loading', 'waiting', 'waiting', 'waiting']
  stepErrors.value = ['', '', '', '']
  tokenData.value = null
  astData.value = null
  symbolData.value = null
  assemblyData.value = null

  const startTime = performance.now()

  try {
    const res = await fetch('/api/compile', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sourceCode: code }),
    })

    const elapsed = Math.round(performance.now() - startTime)
    compileTime.value = elapsed

    if (!res.ok) {
      const text = await res.text()
      throw new Error(`服务器错误 (${res.status}): ${text}`)
    }

    const data = await res.json()

    if (data.success) {
      tokenData.value = data.tokens
      astData.value = data.ast
      symbolData.value = data.symbols
      assemblyData.value = data.assembly || ''
      assemblyRef = data.assembly || ''
      stepErrors.value = ['', '', '', '']

      await nextTick()
      for (let i = 0; i < 4; i++) {
        await delay(i === 0 ? 0 : 200)
        stepStatuses.value[i] = 'done'
      }
    } else {
      const errors = data.errors || []
      const errorText = errors.join('\n')
      const failedStep = detectFailedStep(errorText)

      // 失败阶段之前的阶段：如果有数据则展示
      if (failedStep > 0 && data.tokens) tokenData.value = data.tokens
      if (failedStep > 1 && data.ast) astData.value = data.ast
      if (failedStep > 2 && data.symbols) symbolData.value = data.symbols

      for (let i = 0; i < failedStep; i++) {
        stepStatuses.value[i] = 'done'
      }

      stepStatuses.value[failedStep] = 'error'
      stepErrors.value[failedStep] = errorText || '未知编译错误'

      ElMessage.error('编译失败，请查看错误详情')
    }
  } catch (err) {
    compileTime.value = Math.round(performance.now() - startTime)
    stepStatuses.value = ['error', 'waiting', 'waiting', 'waiting']
    stepErrors.value[0] = err.message || '网络请求失败，请检查后端服务是否启动'
    ElMessage.error('编译请求失败')
  } finally {
    compiling.value = false
  }
}

const detectFailedStep = (errorText) => {
  const lower = errorText.toLowerCase()
  if (lower.includes('lex') || lower.includes('词法') || lower.includes('token') || lower.includes('非法字符') || lower.includes('unrecognized')) return 0
  if (lower.includes('parse') || lower.includes('语法') || lower.includes('syntax') || lower.includes('expected') || lower.includes('unexpected')) return 1
  if (lower.includes('semantic') || lower.includes('语义') || lower.includes('未定义') || lower.includes('类型') || lower.includes('undefined') || lower.includes('type')) return 2
  return 3
}

const copyAssembly = async () => {
  try {
    await navigator.clipboard.writeText(assemblyRef)
    ElMessage.success('汇编代码已复制到剪贴板')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

const loadExample = (value) => {
  if (value === '') return
  const idx = parseInt(value, 10)
  if (idx >= 0 && idx < examples.length) {
    sourceCode.value = examples[idx].code
  }
}

const delay = (ms) => new Promise((resolve) => setTimeout(resolve, ms))
</script>

<style scoped>
.compiler-view {
  height: 100%;
  overflow: hidden;
  position: relative;
  background: #0d0d1a;
}
</style>
