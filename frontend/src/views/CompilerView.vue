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

      <span class="text-xs font-mono mx-1" style="color:rgba(255,255,255,0.08);">|</span>
      <div class="flex items-center gap-1">
        <button
          v-for="ex in examples"
          :key="ex.name"
          class="px-2.5 py-1 text-xs rounded-full font-outfit transition-all duration-200 hover:-translate-y-px active:scale-[0.97]"
          style="background:rgba(255,255,255,0.04);color:rgba(255,255,255,0.45);border:1px solid rgba(255,255,255,0.06);"
          @click="loadExample(ex)"
        >{{ ex.name }}</button>
      </div>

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
      <div class="w-[60%] relative" style="border-right:1px solid rgba(255,255,255,0.06);">
        <!-- LYJ 水印（右上角） -->
        <div style="position:absolute;top:12px;right:16px;z-index:1;pointer-events:none;user-select:none;">
          <svg width="140" height="70" viewBox="0 0 140 70" style="position:absolute;top:-5px;right:-10px;">
            <path d="M 0 58 L 35 58 L 46 46 L 94 46" stroke="#ff6b8a" stroke-width="1" fill="none" opacity="0.18"/>
            <circle cx="35" cy="58" r="2.5" fill="#ff6b8a" opacity="0.18"/>
          </svg>
          <div class="circuit-text circuit-text-coral" style="font-size:48px;opacity:0.18;">LYJ</div>
        </div>
        <!-- WYQ 水印（左下角） -->
        <div style="position:absolute;bottom:12px;left:16px;z-index:1;pointer-events:none;user-select:none;">
          <svg width="140" height="70" viewBox="0 0 140 70" style="position:absolute;bottom:-5px;left:-10px;">
            <path d="M 140 12 L 105 12 L 94 23 L 46 23" stroke="#4da6ff" stroke-width="1" fill="none" opacity="0.18"/>
            <circle cx="105" cy="12" r="2.5" fill="#4da6ff" opacity="0.18"/>
          </svg>
          <div class="circuit-text circuit-text-electric" style="font-size:48px;opacity:0.18;">WYQ</div>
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
          <div class="flex gap-1 mb-3">
            <button
              @click.stop="semanticTab = 'symbols'"
              class="px-3 py-1 text-xs rounded-full font-outfit transition-all duration-200"
              :style="semanticTab === 'symbols'
                ? 'background:rgba(255,212,59,0.15);color:#ffd43b;border:1px solid rgba(255,212,59,0.3);'
                : 'background:rgba(255,255,255,0.04);color:rgba(255,255,255,0.35);border:1px solid rgba(255,255,255,0.06);'"
            >符号表</button>
            <button
              @click.stop="semanticTab = 'quadruples'"
              class="px-3 py-1 text-xs rounded-full font-outfit transition-all duration-200"
              :style="semanticTab === 'quadruples'
                ? 'background:rgba(255,212,59,0.15);color:#ffd43b;border:1px solid rgba(255,212,59,0.3);'
                : 'background:rgba(255,255,255,0.04);color:rgba(255,255,255,0.35);border:1px solid rgba(255,255,255,0.06);'"
            >四元式</button>
          </div>
          <SymbolTableView v-if="semanticTab === 'symbols' && symbolData" :symbols="symbolData" />
          <QuadrupleTableView v-if="semanticTab === 'quadruples' && quadruplesData" :quadruples="quadruplesData" />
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
import QuadrupleTableView from '@/components/QuadrupleTableView.vue'
import AssemblyView from '@/components/AssemblyView.vue'
import { ElMessage } from 'element-plus'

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

const examples = [
  {
    name: '函数',
    code: `// 函数定义与调用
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
`,
  },
  {
    name: '分支',
    code: `// if-else 条件分支
int main() {
    int score;
    score = 85;
    if (score >= 60) {
        return 1;
    } else {
        return 0;
    }
}
`,
  },
  {
    name: '循环',
    code: `// while 循环求和
int main() {
    int i;
    int sum;
    i = 1;
    sum = 0;
    while (i <= 10) {
        sum = sum + i;
        i = i + 1;
    }
    return sum;
}
`,
  },
  {
    name: '综合',
    code: `// 综合示例：变量、分支、循环、函数
int max(int a, int b) {
    if (a > b) {
        return a;
    } else {
        return b;
    }
}

int main() {
    int n;
    int result;
    n = 7;
    result = 1;
    while (n > 0) {
        result = result * n;
        n = n - 1;
    }
    return max(result, 100);
}
`,
  },
]

const loadExample = (ex) => {
  sourceCode.value = ex.code
}

const compiling = ref(false)
const compileTime = ref(null)

const stepStatuses = ref(['waiting', 'waiting', 'waiting', 'waiting'])
const stepErrors = ref(['', '', '', ''])

// 原始数据（传递给可视化组件）
const tokenData = ref(null)
const astData = ref(null)
const symbolData = ref(null)
const quadruplesData = ref(null)
const assemblyData = ref(null)
const semanticTab = ref('symbols')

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
  quadruplesData.value = null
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
      quadruplesData.value = data.quadruples || []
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
