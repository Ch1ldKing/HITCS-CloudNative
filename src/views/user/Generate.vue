<template>
    <div class="ai-report-generator">
        <h2>AI 报表生成器</h2>
        <div class="prompt-area">
            <textarea v-model="prompt" placeholder="请输入报表需求" rows="4"></textarea>
            <div class="buttons">
                <button @click="generateReport" :disabled="loading" class="primary-btn">
                    {{ loading ? '生成中...' : '生成报表' }}
                </button>
                <button @click="testReport" class="test-btn">测试模式</button>
            </div>
        </div>
        <div v-if="error" class="error">{{ error }}</div>
        <div v-if="loading" class="loading">
            <el-progress type="circle" :percentage="50" :indeterminate="true"></el-progress>
            <p>AI 正在生成报表，请稍候...</p>
        </div>
        <div ref="reportContainer" v-if="reportHtml" class="report-container"></div>
    </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElProgress } from 'element-plus'

const prompt = ref('')
const reportHtml = ref('')
const loading = ref(false)
const error = ref('')
const reportContainer = ref(null)

async function generateReport() {
    if (!prompt.value.trim()) {
        error.value = '请输入报表需求后再生成。'
        return
    }
    loading.value = true
    error.value = ''
    reportHtml.value = ''
    try {
        // 假设后端 AI 接口为 /api/ai/report
        const response = await fetch('/api/ai/report', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ prompt: prompt.value })
        })
        if (!response.ok) {
            throw new Error(`AI 服务返回错误：${response.status}`)
        }
        const data = await response.json()
        
        // 设置 HTML 内容
        reportHtml.value = data.html
        
        // 等待 DOM 更新后执行脚本
        await nextTick()
        renderReport()
    } catch (e) {
        error.value = e.message
    } finally {
        loading.value = false
    }
}

function testReport() {
    // 硬编码测试样例
    loading.value = true
    error.value = ''
    reportHtml.value = ''
    
    // 模拟 API 延迟
    setTimeout(() => {
        reportHtml.value = `
        <div>
            <h3>销售报表分析</h3>
            <div id="salesChart" style="width: 100%; height: 400px;"></div>
            <div class="summary">
                <h4>总结</h4>
                <p>根据上述数据分析，1月销售额最高，达到15000元，3月销售额最低，为8000元。整体销售趋势呈现先升后降的态势。</p>
            </div>
            <script>
                // 使用原生JS创建图表，不依赖外部库
                function createChart() {
                    const data = [
                        { month: '1月', sales: 15000 },
                        { month: '2月', sales: 12000 },
                        { month: '3月', sales: 8000 },
                        { month: '4月', sales: 10000 },
                        { month: '5月', sales: 11000 },
                        { month: '6月', sales: 13000 }
                    ];
                    
                    const container = document.getElementById('salesChart');
                    container.innerHTML = '';
                    
                    // 创建简单柱状图
                    const maxSales = Math.max(...data.map(d => d.sales));
                    const chartHeight = 300;
                    
                    const chartDiv = document.createElement('div');
                    chartDiv.style.display = 'flex';
                    chartDiv.style.height = chartHeight + 'px';
                    chartDiv.style.alignItems = 'flex-end';
                    chartDiv.style.justifyContent = 'space-around';
                    chartDiv.style.marginTop = '20px';
                    
                    data.forEach(item => {
                        // 创建柱子
                        const bar = document.createElement('div');
                        const height = (item.sales / maxSales) * chartHeight;
                        
                        bar.style.width = '40px';
                        bar.style.height = height + 'px';
                        bar.style.backgroundColor = '#409EFF';
                        bar.style.marginRight = '10px';
                        bar.style.position = 'relative';
                        
                        // 创建标签
                        const label = document.createElement('div');
                        label.textContent = item.month;
                        label.style.position = 'absolute';
                        label.style.bottom = '-25px';
                        label.style.width = '100%';
                        label.style.textAlign = 'center';
                        
                        // 创建数值标签
                        const value = document.createElement('div');
                        value.textContent = item.sales;
                        value.style.position = 'absolute';
                        value.style.top = '-25px';
                        value.style.width = '100%';
                        value.style.textAlign = 'center';
                        
                        bar.appendChild(label);
                        bar.appendChild(value);
                        chartDiv.appendChild(bar);
                    });
                    
                    container.appendChild(chartDiv);
                }
                
                // 在容器挂载后执行
                setTimeout(createChart, 100);
            </script>
        </div>
        `;
        
        loading.value = false;
        
        // 等待 DOM 更新后执行脚本
        nextTick(() => {
            renderReport();
        });
    }, 1500);
}

function renderReport() {
    if (!reportContainer.value) return;
    
    // 直接设置 innerHTML
    reportContainer.value.innerHTML = reportHtml.value;
    
    // 处理 script 标签并执行
    const scripts = Array.from(reportContainer.value.querySelectorAll('script'));
    scripts.forEach(oldScript => {
        const newScript = document.createElement('script');
        
        // 复制属性
        Array.from(oldScript.attributes).forEach(attr => 
            newScript.setAttribute(attr.name, attr.value)
        );
        
        // 复制内容
        newScript.textContent = oldScript.textContent;
        
        // 替换旧脚本
        oldScript.parentNode.replaceChild(newScript, oldScript);
    });
}
</script>

<style scoped>
.ai-report-generator {
    padding: 16px;
    max-width: 1200px;
    margin: 0 auto;
}

.prompt-area {
    display: flex;
    flex-direction: column;
    margin-bottom: 16px;
    background-color: #f9f9f9;
    padding: 16px;
    border-radius: 8px;
}

textarea {
    width: 100%;
    resize: vertical;
    padding: 12px;
    font-size: 14px;
    margin-bottom: 12px;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    min-height: 100px;
}

.buttons {
    display: flex;
    gap: 12px;
    align-self: flex-end;
}

button {
    padding: 10px 20px;
    cursor: pointer;
    border-radius: 4px;
    font-weight: 500;
    border: none;
}

.primary-btn {
    background-color: #409EFF;
    color: white;
}

.test-btn {
    background-color: #67C23A;
    color: white;
}

.error {
    color: #F56C6C;
    background-color: #FEF0F0;
    padding: 12px;
    border-radius: 4px;
    margin-bottom: 16px;
}

.loading {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin: 40px 0;
}

.report-container {
    margin-top: 24px;
    padding: 20px;
    background-color: white;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>
  
