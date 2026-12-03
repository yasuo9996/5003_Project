<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Investment Accounts</h2>
        <p>Hong Kong brokers, banks, cash and crypto wallets, with marked-to-market holdings.</p>
      </div>
      <el-button type="primary" @click="open()">New account</el-button>
    </div>

    <div class="card">
      <el-table :data="summaries" v-loading="loading">
        <el-table-column prop="name" label="Account" min-width="190" />
        <el-table-column prop="type" label="Type" width="140" />
        <el-table-column prop="currency" label="CCY" width="90" />
        <el-table-column prop="broker" label="Broker / Bank" width="140" />
        <el-table-column prop="holdingCount" label="Holdings" width="100" />
        <el-table-column label="Market Value" width="140">
          <template #default="{ row }">{{ money(row.marketValue) }}</template>
        </el-table-column>
        <el-table-column label="Unrealised P&amp;L" width="150">
          <template #default="{ row }">
            <span :class="row.unrealizedPnl >= 0 ? 'up' : 'down'">{{ money(row.unrealizedPnl) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="open(row)">Edit</el-button>
            <el-button link type="danger" @click="remove(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.accountId ? 'Edit account' : 'New account'" width="500px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="Name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Type">
          <el-select v-model="form.type" style="width:100%">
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
        <el-form-item label="Broker / Bank"><el-input v-model="form.broker" /></el-form-item>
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
import { api, money } from '../api'

const loading = ref(false)
const visible = ref(false)
const summaries = ref([])
const types = ['BROKER', 'BANK', 'CASH', 'CRYPTO_WALLET']
const form = reactive(empty())

function empty() {
  return { accountId: null, name: '', type: 'BROKER', currency: 'HKD', broker: '' }
}

async function load() {
  loading.value = true
  try {
    summaries.value = await api.accountSummaries()
  } finally {
    loading.value = false
  }
}

function open(row) {
  Object.assign(form, empty(), row || {})
  visible.value = true
}

async function save() {
  const payload = { name: form.name, type: form.type, currency: form.currency, broker: form.broker }
  if (form.accountId) await api.updateAccount(form.accountId, payload)
  else await api.createAccount(payload)
  ElMessage.success('Saved')
  visible.value = false
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`Delete account ${row.name}?`, 'Confirm')
  await api.deleteAccount(row.accountId)
  ElMessage.success('Deleted')
  await load()
}

onMounted(load)
</script>
