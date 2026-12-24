<template>
  <div class="interview-analysis-report">
    <!-- 返回按钮 -->
    <el-button class="back-btn" type="info" plain @click="goBack" :icon="ArrowLeft">
      返回
    </el-button>
    <!-- 顶部统计区 -->
    <div class="report-header">
      <div class="header-main">
        <!-- 左侧标题和信息区 -->
        <div class="header-left">
          <div class="title-section">
            <h1 class="main-title">个性化建议报告</h1>
            <p class="sub-title">Interview Analysis Report</p>
          </div>
          <div class="info-row">
            <div class="info-item">
              <div class="info-icon-wrapper">
                <el-icon class="info-icon"><OfficeBuilding /></el-icon>
              </div>
              <div class="info-content">
                <span class="info-label">公司</span>
                <span class="info-value">{{ reportData.companyName }}</span>
              </div>
            </div>
            <div class="info-divider"></div>
            <div class="info-item">
              <div class="info-icon-wrapper">
                <el-icon class="info-icon"><Briefcase /></el-icon>
              </div>
              <div class="info-content">
                <span class="info-label">职位</span>
                <span class="info-value">{{ reportData.positionName }}</span>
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

        <!-- 右侧操作区 -->
        <div class="header-right">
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
    <div class="report-content">




      <!-- 个性化建议 -->
      <div class="chart-row full-width-row">
        <!-- 个性化建议 -->
        <el-card class="suggestion-card full-width-card">
          <template #header>
            <div class="card-header">
              <div class="header-title">
              <el-icon class="card-icon"><Tools /></el-icon>
              <span>个性化建议</span>
              </div>
              <div class="header-actions">
                <el-button 
                  v-if="!isPersonalizedSuggestionsGenerated && !isGeneratingPersonalizedSuggestions"
                  type="primary" 
                  size="small" 
                  @click="handleGeneratePersonalizedSuggestions"
                  :icon="MagicStick"
                >
                  AI分析
                </el-button>
                <el-button 
                  v-if="isGeneratingPersonalizedSuggestions"
                  type="primary" 
                  size="small" 
                  loading
                  disabled
                >
                  分析中...
                </el-button>
                <el-button 
                  v-if="isPersonalizedSuggestionsGenerated && !isGeneratingPersonalizedSuggestions"
                  type="success" 
                  size="small"
                  @click="handleGeneratePersonalizedSuggestions"
                  :icon="MagicStick"
                >
                  再次分析
                </el-button>
              </div>
            </div>
          </template>
          <div class="suggestion-content">
            <!-- AI分析生成的个性化建议 -->
            <div v-if="isPersonalizedSuggestionsGenerated && personalizedSuggestionsData" class="ai-suggestions">
              
              <!-- 技能改进建议 -->
              <div v-if="personalizedSuggestionsData.skillImprovements" class="suggestion-section">
                <h3><el-icon class="section-icon"><MagicStick /></el-icon>技能提升建议</h3>
                <div class="skill-improvements">
                  <div 
                    v-for="(skill, index) in personalizedSuggestionsData.skillImprovements" 
                    :key="'skill-' + index"
                    class="skill-item"
                  >
                    <h4 class="skill-category">{{ skill.category }}</h4>
                    <div class="skill-content">
                      <div class="skill-level">
                        <strong>当前水平：</strong>{{ skill.currentLevel }}
                      </div>
                      <div class="skill-target">
                        <strong>目标水平：</strong>{{ skill.targetLevel }}
                      </div>
                      <div class="skill-suggestions">
                        <strong>具体建议：</strong>
                        <ul>
                          <li v-for="(suggestion, sIndex) in skill.suggestions" :key="'suggestion-' + sIndex">
                            {{ suggestion }}
                </li>
              </ul>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 沟通表达改进 -->
              <div v-if="personalizedSuggestionsData.communicationImprovements" class="suggestion-section">
                <h3><el-icon class="section-icon"><ChatDotRound /></el-icon>沟通表达改进</h3>
                <div class="communication-improvements">
                  <div v-if="personalizedSuggestionsData.communicationImprovements.strengths" class="comm-strengths">
                    <h4>✅ 优势</h4>
                    <ul>
                      <li v-for="(strength, index) in personalizedSuggestionsData.communicationImprovements.strengths" :key="'strength-' + index">
                        {{ strength }}
                      </li>
                    </ul>
                  </div>
                  <div v-if="personalizedSuggestionsData.communicationImprovements.weaknesses" class="comm-weaknesses">
                    <h4>⚠️ 待改进点</h4>
                    <ul>
                      <li v-for="(weakness, index) in personalizedSuggestionsData.communicationImprovements.weaknesses" :key="'weakness-' + index">
                        {{ weakness }}
                      </li>
                    </ul>
                  </div>
                  <div v-if="personalizedSuggestionsData.communicationImprovements.actionPlan" class="comm-actions">
                    <h4>🎯 行动计划</h4>
                    <ul>
                      <li v-for="(action, index) in personalizedSuggestionsData.communicationImprovements.actionPlan" :key="'action-' + index">
                        {{ action }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>

              <!-- 学习路径 -->
              <div v-if="personalizedSuggestionsData.learningPath" class="suggestion-section">
                <h3><el-icon class="section-icon"><Reading /></el-icon>学习路径规划</h3>
                <div class="learning-path">
                  <div 
                    v-for="(phase, phaseKey) in personalizedSuggestionsData.learningPath" 
                    :key="phaseKey"
                    class="phase-item"
                  >
                    <h4 class="phase-title">
                      阶段{{ phaseKey.replace('phase', '') }}：{{ phase.focus }}
                    </h4>
                    <div class="phase-content">
                      <div class="phase-duration">
                        <strong>时间安排：</strong>{{ phase.duration }}
                      </div>
                      <div class="phase-goals">
                        <strong>主要目标：</strong>
                        <ul>
                          <li v-for="(goal, index) in phase.goals" :key="'goal-' + index">
                            {{ goal }}
                          </li>
                        </ul>
                      </div>
                      <div v-if="phase.resources && phase.resources.length > 0" class="phase-resources">
                        <strong>📚 推荐学习资源：</strong>
                        <div class="resource-links">
                          <div 
                            v-for="(resource, index) in phase.resources" 
                            :key="'resource-' + index"
                            class="resource-item"
                          >
                            <div class="resource-info">
                              <span class="resource-title">{{ resource.title }}</span>
                              <span class="resource-platform">{{ resource.platform }}</span>
                            </div>
                            <el-button 
                              type="primary" 
                              size="small" 
                              @click="openLearningLink(resource.url)"
                              class="resource-btn"
                            >
                              <el-icon><Link /></el-icon>
                              去学习
                            </el-button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 实践项目建议 -->
              <div v-if="personalizedSuggestionsData.practiceProjects" class="suggestion-section">
                <h3><el-icon class="section-icon"><FolderOpened /></el-icon>实践项目推荐</h3>
                <div class="practice-projects">
                  <div 
                    v-for="(project, index) in personalizedSuggestionsData.practiceProjects" 
                    :key="'project-' + index"
                    class="project-item"
                  >
                    <h4 class="project-name">{{ project.name }}</h4>
                    <div class="project-content">
                      <div class="project-description">{{ project.description }}</div>
                      <div class="project-meta">
                        <span class="project-difficulty">难度：{{ project.difficulty }}</span>
                        <span class="project-duration">时长：{{ project.duration }}</span>
                      </div>
                      <div class="project-skills">
                        <strong>技能要点：</strong>
                        <el-tag 
                          v-for="skill in project.skills" 
                          :key="skill" 
                          size="small" 
                          type="info"
                          class="skill-tag"
                        >
                          {{ skill }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 面试技巧 -->
              <div v-if="personalizedSuggestionsData.interviewTips" class="suggestion-section">
                <h3><el-icon class="section-icon"><Microphone /></el-icon>面试技巧提升</h3>
                <div class="interview-tips">
                  <div v-if="personalizedSuggestionsData.interviewTips.preparation" class="tips-category">
                    <h4>📋 面试准备</h4>
                    <ul>
                      <li v-for="(tip, index) in personalizedSuggestionsData.interviewTips.preparation" :key="'prep-' + index">
                        {{ tip }}
                      </li>
                    </ul>
                  </div>
                  <div v-if="personalizedSuggestionsData.interviewTips.presentation" class="tips-category">
                    <h4>🎤 表达技巧</h4>
                    <ul>
                      <li v-for="(tip, index) in personalizedSuggestionsData.interviewTips.presentation" :key="'pres-' + index">
                        {{ tip }}
                      </li>
                    </ul>
                  </div>
                  <div v-if="personalizedSuggestionsData.interviewTips.technical" class="tips-category">
                    <h4>💻 技术回答</h4>
                    <ul>
                      <li v-for="(tip, index) in personalizedSuggestionsData.interviewTips.technical" :key="'tech-' + index">
                        {{ tip }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>

              <!-- 职业发展建议 -->
              <div v-if="personalizedSuggestionsData.careerAdvice" class="suggestion-section">
                <h3><el-icon class="section-icon"><TrendCharts /></el-icon>职业发展建议</h3>
                <div class="career-advice">
                  <div v-if="personalizedSuggestionsData.careerAdvice.currentPosition" class="career-current">
                    <h4>📍 当前定位</h4>
                    <p>{{ personalizedSuggestionsData.careerAdvice.currentPosition }}</p>
                  </div>
                  <div v-if="personalizedSuggestionsData.careerAdvice.nextSteps" class="career-next">
                    <h4>🎯 下一步行动</h4>
                    <ul>
                      <li v-for="(step, index) in personalizedSuggestionsData.careerAdvice.nextSteps" :key="'step-' + index">
                        {{ step }}
                      </li>
                    </ul>
                  </div>
                  <div v-if="personalizedSuggestionsData.careerAdvice.longTermGoal" class="career-goal">
                    <h4>🚀 长期目标</h4>
                    <p>{{ personalizedSuggestionsData.careerAdvice.longTermGoal }}</p>
                  </div>
                  <div v-if="personalizedSuggestionsData.careerAdvice.industryTrends" class="career-trends">
                    <h4>📈 行业趋势关注</h4>
                    <ul>
                      <li v-for="(trend, index) in personalizedSuggestionsData.careerAdvice.industryTrends" :key="'trend-' + index">
                        {{ trend }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>

              <!-- 推荐学习资源 -->
              <div class="suggestion-section">
                <h3><el-icon class="section-icon"><Reading /></el-icon>推荐学习资源</h3>
                <div class="recommended-resources">
                  <p class="resources-description">为您精选优质学习资源，助力技能提升</p>
                  <div class="resource-links">
                    <div class="resource-item">
                      <div class="resource-info">
                        <span class="resource-title">前端开发完整教程</span>
                        <span class="resource-platform">哔哩哔哩</span>
                      </div>
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="openLearningLink('https://www.bilibili.com/video/BV1MvaVzUEuz/')"
                        class="resource-btn"
                      >
                        <el-icon><Link /></el-icon>
                        去学习
                      </el-button>
                    </div>
                    <div class="resource-item">
                      <div class="resource-info">
                        <span class="resource-title">后端开发进阶教程</span>
                        <span class="resource-platform">哔哩哔哩</span>
                      </div>
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="openLearningLink('https://www.bilibili.com/video/BV17F411T7Ao/')"
                        class="resource-btn"
                      >
                        <el-icon><Link /></el-icon>
                        去学习
                      </el-button>
                    </div>
                    <div class="resource-item">
                      <div class="resource-info">
                        <span class="resource-title">Java SE 零基础教程</span>
                        <span class="resource-platform">哔哩哔哩</span>
                      </div>
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="openLearningLink('https://www.bilibili.com/video/BV1gb42177hm/?vd_source=f0e2f60f8d6c4300db724713d22eff41')"
                        class="resource-btn"
                      >
                        <el-icon><Link /></el-icon>
                        去学习
                      </el-button>
                    </div>
                    <div class="resource-item">
                      <div class="resource-info">
                        <span class="resource-title">算法工程师成长路径</span>
                        <span class="resource-platform">哔哩哔哩</span>
                      </div>
                      <el-button 
                        type="primary" 
                        size="small" 
                        @click="openLearningLink('https://www.bilibili.com/video/BV1zN4y1v7Vv/?spm_id_from=333.337.search-card.all.click')"
                        class="resource-btn"
                      >
                        <el-icon><Link /></el-icon>
                        去学习
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>

            </div>
            
            <!-- 分析中状态 -->
            <div v-if="isGeneratingPersonalizedSuggestions" class="analysis-loading">
              <el-icon class="loading-icon"><Loading /></el-icon>
              <p class="loading-title">AI正在分析面试表现</p>
              <p class="loading-subtitle">基于您的整体表现生成个性化建议，预计需要30-60秒...</p>
            </div>
            
            <!-- 未分析状态 -->
            <div v-if="!isPersonalizedSuggestionsGenerated && !isGeneratingPersonalizedSuggestions" class="analysis-placeholder">
              <el-icon class="placeholder-icon"><MagicStick /></el-icon>
              <div class="placeholder-content">
                <p class="placeholder-title">获取AI个性化建议</p>
                <p class="placeholder-description">
                  基于您的整体面试表现，AI将为您生成：
                </p>
                <ul class="feature-list">
                  <li><el-icon><Star /></el-icon>技能改进方向分析</li>
                  <li><el-icon><Star /></el-icon>面试技巧优化建议</li>
                  <li><el-icon><Star /></el-icon>职业发展路径指导</li>
                  <li><el-icon><Star /></el-icon>针对性学习计划</li>
                </ul>
                <p class="placeholder-action">点击上方"AI分析"按钮开始生成</p>
              </div>
            </div>
          </div>
        </el-card>
            </div>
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
  ArrowLeft,
  OfficeBuilding,
  Briefcase,
  Timer,
  Star,
  MagicStick,
  Tools,
  Loading,
  ChatDotRound,
  Reading,
  FolderOpened,
  Microphone,
  TrendCharts,
  Link
} from '@element-plus/icons-vue'
import { getReportBySessionId, generatePersonalizedSuggestions, getPersonalizedSuggestions, checkPersonalizedSuggestionsStatus } from '@/api/comprehensiveReport'

const route = useRoute()
const router = useRouter()

// 安全获取token的函数
const getAuthToken = () => {
  try {
    return localStorage?.getItem('token') || ''
  } catch (error) {
    console.error('无法访问localStorage获取token:', error)
    return ''
  }
}

const goBack = () => {
  router.back()
}

// 面试会话ID（从路由获取）
const sessionId = ref(null)

// 个性化建议状态
const isPersonalizedSuggestionsGenerated = ref(false)
const isGeneratingPersonalizedSuggestions = ref(false)
const personalizedSuggestions = ref('')
const personalizedSuggestionsData = ref(null)

// 获取会话ID的方法
const getSessionId = () => {
  const localStorageId = (() => {
    try {
      return localStorage?.getItem('interviewSessionId')
    } catch (error) {
      console.error('无法访问localStorage:', error)
      return null
    }
  })()
  
  const id = route.params.id || route.query.sessionId || localStorageId
  
  if (id) {
    sessionId.value = Number(id)
  } else {
    console.warn('未找到面试会话ID')
  }
  
  return sessionId.value
}



// 报告数据
const reportData = ref({
  id: 1,
  companyName: '科技创新公司',
  positionName: '高级前端开发工程师',
  interviewTime: '2024-07-15T14:30:00',
  duration: 65 // 分钟
})






// 导出报告
const exportReport = () => {
  console.log('报告导出功能正在开发中')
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






// 处理手动生成个性化建议
const handleGeneratePersonalizedSuggestions = async () => {
  try {
    const currentSessionId = sessionId.value || getSessionId()
    if (!currentSessionId) {
      console.error('未找到面试会话ID')
      return
    }

    console.log('用户手动触发个性化建议生成，会话ID:', currentSessionId)
    
    // 显示确认对话框
    const isRegenerate = isPersonalizedSuggestionsGenerated.value
    const result = await ElMessageBox.confirm(
      isRegenerate 
        ? '将重新生成AI个性化建议，这会覆盖现有的建议内容，基于您的整体面试表现提供更精准的改进方向，分析过程可能需要30-60秒，是否继续？'
        : '即将基于您的整体面试表现生成AI个性化建议，包括技能改进方向、面试技巧优化和职业发展建议，分析过程可能需要30-60秒，是否继续？',
      isRegenerate ? '重新生成个性化建议' : '生成个性化建议',
      {
        confirmButtonText: isRegenerate ? '重新分析' : '开始分析',
        cancelButtonText: '取消',
        type: isRegenerate ? 'warning' : 'info',
        icon: markRaw(MagicStick)
      }
    ).catch(() => {
      // 用户取消
      return false
    })

    if (!result) {
      return
    }

    isGeneratingPersonalizedSuggestions.value = true
    
    // 后台输出生成进度信息
    console.log('开始AI生成个性化建议...', { sessionId: currentSessionId, timestamp: new Date().toISOString() })
    
    const loadingMessage = ElMessage({
      message: 'AI正在分析您的面试表现，生成个性化建议...',
      type: 'info',
      duration: 0, // 不自动关闭
      showClose: false
    })

    try {
      // 调用后端API生成个性化建议
      const result = await generatePersonalizedSuggestions(currentSessionId, isRegenerate)
      
      loadingMessage.close()
      
      if (result.code === 0) {
        console.log('手动生成个性化建议成功', { sessionId: currentSessionId, timestamp: new Date().toISOString() })
        console.log('个性化建议生成完成')
        
        // 获取生成的个性化建议
        await fetchPersonalizedSuggestions(currentSessionId)
        isPersonalizedSuggestionsGenerated.value = true
        
        ElMessage({
          message: '个性化建议生成完成！',
          type: 'success',
          duration: 3000
        })
      } else {
        console.error(`生成失败：${result.msg || '未知错误'}`)
        ElMessage({
          message: `生成失败：${result.msg || '未知错误'}`,
          type: 'error',
          duration: 5000
        })
      }
    } catch (error) {
      loadingMessage.close()
      console.error('手动生成个性化建议失败:', error)
      
      // 判断错误类型并给出相应的提示
      let errorMessage = '生成失败：'
      if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
        errorMessage += 'AI分析需要较长时间，请稍后再试或检查网络连接'
      } else if (error.response && error.response.status >= 500) {
        errorMessage += '服务器暂时无法处理请求，请稍后再试'
      } else {
        errorMessage += '网络错误或服务暂不可用，请检查网络连接后重试'
      }
      
      console.error(errorMessage)
      ElMessage({
        message: errorMessage,
        type: 'error',
        duration: 8000,
        showClose: true
      })
    } finally {
      isGeneratingPersonalizedSuggestions.value = false
    }
  } catch (error) {
    console.error('处理个性化建议生成失败:', error)
    isGeneratingPersonalizedSuggestions.value = false
  }
}

// 获取个性化建议数据
const fetchPersonalizedSuggestions = async (currentSessionId) => {
  try {
    const result = await getPersonalizedSuggestions(currentSessionId)
    
    if (result.code === 0 && result.data) {
        console.log('获取个性化建议原始数据:', result.data)
        
        // 解析个性化建议数据
        try {
          let dataToProcess = result.data
          
          // 如果数据是对象，直接使用
          if (typeof result.data === 'object' && result.data !== null) {
            personalizedSuggestionsData.value = result.data
            personalizedSuggestions.value = '数据已解析'
          } 
          // 如果数据是字符串，尝试解析为JSON
          else if (typeof result.data === 'string') {
            // 检查是否是markdown格式的JSON（以```json开头，以```结尾）
            let jsonString = result.data
            if (jsonString.startsWith('```json') && jsonString.endsWith('```')) {
              // 提取JSON部分
              jsonString = jsonString.replace(/^```json\s*\n/, '').replace(/\n\s*```$/, '')
            } else if (jsonString.startsWith('```') && jsonString.endsWith('```')) {
              // 处理其他格式的代码块
              jsonString = jsonString.replace(/^```[a-zA-Z]*\s*\n/, '').replace(/\n\s*```$/, '')
            }
            
            const parsedData = JSON.parse(jsonString)
            personalizedSuggestionsData.value = parsedData
            personalizedSuggestions.value = '数据已解析'
          }
          
          console.log('个性化建议数据解析成功:', personalizedSuggestionsData.value)
          console.log('isPersonalizedSuggestionsGenerated状态:', isPersonalizedSuggestionsGenerated.value)
          console.log('personalizedSuggestionsData状态:', !!personalizedSuggestionsData.value)
        } catch (parseError) {
          console.error('解析个性化建议数据失败:', parseError)
          // 如果解析失败，fallback到原来的逻辑
          personalizedSuggestions.value = typeof result.data === 'string' ? result.data : JSON.stringify(result.data, null, 2)
          personalizedSuggestionsData.value = null
        }
      } else {
        console.warn('获取个性化建议失败:', result.msg)
        personalizedSuggestions.value = ''
        personalizedSuggestionsData.value = null
      }
  } catch (error) {
    console.error('获取个性化建议异常:', error)
    personalizedSuggestions.value = ''
    personalizedSuggestionsData.value = null
  }
}

// 检查个性化建议状态并获取数据
const checkAndFetchPersonalizedSuggestions = async (currentSessionId) => {
  try {
    console.log('检查个性化建议状态，当前session_id:', currentSessionId)
    // 检查个性化建议是否已生成
    const statusResult = await checkPersonalizedSuggestionsStatus(currentSessionId)
    
    if (statusResult.code === 0 && statusResult.data && statusResult.data.isGenerated === true) {
      // 已生成，获取数据
      console.log('检测到个性化建议已生成，准备获取数据...')
      isPersonalizedSuggestionsGenerated.value = true
      await fetchPersonalizedSuggestions(currentSessionId)
      console.log('获取数据后的状态:', {
        isGenerated: isPersonalizedSuggestionsGenerated.value,
        hasData: !!personalizedSuggestionsData.value
      })
    } else if (statusResult.code === 0 && statusResult.data && statusResult.data.isGenerated === false) {
      // 未生成
      console.log('个性化建议尚未生成')
      isPersonalizedSuggestionsGenerated.value = false
      personalizedSuggestions.value = ''
      personalizedSuggestionsData.value = null
    } else {
      console.warn('检查个性化建议状态失败')
      isPersonalizedSuggestionsGenerated.value = false
    }
  } catch (error) {
    console.error('检查个性化建议状态异常:', error)
    isPersonalizedSuggestionsGenerated.value = false
  }
}

// 更新面试状态为report
const updateInterviewStatusToReport = async (sessionId, reportId) => {
  try {

    
    // 存储报告ID到localStorage
    if (reportId) {
      localStorage.setItem('lastReportId', reportId)

    }
    
    // 更新面试状态
    localStorage.setItem('interviewStatus', 'report')
    
    // 同步更新后端申请状态为4(已完成)
    try {
      const response = await fetch('/api/users/current', {
        method: 'GET',
        headers: {
          'Authorization': getAuthToken(),
          'Content-Type': 'application/json'
        }
      });
      if (response.ok) {
        const userData = await response.json();
        
        // 查找对应的申请记录并更新状态
        const appResponse = await fetch(`/api/job-applications/user?userId=${userData.id}`, {
          method: 'GET',
          headers: {
            'Authorization': getAuthToken(),
            'Content-Type': 'application/json'
          }
        });
        if (appResponse.ok) {
          const applications = await appResponse.json();
          // 找到对应会话的申请记录
          const matchedApp = applications.find(app => 
            app.interviewSessionId === currentSessionId || app.sessionId === currentSessionId
          );
          
          if (matchedApp && matchedApp.status < 4) {
            await fetch(`/api/job-applications/${matchedApp.id}/status`, {
              method: 'PUT',
              headers: {
                'Authorization': getAuthToken(),
                'Content-Type': 'application/json'
              },
              body: JSON.stringify({
                status: 4,
                feedback: `用户已查看分析报告，面试完成，报告ID: ${reportId}`
              })
            });

          }
        }
      }
    } catch (error) {

    }
    
    // 通知首页更新状态（如果首页已加载）
    if (window.setInterviewReportReady) {

      window.setInterviewReportReady()
    }
    
    // 后台刷新统计数据
    console.log('刷新首页统计数据...', { timestamp: new Date().toISOString() })
    if (window.refreshDashboardStatistics) {
      window.refreshDashboardStatistics()
    }
    
    // 如果有面试store，也更新store状态
    if (window.interviewStore && window.interviewStore.setStatus) {
      window.interviewStore.setStatus('report')

    }
    
  } catch (error) {
    console.error('更新面试状态失败:', error)
  }
}

// 打开学习链接
const openLearningLink = (url) => {
  if (url) {
    window.open(url, '_blank')
  } else {
    ElMessage.warning('学习链接暂不可用')
  }
}

// 生命周期钩子
onMounted(async () => {
  // 初始化会话ID
  const currentSessionId = getSessionId()
  console.log('页面初始化，当前session_id:', currentSessionId)

  // 获取报告基本信息
  try {
    const reportRes = await getReportBySessionId(currentSessionId)
    if (reportRes.code === 0 && reportRes.data) {
      const report = reportRes.data
      // 同步报告基本信息
      reportData.value.companyName = report.companyName || '未知公司'
      reportData.value.positionName = report.positionName || '未知职位'
      reportData.value.interviewTime = report.interviewTime || report.startTime
      reportData.value.duration = report.duration || 0
      
      // 报告成功加载，更新面试状态为'report'
      await updateInterviewStatusToReport(currentSessionId, report.id)
    }
  } catch (e) {
    console.error('获取报告基本信息失败', e)
  }

  // 检查个性化建议状态并获取数据
  await checkAndFetchPersonalizedSuggestions(currentSessionId)
})
</script>

<style scoped>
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
}

.chart-row {
  display: flex;
  gap: 28px;
  margin-bottom: 0;
  animation: slideInUp 0.6s ease-out both;
}

.chart-row.half-width {
  max-width: 50%;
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

.chart-row:nth-child(5) {
  animation-delay: 0.7s;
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

.large-chart {
  flex: 2;
}

.medium-chart {
  flex: 1;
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

.card-header .header-actions .el-tag {
  font-weight: 500;
  border-radius: 6px;
  padding: 4px 8px;
}

.card-icon {
  color: #457B9D;
  font-size: 22px;
}



/* 全宽度行布局 */
.full-width-row {
  width: 100%;
}

.full-width-card {
  width: 100%;
  flex: none;
}


.suggestion-card {
  flex: 1;
  border-radius: 20px;
  box-shadow: 0 6px 24px rgba(69, 123, 157, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(226, 232, 240, 0.8);
  background: linear-gradient(135deg, #f0f7ff 0%, #ffffff 100%);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.suggestion-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(69, 123, 157, 0.12), 0 4px 16px rgba(0, 0, 0, 0.08);
  border-color: rgba(69, 123, 157, 0.2);
}



.suggestion-content {
  padding: 12px;
}

.suggestion-section {
  margin-bottom: 16px;
}

.suggestion-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  border-bottom: 2px solid #eaeaea;
  padding-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.section-icon {
  color: #A8DADC;
  font-size: 16px;
}

/* AI个性化建议样式 */
.ai-suggestions {
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fcff 0%, #f0f7ff 100%);
  border-radius: 12px;
  border: 1px solid rgba(69, 123, 157, 0.1);
}

.ai-suggestion-content {
  margin-top: 8px;
}

.suggestion-text {
  font-size: 14px;
  line-height: 1.6;
  color: #444;
  margin: 0;
  text-align: justify;
  background: rgba(255, 255, 255, 0.8);
  padding: 12px;
  border-radius: 8px;
  border-left: 4px solid #457B9D;
}

.suggestion-section.with-ai-suggestions {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(69, 123, 157, 0.1);
}


/* 个性化建议卡片的分析状态样式 */
.suggestion-card .analysis-placeholder {
  background: linear-gradient(135deg, #f8fcff 0%, #f0f7ff 100%);
  border: 2px dashed rgba(69, 123, 157, 0.3);
  border-radius: 16px;
  padding: 48px 32px;
  text-align: center;
}

.suggestion-card .analysis-placeholder .placeholder-icon {
  font-size: 48px;
  color: #457B9D;
  margin-bottom: 20px;
  opacity: 0.8;
}

.suggestion-card .analysis-placeholder .placeholder-content {
  max-width: 400px;
  margin: 0 auto;
}

.suggestion-card .analysis-placeholder .placeholder-title {
  font-size: 20px;
  font-weight: 600;
  color: #264653;
  margin-bottom: 12px;
  line-height: 1.3;
}

.suggestion-card .analysis-placeholder .placeholder-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
  line-height: 1.5;
}

.suggestion-card .analysis-placeholder .feature-list {
  list-style: none;
  padding: 0;
  margin: 0 0 24px 0;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.suggestion-card .analysis-placeholder .feature-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #457B9D;
  font-weight: 500;
  padding: 8px 12px;
  background: rgba(69, 123, 157, 0.05);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.suggestion-card .analysis-placeholder .feature-list li:hover {
  background: rgba(69, 123, 157, 0.1);
  transform: translateY(-1px);
}

.suggestion-card .analysis-placeholder .feature-list li .el-icon {
  color: #A8DADC;
  font-size: 14px;
}

.suggestion-card .analysis-placeholder .placeholder-action {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  margin: 0;
  padding: 16px 20px;
  background: rgba(69, 123, 157, 0.05);
  border-radius: 12px;
  border: 1px solid rgba(69, 123, 157, 0.15);
}

/* 个性化建议卡片的分析中状态样式 */
.suggestion-card .analysis-loading {
  background: linear-gradient(135deg, #fff8f0 0%, #fff4e6 100%);
  border: 2px solid rgba(255, 159, 64, 0.2);
  border-radius: 16px;
  padding: 48px 32px;
  text-align: center;
}

.suggestion-card .analysis-loading .loading-icon {
  font-size: 36px;
  color: #ff9f40;
  margin-bottom: 16px;
  animation: spin 1.5s linear infinite;
}

.suggestion-card .analysis-loading .loading-title {
  font-size: 18px;
  font-weight: 600;
  color: #264653;
  margin-bottom: 8px;
  line-height: 1.3;
}

.suggestion-card .analysis-loading .loading-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
  line-height: 1.5;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

@media (max-width: 1200px) {
  .chart-row {
    flex-direction: column;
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


  .export-btn {
    height: 36px;
    font-size: 14px;
    min-width: 100px;
  }

  /* 学习资源链接移动端适配 */
  .resource-item {
    flex-direction: column;
    align-items: flex-start;
    padding: 15px;
  }

  .resource-info {
    margin-bottom: 10px;
  }

  .resource-btn {
    margin-left: 0;
    width: 100%;
    justify-content: center;
  }
}

/* 个性化建议样式 */
.ai-suggestions {
  padding: 20px 0;
}

.suggestion-section {
  margin-bottom: 30px;
}

.suggestion-section h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 8px;
}

.suggestion-section .section-icon {
  color: #457b9d;
}

/* 技能改进样式 */
.skill-improvements .skill-item {
  margin-bottom: 20px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #457b9d;
}

.skill-category {
  font-size: 16px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
}

.skill-content > div {
  margin-bottom: 8px;
}

.skill-suggestions ul {
  margin: 5px 0 0 20px;
  padding: 0;
}

.skill-suggestions li {
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 沟通改进样式 */
.communication-improvements > div {
  margin-bottom: 15px;
  padding: 12px;
  border-radius: 6px;
}

.comm-strengths {
  background: #e8f5e8;
  border-left: 4px solid #28a745;
}

.comm-weaknesses {
  background: #fff3cd;
  border-left: 4px solid #ffc107;
}

.comm-actions {
  background: #e3f2fd;
  border-left: 4px solid #2196f3;
}

.communication-improvements h4 {
  margin-bottom: 8px;
  font-size: 14px;
}

.communication-improvements ul {
  margin: 5px 0 0 20px;
  padding: 0;
}

.communication-improvements li {
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 学习路径样式 */
.learning-path .phase-item {
  margin-bottom: 20px;
  padding: 15px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 8px;
  border: 1px solid #e1e5e9;
}

.phase-title {
  font-size: 16px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 10px;
}

.phase-content > div {
  margin-bottom: 8px;
}

.phase-goals ul {
  margin: 5px 0 0 20px;
  padding: 0;
}

.phase-goals li {
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 学习资源链接样式 */
.phase-resources {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e1e5e9;
}

.resource-links {
  margin-top: 10px;
}

.resource-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  margin-bottom: 10px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  border: 1px solid #e8f4f8;
  transition: all 0.3s ease;
}

.resource-item:hover {
  background: rgba(69, 123, 157, 0.05);
  border-color: #457b9d;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(69, 123, 157, 0.1);
}

.resource-info {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.resource-title {
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.resource-platform {
  font-size: 12px;
  color: #7f8c8d;
  background: #ecf0f1;
  padding: 2px 8px;
  border-radius: 12px;
  display: inline-block;
  width: fit-content;
}

.resource-btn {
  margin-left: 15px;
  min-width: 80px;
  height: 32px;
  font-size: 12px;
  background: linear-gradient(135deg, #457b9d 0%, #a8dadc 100%);
  border: none;
  border-radius: 6px;
  color: white;
  transition: all 0.3s ease;
}

.resource-btn:hover {
  background: linear-gradient(135deg, #264653 0%, #457b9d 100%);
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(69, 123, 157, 0.3);
}

/* 实践项目样式 */
.practice-projects .project-item {
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e1e5e9;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.project-name {
  font-size: 16px;
  font-weight: bold;
  color: #457b9d;
  margin-bottom: 10px;
}

.project-description {
  margin-bottom: 10px;
  line-height: 1.5;
  color: #555;
}

.project-meta {
  margin-bottom: 10px;
  font-size: 14px;
}

.project-meta span {
  margin-right: 15px;
  color: #666;
}

.project-skills {
  margin-top: 10px;
}

.skill-tag {
  margin-right: 8px;
  margin-bottom: 5px;
}

/* 面试技巧样式 */
.interview-tips .tips-category {
  margin-bottom: 15px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.interview-tips h4 {
  margin-bottom: 8px;
  font-size: 14px;
  color: #2c3e50;
}

.interview-tips ul {
  margin: 5px 0 0 20px;
  padding: 0;
}

.interview-tips li {
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 职业发展样式 */
.career-advice > div {
  margin-bottom: 15px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.career-advice h4 {
  margin-bottom: 8px;
  font-size: 14px;
  color: #2c3e50;
}

.career-advice p {
  margin: 0;
  line-height: 1.5;
}

.career-advice ul {
  margin: 5px 0 0 20px;
  padding: 0;
}

.career-advice li {
  margin-bottom: 5px;
  line-height: 1.5;
}

/* 推荐学习资源样式 */
.recommended-resources {
  padding: 15px;
  background: linear-gradient(135deg, #f0f7ff 0%, #e8f4f8 100%);
  border-radius: 12px;
  border: 1px solid rgba(69, 123, 157, 0.15);
}

.resources-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  text-align: center;
  font-style: italic;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 8px;
  border-left: 4px solid #457b9d;
}
</style> 