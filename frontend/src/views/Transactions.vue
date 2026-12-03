<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Transactions</h2>
        <p>Record buys, sells, dividends, deposits and withdrawals. Holdings are rebuilt after each buy or sell.</p>
      </div>
      <el-button type="primary" @click="open()">New transaction</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="query.accountId" clearable placeholder="Account" style="width:220px">
        <el-option v-for="a in accounts" :key="a.accountId" :label="a.name" :value="a.accountId" />
      </el-select>
      <el-select v-model="query.assetId" clearable filterable placeholder="Asset" style="width:240px">
        <el-option v-for="a in assets" :key="a.assetId" :label="`${a.symbol} ${a.name}`" :value="a.assetId" />
      </el-select>
      <el-select v-model="query.type" clearable placeholder="Type" style="width:150px">
        <el-option v-for="t in types" :key="t" :label="t" :value="t" />
      </el-select>
      <el-date-picker v-model="query.startDate" type="date" value-format="YYYY-MM-DD" placeholder="Start date" />
      <el-date-picker v-model="query.endDate" type="date" value-format="YYYY-MM-DD" placeholder="End date" />
      <el-button @click="load">Search</el-button>
    </div>

    <div class="card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="tradeDate" label="Date" width="120" />
        <el-table-column prop="accountName" label="Account" min-width="160" />
        <el-table-column prop="assetSymbol" label="Ticker" width="110" />
        <el-table-column prop="assetName" label="Asset" min-width="150" />
        <el-table-column prop="type" label="Type" width="110" />
        <el-table-column prop="quantity" label="Qty" width="90" />
        <el-table-column label="Price" width="100">
          <template #default="{ row }">{{ money(row.price, 4) }}</template>
        </el-table-column>
        <el-table-column label="Fee" width="90">
          <template #default="{ row }">{{ money(row.fee) }}</template>
        </el-table-column>
        <el-table-column label="Amount" width="120">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="notes" label="Notes" min-width="180" />
        <el-table-column label="Actions" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="open(row)">Edit</el-button>
            <el-button link type="danger" @click="remove(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.transactionId ? 'Edit transaction' : 'New transaction'" width="560px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="Account">
          <el-select v-model="form.accountId" style="width:100%">
            <el-option v-for="a in accounts" :key="a.accountId" :label="a.name" :value="a.accountId" />
          </el-select>
        </el-form-item>
        <el-form-item label="Type">
          <el-select v-model="form.type" style="width:100%">
            <el-option v-for="t in types" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="Asset">
          <el-select v-model="form.assetId" clearable filterable style="width:100%">
            <el-option v-for="a in assets" :key="a.assetId" :label="`${a.symbol} ${a.name}`" :value="a.assetId" />
          </el-select>
        </el-form-item>
        <el-form-item label="Trade date">
          <el-date-picker v-model="form.tradeDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="Quantity">
          <el-input-number v-model="form.quantity" :controls="false" style="width:100%" />
        </el-form-item>
        <el-form-item label="Price">
          <el-input-number v-model="form.price" :controls="false" :precision="4" style="width:100%" />
        </el-form-item>
        <el-form-item label="Fee">
          <el-input-number v-model="form.fee" :controls="false" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="Amount">
          <el-input-number v-model="form.amount" :controls="false" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="Notes">
          <el-input v-model="form.notes" />
        </el-form-item>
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
const rows = ref([])
const accounts = ref([])
const assets = ref([])
const types = ['BUY', 'SELL', 'DIVIDEND', 'INTEREST', 'DEPOSIT', 'WITHDRAW', 'TRANSFER', 'FEE']
const query = reactive({ accountId: null, assetId: null, type: null, startDate: '', endDate: '' })
const form = reactive(empty())

function empty() {
  return {
    transactionId: null,
    accountId: null,
    assetId: null,
    type: 'BUY',
    tradeDate: '',
    quantity: null,
    price: null,
    fee: 0,
    amount: 0,
    notes: ''
  }
}

async function load() {
  loading.value = true
  try {
    rows.value = await api.transactions(query)
  } finally {
    loading.value = false
  }
}

function open(row) {
  Object.assign(form, empty(), row || {})
  visible.value = true
}

async function save() {
  const payload = { ...form }
  if (form.transactionId) {
    await api.updateTransaction(form.transactionId, payload)
  } else {
    await api.createTransaction(payload)
  }
  ElMessage.success('Saved')
  visible.value = false
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`Delete the ${row.type} record dated ${row.tradeDate}?`, 'Confirm')
  await api.deleteTransaction(row.transactionId)
  ElMessage.success('Deleted')
  await load()
}

onMounted(async () => {
  accounts.value = await api.accounts()
  assets.value = await api.assets()
  await load()
})
</script>
