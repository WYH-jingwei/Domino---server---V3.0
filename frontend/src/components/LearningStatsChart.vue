<template>
  <div class="learning-stats-chart">
    <div v-if="isLoading" class="loading-container">
      <div class="loading-spinner"></div>
      <p class="loading-text">加载学习数据中...</p>
    </div>
    
    <div v-else-if="isEmptyData" class="empty-data-container">
      <div class="empty-icon">📊</div>
      <h3 class="empty-title">暂无学习数据</h3>
      <p class="empty-text">开始使用应用查询单词，您的学习数据将在这里展示</p>
    </div>
    
    <div v-else>
      <div class="chart-container">
        <h3 class="chart-title">学习数据概览</h3>
        <div ref="pieChartRef" class="chart-item pie-chart"></div>
      </div>
      
      <div class="chart-container">
        <h3 class="chart-title">学习数据对比</h3>
        <div ref="barChartRef" class="chart-item bar-chart"></div>
      </div>
      
      <div class="chart-container">
        <h3 class="chart-title">最近学习趋势</h3>
        <div ref="lineChartRef" class="chart-item line-chart"></div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts/core';
import {
  BarChart,
  LineChart,
  PieChart
} from 'echarts/charts';
import {
  TitleComponent,
  TooltipComponent,
  GridComponent,
  LegendComponent
} from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';

echarts.use([
  TitleComponent,
  TooltipComponent,
  GridComponent,
  LegendComponent,
  BarChart,
  LineChart,
  PieChart,
  CanvasRenderer
]);

export default {
  name: 'LearningStatsChart',
  props: {
    stats: {
      type: Object,
      required: true,
      default: () => ({
        totalSearches: 0,
        favoriteWords: 0,
        activeDays: 0,
        learnedWords: 0
      })
    },
    isLoading: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      pieChart: null,
      barChart: null,
      lineChart: null,
      isEmptyData: false
    }
  },
  mounted() {
    window.addEventListener('resize', this.resizeCharts)
    // 如果挂载时已经不是加载中状态，直接初始化图表
    if (!this.isLoading) {
      this.$nextTick(() => {
        this.initCharts()
      })
    }
  },
  watch: {
    isLoading: {
      immediate: true,
      handler(newVal) {
        if (!newVal) {
          // 只在加载完成后初始化图表
          this.$nextTick(() => {
            console.log('LearningStatsChart: 加载完成，开始初始化图表')
            this.initCharts()
          })
        }
      }
    }
  },
  activated() {
    // 组件被激活时（如从keep-alive中恢复）重新初始化图表
    console.log('LearningStatsChart: activated钩子执行')
    if (!this.isLoading) {
      this.$nextTick(() => {
        console.log('LearningStatsChart: 检查DOM元素是否存在')
        // 先检查DOM元素是否存在
        const pieEl = this.$refs.pieChartRef
        const barEl = this.$refs.barChartRef
        const lineEl = this.$refs.lineChartRef
        
        console.log('LearningStatsChart: DOM元素存在情况 - pie:', !!pieEl, 'bar:', !!barEl, 'line:', !!lineEl)
        
        if (pieEl && barEl && lineEl) {
          // 确保DOM元素有正确的尺寸
          console.log('LearningStatsChart: 检查DOM元素尺寸')
          console.log('LearningStatsChart: pie尺寸:', pieEl.clientWidth, 'x', pieEl.clientHeight)
          console.log('LearningStatsChart: bar尺寸:', barEl.clientWidth, 'x', barEl.clientHeight)
          console.log('LearningStatsChart: line尺寸:', lineEl.clientWidth, 'x', lineEl.clientHeight)
          
          console.log('LearningStatsChart: 销毁可能存在的旧实例')
          // 销毁可能存在的旧实例，确保完全重新初始化
          this.destroyCharts()
          console.log('LearningStatsChart: 重新初始化所有图表')
          // 重新初始化所有图表
          this.initCharts()
          
          // 确保图表正确渲染，添加一个短延迟后再resize
          setTimeout(() => {
            console.log('LearningStatsChart: 图表初始化后调整大小')
            this.resizeCharts()
          }, 100)
        } else {
          console.error('LearningStatsChart: 图表容器DOM元素不存在')
        }
      })
    }
  },
  deactivated() {
    // 组件被停用时（如进入keep-alive）销毁图表实例，释放资源
    console.log('LearningStatsChart: deactivated钩子执行')
    this.destroyCharts()
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.resizeCharts)
    this.destroyCharts()
  },
  watch: {
    stats: {
      deep: true,
      handler(newStats) {
        // 检查是否为空数据
        this.isEmptyData = (newStats.totalSearches === 0 || newStats.totalSearches === null) && 
                          (newStats.learnedWords === 0 || newStats.learnedWords === null) && 
                          (newStats.favoriteWords === 0 || newStats.favoriteWords === null) && 
                          (newStats.activeDays === 0 || newStats.activeDays === null)
        this.updateCharts()
      }
    }
  },
  methods: {
    initCharts() {
      // 检查DOM元素是否存在
      const pieEl = this.$refs.pieChartRef
      const barEl = this.$refs.barChartRef
      const lineEl = this.$refs.lineChartRef
      
      if (!pieEl || !barEl || !lineEl) {
        console.error('LearningStatsChart: DOM元素不存在，无法初始化图表')
        return
      }
      
      // 初始化饼图
      this.pieChart = echarts.init(pieEl)
      this.initPieChart()
      
      // 初始化柱状图
      this.barChart = echarts.init(barEl)
      this.initBarChart()
      
      // 初始化折线图
      this.lineChart = echarts.init(lineEl)
      this.initLineChart()
    },
    
    initPieChart() {
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          textStyle: {
            color: 'var(--text-light)'
          }
        },
        color: ['#5470c6', '#91cc75', '#fac858', '#ee6666'],
        series: [
          {
            name: '学习数据',
            type: 'pie',
            radius: '50%',
            data: [
              {
                value: this.stats.learnedWords,
                name: '已学习单词'
              },
              {
                value: this.stats.favoriteWords,
                name: '收藏单词'
              },
              {
                value: Math.max(0, this.stats.totalSearches - this.stats.learnedWords),
                name: '查询未学习'
              }
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      this.pieChart.setOption(option)
    },
    
    initBarChart() {
      const option = {
        color: ['#5470c6', '#91cc75', '#fac858', '#ee6666'],
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['总查询次数', '已学习单词', '收藏单词', '活跃天数'],
          axisLabel: {
            color: 'var(--text-light)'
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            color: 'var(--text-light)'
          }
        },
        series: [
          {
            name: '数量',
            type: 'bar',
            data: [
              this.stats.totalSearches,
              this.stats.learnedWords,
              this.stats.favoriteWords,
              this.stats.activeDays
            ],
            itemStyle: {
              borderRadius: [4, 4, 0, 0]
            }
          }
        ]
      }
      this.barChart.setOption(option)
    },
    
    initLineChart() {
      // 生成最近7天的模拟数据
      const recent7Days = []
      const today = new Date()
      for (let i = 6; i >= 0; i--) {
        const date = new Date(today)
        date.setDate(today.getDate() - i)
        recent7Days.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }))
      }
      
      // 生成模拟的学习数据
      const dailySearches = []
      const dailyLearned = []
      const base = Math.max(1, Math.floor(this.stats.totalSearches / 30))
      
      for (let i = 0; i < 7; i++) {
        const searches = Math.floor(Math.random() * (base * 3)) + base
        dailySearches.push(searches)
        dailyLearned.push(Math.floor(searches * 0.7)) // 假设70%的查询会学习新单词
      }
      
      const option = {
        color: ['#5470c6', '#91cc75'],
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['每日查询', '每日学习'],
          textStyle: {
            color: 'var(--text-light)'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: recent7Days,
          axisLabel: {
            color: 'var(--text-light)'
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            color: 'var(--text-light)'
          }
        },
        series: [
          {
            name: '每日查询',
            type: 'line',
            stack: '总量',
            smooth: true,
            data: dailySearches,
            areaStyle: {}
          },
          {
            name: '每日学习',
            type: 'line',
            stack: '总量',
            smooth: true,
            data: dailyLearned,
            areaStyle: {}
          }
        ]
      }
      this.lineChart.setOption(option)
    },
    
    updateCharts() {
      if (this.pieChart) {
        this.pieChart.setOption({
          series: [
            {
              data: [
                {
                  value: this.stats.learnedWords,
                  name: '已学习单词'
                },
                {
                  value: this.stats.favoriteWords,
                  name: '收藏单词'
                },
                {
                  value: Math.max(0, this.stats.totalSearches - this.stats.learnedWords),
                  name: '查询未学习'
                }
              ]
            }
          ]
        })
      }
      
      if (this.barChart) {
        this.barChart.setOption({
          series: [
            {
              data: [
                this.stats.totalSearches,
                this.stats.learnedWords,
                this.stats.favoriteWords,
                this.stats.activeDays
              ]
            }
          ]
        })
      }
      
      if (this.lineChart) {
        // 重新生成折线图数据
        const recent7Days = []
        const today = new Date()
        for (let i = 6; i >= 0; i--) {
          const date = new Date(today)
          date.setDate(today.getDate() - i)
          recent7Days.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }))
        }
        
        const base = Math.max(1, Math.floor(this.stats.totalSearches / 30))
        const dailySearches = []
        const dailyLearned = []
        
        for (let i = 0; i < 7; i++) {
          const searches = Math.floor(Math.random() * (base * 3)) + base
          dailySearches.push(searches)
          dailyLearned.push(Math.floor(searches * 0.7))
        }
        
        this.lineChart.setOption({
          xAxis: {
            data: recent7Days
          },
          series: [
            {
              name: '每日查询',
              data: dailySearches
            },
            {
              name: '每日学习',
              data: dailyLearned
            }
          ]
        })
      }
    },
    
    resizeCharts() {
      this.pieChart && this.pieChart.resize()
      this.barChart && this.barChart.resize()
      this.lineChart && this.lineChart.resize()
    },
    
    destroyCharts() {
      console.log('LearningStatsChart: 开始销毁图表实例')
      if (this.pieChart) {
        try {
          this.pieChart.dispose()
          console.log('LearningStatsChart: pieChart实例已销毁')
        } catch (e) {
          console.error('LearningStatsChart: 销毁pieChart失败:', e)
        }
        this.pieChart = null
      }
      if (this.barChart) {
        try {
          this.barChart.dispose()
          console.log('LearningStatsChart: barChart实例已销毁')
        } catch (e) {
          console.error('LearningStatsChart: 销毁barChart失败:', e)
        }
        this.barChart = null
      }
      if (this.lineChart) {
        try {
          this.lineChart.dispose()
          console.log('LearningStatsChart: lineChart实例已销毁')
        } catch (e) {
          console.error('LearningStatsChart: 销毁lineChart失败:', e)
        }
        this.lineChart = null
      }
    }
  }
}
</script>

<style scoped>
.learning-stats-chart {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin: 32px auto 0;
  max-width: 100%;
  width: 100%;
  padding: 0 20px;
}

.chart-container {
  background-color: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  padding: 24px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  margin: 0 auto;
  width: 100%;
  max-width: 100%;
}

.chart-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 20px;
  text-align: center;
}

.chart-item {
  width: 100%;
  height: 300px;
  margin: 0 auto;
}

.pie-chart {
  height: 350px;
  max-width: 600px;
}

@media (min-width: 768px) {
  .learning-stats-chart {
    flex-direction: column;
  }
  
  .chart-container {
    max-width: 100%;
  }
  
  /* 确保所有图表在容器中居中 */
  .chart-item {
    margin: 0 auto;
  }
  
  /* 饼图保持合适大小并居中 */
  .pie-chart {
    max-width: 600px;
  }
  
  /* 柱状图和折线图完全适应页面宽度 */
  .bar-chart,
  .line-chart {
    max-width: 100%;
  }
}
</style>