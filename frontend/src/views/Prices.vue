<template>
  <div>
    <div class="page-title">
      <div>
        <h2>Market Prices</h2>
        <p>Record closing prices. Leave the asset filter empty to show the latest price for each ticker.</p>
      </div>
      <el-button type="primary" @click="open()">New price</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="assetId" clearable filterable placeholder="Latest prices for all assets" style="width:320px" @change="load">
        <el-option v-for="a in assets" :key="a.assetId" :label="`${a.symbol} ${a.name}`" :value="a.assetId" />
      </el-select>
    </div>

    <div class="card">
      <el-table :data="rows" v-loading="loading">
        <el-table-column prop="assetSymbol" label="Ticker" width="130" />
        <el-table-column prop="assetName" label="Name" min-width="180" />
        <el-table-column prop="priceDate" label="Date" width="130" />
        <el-table-column label="Close" width="140">
          <template #default="{ row }">{{ money(row.closePrice, 4) }}</template>
        </el-table-column>
        <el-table-column label="Actions" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="open(row)">Edit</el-button>
            <el-button link type="danger" @click="remove(row)">Delete</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.priceId ? 'Edit price' : 'New price'" width="480px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Asset">
          <el-select v-model="form.assetId" filterable style="width:100%">
            <el-option v-for="a in assets" :key="a.assetId" :label="`${a.symbol} ${a.name}`" :value="a.assetId" />
          </el-select>
        </el-form-item>
        <el-form-item label="Date">
          <el-date-picker v-model="form.priceDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="Close">
          <el-input-number v-model="form.closePrice" :controls="false" :precision="4" style="width:100%" />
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
const assets = ref([])
const assetId = ref()
const form = reactive(empty())

function empty() {
  return { priceId: null, assetId: null, priceDate: '', closePrice: 0 }
}

async function load() {
  loading.value = true
  try {
    rows.value = await api.prices({ assetId: assetId.value })
  } finally {
    loading.value = false
  }
}

function open(row) {
  Object.assign(form, empty(), row || {})
  visible.value = true
}

async function save() {
  if (form.priceId) await api.updatePrice(form.priceId, form)
  else await api.createPrice(form)
  ElMessage.success('Saved')
  visible.value = false
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm('Delete this price record?', 'Confirm')
  await api.deletePrice(row.priceId)
  ElMessage.success('Deleted')
  await load()
}

onMounted(async () => {
  assets.value = await api.assets()
  await load()
})
</script>
