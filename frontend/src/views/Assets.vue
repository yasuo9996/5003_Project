<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Assets</h2>
        <p>Hong Kong stocks, ETFs, funds, cash and crypto tickers used in the portfolio.</p>
      </div>
      <el-button type="primary" @click="open()">New asset</el-button>
    </div>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="Search ticker or name" style="width:240px" clearable @keyup.enter="load" />
      <el-select v-model="assetType" clearable placeholder="Type" style="width:160px" @change="load">
        <el-option v-for="t in types" :key="t" :label="t" :value="t" />
      </el-select>
      <el-button @click="load">Search</el-button>
    </div>

    <div class="card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="symbol" label="Ticker" width="130" />
        <el-table-column prop="name" label="Name" min-width="180" />
        <el-table-column prop="assetType" label="Type" width="100" />
        <el-table-column prop="currency" label="CCY" width="90" />
        <el-table-column prop="exchange" label="Exchange" width="110" />
        <el-table-column prop="sector" label="Sector" min-width="150" />
        <el-table-column label="Actions" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="open(row)">Edit</el-button>
            <el-button link type="danger" @click="remove(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.assetId ? 'Edit asset' : 'New asset'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Ticker"><el-input v-model="form.symbol" /></el-form-item>
        <el-form-item label="Name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Type">
          <el-select v-model="form.assetType" style="width:100%">
            <el-option v-for="t in types" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="Currency">
          <el-select v-model="form.currency" style="width:100%">
            <el-option label="HKD" value="HKD" />
            <el-option label="USD" value="USD" />
            <el-option label="USDT" value="USDT" />
          </el-select>
        </el-form-item>
        <el-form-item label="Exchange"><el-input v-model="form.exchange" /></el-form-item>
        <el-form-item label="Sector"><el-input v-model="form.sector" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">Cancel</el-button>
        <el-button type="primary" @click="save">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'

const loading = ref(false)
const visible = ref(false)
const rows = ref([])
const keyword = ref('')
const assetType = ref()
const types = ['STOCK', 'ETF', 'FUND', 'BOND', 'CASH', 'CRYPTO', 'OTHER']
const form = reactive(empty())

function empty() {
  return { assetId: null, symbol: '', name: '', assetType: 'STOCK', currency: 'HKD', exchange: 'HKEX', sector: '' }
}

async function load() {
  loading.value = true
  try {
    rows.value = await api.assets({ keyword: keyword.value, assetType: assetType.value })
  } finally {
    loading.value = false
  }
}

function open(row) {
  Object.assign(form, empty(), row || {})
  visible.value = true
}

async function save() {
  if (form.assetId) await api.updateAsset(form.assetId, form)
  else await api.createAsset(form)
  ElMessage.success('Saved')
  visible.value = false
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`Delete asset ${row.symbol}?`, 'Confirm')
  await api.deleteAsset(row.assetId)
  ElMessage.success('Deleted')
  await load()
}

onMounted(load)
</script>
