<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">HK</div>
        <div>
          <div>Portfolio</div>
          <small style="color:#93a0bb">Hong Kong tracker</small>
        </div>
      </div>
      <router-link class="menu-item" to="/"><el-icon><DataAnalysis /></el-icon>Overview</router-link>
      <router-link class="menu-item" to="/holdings"><el-icon><Wallet /></el-icon>Holdings</router-link>
      <router-link class="menu-item" to="/transactions"><el-icon><List /></el-icon>Transactions</router-link>
      <router-link class="menu-item" to="/assets"><el-icon><Collection /></el-icon>Assets</router-link>
      <router-link class="menu-item" to="/accounts"><el-icon><OfficeBuilding /></el-icon>Accounts</router-link>
      <router-link class="menu-item" to="/prices"><el-icon><TrendCharts /></el-icon>Market Prices</router-link>
    </aside>
    <main class="content">
      <router-view />
    </main>
  </div>
</template>
