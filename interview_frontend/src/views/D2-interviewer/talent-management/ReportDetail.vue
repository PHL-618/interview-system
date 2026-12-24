<template>
  <div class="interview-analysis-report">
    <!-- 返回按钮 -->
    <el-button class="back-btn" type="info" plain @click="goBack" :icon="ArrowLeft">
      返回人才管理
    </el-button>
    
    <!-- 数据加载状态 - 骨架屏 -->
    <div v-if="isLoadingData" class="skeleton-container">
      <!-- 骨架屏头部 -->
      <div class="skeleton-header">
        <div class="skeleton-header-left">
          <div class="skeleton-title"></div>
          <div class="skeleton-subtitle"></div>
          <div class="skeleton-info-row">
            <div class="skeleton-info-item" v-for="i in 3" :key="i">
              <div class="skeleton-icon"></div>
              <div class="skeleton-text-group">
                <div class="skeleton-label"></div>
                <div class="skeleton-value"></div>
              </div>
            </div>
          </div>
        </div>
        <div class="skeleton-header-right">
          <div class="skeleton-score">
            <div class="skeleton-score-label"></div>
            <div class="skeleton-score-number"></div>
          </div>
          <div class="skeleton-button"></div>
        </div>
      </div>
      
      <!-- 骨架屏图表区域 -->
      <div class="skeleton-charts">
        <!-- 第一行 -->
        <div class="skeleton-chart-row">
          <div class="skeleton-chart skeleton-chart-wide">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
          <div class="skeleton-chart skeleton-chart-narrow">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
        </div>
        
        <!-- 第二行 -->
        <div class="skeleton-chart-row">
          <div class="skeleton-chart">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
          <div class="skeleton-chart">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
        </div>
        
        <!-- 第三行 -->
        <div class="skeleton-chart-row">
          <div class="skeleton-chart">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
          <div class="skeleton-chart">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
              <div class="skeleton-button-small"></div>
            </div>
            <div class="skeleton-chart-content"></div>
          </div>
        </div>
        
        <!-- 第四行 - 全宽 -->
        <div class="skeleton-chart-row">
          <div class="skeleton-chart skeleton-chart-full">
            <div class="skeleton-chart-header">
              <div class="skeleton-chart-title"></div>
              <div class="skeleton-button-small"></div>
            </div>
            <div class="skeleton-analysis-content">
              <div class="skeleton-analysis-section" v-for="i in 3" :key="i">
                <div class="skeleton-section-title"></div>
                <div class="skeleton-section-content">
                  <div class="skeleton-text-line" v-for="j in 2" :key="j"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 数据加载错误 -->
    <el-alert
      v-if="dataLoadError && !isLoadingData"
      :title="dataLoadError"
      type="error"
      show-icon
      :closable="false"
      class="error-alert"
    />
    
    <!-- 顶部统计区 -->
    <div class="report-header">
      <div class="header-main">
        <!-- 左侧标题和信息区 -->
        <div class="header-left">
          <div class="title-section">
            <h1 class="main-title">面试分析报告</h1>
            <p class="sub-title">Interview Analysis Report</p>
          </div>
          <div class="info-row">
            <div class="info-item">
              <div class="info-icon-wrapper">
                <el-icon class="info-icon"><User /></el-icon>
              </div>
              <div class="info-content">
                <span class="info-label">候选人</span>
                <span class="info-value">{{ candidateName }}</span>
              </div>
            </div>
            <div class="info-divider"></div>
            <div class="info-item">
              <div class="info-icon-wrapper">
                <el-icon class="info-icon"><Briefcase /></el-icon>
              </div>
              <div class="info-content">
                <span class="info-label">职位</span>
                <span class="info-value">{{ position }}</span>
              </div>
            </div>
            <div class="info-divider"></div>
            <div class="info-item">
              <div class="info-icon-wrapper">
                <el-icon class="info-icon"><Timer /></el-icon>
              </div>
              <div class="info-content">
                <span class="info-label">面试时间</span>
                <span class="info-value">{{ formatDateTime(reportData.interviewTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧评分和操作区 -->
        <div class="header-right">
          <div class="score-section">
            <div class="score-label">综合评分</div>
            <div class="score-display">
              <span class="current-score">{{ reportData.totalScore }}</span>
              <span class="total-score">/100</span>
            </div>
            <div class="score-desc">Overall Score</div>
          </div>
          <el-button
              type="primary"
              @click="exportReport"
              :icon="Download"
              class="export-btn"
              size="large"
          >
            导出报告
          </el-button>
        </div>
      </div>
    </div>

    <!-- 核心图表区 -->
    <div v-if="!isLoadingData && !dataLoadError && showContent" class="report-content" :class="{ 'content-fade-in': isDataReady }">
      <!-- 第一行卡片 -->
      <div class="chart-row">
        <el-card class="chart-card medium-chart expression-chart expression-wide">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon class="card-icon"><UserFilled /></el-icon>
                <span>表情分析</span>
              </div>
            </div>
          </template>
          <div class="chart-container" ref="expressionChartRef"></div>
        </el-card>

        <el-card class="chart-card medium-chart star-chart star-narrow">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon class="card-icon"><PieChart /></el-icon>
                <span>STAR结构完整度</span>
                <el-tooltip content="情境(Situation)、任务(Task)、行动(Action)、结果(Result)">
                  <el-icon><QuestionFilled /></el-icon>
                </el-tooltip>
              </div>
            </div>
          </template>
          <div class="chart-container" ref="starChartRef"></div>
        </el-card>
      </div>

      <!-- 第二行卡片 -->
      <div class="chart-row">
        <el-card class="chart-card medium-chart answer-quality-chart">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon class="card-icon"><DocumentChecked /></el-icon>
                <span>问题回答质量分析</span>
              </div>
            </div>
          </template>
          <div class="chart-container" ref="answerQualityChartRef"></div>
        </el-card>
        <el-card class="chart-card medium-chart tech-analysis-chart">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon class="card-icon"><DocumentChecked /></el-icon>
                <span>技术能力分析</span>
              </div>
            </div>
          </template>
          <div class="tech-analysis-container">
            <!-- 综合得分标题 -->
            <div class="overall-score-header">
              <h3 class="score-title">
                <el-icon class="score-icon"><Trophy /></el-icon>
                综合技术得分：<span class="score-highlight">{{ techAnalysisData.overallScore }}分</span>
              </h3>
            </div>

            <!-- 分项得分分析 -->
            <div class="score-breakdown">
              <div class="score-item" v-if="techAnalysisData.basicQaAnalysis">
                <div class="score-item-header">
                  <el-icon class="item-icon"><DocumentChecked /></el-icon>
                  <span class="item-title">基础知识掌握</span>
                  <span class="item-score">{{ getBasicQaScore() }}分</span>
                </div>
                <div class="score-item-description">
                  {{ getBasicQaAnalysis() }}
                </div>
              </div>

              <div class="score-item" v-if="techAnalysisData.codeAnalysis">
                <div class="score-item-header">
                  <el-icon class="item-icon"><Monitor /></el-icon>
                  <span class="item-title">编程实战能力</span>
                  <span class="item-score">{{ getCodeScore() }}分</span>
                </div>
                <div class="score-item-description">
                  {{ getCodeAnalysisDescription() }}
                </div>
              </div>

              <div class="score-item" v-if="!techAnalysisData.basicQaAnalysis && !techAnalysisData.codeAnalysis">
                <div class="evaluation-pending">
                  <el-icon class="pending-icon"><Loading /></el-icon>
                  <span class="pending-text">技术评估正在进行中...</span>
                </div>
              </div>
            </div>

            <!-- AI 总体评估 -->
            <div class="ai-summary-section" v-if="techAnalysisData.summary">
              <div class="summary-header">
                <el-icon class="summary-icon"><MagicStick /></el-icon>
                <span class="summary-title">答题情况</span>
              </div>
              <div class="summary-content">
                <p class="summary-text">{{ formatTechSummary(techAnalysisData.summary) }}</p>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 第三行卡片 -->
      <div class="chart-row">
        <div class="chart-card medium-chart introduction-chart">
          <IntroductionAnalysisChart :sessionId="sessionId" />
        </div>
        <el-card class="chart-card medium-chart ability-chart">
          <template #header>
            <div class="card-header">
              <div class="header-title">
              <el-icon class="card-icon"><PieChart /></el-icon>
              <span>能力评估矩阵</span>
              </div>
              <div class="header-actions">
                <el-button 
                  v-if="!isAbilityMatrixGenerated && !isGeneratingAbilityMatrix"
                  type="primary" 
                  size="small" 
                  @click="handleGenerateAbilityMatrix"
                  :icon="MagicStick"
                >
                  AI分析
                </el-button>
                <el-button 
                  v-if="isGeneratingAbilityMatrix"
                  type="primary" 
                  size="small" 
                  loading
                  disabled
                >
                  分析中...
                </el-button>
                <el-button 
                  v-if="isAbilityMatrixGenerated && !isGeneratingAbilityMatrix"
                  type="success" 
                  size="small"
                  @click="handleGenerateAbilityMatrix"
                  :icon="MagicStick"
                >
                  再次分析
                </el-button>
              </div>
            </div>
          </template>
          <div class="chart-container" ref="abilityChartRef"></div>
        </el-card>
      </div>

      <!-- 第四行：AI综合分析简报 -->
      <div class="chart-row full-width-row">
        <!-- AI综合分析简报 -->
        <el-card class="analysis-card full-width-card">
          <template #header>
            <div class="card-header">
              <div class="header-title">
              <el-icon class="card-icon"><MagicStick /></el-icon>
              <span>AI综合分析简报</span>
              </div>
              <div class="header-actions">
                <el-button 
                  v-if="!isComprehensiveAnalysisGenerated && !isGeneratingComprehensiveAnalysis"
                  type="primary" 
                  size="small" 
                  @click="handleGenerateComprehensiveAnalysis"
                  :icon="MagicStick"
                >
                  AI分析
                </el-button>
                <el-button 
                  v-if="isGeneratingComprehensiveAnalysis"
                  type="primary" 
                  size="small" 
                  loading
                  disabled
                >
                  分析中...
                </el-button>
                <el-button 
                  v-if="isComprehensiveAnalysisGenerated && !isGeneratingComprehensiveAnalysis"
                  type="success" 
                  size="small"
                  @click="handleGenerateComprehensiveAnalysis"
                  :icon="MagicStick"
                >
                  再次分析
                </el-button>
              </div>
            </div>
          </template>
          <div class="analysis-content">
            <div v-if="!isComprehensiveAnalysisGenerated && !isGeneratingComprehensiveAnalysis" class="analysis-placeholder">
              <div class="placeholder-content">
                <el-icon class="placeholder-icon"><MagicStick /></el-icon>
                <p class="placeholder-text">点击"AI分析"按钮开始生成综合分析简报</p>
                <p class="placeholder-desc">系统将基于候选人的面试表现生成详细的综合评估报告</p>
              </div>
            </div>
            
            <div v-else-if="isGeneratingComprehensiveAnalysis" class="analysis-loading">
              <div class="loading-content">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <p class="loading-text">AI正在分析候选人的面试表现...</p>
                <p class="loading-desc">请稍候，这可能需要30-60秒</p>
              </div>
            </div>
            
            <div v-else-if="isComprehensiveAnalysisGenerated" class="analysis-sections">
            <div class="analysis-section">
              <h3><el-icon class="section-icon"><Trophy /></el-icon>综合表现评估</h3>
              <div class="analysis-summary">
                  <p class="summary-text" v-if="reportData.comprehensiveAnalysis?.summary">
                    {{ reportData.comprehensiveAnalysis.summary }}
                  </p>
                  <div v-else class="no-data">
                    <p>暂无综合分析数据</p>
                  </div>
                  <div class="key-metrics" v-if="reportData.comprehensiveAnalysis?.metrics">
                    <div 
                      v-for="(metric, index) in reportData.comprehensiveAnalysis.metrics" 
                      :key="'metric-'+index"
                      class="metric-item"
                    >
                      <span class="metric-label">{{ metric.label }}</span>
                      <span class="metric-value">{{ metric.value }}分</span>
                  </div>
                  </div>
                  <div v-else class="no-data">
                    <p>暂无评分数据</p>
                </div>
              </div>
            </div>
            
            <!-- 详细分析部分 -->
            <div class="analysis-section" v-if="reportData.comprehensiveAnalysis?.detailedAnalysis">
              <h3><el-icon class="section-icon"><Document /></el-icon>详细分析</h3>
              <div class="detailed-analysis">
                <p class="detailed-text">{{ reportData.comprehensiveAnalysis.detailedAnalysis }}</p>
              </div>
            </div>
            
            <div class="analysis-section">
              <h3><el-icon class="section-icon"><DocumentChecked /></el-icon>面试亮点</h3>
                <ul class="highlight-list" v-if="reportData.advantages && reportData.advantages.length > 0">
                <li v-for="(advantage, index) in reportData.advantages" :key="'adv-'+index">
                  <el-icon class="highlight-icon"><SuccessFilled /></el-icon>
                  <span>{{ advantage }}</span>
                </li>
              </ul>
                <div v-else class="no-data">
                  <p>暂无亮点数据</p>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 无数据提示 -->
    <div v-if="!isLoadingData && !dataLoadError && !sessionId" class="no-data-container">
      <el-empty description="未找到面试会话数据">
        <el-button type="primary" @click="goBack">返回人才管理</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, markRaw } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import {
  Download,
  Timer,
  QuestionFilled,
  SuccessFilled,
  InfoFilled,
  ArrowLeft,
  Histogram,
  User,
  Briefcase,
  StarFilled,
  Star,
  UserFilled,
  Filter,
  DocumentChecked,
  Document,
  PieChart,
  MagicStick,
  Trophy,
  Tools,
  Loading,
  ChatDotRound,
  Reading,
  FolderOpened,
  Microphone,
  TrendCharts,
  Monitor
} from '@element-plus/icons-vue'
import { 
  getExpressionAnalysis,
  getStarScores, 
  getAnswerQuality, 
  getReportBySessionId, 
  getTechAnalysis, 
  getAbilityMatrix, 
  generateAbilityMatrix, 
  checkAbilityMatrixStatus, 
  getComprehensiveAnalysis, 
  generateComprehensiveAnalysis, 
  checkComprehensiveAnalysisStatus,
  generateStarScores,
  getReportList
} from '@/api/comprehensiveReport'
import { getExpressionSummary } from '@/api/faceExpression'
import IntroductionAnalysisChart from '@/components/IntroductionAnalysisChart.vue'

const route = useRoute()
const router = useRouter()

const goBack = () => {
  router.push('/interviewer/talent-management/ai-screening')
}

// 从路由参数获取候选人信息
const candidateId = ref(route.query.candidateId)
const candidateName = ref(route.query.candidateName || '未知候选人')
const position = ref(route.query.position || '未知职位')
const score = ref(Number(route.query.score) || 0)

// 面试会话ID（从路由参数获取）
const sessionId = ref(route.query.sessionId ? Number(route.query.sessionId) : null)

// 数据加载状态
const isLoadingData = ref(false)
const dataLoadError = ref('')
const isDataReady = ref(false) // 数据是否准备就绪
const showContent = ref(false) // 是否显示内容（用于渐进式显示）

// 表情分析数据
const expressionData = ref([0, 0, 0, 0]) // [惊讶, 紧张, 思考, 微笑]

// 技术能力分析数据
const techAnalysisData = ref({
  overallScore: 0,
  summary: '',
  basicQaAnalysis: null,
  codeAnalysis: null
})

// 能力评估矩阵状态
const isAbilityMatrixGenerated = ref(false)
const isGeneratingAbilityMatrix = ref(false)

// 综合分析简报状态
const isComprehensiveAnalysisGenerated = ref(false)
const isGeneratingComprehensiveAnalysis = ref(false)

// 图表引用
const expressionChartRef = ref(null)
const starChartRef = ref(null)
const answerQualityChartRef = ref(null)
const abilityChartRef = ref(null)

// 报告数据
const reportData = ref({
  id: 1,
  companyName: '科技创新公司',
  positionName: position.value,
  interviewTime: '2024-07-15T14:30:00',
  duration: 65, // 分钟
  totalScore: score.value,
  starRating: 4.3,
  expressionData: {
    timeAxis: ['14:30', '14:35', '14:40', '14:45', '14:50', '14:55', '15:00', '15:05', '15:10', '15:15', '15:20', '15:25', '15:30', '15:35'],
    neutral: [75, 80, 82, 78, 75, 70, 65, 68, 72, 75, 78, 80, 75, 72],
    happy: [15, 10, 8, 12, 15, 18, 22, 20, 18, 15, 12, 10, 15, 18],
    thinking: [8, 8, 8, 8, 8, 10, 10, 10, 8, 8, 8, 8, 8, 8],
    nervous: [2, 2, 2, 2, 2, 2, 3, 2, 2, 2, 2, 2, 2, 2]
  },
  starAnalysis: {
    situation: 92,
    task: 85,
    action: 76,
    result: 68
  },
  answerQuality: [
    {name: '技术问题', score: 88},
    {name: '项目经验', score: 82},
    {name: '团队协作', score: 75},
    {name: '沟通表达', score: 85},
    {name: '解决方案', score: 78}
  ],
  abilityMatrix: [], // 空数组，等待AI分析生成数据
  advantages: [], // 空数组，等待AI分析生成数据
  improvements: [], // 空数组，等待AI分析生成数据
  comprehensiveAnalysis: null // 综合分析简报数据
})

// 初始化各个图表 - 渐进式加载
const initCharts = () => {
  console.log('🎯 开始渐进式初始化图表...')
  
  // 首先显示内容区域
  showContent.value = true
  
  // 延迟一些时间确保DOM完全渲染
  setTimeout(() => {
    console.log('🔍 检查DOM元素是否存在...')
    
    const domCheck = {
      expressionChart: !!expressionChartRef.value,
      starChart: !!starChartRef.value,
      answerQualityChart: !!answerQualityChartRef.value,
      abilityChart: !!abilityChartRef.value
    }
    
    console.log('DOM元素检查结果:', domCheck)
    
    // 渐进式初始化图表，避免同时初始化造成卡顿
    nextTick(() => {
      // 标记数据准备就绪，触发渐入动画
      isDataReady.value = true
      
      // 分批初始化图表，减少同时渲染的压力
      setTimeout(() => initExpressionChart(), 50)
      setTimeout(() => initStarChart(), 150)
      setTimeout(() => initAnswerQualityChart(), 250)
      setTimeout(() => initAbilityChart(), 350)
    })
  }, 100)
}

// 表情分析横向柱状图
const initExpressionChart = () => {
  const chartDom = expressionChartRef.value
  if (!chartDom) {
    console.log('❌ 表情分析图表DOM元素不存在，延迟重试...')
    setTimeout(() => initExpressionChart(), 200)
    return
  }
  
  console.log('✅ 开始初始化表情分析图表')

  try {
    // 检查是否已有图表实例，如果有则销毁
    const existingChart = echarts.getInstanceByDom(chartDom)
    if (existingChart) {
      existingChart.dispose()
    }

    const chart = echarts.init(chartDom)
  
  // 表情分类和对应的次数数据
  const expressionCategories = ['惊讶', '紧张', '思考', '微笑']
  const expressionCounts = expressionData.value // 使用从API获取的真实数据

  // 定义颜色映射（深色柔和主题色调）
  const colorMap = {
    '惊讶': '#C4A55A',  // 深黄色
    '紧张': '#5F8A4A',  // 深绿色
    '思考': '#5B82B3',  // 深蓝色
    '微笑': '#D1849C'   // 深粉色
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: 'rgba(102, 126, 234, 0.2)',
      borderWidth: 1,
      borderRadius: 12,
      textStyle: {
        color: '#2d3748',
        fontSize: 13,
        fontWeight: 500
      },
      padding: [16, 20],
      axisPointer: {
        type: 'shadow',
        shadowStyle: {
          color: 'rgba(102, 126, 234, 0.1)',
          width: 'auto'
        }
      },
      formatter: function(params) {
        const param = params[0]
        const color = colorMap[param.name]
        const dot = `<span style="display: inline-block; width: 10px; height: 10px; border-radius: 50%; background: ${color}; margin-right: 8px;"></span>`
        return `<div style="font-weight: 600; color: #1a202c;">${dot}${param.name}: <span style="font-weight: 600;">${param.value}次</span></div>`
      },
      extraCssText: 'box-shadow: 0 8px 32px rgba(102, 126, 234, 0.15); backdrop-filter: blur(10px);'
    },
    grid: {
      left: '8%',
      right: '8%',
      bottom: '5%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      min: 0,
      max: 6,
      interval: 1,
      axisLine: {
        lineStyle: {
          color: 'rgba(102, 126, 234, 0.15)',
          width: 2
        }
      },
      axisLabel: {
        color: '#718096',
        fontSize: 14,
        fontWeight: 500,
        formatter: '{value}次',
        margin: 12
      },
      axisTick: {
        show: true,
        lineStyle: {
          color: 'rgba(102, 126, 234, 0.2)',
          width: 1
        },
        length: 6
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(102, 126, 234, 0.06)',
          width: 1,
          type: 'solid'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: expressionCategories,
      axisLine: {
        show: false
      },
      axisLabel: {
        color: '#4a5568',
        fontSize: 14,
        fontWeight: 600,
        margin: 12
      },
      axisTick: {
        show: false
      }
    },
    series: [
      {
        name: '表情次数',
        type: 'bar',
        barWidth: '60%',
        data: expressionCategories.map((category, index) => ({
          name: category,
          value: expressionCounts[index],
          itemStyle: {
            color: {
              type: 'linear',
              x: 0, y: 0, x2: 1, y2: 0,
              colorStops: [
                { offset: 0, color: colorMap[category] },
                { offset: 1, color: colorMap[category] + 'CC' } // 添加透明度
              ]
            },
            borderRadius: [0, 6, 6, 0],
            shadowColor: colorMap[category] + '40',
            shadowBlur: 8,
            shadowOffsetX: 2
          }
        })),
        emphasis: {
          itemStyle: {
            shadowBlur: 12,
            shadowOffsetX: 4,
            scale: 1.02
          }
        },
        label: {
          show: true,
          position: 'right',
          formatter: '{c}次',
          color: '#4a5568',
          fontWeight: 600,
          fontSize: 13
        }
      }
    ],
    animationDuration: 1200,
    animationEasing: 'cubicOut',
    animationDelay: function (idx) {
      return idx * 150
    }
  }

    chart.setOption(option)

    // 添加鼠标悬停效果
    chart.on('mouseover', 'series', function(params) {
      chart.dispatchAction({
        type: 'highlight',
        dataIndex: params.dataIndex
      })
    })

    chart.on('mouseout', 'series', function(params) {
      chart.dispatchAction({
        type: 'downplay',
        dataIndex: params.dataIndex
      })
    })

    window.addEventListener('resize', () => chart.resize())
    console.log('✅ 表情分析图表初始化完成')
  } catch (error) {
    console.error('❌ 表情分析图表初始化失败:', error)
  }
}

// STAR环形图
const initStarChart = () => {
  const chartDom = starChartRef.value
  if (!chartDom) {
    console.log('❌ STAR图表DOM元素不存在，延迟重试...')
    setTimeout(() => initStarChart(), 200)
    return
  }
  
  console.log('✅ 开始初始化STAR图表')

  try {
    // 检查是否已有图表实例，如果有则销毁
    const existingChart = echarts.getInstanceByDom(chartDom)
    if (existingChart) {
      existingChart.dispose()
    }

    const chart = echarts.init(chartDom)
    const starData = reportData.value.starAnalysis

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: 'rgba(102, 126, 234, 0.2)',
      borderWidth: 1,
      borderRadius: 12,
      textStyle: {
        color: '#2d3748',
        fontSize: 13,
        fontWeight: 500
      },
      padding: [16, 20],
      formatter: function(params) {
        return `<div style="font-weight: 600; margin-bottom: 4px;">${params.name}</div><div style="color: #667eea; font-weight: 600;">${params.value}分</div>`
      },
      extraCssText: 'box-shadow: 0 8px 32px rgba(102, 126, 234, 0.15); backdrop-filter: blur(10px);'
    },
    legend: {
      show: false
    },
    series: [
      {
        name: 'STAR分析',
        type: 'pie',
        radius: ['35%', '65%'],
        center: ['50%', '55%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#ffffff',
          borderWidth: 3,
          shadowColor: 'rgba(0, 0, 0, 0.1)',
          shadowBlur: 6
        },
        label: {
          show: true,
          position: 'outside',
          formatter: function(params) {
            return `{name|${params.name}}\n{value|${params.value}分}`
          },
          rich: {
            name: {
              fontSize: 13,
              fontWeight: 600,
              color: '#4a5568',
              padding: [0, 0, 4, 0]
            },
            value: {
              fontSize: 14,
              fontWeight: 700,
              color: '#2d3748'
            }
          }
        },
        labelLine: {
          show: true,
          length: 15,
          length2: 8,
          lineStyle: {
            width: 2,
            color: '#e2e8f0'
          }
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 12,
            shadowOffsetX: 0,
            shadowOffsetY: 2,
            shadowColor: 'rgba(0, 0, 0, 0.2)',
            scale: 1.05
          },
          label: {
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        animationType: 'scale',
        animationEasing: 'elasticOut',
        animationDelay: function (idx) {
          return Math.random() * 200
        },
        data: [
          { value: starData.situation, name: '情境(S)', itemStyle: { color: '#6B9AC4' }},
          { value: starData.task, name: '任务(T)', itemStyle: { color: '#F2B366' }},
          { value: starData.action, name: '行动(A)', itemStyle: { color: '#D4A5A5' }},
          { value: starData.result, name: '结果(R)', itemStyle: { color: '#7AADAD' }}
        ]
      }
    ]
  }

    chart.setOption(option)
    window.addEventListener('resize', () => chart.resize())
    console.log('✅ STAR图表初始化完成')
  } catch (error) {
    console.error('❌ STAR图表初始化失败:', error)
  }
}

// 问题回答质量分析图
const initAnswerQualityChart = () => {
  const chartDom = answerQualityChartRef.value
  if (!chartDom) {
    console.log('❌ 问题回答质量图表DOM元素不存在，延迟重试...')
    setTimeout(() => initAnswerQualityChart(), 200)
    return
  }
  
  console.log('✅ 开始初始化问题回答质量图表')

  try {
    // 检查是否已有图表实例，如果有则销毁
    const existingChart = echarts.getInstanceByDom(chartDom)
    if (existingChart) {
      existingChart.dispose()
    }

    const chart = echarts.init(chartDom)
    let data = reportData.value.answerQuality
    
    // 验证数据格式
    if (!Array.isArray(data) || data.length === 0) {
      console.warn('⚠️ 问题回答质量数据无效，使用默认数据')
      data = [
        {name: '技术问题', score: 0},
        {name: '项目经验', score: 0},
        {name: '团队协作', score: 0},
        {name: '沟通表达', score: 0},
        {name: '解决方案', score: 0}
      ]
    }
    
    console.log('📊 问题回答质量图表数据:', data)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow',
        shadowStyle: {
          color: 'rgba(58,122,254,0.04)'
        }
      },
      formatter: function(params) {
        return `${params[0].name}: ${params[0].value}分`
      }
    },
    grid: {
      left: '5%',
      right: '8%',
      bottom: '5%',
      top: '5%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      max: 100,
      axisLabel: {
        formatter: '{value}分',
        color: '#7A869A'
      },
      splitLine: {
        lineStyle: {
          type: 'dashed',
          color: '#E5EAF3'
        }
      },
      axisLine: {
        lineStyle: {
          color: '#B0B8C9'
        }
      }
    },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name),
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        margin: 10,
        fontSize: 14,
        color: '#7A869A'
      }
    },
    series: [
      {
        name: '得分',
        type: 'bar',
        barWidth: '60%',
        data: data.map((item, index) => {
          // 找到最高分
          const maxScore = Math.max(...data.map(d => d.score))
          // 判断当前项是否为最高分
          const isMaxScore = item.score === maxScore

          // 定义优先级顺序
          const priorityOrder = ['解决方案', '沟通表达', '团队协作', '项目经验', '技术问题']

          // 找到所有最高分项
          const maxScoreItems = data.filter(d => d.score === maxScore)

          // 如果有多个最高分，按优先级顺序找到排在最前面的
          let highestPriorityItem = null
          if (maxScoreItems.length > 1) {
            for (const priorityName of priorityOrder) {
              const found = maxScoreItems.find(item => item.name === priorityName)
              if (found) {
                highestPriorityItem = found
                break
              }
            }
          } else {
            highestPriorityItem = maxScoreItems[0]
          }

          // 判断当前项是否是应该显示为淡粉色的项
          const isHighestPriority = isMaxScore && item.name === highestPriorityItem?.name

          // 设置颜色：最高优先级的最高分为淡粉色，其他为淡蓝色
          const color = isHighestPriority ?
              ['#E9B3A3', '#D4998A'] :  // 淡粉色渐变
              ['#B9D7E1', '#A4C4D1']    // 淡蓝色渐变

          return {
            value: item.score,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: color[0] },
                { offset: 1, color: color[1] }
              ])
            },
            label: {
              show: true,
              position: 'right',
              formatter: `${item.score}分`,
              color: isHighestPriority ? '#D4998A' : '#A4C4D1',  // 粉色 : 蓝色
              fontWeight: 600
            }
          }
        })
      }
    ]
  }

    chart.setOption(option)
    window.addEventListener('resize', () => chart.resize())
    console.log('✅ 问题回答质量图表初始化完成')
  } catch (error) {
    console.error('❌ 问题回答质量图表初始化失败:', error)
  }
}

// 能力评估雷达图
const initAbilityChart = () => {
  const chartDom = abilityChartRef.value
  if (!chartDom) {
    console.log('❌ 能力评估图表DOM元素不存在，延迟重试...')
    setTimeout(() => initAbilityChart(), 200)
    return
  }
  
  console.log('✅ 开始初始化能力评估图表')

  try {
    // 检查是否已有图表实例，如果有则销毁
    const existingChart = echarts.getInstanceByDom(chartDom)
    if (existingChart) {
      existingChart.dispose()
    }

    const chart = echarts.init(chartDom)
    const abilityData = reportData.value.abilityMatrix

  // 检查是否有能力评估矩阵数据
  if (!abilityData || !Array.isArray(abilityData) || abilityData.length === 0) {
    // 没有数据时显示提示信息
    const emptyOption = {
      title: {
        text: '未进行分析',
        subtext: '可点击右上按钮进行分析',
        left: 'center',
        top: 'middle',
        textStyle: {
          fontSize: 18,
          color: '#909399',
          fontWeight: 'normal'
        },
        subtextStyle: {
          fontSize: 14,
          color: '#C0C4CC',
          fontWeight: 'normal'
        }
      }
    }
    chart.setOption(emptyOption)
    window.addEventListener('resize', () => chart.resize())
    return
  }

  // 有数据时显示正常的雷达图
  // 检测循环引用的Set
  const seen = new Set()
  
  console.log('🎯 能力评估矩阵原始数据:', abilityData)
  
  // 安全的序列化，防止循环引用
  let safeStringify = 'undefined'
  try {
    safeStringify = JSON.stringify(abilityData, (key, value) => {
      if (typeof value === 'object' && value !== null) {
        if (seen.has(value)) {
          return '[Circular Reference]'
        }
        seen.add(value)
      }
      return value
    }, 2)
  } catch (stringifyError) {
    safeStringify = `[序列化错误: ${stringifyError.message}]`
  }
  
  console.log('🎯 数据类型检查:', {
    isArray: Array.isArray(abilityData),
    length: abilityData?.length,
    firstItem: abilityData?.[0],
    dataStringify: safeStringify
  })
  
  const option = {
    tooltip: {},
    radar: {
      indicator: abilityData.map(item => ({
        name: String(item.name || '未知能力'),
        min: 0,
        max: 100
      })),
      shape: 'circle',
      radius: '70%',
      splitNumber: 5,
      scale: false,
      axisLine: {
        lineStyle: {
          color: '#6B9AC4'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(107,154,196,0.2)'
        }
      },
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(107,154,196,0.06)', 'rgba(255,214,102,0.06)']
        }
      },
      name: {
        textStyle: {
          color: '#6B9AC4',
          fontSize: 14
        }
      }
    },
    series: [
      {
        name: '能力评估',
        type: 'radar',
        data: [
          {
            value: abilityData.map(item => {
              // 安全提取数值，避免循环引用和对象错误
              let value = 0
              if (typeof item.value === 'number') {
                value = item.value
              } else if (Array.isArray(item.value) && item.value.length > 0) {
                // 如果是数组，取第一个数值或计算平均值
                const numbers = item.value.filter(v => typeof v === 'number')
                if (numbers.length > 0) {
                  value = numbers.reduce((sum, v) => sum + v, 0) / numbers.length
                }
              } else if (typeof item.value === 'string') {
                const parsed = parseFloat(item.value)
                if (!isNaN(parsed)) {
                  value = parsed
                }
              }
              // 确保数值在合理范围内
              return Math.max(0, Math.min(100, Math.round(value * 10) / 10))
            }),
            name: '能力得分',
            areaStyle: {
              color: new echarts.graphic.RadialGradient(0.5, 0.5, 1, [
                {
                  color: 'rgba(107,154,196,0.35)',
                  offset: 0
                },
                {
                  color: 'rgba(255,214,102,0.18)',
                  offset: 1
                }
              ])
            },
            symbol: 'circle',
            symbolSize: 8,
            lineStyle: {
              width: 2,
              color: '#6B9AC4'
            }
          }
        ]
      }
    ]
  }

    chart.setOption(option)
    window.addEventListener('resize', () => chart.resize())
    console.log('✅ 能力评估图表初始化完成')
  } catch (error) {
    console.error('❌ 能力评估图表初始化失败:', error)
  }
}

// 导出报告
const exportReport = () => {
  ElMessage.info('报告导出功能正在开发中')
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '未知'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 格式化技术分析摘要
const formatTechSummary = (summary) => {
  if (!summary || summary.trim() === '') {
    return '暂无分析数据'
  }
  
  // 尝试从 getCodeAnalysisDescription 获取简洁描述
  const codeDescription = getCodeAnalysisDescription()
  
  // 如果没有代码分析数据，尝试从原始摘要中提取符合格式的文字
  if (codeDescription === '暂无代码题完成记录' || codeDescription === '暂无编程能力测评数据') {
    // 直接匹配符合格式的文字：代码实操分析：共完成X道代码题，成功通过Y道，平均得分Z分。
    const formatMatch = summary.match(/代码实操分析：共完成(\d+)道代码题，成功通过(\d+)道，平均得分(\d+)分。/)
    if (formatMatch) {
      return formatMatch[0]  // 直接返回匹配到的完整文字
    }
    
    // 如果没有找到标准格式，返回通用描述
    return '代码实操分析：面试已完成代码编程测试，具体得分情况请参考详细报告。'
  }
  
  return codeDescription
}

// 获取基础问答得分
const getBasicQaScore = () => {
  if (techAnalysisData.value.basicQaAnalysis && techAnalysisData.value.basicQaAnalysis.technicalScore) {
    return techAnalysisData.value.basicQaAnalysis.technicalScore
  }
  return 0
}

// 获取代码能力得分
const getCodeScore = () => {
  if (techAnalysisData.value.codeAnalysis && techAnalysisData.value.codeAnalysis.averageScore) {
    return techAnalysisData.value.codeAnalysis.averageScore
  }
  return 0
}

// 获取基础知识分析描述
const getBasicQaAnalysis = () => {
  if (!techAnalysisData.value.basicQaAnalysis) {
    return '暂无基础知识测评数据'
  }
  
  const analysis = techAnalysisData.value.basicQaAnalysis
  const score = analysis.technicalScore || 0
  
  if (score >= 90) {
    return '基础知识掌握扎实，理论功底深厚，具备良好的专业素养'
  } else if (score >= 80) {
    return '基础知识掌握良好，理论基础较为牢固，有一定的专业深度'
  } else if (score >= 70) {
    return '基础知识掌握一般，建议加强理论学习，提升专业基础'
  } else if (score >= 60) {
    return '基础知识有所欠缺，需要系统性地补强理论基础'
  } else {
    return '基础知识掌握不足，建议重点加强基础理论学习'
  }
}

// 获取代码能力分析描述
const getCodeAnalysisDescription = () => {
  if (!techAnalysisData.value.codeAnalysis) {
    return '暂无编程能力测评数据'
  }
  
  const analysis = techAnalysisData.value.codeAnalysis
  const score = Math.round(analysis.averageScore || 0)
  const totalProblems = analysis.totalProblems || 0
  const solvedProblems = analysis.solvedProblems || 0
  
  if (totalProblems > 0) {
    return `代码实操分析：共完成${totalProblems}道代码题，成功通过${solvedProblems}道，平均得分${score}分。`
  }
  
  return '暂无代码题完成记录'
}

// 处理手动生成能力评估矩阵
const handleGenerateAbilityMatrix = async () => {
  if (!sessionId.value) {
    ElMessage.error('未找到面试会话ID')
    return
  }

  try {
    // 显示确认对话框
    const isRegenerate = isAbilityMatrixGenerated.value
    const result = await ElMessageBox.confirm(
      isRegenerate 
        ? '将重新生成能力评估矩阵，这会覆盖现有的评估内容，基于面试表现重新计算各项能力得分，分析过程可能需要30-60秒，是否继续？'
        : '即将基于面试表现生成能力评估矩阵，对各项技能进行量化评估和可视化展示，分析过程可能需要30-60秒，是否继续？',
      isRegenerate ? '重新生成能力评估矩阵' : '生成能力评估矩阵',
      {
        confirmButtonText: isRegenerate ? '重新分析' : '开始分析',
        cancelButtonText: '取消',
        type: isRegenerate ? 'warning' : 'info'
      }
    ).catch(() => {
      return false // 用户取消
    })

    if (!result) {
      return
    }

    isGeneratingAbilityMatrix.value = true
    
    console.log('🚀 开始生成能力评估矩阵，sessionId:', sessionId.value)
    
    const loadingMessage = ElMessage({
      message: 'AI正在分析技能表现，生成能力评估矩阵...',
      type: 'info',
      duration: 0, // 不自动关闭
      showClose: false
    })

    try {
      // 直接等待API完成，不使用轮询
      const response = await generateAbilityMatrix(sessionId.value, true)
      
      loadingMessage.close()
      
      console.log('📤 能力评估矩阵生成API响应:', response)
      
      if (response && response.code === 0) {
        console.log('✅ 能力评估矩阵生成成功！')
        ElMessage.success('能力评估矩阵生成成功')
        
        // 立即获取生成的数据
        await fetchAbilityMatrix()
        initAbilityChart() // 重新初始化图表
        isAbilityMatrixGenerated.value = true
        
      } else {
        console.error('❌ 生成请求失败:', response)
        ElMessage.error(response?.msg || '生成能力评估矩阵失败')
      }
    } catch (error) {
      loadingMessage.close()
      console.error('❌ 生成能力评估矩阵异常:', error)
      ElMessage.error('生成能力评估矩阵失败，请稍后重试')
    }
    
  } catch (error) {
    console.error('❌ 处理能力评估矩阵生成失败:', error)
    ElMessage.error('生成失败，请稍后重试')
  } finally {
    isGeneratingAbilityMatrix.value = false
  }
}

// 处理手动生成综合分析简报
const handleGenerateComprehensiveAnalysis = async () => {
  if (!sessionId.value) {
    ElMessage.error('未找到面试会话ID')
    return
  }

  try {
    // 显示确认对话框
    const isRegenerate = isComprehensiveAnalysisGenerated.value
    const result = await ElMessageBox.confirm(
      isRegenerate 
        ? '将重新生成综合分析简报，这会覆盖现有的分析内容，基于整体面试表现提供全面的能力评估和建议，分析过程可能需要30-60秒，是否继续？'
        : '即将基于整体面试表现生成综合分析简报，包括能力评估、优势分析和改进建议，分析过程可能需要30-60秒，是否继续？',
      isRegenerate ? '重新生成综合分析简报' : '生成综合分析简报',
      {
        confirmButtonText: isRegenerate ? '重新分析' : '开始分析',
        cancelButtonText: '取消',
        type: isRegenerate ? 'warning' : 'info'
      }
    ).catch(() => {
      return false // 用户取消
    })

    if (!result) {
      return
    }

    isGeneratingComprehensiveAnalysis.value = true
    
    console.log('🚀 开始生成综合分析简报，sessionId:', sessionId.value)
    
    const loadingMessage = ElMessage({
      message: 'AI正在分析面试表现，生成综合分析简报...',
      type: 'info',
      duration: 0, // 不自动关闭
      showClose: false
    })

    try {
      // 直接等待API完成，不使用轮询
      const response = await generateComprehensiveAnalysis(sessionId.value, true)
      
      loadingMessage.close()
      
      console.log('📤 生成API响应:', response)
      
      if (response && response.code === 0) {
        console.log('✅ 综合分析简报生成成功！')
        ElMessage.success('综合分析简报生成成功')
        
        // 立即获取生成的数据
        await fetchComprehensiveAnalysis()
        isComprehensiveAnalysisGenerated.value = true
        
      } else {
        console.error('❌ 生成请求失败:', response)
        ElMessage.error(response?.msg || '生成综合分析简报失败')
      }
    } catch (error) {
      loadingMessage.close()
      console.error('❌ 生成综合分析简报异常:', error)
      ElMessage.error('生成综合分析简报失败，请稍后重试')
    }
    
  } catch (error) {
    console.error('❌ 处理综合分析简报生成失败:', error)
    ElMessage.error('生成失败，请稍后重试')
  } finally {
    isGeneratingComprehensiveAnalysis.value = false
  }
}

// 获取表情分析数据
const fetchExpressionData = async () => {
  if (!sessionId.value) return
  
  try {
    const response = await getExpressionAnalysis(sessionId.value)
    console.log('📥 表情分析API响应:', response)
    if (response && response.code === 0 && response.data) {
      // 转换数据格式为图表需要的格式
      const expressionMap = {
        '惊讶': 0,      // 惊讶
        '紧张': 1,      // 紧张  
        '思考': 2,      // 思考
        '微笑': 3,      // 微笑
        '高兴': 3,      // 高兴也映射到微笑
        '正常': 2       // 正常表情映射到紧张（或者可以单独处理）
      }
      
      const newExpressionData = [0, 0, 0, 0]
      response.data.forEach(item => {
        const index = expressionMap[item.expressionName]
        if (index !== undefined) {
          newExpressionData[index] = item.count || 0
        }
      })
      
      expressionData.value = newExpressionData
      console.log('表情分析数据更新:', expressionData.value)
    }
  } catch (error) {
    console.error('获取表情分析数据失败:', error)
  }
}

// 获取STAR结构分析数据
const fetchStarAnalysis = async () => {
  if (!sessionId.value) return
  
  try {
    const response = await getStarScores(sessionId.value)
    console.log('📥 STAR分析API响应:', response)
    if (response && response.code === 0 && response.data) {
      reportData.value.starAnalysis = {
        situation: response.data.star_situation_score || 0,
        task: response.data.star_task_score || 0,
        action: response.data.star_action_score || 0,
        result: response.data.star_result_score || 0
      }
      console.log('STAR分析数据更新:', reportData.value.starAnalysis)
    } else {
      // 如果没有数据，尝试生成
      console.log('未找到STAR分析数据，尝试生成...')
      await generateStarScores(sessionId.value)
      // 生成后重新获取
      setTimeout(() => fetchStarAnalysis(), 2000)
    }
  } catch (error) {
    console.error('获取STAR分析数据失败:', error)
  }
}

// 获取问题回答质量分析数据
const fetchAnswerQuality = async () => {
  if (!sessionId.value) return
  
  try {
    const response = await getAnswerQuality(sessionId.value)
    console.log('📥 问题回答质量API响应:', response)
    if (response && response.code === 0 && response.data) {
      // 验证数据格式并转换
      let answerQualityData = response.data
      
      // 如果API返回的是对象而不是数组，转换为数组格式
      if (answerQualityData && typeof answerQualityData === 'object' && !Array.isArray(answerQualityData)) {
        console.log('📝 转换问题回答质量数据格式从对象到数组')
        
        // 英文key到中文名称的映射
        const keyMapping = {
          'team_score': '团队协作',
          'project_score': '项目经验', 
          'tech_score': '技术问题',
          'plan_score': '解决方案',
          'attitude_score': '沟通表达',
          'communication_score': '沟通表达',
          'technical_score': '技术问题',
          'teamwork_score': '团队协作',
          'problem_solving_score': '解决方案'
        }
        
        answerQualityData = Object.keys(answerQualityData).map(key => ({
          name: keyMapping[key] || key, // 使用映射的中文名称，如果没有映射则使用原key
          score: answerQualityData[key] || 0
        }))
      }
      
      // 如果是数组，确保每个元素都有必需的字段
      if (Array.isArray(answerQualityData)) {
        // 英文名称到中文名称的映射
        const nameMapping = {
          'team_score': '团队协作',
          'project_score': '项目经验', 
          'tech_score': '技术问题',
          'plan_score': '解决方案',
          'attitude_score': '沟通表达',
          'communication_score': '沟通表达',
          'technical_score': '技术问题',
          'teamwork_score': '团队协作',
          'problem_solving_score': '解决方案'
        }
        
        answerQualityData = answerQualityData.map(item => {
          const originalName = item.name || item.type || '未知'
          return {
            name: nameMapping[originalName] || originalName, // 使用映射的中文名称
            score: typeof item.score === 'number' ? item.score : (parseInt(item.score) || 0)
          }
        })
        reportData.value.answerQuality = answerQualityData
      } else {
        console.warn('⚠️ 问题回答质量数据格式不正确，使用默认数据')
        reportData.value.answerQuality = [
          {name: '技术问题', score: 0},
          {name: '项目经验', score: 0},
          {name: '团队协作', score: 0},
          {name: '沟通表达', score: 0},
          {name: '解决方案', score: 0}
        ]
      }
      console.log('问题回答质量数据更新:', reportData.value.answerQuality)
    }
  } catch (error) {
    console.error('获取问题回答质量数据失败:', error)
    // 发生错误时使用默认数据
    reportData.value.answerQuality = [
      {name: '技术问题', score: 0},
      {name: '项目经验', score: 0},
      {name: '团队协作', score: 0},
      {name: '沟通表达', score: 0},
      {name: '解决方案', score: 0}
    ]
  }
}

// 获取技术能力分析数据
const fetchTechAnalysis = async () => {
  if (!sessionId.value) return
  
  try {
    const response = await getTechAnalysis(sessionId.value)
    if (response && response.code === 0 && response.data) {
      techAnalysisData.value = {
        overallScore: response.data.overallScore || 0,
        summary: response.data.summary || '暂无分析数据',
        basicQaAnalysis: response.data.basicQaAnalysis,
        codeAnalysis: response.data.codeAnalysis
      }
      console.log('技术能力分析数据更新:', techAnalysisData.value)
    }
  } catch (error) {
    console.error('获取技术能力分析数据失败:', error)
  }
}

// 获取能力评估矩阵数据
const fetchAbilityMatrix = async () => {
  if (!sessionId.value) {
    console.warn('⚠️ fetchAbilityMatrix: 没有sessionId')
    return
  }
  
  console.log('🔍 开始获取能力评估矩阵数据，sessionId:', sessionId.value)
  
  try {
    // 先检查状态
    console.log('📡 正在检查能力评估矩阵状态...')
    const statusResponse = await checkAbilityMatrixStatus(sessionId.value)
    console.log('📊 能力评估矩阵状态API响应:', statusResponse)
    
    if (statusResponse && statusResponse.code === 0) {
      if (statusResponse.data?.isGenerated) {
        console.log('✅ 能力评估矩阵已生成，开始获取数据...')
        isAbilityMatrixGenerated.value = true
        
        // 获取数据
        const response = await getAbilityMatrix(sessionId.value)
        console.log('📦 能力评估矩阵数据API响应:', {
          code: response?.code,
          msg: response?.msg,
          hasData: !!response?.data,
          dataType: typeof response?.data,
          dataLength: Array.isArray(response?.data) ? response?.data.length : 'not array',
          rawData: response?.data
        })
        
        if (response && response.code === 0 && response.data) {
          // 后端返回的数据结构是 { ability_matrix_data: {...} }
          let abilityMatrixData = response.data.ability_matrix_data
          
          console.log('🔧 开始验证和转换数据格式...', abilityMatrixData)
          
          // 验证和转换数据格式
          if (abilityMatrixData && abilityMatrixData.abilityMatrix && Array.isArray(abilityMatrixData.abilityMatrix)) {
            console.log('✅ 数据结构正确，包含abilityMatrix数组')
            // 处理标准的abilityMatrix数组格式
            const matrixArray = abilityMatrixData.abilityMatrix.map((item, index) => {
              console.log(`处理第${index}项:`, item)
              return {
                name: item.name || '未知能力',
                value: typeof item.value === 'number' ? item.value : 0
              }
            })
            reportData.value.abilityMatrix = matrixArray
            console.log('✅ 能力评估矩阵数据设置成功:', reportData.value.abilityMatrix)
          } else if (abilityMatrixData && Array.isArray(abilityMatrixData)) {
            console.log('✅ 数据是数组格式，进行标准化处理')
            // 确保每个数据项都有必需的字段
            const matrixArray = abilityMatrixData.map((item, index) => {
              console.log(`处理第${index}项:`, item)
              return {
                name: item.name || '未知能力',
                value: typeof item.value === 'number' ? item.value : 0
              }
            })
            reportData.value.abilityMatrix = matrixArray
            console.log('✅ 能力评估矩阵数据设置成功:', reportData.value.abilityMatrix)
          } else if (abilityMatrixData && typeof abilityMatrixData === 'object') {
            // 如果是对象格式，转换为数组格式
            console.log('🔄 转换能力评估矩阵数据格式从对象到数组')
            const convertedData = Object.keys(abilityMatrixData).map(key => ({
              name: key,
              value: typeof abilityMatrixData[key] === 'number' ? abilityMatrixData[key] : 0
            }))
            reportData.value.abilityMatrix = convertedData
            console.log('✅ 对象转数组完成:', reportData.value.abilityMatrix)
          } else {
            console.warn('⚠️ 能力评估矩阵数据格式不正确:', abilityMatrixData)
            reportData.value.abilityMatrix = []
          }
        } else {
          console.warn('⚠️ 获取能力评估矩阵数据失败:', response)
          reportData.value.abilityMatrix = []
        }
      } else {
        console.log('⏳ 能力评估矩阵尚未生成')
        isAbilityMatrixGenerated.value = false
        reportData.value.abilityMatrix = []
      }
    } else {
      console.error('❌ 状态检查失败:', statusResponse)
      isAbilityMatrixGenerated.value = false
      reportData.value.abilityMatrix = []
    }
  } catch (error) {
    console.error('❌ 获取能力评估矩阵数据异常:', error)
    isAbilityMatrixGenerated.value = false
    reportData.value.abilityMatrix = []
  }
  
  // 数据获取完成后，尝试初始化图表
  console.log('🎯 能力评估矩阵数据获取完成，准备初始化图表')
  nextTick(() => {
    initAbilityChart()
  })
}

// 获取综合分析简报数据
const fetchComprehensiveAnalysis = async () => {
  if (!sessionId.value) {
    console.warn('⚠️ fetchComprehensiveAnalysis: 没有sessionId')
    return
  }
  
  console.log('🔍 开始获取综合分析简报数据，sessionId:', sessionId.value)
  
  try {
    // 先检查状态
    console.log('📡 正在检查综合分析简报状态...')
    const statusResponse = await checkComprehensiveAnalysisStatus(sessionId.value)
    console.log('📊 综合分析简报状态API响应:', statusResponse)
    
    if (statusResponse && statusResponse.code === 0) {
      if (statusResponse.data?.isGenerated) {
        console.log('✅ 综合分析简报已生成，开始获取数据...')
        isComprehensiveAnalysisGenerated.value = true
        
        // 获取数据
        const response = await getComprehensiveAnalysis(sessionId.value)
        console.log('📦 综合分析简报数据API响应:', {
          code: response?.code,
          msg: response?.msg,
          hasData: !!response?.data,
          dataType: typeof response?.data,
          rawData: response?.data
        })
        
        if (response && response.code === 0 && response.data) {
          // 安全处理综合分析数据，避免循环引用
          try {
            let analysisData = response.data
            
            console.log('🔧 开始安全处理综合分析数据...')
            console.log('📊 原始数据详情:', {
              isString: typeof analysisData === 'string',
              isObject: typeof analysisData === 'object',
              keys: typeof analysisData === 'object' ? Object.keys(analysisData) : 'not object'
            })
            
            // 如果数据是字符串，尝试解析为JSON
            if (typeof analysisData === 'string') {
              try {
                console.log('🔄 尝试解析JSON字符串...')
                analysisData = JSON.parse(analysisData)
                console.log('✅ 成功解析JSON字符串:', analysisData)
              } catch (parseError) {
                console.warn('⚠️ JSON解析失败，使用原始字符串:', parseError)
                analysisData = { summary: analysisData }
              }
            }
            
            // 创建安全的数据副本，避免循环引用
            console.log('🛡️ 创建安全数据副本...')
            const safeData = {
              summary: analysisData.overallAssessment || analysisData.summary || analysisData.overAll || '暂无分析总结',
              detailedAnalysis: analysisData.detailedAnalysis || '暂无详细分析',
              metrics: Array.isArray(analysisData.metrics) ? analysisData.metrics.slice() : [
                { label: '技术能力', value: analysisData.technicalScore || 0 },
                { label: '沟通能力', value: analysisData.communicationScore || 0 },
                { label: '学习能力', value: analysisData.learningScore || 0 }
              ],
              advantages: Array.isArray(analysisData.advantages) ? analysisData.advantages.slice() : [],
              improvements: Array.isArray(analysisData.improvements) ? analysisData.improvements.slice() : [],
              recommendations: Array.isArray(analysisData.recommendations) ? analysisData.recommendations.slice() : []
            }
            
            console.log('✅ 安全数据副本创建成功:', safeData)
            console.log('📊 评分数据详情:', safeData.metrics)
            console.log('📝 总结内容:', safeData.summary)
            console.log('📋 详细分析:', safeData.detailedAnalysis)
            
            reportData.value.comprehensiveAnalysis = safeData
            
            // 更新优势和改进建议数据
            if (safeData.advantages && Array.isArray(safeData.advantages)) {
              reportData.value.advantages = safeData.advantages
              console.log('✅ 优势数据更新成功:', safeData.advantages)
            }
            
            if (safeData.improvements && Array.isArray(safeData.improvements)) {
              reportData.value.improvements = safeData.improvements  
              console.log('✅ 改进建议数据更新成功:', safeData.improvements)
            }
            
            console.log('✅ 综合分析简报数据设置成功')
            
          } catch (dataError) {
            console.error('❌ 处理综合分析数据时发生错误:', dataError)
            reportData.value.comprehensiveAnalysis = {
              summary: '数据处理异常，请重新生成分析',
              metrics: [],
              advantages: [],
              improvements: [],
              recommendations: []
            }
          }
        } else {
          console.warn('⚠️ 获取综合分析简报数据失败:', response)
          reportData.value.comprehensiveAnalysis = null
        }
      } else {
        console.log('⏳ 综合分析简报尚未生成')
        isComprehensiveAnalysisGenerated.value = false
        reportData.value.comprehensiveAnalysis = null
      }
    } else {
      console.error('❌ 状态检查失败:', statusResponse)
      isComprehensiveAnalysisGenerated.value = false
      reportData.value.comprehensiveAnalysis = null
    }
  } catch (error) {
    console.error('❌ 获取综合分析简报数据异常:', error)
    isComprehensiveAnalysisGenerated.value = false
    reportData.value.comprehensiveAnalysis = null
  }
}

// 通过userId查找面试会话ID的备用方案
const findSessionIdByUserId = async (userId) => {
  try {
    // 这里可以调用一个接口来查找用户的最新面试会话
    // 暂时使用综合报告接口来查找
    const reports = await getReportList({
      userId: userId,
      page: 0,
      size: 1,
      sortBy: 'newest'
    })
    
    if (reports && reports.code === 0 && reports.data && reports.data.content && reports.data.content.length > 0) {
      const latestReport = reports.data.content[0]
      return latestReport.sessionId
    }
  } catch (error) {
    console.error('通过userId查找sessionId失败:', error)
  }
  return null
}

// 获取基础报告数据
const fetchReportData = async () => {
  if (!sessionId.value) return
  
  try {
    const response = await getReportBySessionId(sessionId.value)
    if (response && response.code === 0 && response.data) {
      const report = response.data
      
      // 更新基础报告数据
      reportData.value = {
        ...reportData.value,
        id: report.id,
        companyName: report.companyName || '未知公司',
        positionName: report.positionName || position.value,
        interviewTime: report.startTime || report.createdAt,
        duration: report.duration || 0,
        totalScore: report.totalScore || score.value,
        starRating: report.starRating || 0
      }
      
      console.log('基础报告数据更新:', reportData.value)
    }
  } catch (error) {
    console.error('获取基础报告数据失败:', error)
  }
}

// 加载所有数据
const loadAllData = async () => {
  if (!sessionId.value) {
    dataLoadError.value = '未找到面试会话ID'
    return
  }
  
  isLoadingData.value = true
  dataLoadError.value = ''
  showContent.value = false
  isDataReady.value = false
  
  // 记录加载开始时间
  window.pageLoadStartTime = Date.now()
  
  try {
    console.log('开始加载企业端报告数据，sessionId:', sessionId.value)
    
    // 并行加载所有数据
    await Promise.allSettled([
      fetchReportData(),
      fetchExpressionData(),
      fetchStarAnalysis(),
      fetchAnswerQuality(),
      fetchTechAnalysis(),
      fetchAbilityMatrix(),
      fetchComprehensiveAnalysis()
    ])
    
    console.log('所有数据加载完成')
    
    // 数据加载完成后，先等待一小段时间让骨架屏显示完整，然后再初始化图表
    console.log('🎯 数据加载完成，准备初始化图表')
    
    // 确保骨架屏至少显示800ms，提供更好的用户体验
    const minLoadingTime = 800
    const loadingEndTime = Date.now()
    const actualLoadingTime = loadingEndTime - (window.pageLoadStartTime || loadingEndTime)
    const remainingTime = Math.max(0, minLoadingTime - actualLoadingTime)
    
    setTimeout(async () => {
      // 先添加骨架屏淡出效果
      const skeletonContainer = document.querySelector('.skeleton-container')
      if (skeletonContainer) {
        skeletonContainer.classList.add('fade-out')
      }
      
      // 等待骨架屏淡出动画完成后再显示内容
      setTimeout(async () => {
        isLoadingData.value = false
        showContent.value = true
        isDataReady.value = true
        
        await nextTick()
        
        // 触发内容渐入动画
        const reportContent = document.querySelector('.report-content')
        if (reportContent) {
          reportContent.classList.add('content-fade-in')
        }
        
        // 延迟初始化图表，让动画更流畅
        setTimeout(() => {
          initCharts()
        }, 200)
      }, 400) // 等待骨架屏淡出动画完成
    }, remainingTime)
    
  } catch (error) {
    console.error('加载数据失败:', error)
    dataLoadError.value = '加载数据失败，请刷新页面重试'
    ElMessage.error('加载数据失败，请刷新页面重试')
  } finally {
    isLoadingData.value = false
  }
}

// 页面加载时初始化数据
onMounted(async () => {
  console.log('企业端报告详情页面初始化')
  console.log('候选人ID:', candidateId.value)
  console.log('会话ID:', sessionId.value)
  console.log('候选人姓名:', candidateName.value)
  console.log('职位:', position.value)
  
  // 如果没有sessionId，尝试通过candidateId查找
  if (!sessionId.value && candidateId.value) {
    console.log('未找到sessionId，尝试通过candidateId查找...')
    
    // 这里可以添加通过candidateId查找sessionId的逻辑
    // 暂时显示错误信息
    ElMessage.error('未找到面试会话ID，请从人才管理页面正确进入')
    return
  }
  
  if (!sessionId.value) {
    ElMessage.error('未找到面试会话ID，请从人才管理页面正确进入')
    return
  }
  
  // 加载所有数据
  await loadAllData()
})
</script>

<style scoped>
/* 复用用户端报告页面的所有样式 */
.interview-analysis-report {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.back-btn {
  margin-bottom: 24px;
  font-size: 15px;
  color: #457B9D;
  border: 1px solid #A8DADC;
  background: linear-gradient(135deg, #f0f7ff 0%, #ffffff 100%);
  border-radius: 12px;
  padding: 10px 20px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(69, 123, 157, 0.1);
}

.back-btn:hover {
  background: linear-gradient(135deg, #457B9D 0%, #A8DADC 100%);
  color: #ffffff;
  border-color: transparent;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(69, 123, 157, 0.2);
}

/* 顶部统计区 */
.report-header {
  margin-bottom: 36px;
  background: linear-gradient(135deg, #f0f7ff 0%, #f9fcff 100%);
  border-radius: 20px;
  padding: 36px 44px;
  box-shadow: 0 8px 32px rgba(69, 123, 157, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(168, 218, 220, 0.3);
  backdrop-filter: blur(10px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.report-header:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(69, 123, 157, 0.12), 0 4px 16px rgba(0, 0, 0, 0.06);
  border-color: rgba(168, 218, 220, 0.4);
}

.header-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  width: 100%;
  gap: 40px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 20px;
  flex: 1;
}

.title-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.main-title {
  font-size: 40px;
  font-weight: 800;
  background: linear-gradient(135deg, #264653 0%, #457B9D 100%);
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
  margin: 0;
  letter-spacing: -1px;
  line-height: 1.1;
  animation: slideInDown 0.8s ease-out 0.2s both;
}

@keyframes slideInDown {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.sub-title {
  font-size: 16px;
  color: #7a869a;
  margin: 0;
  font-weight: 500;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 16px 0;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.info-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: rgba(69, 123, 157, 0.1);
  border-radius: 8px;
  flex-shrink: 0;
}

.info-icon {
  color: #457B9D;
  font-size: 16px;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #7a869a;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #264653;
  line-height: 1.2;
}

.info-divider {
  width: 1px;
  height: 32px;
  background: linear-gradient(to bottom, transparent, #e0e6f3, transparent);
  flex-shrink: 0;
}

.header-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 20px;
  min-width: 200px;
}

.score-section {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  text-align: right;
}

.score-label {
  font-size: 14px;
  color: #7a869a;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.score-display {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.current-score {
  font-size: 48px;
  font-weight: 800;
  color: #264653;
  line-height: 1;
  letter-spacing: -1px;
}

.total-score {
  font-size: 18px;
  color: #7a869a;
  font-weight: 600;
}

.score-desc {
  font-size: 12px;
  color: #7a869a;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-top: 4px;
}

.export-btn {
  min-width: 120px;
  height: 36px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #457B9D 0%, #A8DADC 100%);
  border: none;
  border-radius: 8px;
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  box-shadow: 0 2px 8px rgba(69, 123, 157, 0.25);
  transition: all 0.3s ease;
}

.export-btn:hover {
  background: linear-gradient(135deg, #264653 0%, #457B9D 100%);
  box-shadow: 0 6px 20px rgba(69, 123, 157, 0.4);
  transform: translateY(-2px);
}

.export-btn:active {
  transform: translateY(0px);
  box-shadow: 0 2px 12px rgba(69, 123, 157, 0.3);
}

/* 核心图表区 */
.report-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
  opacity: 0;
  transform: translateY(30px) scale(0.98);
  transition: all 0.8s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.report-content.content-fade-in {
  opacity: 1;
  transform: translateY(0) scale(1);
}

/* 内容区域的渐进式显示 */
.report-content.content-fade-in .chart-section {
  animation: slideInUp 0.6s ease-out forwards;
}

.report-content.content-fade-in .chart-section:nth-child(1) {
  animation-delay: 0.1s;
}

.report-content.content-fade-in .chart-section:nth-child(2) {
  animation-delay: 0.2s;
}

.report-content.content-fade-in .chart-section:nth-child(3) {
  animation-delay: 0.3s;
}

.report-content.content-fade-in .chart-section:nth-child(4) {
  animation-delay: 0.4s;
}

@keyframes slideInUp {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.chart-row {
  display: flex;
  gap: 28px;
  margin-bottom: 0;
  animation: slideInUp 0.6s ease-out both;
}

.chart-row:nth-child(1) {
  animation-delay: 0.3s;
}

.chart-row:nth-child(2) {
  animation-delay: 0.4s;
}

.chart-row:nth-child(3) {
  animation-delay: 0.5s;
}

.chart-row:nth-child(4) {
  animation-delay: 0.6s;
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.chart-card {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 6px 24px rgba(69, 123, 157, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(226, 232, 240, 0.8);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, #ffffff 0%, #fafbfc 100%);
}

.chart-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 48px rgba(69, 123, 157, 0.12), 0 4px 16px rgba(0, 0, 0, 0.08);
  border-color: rgba(69, 123, 157, 0.2);
}

.medium-chart {
  flex: 1;
}

/* 第一行卡片宽度比例设置 */
.expression-wide {
  flex: 0 0 calc(60% - 16.8px);
  max-width: calc(60% - 16.8px);
}

.star-narrow {
  flex: 0 0 calc(40% - 11.2px);
  max-width: calc(40% - 11.2px);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 19px;
  font-weight: 700;
  color: #264653;
  height: 44px;
  padding: 0;
  letter-spacing: -0.3px;
}

.card-header .header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  justify-content: flex-start;
}

.card-header .header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-header .header-actions .el-button {
  font-weight: 600;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(69, 123, 157, 0.2);
  transition: all 0.3s ease;
}

.card-header .header-actions .el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(69, 123, 157, 0.3);
}

.card-icon {
  color: #457B9D;
  font-size: 22px;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.expression-chart .chart-container {
  height: 400px;
}

.star-chart .chart-container {
  height: 380px;
}

/* 自我介绍分析卡片样式 */
.introduction-chart {
  display: flex;
  flex-direction: column;
}

.introduction-chart .introduction-analysis-chart {
  height: 350px;
}

/* 技术能力分析卡片样式 */
.tech-analysis-chart .tech-analysis-container {
  height: 350px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow-y: auto;
}

/* 综合得分标题样式 */
.overall-score-header {
  margin-bottom: 8px;
}

.score-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.score-icon {
  color: #f39c12;
  font-size: 18px;
}

.score-highlight {
  color: #457B9D;
  font-weight: 700;
  font-size: 18px;
}

/* 分项得分分析样式 */
.score-breakdown {
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex: 1;
}

.score-item {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border: 1px solid #dee2e6;
  border-radius: 8px;
  padding: 12px;
  transition: all 0.2s ease;
}

.score-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.score-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.item-icon {
  color: #457B9D;
  font-size: 16px;
}

.item-title {
  font-weight: 600;
  color: #333;
  font-size: 14px;
  flex: 1;
}

.item-score {
  font-weight: 700;
  color: #457B9D;
  font-size: 14px;
  background: rgba(69, 123, 157, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
}

.score-item-description {
  color: #666;
  font-size: 13px;
  line-height: 1.5;
  margin-left: 24px;
}

/* 评估中状态样式 */
.evaluation-pending {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  text-align: center;
}

.pending-icon {
  color: #6c757d;
  font-size: 18px;
}

.pending-text {
  color: #6c757d;
  font-size: 14px;
}

/* AI 总体评估样式 */
.ai-summary-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #dee2e6;
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.summary-icon {
  color: #457B9D;
  font-size: 16px;
}

.summary-title {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.summary-content {
  min-height: 40px;
  max-height: 100px;
  overflow-y: auto;
  padding: 8px 0;
}

.summary-text {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
  word-wrap: break-word;
}

/* 全宽度行布局 */
.full-width-row {
  width: 100%;
}

.full-width-card {
  width: 100%;
  flex: none;
}

.analysis-card {
  flex: 1;
  border-radius: 20px;
  box-shadow: 0 6px 24px rgba(69, 123, 157, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(226, 232, 240, 0.8);
  background: linear-gradient(135deg, #f0f7ff 0%, #ffffff 100%);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.analysis-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(69, 123, 157, 0.12), 0 4px 16px rgba(0, 0, 0, 0.08);
  border-color: rgba(69, 123, 157, 0.2);
}

.analysis-content {
  padding: 12px;
}

.analysis-section {
  margin-bottom: 24px;
}

.analysis-section:last-child {
  margin-bottom: 0;
}

.analysis-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  border-bottom: 2px solid #eaeaea;
  padding-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.analysis-summary {
  margin-bottom: 16px;
}

.summary-text {
  font-size: 15px;
  line-height: 1.6;
  color: #555;
  margin-bottom: 16px;
  text-align: justify;
}

.detailed-analysis {
  margin-bottom: 16px;
}

.detailed-text {
  font-size: 14px;
  line-height: 1.7;
  color: #666;
  margin: 0;
  text-align: justify;
  background: #f8f9fa;
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

.key-metrics {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.metric-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f8fcff 0%, #f0f7ff 100%);
  border-radius: 16px;
  border: 1px solid rgba(168, 218, 220, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(69, 123, 157, 0.05);
}

.metric-item:hover {
  transform: translateY(-2px);
  background: linear-gradient(135deg, #ffffff 0%, #f8fcff 100%);
  border-color: rgba(69, 123, 157, 0.2);
  box-shadow: 0 4px 16px rgba(69, 123, 157, 0.08);
}

/* 分析内容状态样式 */
.analysis-placeholder,
.analysis-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  padding: 40px 20px;
}

.placeholder-content,
.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  text-align: center;
}

.placeholder-icon,
.loading-icon {
  font-size: 48px;
  color: #A8DADC;
  margin-bottom: 8px;
}

.loading-icon {
  animation: rotate 2s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.placeholder-text,
.loading-text {
  font-size: 18px;
  font-weight: 600;
  color: #457B9D;
  margin: 0;
}

.placeholder-desc,
.loading-desc {
  font-size: 14px;
  color: #7a869a;
  margin: 0;
  max-width: 300px;
  line-height: 1.5;
}

.analysis-sections {
  padding: 0;
}

.no-data {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #7a869a;
  font-size: 14px;
  font-style: italic;
}

.metric-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.metric-value {
  font-size: 18px;
  font-weight: 700;
  color: #457B9D;
}

.highlight-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.highlight-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 12px;
  font-size: 14px;
  line-height: 1.5;
}

.highlight-icon {
  color: #457B9D;
  font-size: 16px;
  margin-top: 2px;
}

.section-icon {
  color: #A8DADC;
  font-size: 16px;
}

/* 骨架屏样式 */
.skeleton-container {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
  animation: fadeIn 0.5s ease-out;
  background: rgba(255, 255, 255, 0.98);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(69, 123, 157, 0.08);
  border: 1px solid rgba(69, 123, 157, 0.05);
}

/* 骨架屏淡出效果 */
.skeleton-container.fade-out {
  animation: fadeOut 0.4s ease-out forwards;
}

@keyframes fadeOut {
  0% {
    opacity: 1;
    transform: translateY(0);
  }
  100% {
    opacity: 0;
    transform: translateY(-10px);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

/* 骨架屏呼吸式动画效果 */
@keyframes breathe {
  0%, 100% {
    opacity: 0.6;
    transform: scale(1);
  }
  50% {
    opacity: 0.9;
    transform: scale(1.005);
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.3;
  }
  50% {
    opacity: 0.6;
  }
}

/* 骨架屏基础样式 */
.skeleton-title,
.skeleton-subtitle,
.skeleton-icon,
.skeleton-label,
.skeleton-value,
.skeleton-score-label,
.skeleton-score-number,
.skeleton-button,
.skeleton-button-small,
.skeleton-chart-title,
.skeleton-chart-content,
.skeleton-section-title,
.skeleton-text-line {
  background: linear-gradient(135deg, 
    rgba(69, 123, 157, 0.08) 0%, 
    rgba(69, 123, 157, 0.15) 50%, 
    rgba(69, 123, 157, 0.08) 100%);
  animation: pulse 3s ease-in-out infinite;
  border-radius: 8px;
  transition: all 0.3s ease;
}

/* 错开动画延迟，创造波浪效果 */
.skeleton-title {
  animation-delay: 0s;
}

.skeleton-subtitle {
  animation-delay: 0.2s;
}

.skeleton-info-item:nth-child(1) .skeleton-label,
.skeleton-info-item:nth-child(1) .skeleton-value {
  animation-delay: 0.4s;
}

.skeleton-info-item:nth-child(2) .skeleton-label,
.skeleton-info-item:nth-child(2) .skeleton-value {
  animation-delay: 0.6s;
}

.skeleton-info-item:nth-child(3) .skeleton-label,
.skeleton-info-item:nth-child(3) .skeleton-value {
  animation-delay: 0.8s;
}

.skeleton-score-label,
.skeleton-score-number {
  animation-delay: 1s;
}

.skeleton-button {
  animation-delay: 1.2s;
}

.skeleton-chart-row:nth-child(1) .skeleton-chart-title,
.skeleton-chart-row:nth-child(1) .skeleton-chart-content {
  animation-delay: 0.3s;
}

.skeleton-chart-row:nth-child(2) .skeleton-chart-title,
.skeleton-chart-row:nth-child(2) .skeleton-chart-content {
  animation-delay: 0.6s;
}

.skeleton-chart-row:nth-child(3) .skeleton-chart-title,
.skeleton-chart-row:nth-child(3) .skeleton-chart-content {
  animation-delay: 0.9s;
}

.skeleton-chart-row:nth-child(4) .skeleton-chart-title,
.skeleton-chart-row:nth-child(4) .skeleton-chart-content {
  animation-delay: 1.2s;
}

/* 骨架屏头部 */
.skeleton-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 40px;
  margin-bottom: 36px;
  background: linear-gradient(135deg, #f0f7ff 0%, #f9fcff 100%);
  border-radius: 20px;
  padding: 36px 44px;
  box-shadow: 0 8px 32px rgba(69, 123, 157, 0.08);
  border: 1px solid rgba(168, 218, 220, 0.3);
}

.skeleton-header-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.skeleton-title {
  height: 44px;
  width: 280px;
  border-radius: 8px;
}

.skeleton-subtitle {
  height: 16px;
  width: 200px;
  margin-top: 8px;
}

.skeleton-info-row {
  display: flex;
  gap: 24px;
  padding: 16px 0;
}

.skeleton-info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.skeleton-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  flex-shrink: 0;
}

.skeleton-text-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.skeleton-label {
  height: 12px;
  width: 60px;
}

.skeleton-value {
  height: 16px;
  width: 100px;
}

.skeleton-header-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 20px;
  min-width: 200px;
}

.skeleton-score {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
}

.skeleton-score-label {
  height: 14px;
  width: 80px;
}

.skeleton-score-number {
  height: 48px;
  width: 120px;
  border-radius: 8px;
}

.skeleton-button {
  height: 36px;
  width: 120px;
  border-radius: 8px;
}

.skeleton-button-small {
  height: 28px;
  width: 80px;
  border-radius: 6px;
}

/* 骨架屏图表区域 */
.skeleton-charts {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.skeleton-chart-row {
  display: flex;
  gap: 28px;
}

.skeleton-chart {
  flex: 1;
  background: linear-gradient(135deg, #ffffff 0%, #fafbfc 100%);
  border-radius: 20px;
  box-shadow: 0 6px 24px rgba(69, 123, 157, 0.08);
  border: 1px solid rgba(226, 232, 240, 0.8);
  overflow: hidden;
}

.skeleton-chart-wide {
  flex: 0 0 calc(60% - 16.8px);
  max-width: calc(60% - 16.8px);
}

.skeleton-chart-narrow {
  flex: 0 0 calc(40% - 11.2px);
  max-width: calc(40% - 11.2px);
}

.skeleton-chart-full {
  width: 100%;
  flex: none;
}

.skeleton-chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.5);
}

.skeleton-chart-title {
  height: 20px;
  width: 150px;
}

.skeleton-chart-content {
  height: 350px;
  margin: 20px;
  border-radius: 12px;
}

/* 骨架屏分析内容 */
.skeleton-analysis-content {
  padding: 20px 24px;
}

.skeleton-analysis-section {
  margin-bottom: 24px;
}

.skeleton-analysis-section:last-child {
  margin-bottom: 0;
}

.skeleton-section-title {
  height: 18px;
  width: 120px;
  margin-bottom: 16px;
}

.skeleton-section-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-text-line {
  height: 14px;
}

.skeleton-text-line:nth-child(1) {
  width: 90%;
}

.skeleton-text-line:nth-child(2) {
  width: 75%;
}

/* 数据加载状态样式 */
.loading-container {
  margin: 24px 0;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.error-alert {
  margin: 24px 0;
}

.no-data-container {
  margin: 48px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

@media (max-width: 1200px) {
  .chart-row {
    flex-direction: column;
  }

  /* 移动设备上恢复等宽布局 */
  .expression-wide,
  .star-narrow {
    flex: 1;
    max-width: 100%;
  }
  
  /* 骨架屏移动端适配 */
  .skeleton-chart-row {
    flex-direction: column;
  }
  
  .skeleton-chart-wide,
  .skeleton-chart-narrow {
    flex: 1;
    max-width: 100%;
  }
  
  .skeleton-header {
    flex-direction: column;
    align-items: stretch;
    gap: 24px;
    padding: 24px 28px;
  }
  
  .skeleton-header-left {
    width: 100%;
    gap: 16px;
  }
  
  .skeleton-title {
    width: 200px;
    height: 32px;
  }
  
  .skeleton-subtitle {
    width: 150px;
  }
  
  .skeleton-header-right {
    width: 100%;
    align-items: stretch;
    gap: 16px;
    min-width: auto;
  }
  
  .skeleton-info-row {
    flex-direction: column;
    gap: 16px;
    padding: 12px 0;
  }
  
  .skeleton-info-item {
    width: 100%;
    justify-content: flex-start;
    padding: 12px 16px;
    background: rgba(255, 255, 255, 0.6);
    border-radius: 12px;
    border: 1px solid rgba(69, 123, 157, 0.1);
  }
  
  .skeleton-score {
    width: 100%;
    align-items: center;
    text-align: center;
    padding: 20px;
    background: rgba(255, 255, 255, 0.6);
    border-radius: 12px;
    border: 1px solid rgba(69, 123, 157, 0.1);
  }
  
  .skeleton-score-number {
    height: 36px;
    width: 100px;
  }
  
  .skeleton-button {
    width: 100%;
    height: 48px;
  }

  .report-header {
    padding: 24px 28px;
  }

  .header-main {
    flex-direction: column;
    align-items: stretch;
    gap: 24px;
  }

  .header-left {
    width: 100%;
    gap: 16px;
  }

  .main-title {
    font-size: 28px;
    letter-spacing: -0.6px;
  }

  .sub-title {
    font-size: 14px;
  }

  .header-right {
    width: 100%;
    align-items: stretch;
    gap: 16px;
    min-width: auto;
  }

  .info-row {
    flex-direction: column;
    gap: 16px;
    padding: 12px 0;
  }

  .info-item {
    width: 100%;
    justify-content: flex-start;
    padding: 12px 16px;
    background: rgba(255, 255, 255, 0.6);
    border-radius: 12px;
    border: 1px solid rgba(69, 123, 157, 0.1);
  }

  .info-divider {
    display: none;
  }

  .score-section {
    width: 100%;
    align-items: center;
    text-align: center;
    padding: 20px;
    background: rgba(255, 255, 255, 0.6);
    border-radius: 12px;
    border: 1px solid rgba(69, 123, 157, 0.1);
  }

  .score-display {
    align-items: center;
    justify-content: center;
  }

  .current-score {
    font-size: 36px;
  }

  .total-score {
    font-size: 16px;
  }

  .export-btn {
    width: 100%;
    height: 48px;
    font-size: 16px;
    min-width: auto;
  }

  .full-width-row {
    flex-direction: column;
  }

  .key-metrics {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .report-header {
    padding: 20px 24px;
  }

  .main-title {
    font-size: 24px;
    letter-spacing: -0.4px;
  }

  .sub-title {
    font-size: 13px;
  }

  .info-icon-wrapper {
    width: 32px;
    height: 32px;
  }

  .info-icon {
    font-size: 14px;
  }

  .info-value {
    font-size: 15px;
  }

  .current-score {
    font-size: 32px;
  }

  .total-score {
    font-size: 14px;
  }

  .export-btn {
    height: 36px;
    font-size: 14px;
    min-width: 100px;
  }
}
</style>
