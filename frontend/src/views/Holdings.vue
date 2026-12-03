<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Current Holdings</h2>
        <p>Quantity and average cost are rolled from buy/sell trades, then marked to the latest close.</p>
      </div>
      <el-button type="primary" @click="rebuild">Rebuild from trades</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="accountId" clearable placeholder="All accounts" style="width:260px" @change="load">
        <el-option v-for="a in accounts" :key="a.accountId" :label="a.name" :value="a.accountId" />
      </el-select>
    </div>

    <div class="card">
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="accountName" label="Account" min-width="170" />
        <el-table-column prop="symbol" label="Ticker" width="110" />
        <el-table-column prop="assetName" label="Name" min-width="160" />
        <el-table-column prop="assetType" label="Type" width="90" />
        <el-table-column prop="currency" label="CCY" width="80" />
        <el-table-column prop="quantity" label="Qty" width="100" />
        <el-table-column label="Avg Cost" width="110">
          <template #default="{ row }">{{ money(row.avgCost, 4) }}</template>
        </el-table-column>
        <el-table-column label="Last Price" width="110">
          <template #default="{ row }">{{ money(row.currentPrice, 4) }}</template>
        </el-table-column>
        <el-table-column label="Market Value" width="130">
          <template #default="{ row }">{{ money(row.marketValue) }}</template>
        </el-table-column>
        <el-table-column label="Unrealised P&amp;L" width="140">
          <template #default="{ row }">
            <span :class="row.unrealizedPnl >= 0 ? 'up' : 'down'">{{ money(row.unrealizedPnl) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Return" width="100">
          <template #default="{ row }">
            <span :class="row.pnlPercent >= 0 ? 'up' : 'down'">{{ money(row.pnlPercent) }}%</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api, money } from '../api'

const loading = ref(false)
const rows = ref([])
const accounts = ref([])
const accountId = ref()

async function load() {
  loading.value = true
  try {
    rows.value = await api.holdings({ accountId: accountId.value })
  } finally {
    loading.value = false
  }
}

async function rebuild() {
  await api.rebuildHoldings()
  ElMessage.success('Holdings rebuilt from transactions')
  await load()
}

onMounted(async () => {
  accounts.value = await api.accounts()
  await load()
})
</script>
