<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">报表</h1>
      <p class="subtitle">展示关键业务数据概览，便于快速掌握当前成本状态。</p>
    </section>

    <section class="grid grid-2">
      <StatCard label="项目数量" :value="summary.projects" hint="已登记项目" />
      <StatCard label="合同数量" :value="summary.contracts" hint="已创建合同" />
      <StatCard label="资源数量" :value="summary.resources" hint="资源库条目" />
      <StatCard label="成本科目" :value="summary.costCodes" hint="成本科目条目" />
    </section>

    <section class="card">
      <h2 class="section-title" style="font-size: 20px;">最新数据刷新时间</h2>
      <p class="subtitle">{{ summary.updatedAt }}</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue';
import StatCard from '../components/StatCard.vue';
import { fetchProjects } from '../api/projects';
import { fetchCostCodes, fetchResources } from '../api/master';
import { fetchContracts } from '../api/contracts';

const summary = reactive({
  projects: 0,
  contracts: 0,
  resources: 0,
  costCodes: 0,
  updatedAt: '',
});

const loadSummary = async () => {
  const [projectPage, contractPage, resourcePage, costCodes] = await Promise.all([
    fetchProjects({ page: 1, pageSize: 200 }),
    fetchContracts({ page: 1, pageSize: 200 }),
    fetchResources({ page: 1, pageSize: 200 }),
    fetchCostCodes(),
  ]);
  summary.projects = projectPage.total;
  summary.contracts = contractPage.total;
  summary.resources = resourcePage.total;
  summary.costCodes = costCodes.length;
  summary.updatedAt = new Date().toLocaleString();
};

onMounted(loadSummary);
</script>
