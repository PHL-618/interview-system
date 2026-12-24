<template>
  <div class="page-container">
    <div class="page-header">
      <h1>面试候选人管理</h1>
      <p>查看AI面试者报告，发布面试通知</p>
    </div>
    
    <div class="page-content">
      <el-card class="filter-card">
        <div class="filter-container">
          <el-input 
            v-model="searchQuery" 
            placeholder="搜索候选人姓名/技能/职位" 
            prefix-icon="Search" 
            class="search-input"
          />
          <el-select v-model="positionFilter" placeholder="筛选职位" clearable class="filter-select">
            <el-option label="前端开发工程师" value="前端开发工程师" />
            <el-option label="后端开发工程师" value="后端开发工程师" />
            <el-option label="UI设计师" value="UI设计师" />
            <el-option label="产品经理" value="产品经理" />
          </el-select>
          <el-select v-model="statusFilter" placeholder="筛选状态" clearable class="filter-select">
            <el-option label="待处理" value="待处理" />
            <el-option label="已通过" value="已通过" />
            <el-option label="已拒绝" value="已拒绝" />
          </el-select>
          <div class="filter-buttons">
            <el-button type="primary" @click="onSearch">搜索</el-button>
            <el-button @click="onReset">重置</el-button>
          </div>
        </div>
      </el-card>

      <el-card>
        <div class="table-toolbar">
          <div class="left">
            <el-button type="primary" :loading="loading" @click="batchNotify">批量发布通过通知</el-button>
            <el-button type="danger" :loading="loading" @click="batchReject">批量拒绝</el-button>
          </div>
          <div class="right">
            <span>共 {{ total }} 条</span>
          </div>
        </div>

        <div class="table-wrapper">
          <el-table
            ref="tableRef"
            :key="tableKey"
            :data="candidateList"
            :loading="loading"
            table-layout="auto"
            @selection-change="handleSelectionChange"
            style="width: 100%"
          >
            <el-table-column type="selection" width="48" />
            <el-table-column prop="name" label="姓名" min-width="120" show-overflow-tooltip />
            <el-table-column prop="position" label="应聘职位" min-width="160" show-overflow-tooltip class-name="position-column" />
            <el-table-column prop="score" label="AI评分" width="100">
              <template #default="scope">
                <el-tag :type="getScoreTagType(scope.row.score)">{{ scope.row.score }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="面试时间" min-width="180" class-name="time-column">
              <template #default="scope">
                {{ formatDateTimeDisplay(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="240">
              <template #default="scope">
                <div class="action-buttons">
                  <el-button link type="primary" @click="showReport(scope.row)">查看报告</el-button>
                  <el-button link type="primary" @click="notifyCandidate(scope.row)">发布通知</el-button>
                  <el-button link type="danger" @click="rejectCandidate(scope.row)">拒绝</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <div class="pagination-container">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="total"
            :page-size="pageSize"
            prev-text="上一页"
            next-text="下一页"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { formatDateTimeDisplay } from '@/utils/dateUtils';
import { fetchCandidates, notifyPass as apiNotifyPass, rejectCandidate as apiReject, batchNotify as apiBatchNotify, batchReject as apiBatchReject } from '@/api/aiScreening';
import { checkReportExists } from '@/api/comprehensiveReport';

const searchQuery = ref('');
const positionFilter = ref('');
const statusFilter = ref('');

// 分页
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const router = useRouter();
const loading = ref(false);
const selection = ref<any[]>([]);

const screenWidth = ref(window.innerWidth);
const tableRef = ref<any>(null);

// 防抖函数
const debounce = (fn: Function, delay: number) => {
  let timeoutId: NodeJS.Timeout;
  return (...args: any[]) => {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => fn.apply(null, args), delay);
  };
};


const candidateList = ref<any[]>([]);

const loadData = async () => {
  loading.value = true;
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    };
    if (searchQuery.value) params.keyword = searchQuery.value;
    if (positionFilter.value) params.position = positionFilter.value;
    if (statusFilter.value) params.status = statusFilter.value === '已通过' ? 1 : (statusFilter.value === '已拒绝' ? 2 : 0);
    const res: any = await fetchCandidates(params);
    const list = Array.isArray(res && res.list) ? res.list : [];
    candidateList.value = list.map((i: any) => ({
      id: i.applicationId,
      name: i.name,
      position: i.position,
      score: i.score,
      skills: i.skills || [],
      createTime: i.createTime,
      status: i.status,
      sessionId: i.sessionId  // 添加sessionId
    }));
    total.value = Number((res && res.total) || 0);
    
    // 数据加载完成后，触发表格重新布局
    setTimeout(() => {
      resizeTable();
    }, 50);
  } catch (e) {
    console.error('加载数据失败');
  } finally {
    loading.value = false;
  }
};

// 强制刷新表格的标志
const tableKey = ref(0);

// 表格重新布局函数
const resizeTable = () => {
  if (tableRef.value) {
    // 多重方法确保表格重新布局
    tableRef.value.doLayout();
    
    // 强制重新计算表格尺寸
    nextTick(() => {
      if (tableRef.value) {
        // 清除表格内部宽度缓存
        const tableElement = tableRef.value.$el;
        if (tableElement) {
          // 临时设置宽度为auto，强制重新计算
          const originalWidth = tableElement.style.width;
          tableElement.style.width = 'auto';
          
          // 使用setTimeout确保DOM更新完成
          setTimeout(() => {
            tableElement.style.width = originalWidth || '100%';
            tableRef.value.doLayout();
          }, 10);
        }
      }
    });
  }
};

// 强制刷新表格（在极端情况下使用）
const forceRefreshTable = () => {
  tableKey.value += 1;
  nextTick(() => {
    setTimeout(() => {
      resizeTable();
    }, 50);
  });
};

// 防抖的重新布局函数 - 增加防抖时间
const debouncedResizeTable = debounce(resizeTable, 150);

const handleResize = () => {
  const newWidth = window.innerWidth;
  const oldWidth = screenWidth.value;
  screenWidth.value = newWidth;
  
  // 计算窗口变化比例
  const widthChange = newWidth - oldWidth;
  const changeRatio = Math.abs(widthChange) / oldWidth;
  
  // 检测是否是窗口大幅放大（变化超过20%或绝对值超过200px）
  if (widthChange > 50 && (changeRatio > 0.2 || Math.abs(widthChange) > 200)) {
    // 窗口大幅放大时使用强制刷新
    console.log('窗口大幅放大，强制刷新表格');
    forceRefreshTable();
  } else if (widthChange > 10) {
    // 窗口小幅放大时多次触发布局更新
    resizeTable();
    setTimeout(() => {
      resizeTable();
    }, 100);
    setTimeout(() => {
      resizeTable();
    }, 300);
  } else {
    // 其他情况使用防抖
    debouncedResizeTable();
  }
};

onMounted(() => {
  window.addEventListener('resize', handleResize);
  loadData();
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});

const onSearch = () => {
  currentPage.value = 1;
  loadData();
};

const onReset = () => {
  searchQuery.value = '';
  positionFilter.value = '';
  statusFilter.value = '';
  currentPage.value = 1;
  pageSize.value = 10;
  loadData();
};

const handleSizeChange = (size: number) => {
  pageSize.value = size;
  loadData();
};

const handleCurrentChange = (page: number) => {
  currentPage.value = page;
  loadData();
};

const handleSelectionChange = (rows: any[]) => {
  selection.value = rows;
};

const getScoreTagType = (score: number): string => {
  if (score >= 90) return 'success';
  if (score >= 75) return '';
  if (score >= 60) return 'warning';
  return 'danger';
};

const getStatusTagType = (status: string): string => {
  if (status === '已通过') return 'success';
  if (status === '待处理') return 'info';
  if (status === '已拒绝') return 'danger';
  return '';
};


const notifyCandidate = async (candidate: any) => {
  const confirmed = await ElMessageBox.confirm(
    `确定向候选人 ${candidate.name} 发布通过通知吗？`,
    '发布通知',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => true).catch(() => false);

  if (!confirmed) return;

  loading.value = true;
  try {
    await apiNotifyPass(candidate.id);
    console.log('已成功发布通过通知');
    loadData();
  } finally {
    loading.value = false;
  }
};

const rejectCandidate = async (candidate: any) => {
  const { value: reason } = await ElMessageBox.prompt(
    `请输入拒绝理由（必填，便于复盘）`,
    '拒绝候选人',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '如 技术深度不足/岗位不匹配',
      inputValidator: (v: string) => !!v || '拒绝理由不能为空'
    }
  ).catch(() => ({ value: null } as any));

  if (!reason) return;

  loading.value = true;
  try {
    await apiReject(candidate.id, reason);
    console.log('已拒绝该候选人');
    loadData();
  } finally {
    loading.value = false;
  }
};

const batchNotify = async () => {
  if (!selection.value.length) return console.error('请先选择候选人');
  const confirmed = await ElMessageBox.confirm('确定批量发布通过通知吗？', '批量通知', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => true).catch(() => false);
  if (!confirmed) return;

  loading.value = true;
  try {
    await apiBatchNotify(selection.value.map((i: any) => i.id));
    console.log('批量发布通知完成');
    loadData();
  } finally {
    loading.value = false;
  }
};

const batchReject = async () => {
  if (!selection.value.length) return console.error('请先选择候选人');
  const { value: reason } = await ElMessageBox.prompt(
    `请输入拒绝理由（必填，便于复盘）`,
    '批量拒绝',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '如 技术深度不足/岗位不匹配',
      inputValidator: (v: string) => !!v || '拒绝理由不能为空'
    }
  ).catch(() => ({ value: null } as any));

  if (!reason) return;

  loading.value = true;
  try {
    await apiBatchReject(selection.value.map((i: any) => i.id), reason);
    console.log('批量拒绝完成');
    loadData();
  } finally {
    loading.value = false;
  }
};

// 查看报告 - 跳转到企业端报告详情页
const showReport = async (row: any) => {
  // 检查是否有sessionId
  if (!row.sessionId) {
    ElMessage.warning('该候选人尚未完成面试，无法查看报告');
    return;
  }
  
  try {
    // 显示加载状态
    const loadingMessage = ElMessage({
      message: '正在检查面试报告状态...',
      type: 'info',
      duration: 0 // 不自动关闭
    });
    
    // 检查面试报告是否已生成
    const response = await checkReportExists(row.sessionId);
    
    // 关闭加载提示
    loadingMessage.close();
    
    if (response && response.code === 0) {
      if (response.exists) {
        // 报告已生成，跳转到企业端面试报告详情页面
        router.push({
          path: '/interviewer/report-detail',
          query: {
            candidateId: row.id,
            candidateName: row.name,
            position: row.position,
            score: row.score,
            sessionId: row.sessionId
          }
        });
      } else {
        ElMessage.warning('该候选人的面试报告尚未生成，请稍后再试');
      }
    } else {
      ElMessage.error('检查报告状态失败，请重试');
    }
  } catch (error) {
    console.error('检查面试报告状态失败:', error);
    ElMessage.error('检查报告状态失败，请重试');
  }
};
</script>

<style scoped>
.page-container {
  padding: 16px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 24px;
  margin-bottom: 8px;
}

.page-header p {
  color: #606266;
  font-size: 14px;
}

.page-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 12px;
  width: 100%; /* 确保内容区域占据全宽 */
  box-sizing: border-box;
}

.filter-card {
  margin-bottom: 0;
}

/* 优化卡片内边距 */
:deep(.el-card__body) {
  padding: 16px !important;
}

/* 表格卡片减少内边距 */
:deep(.el-card:last-child .el-card__body) {
  padding: 12px 16px 16px 16px !important;
}

.filter-container {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
  min-width: 200px;
}

.filter-select {
  width: 180px;
  min-width: 150px;
}

.filter-buttons {
  display: flex;
  gap: 8px;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: nowrap;
  gap: 10px;
  width: 100%; /* 确保工具栏占据全宽 */
  box-sizing: border-box;
  padding: 0; /* 移除可能的内边距 */
}

.table-toolbar .left {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.table-wrapper {
  width: 100%;
  overflow-x: auto;
  min-width: 0; /* 允许弹性收缩 */
  box-sizing: border-box;
  margin: 0; /* 移除外边距 */
  padding: 0; /* 移除内边距 */
}

/* 确保表格本身能够自适应 */
:deep(.el-table) {
  table-layout: auto;
  width: 100% !important;
  min-width: 800px; /* 设置最小宽度防止过度压缩 */
  transition: none; /* 移除过渡效果，避免布局延迟 */
}

/* 确保表格在窗口变化时能够重新计算 */
:deep(.el-table__header-wrapper),
:deep(.el-table__body-wrapper) {
  width: 100% !important;
  transition: none; /* 移除过渡效果 */
}

/* 强制表格列能够动态调整 */
:deep(.el-table th),
:deep(.el-table td) {
  box-sizing: border-box;
}

/* 确保表格头和主体同步调整 */
:deep(.el-table__header),
:deep(.el-table__body) {
  width: 100% !important;
  table-layout: auto;
}

/* 优化表格容器的弹性布局 */
:deep(.el-table__inner-wrapper) {
  width: 100% !important;
}

/* 强制表格充满整个容器宽度 */
:deep(.el-table) {
  margin: 0 !important;
  border-spacing: 0 !important;
}

/* 确保表格容器没有额外的间距 */
:deep(.el-table-v2) {
  width: 100% !important;
}

/* 移除表格可能存在的右侧边距 */
:deep(.el-table__body),
:deep(.el-table__header) {
  margin: 0 !important;
  padding: 0 !important;
}

/* 确保最后一列能够扩展到边缘 */
:deep(.el-table__body-wrapper),
:deep(.el-table__header-wrapper) {
  margin: 0 !important;
  padding: 0 !important;
  overflow-x: hidden; /* 避免不必要的滚动条 */
}

/* 强制表格使用全部可用宽度 */
:deep(.el-scrollbar__view) {
  width: 100% !important;
}

/* 处理滚动条可能造成的布局问题 */
:deep(.el-scrollbar) {
  width: 100% !important;
}

/* 确保表格在各种情况下都能占满宽度 */
:deep(.el-table--scrollable-x .el-table__body-wrapper) {
  overflow-x: auto !important;
}

/* 移除可能的右侧间距 */
:deep(.el-table__fixed-right) {
  right: 0 !important;
}

.action-buttons {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
  justify-content: flex-start;
  white-space: nowrap;
}

.skill-tag {
  margin-right: 4px;
}

:deep(.el-table .el-table__row) {
  height: 54px;
}

:deep(.el-table .el-table__cell) {
  padding: 8px 12px;
}

/* 优化表格列的宽度分配 */
:deep(.el-table colgroup col) {
  width: auto !important;
}

/* 确保操作列不会占用过多空间 */
:deep(.el-table .cell) {
  word-break: break-word;
  line-height: 1.4;
}

/* 优化最后一列（操作列）的布局 */
:deep(.el-table td:last-child),
:deep(.el-table th:last-child) {
  padding-right: 12px !important;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .page-container {
    padding: 12px;
  }
  
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input,
  .filter-select {
    width: 100%;
  }
  
  .filter-buttons {
    justify-content: center;
  }
  
  .table-toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .table-toolbar .left {
    display: flex;
    gap: 6px;
    margin-bottom: 8px;
    flex-wrap: nowrap;
  }
  
  .table-toolbar .left .el-button {
    font-size: 13px;
    padding: 6px 12px;
  }
  
  .table-toolbar .right {
    text-align: center;
  }
  
  .pagination-container {
    justify-content: center;
  }

  :deep(.position-column),
  :deep(.time-column) {
    display: none;
  }
}

@media (max-width: 1024px) {
  .page-container {
    padding: 16px;
  }
  
  .search-input {
    width: 250px;
  }
  
  .filter-select {
    width: 160px;
  }

  :deep(.time-column) {
    display: none;
  }
}

@media (max-width: 480px) {
  .table-toolbar .left {
    gap: 4px;
  }
  
  .table-toolbar .left .el-button {
    font-size: 12px;
    padding: 4px 8px;
  }
  
  .action-buttons {
    gap: 4px;
  }
  
  .action-buttons .el-button {
    font-size: 12px;
    padding: 2px 6px;
  }
}
</style> 