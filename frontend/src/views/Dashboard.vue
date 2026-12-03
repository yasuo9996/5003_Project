<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Portfolio Overview</h2>
        <p>Holdings, accounts and P&amp;L shown in each asset's original currency, with no FX conversion.</p>
      </div>
    </div>

    <div class="kpi-grid" v-loading="loading">
      <div class="kpi">
        <div class="label">Total Market Value</div>
        <div class="value">{{ money(data.totalMarketValue) }}</div>
        <div class="sub">Cost {{ money(data.totalCost) }}</div>
      </div>
      <div class="kpi">
        <div class="label">Unrealised P&amp;L</div>
        <div class="value" :class="pnlClass(data.totalUnrealizedPnl)">
          {{ signed(data.totalUnrealizedPnl) }}
        </div>
        <div class="sub">Return {{ signed(data.totalPnlPercent) }}%</div>
      </div>
      <div class="kpi">
        <div class="label">Assets / Accounts</div>
        <div class="value">{{ data.assetCount || 0 }} / {{ data.accountCount || 0 }}</div>
        <div class="sub">{{ data.transactionCount || 0 }} transactions</div>
      </div>
      <div class="kpi">
        <div class="label">Currencies</div>
        <div class="value" style="font-size:18px">{{ currencySummary }}</div>
        <div class="sub">Values are shown as stored, not converted</div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">Market Value by Account</h3>
        <v-chart class="chart-box" :option="accountOption" autoresize />
      </div>
      <div class="card">
        <h3 class="card-title">Asset Type Mix</h3>
        <v-chart class="chart-box" :option="typeOption" autoresize />
      </div>
    </div>

    <div class="chart-grid">
      <div class="card">
        <h3 class="card-title">Sector Mix</h3>
        <v-chart class="chart-box" :option="sectorOption" autoresize />
      </div>
      <div class="card">
        <h3 class="card-title">Top Movers</h3>
        <el-table :data="data.topGainers || []" size="small">
          <el-table-column prop="symbol" label="Ticker" width="110" />
          <el-table-column prop="assetName" label="Name" />
          <el-table-column label="Return" width="100">
            <template #default="{ row }">
              <span :class="pnlClass(row.pnlPercent)">{{ signed(row.pnlPercent) }}%</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div class="card">
      <h3 class="card-title">Top Holdings by Market Value</h3>
      <el-table :data="data.topHoldings || []" size="small">
        <el-table-column prop="accountName" label="Account" min-width="160" />
        <el-table-column prop="symbol" label="Ticker" width="110" />
        <el-table-column prop="assetName" label="Name" min-width="160" />
        <el-table-column prop="currency" label="CCY" width="80" />
        <el-table-column prop="quantity" label="Qty" width="90" />
        <el-table-column label="Market Value" width="140">
          <template #default="{ row }">{{ money(row.marketValue) }}</template>
        </el-table-column>
        <el-table-column label="Unrealised P&amp;L" width="150">
          <template #default="{ row }">
            <span :class="pnlClass(row.unrealizedPnl)">{{ signed(row.unrealizedPnl) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { api, money } from '../api'

use([CanvasRenderer, BarChart, PieChart, GridComponent, LegendComponent, TooltipComponent])

const loading = ref(false)
const data = ref({})

const darkTooltip = {
  backgroundColor: '#10182a',
  borderColor: '#243049',
  textStyle: { color: '#e8eefc' }
}

const currencySummary = computed(() =>
  (data.value.byCurrency || []).map(i => i.name).join(' / ') || '-'
)

const accountOption = computed(() => ({
  tooltip: { ...darkTooltip, trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 70 },
  xAxis: {
    type: 'category',
    data: (data.value.byAccount || []).map(i => i.name),
    axisLabel: { color: '#93a0bb', rotate: 20 }
  },
  yAxis: { type: 'value', axisLabel: { color: '#93a0bb' }, splitLine: { lineStyle: { color: '#243049' } } },
  series: [{
    type: 'bar',
    data: (data.value.byAccount || []).map(i => i.value),
    itemStyle: { color: '#3b82f6', borderRadius: [6, 6, 0, 0] }
  }]
}))

const typeOption = computed(() => pieOption(data.value.byAssetType || []))
const sectorOption = computed(() => pieOption(data.value.bySector || []))

function pieOption(list) {
  return {
    tooltip: { ...darkTooltip, trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#93a0bb' } },
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      data: list.map(i => ({ name: i.name, value: i.value })),
      label: { color: '#c9d4ee' }
    }]
  }
}

function signed(n) {
  if (n == null) return '-'
  const prefix = n > 0 ? '+' : ''
  return prefix + money(n)
}
function pnlClass(n) {
  if (n > 0) return 'up'
  if (n < 0) return 'down'
  return ''
}

onMounted(async () => {
  loading.value = true
  try {
    data.value = await api.dashboard()
  } finally {
    loading.value = false
  }
})
</script>
