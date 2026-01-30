<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">合同</h1>
      <p class="subtitle">管理合同基本信息与合同清单项。</p>
      <div class="grid grid-2" style="gap: 12px;">
        <input v-model="filters.keyword" class="input" placeholder="按合同编号或名称搜索" />
        <button class="button secondary" @click="loadContracts">搜索</button>
      </div>
      <div class="grid grid-2" style="gap: 12px; margin-top: 12px;">
        <select v-model="filters.projectId" class="input">
          <option value="">全部项目</option>
          <option v-for="proj in projects" :key="proj.id" :value="proj.id">
            {{ proj.name }}
          </option>
        </select>
        <select v-model="filters.sectionId" class="input">
          <option value="">全部标段</option>
          <option v-for="sec in filterSections" :key="sec.id" :value="sec.id">
            {{ sec.name }}
          </option>
        </select>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">合同列表</h2>
        <p class="subtitle">{{ contracts.total }} 份合同</p>
        <table v-if="contracts.items.length" class="table">
          <thead>
            <tr>
              <th>合同编号</th>
              <th>名称</th>
              <th>项目</th>
              <th>标段</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="contract in contracts.items" :key="contract.id">
              <td>{{ contract.contractNo }}</td>
              <td>{{ contract.name }}</td>
              <td>{{ projectName(contract.projectId) }}</td>
              <td>{{ sectionName(contract.sectionId) }}</td>
              <td><span class="badge">{{ contract.status }}</span></td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无合同"
          subtitle="可先创建合同或调整筛选条件。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新建合同</h2>
        <form @submit.prevent="createContractAction" class="grid" style="gap: 12px;">
          <select v-model="contractForm.projectId" class="input" required>
            <option value="" disabled>选择项目</option>
            <option v-for="proj in projects" :key="proj.id" :value="proj.id">
              {{ proj.name }}
            </option>
          </select>
          <select v-model="contractForm.sectionId" class="input" required>
            <option value="" disabled>选择标段</option>
            <option v-for="sec in formSections" :key="sec.id" :value="sec.id">
              {{ sec.name }}
            </option>
          </select>
          <input v-model="contractForm.contractNo" class="input" placeholder="合同编号" required />
          <input v-model="contractForm.name" class="input" placeholder="合同名称" required />
          <input v-model="contractForm.partyA" class="input" placeholder="甲方单位" />
          <input v-model="contractForm.partyB" class="input" placeholder="乙方单位" />
          <select v-model="contractForm.pricingMode" class="input">
            <option value="UNIT_PRICE">单价合同</option>
            <option value="LUMP_SUM">总价合同</option>
          </select>
          <select v-model="contractForm.taxIncluded" class="input">
            <option :value="true">含税</option>
            <option :value="false">不含税</option>
          </select>
          <input v-model="contractForm.taxRate" class="input" placeholder="税率，如 0.09" />
          <input v-model="contractForm.signDate" type="date" class="input" />
          <button class="button" :disabled="saving.contract">
            {{ saving.contract ? '保存中...' : '创建合同' }}
          </button>
          <p v-if="message.contract" class="notice">{{ message.contract }}</p>
        </form>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">录入合同清单项</h2>
        <p class="subtitle">为指定合同补充清单项。</p>
        <form @submit.prevent="createItemAction" class="grid" style="gap: 12px;">
          <select v-model="itemForm.contractId" class="input" required>
            <option value="" disabled>选择合同</option>
            <option v-for="contract in contracts.items" :key="contract.id" :value="contract.id">
              {{ contract.contractNo }} · {{ contract.name }}
            </option>
          </select>
          <input v-model="itemForm.itemCode" class="input" placeholder="清单项编码" required />
          <input v-model="itemForm.itemName" class="input" placeholder="清单项名称" required />
          <input v-model="itemForm.unit" class="input" placeholder="计量单位" required />
          <input v-model="itemForm.quantity" class="input" placeholder="数量" required />
          <input v-model="itemForm.unitPriceExclTax" class="input" placeholder="不含税单价" required />
          <input v-model="itemForm.taxRate" class="input" placeholder="税率" required />
          <input v-model="itemForm.costCode" class="input" placeholder="成本科目（可选）" />
          <button class="button" :disabled="saving.item">
            {{ saving.item ? '保存中...' : '添加清单项' }}
          </button>
          <p v-if="message.item" class="notice">{{ message.item }}</p>
        </form>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue';
import EmptyState from '../components/EmptyState.vue';
import { fetchContracts, createContract, createContractItems } from '../api/contracts';
import { fetchProjects, fetchSections } from '../api/projects';
import type { Contract, PageResponse, Project, Section } from '../api/types';

const projects = ref<Project[]>([]);
const filterSections = ref<Section[]>([]);
const formSections = ref<Section[]>([]);

const contracts = ref<PageResponse<Contract>>({ items: [], total: 0, page: 1, pageSize: 20 });

const filters = reactive({
  keyword: '',
  projectId: '',
  sectionId: '',
});

const contractForm = reactive({
  projectId: '',
  sectionId: '',
  contractNo: '',
  name: '',
  partyA: '',
  partyB: '',
  pricingMode: 'UNIT_PRICE',
  taxIncluded: true,
  taxRate: '0.09',
  signDate: '',
});

const itemForm = reactive({
  contractId: '',
  itemCode: '',
  itemName: '',
  unit: '',
  quantity: '',
  unitPriceExclTax: '',
  taxRate: '0.09',
  costCode: '',
});

const saving = reactive({
  contract: false,
  item: false,
});

const message = reactive({
  contract: '',
  item: '',
});

const loadProjects = async () => {
  const page = await fetchProjects({ page: 1, pageSize: 50 });
  projects.value = page.items;
};

const loadContracts = async () => {
  contracts.value = await fetchContracts({
    page: 1,
    pageSize: 20,
    keyword: filters.keyword || undefined,
    projectId: filters.projectId || undefined,
    sectionId: filters.sectionId || undefined,
  });
};

const loadSectionsForFilter = async (projectId: string) => {
  if (!projectId) {
    filterSections.value = [];
    return;
  }
  filterSections.value = await fetchSections(projectId);
};

const loadSectionsForForm = async (projectId: string) => {
  if (!projectId) {
    formSections.value = [];
    return;
  }
  formSections.value = await fetchSections(projectId);
};

const createContractAction = async () => {
  saving.contract = true;
  message.contract = '';
  try {
    await createContract(contractForm);
    message.contract = '合同已创建';
    contractForm.contractNo = '';
    contractForm.name = '';
    contractForm.partyA = '';
    contractForm.partyB = '';
    contractForm.taxRate = '0.09';
    contractForm.signDate = '';
    await loadContracts();
  } catch (err: any) {
    message.contract = err?.message || '创建失败';
  } finally {
    saving.contract = false;
  }
};

const createItemAction = async () => {
  saving.item = true;
  message.item = '';
  try {
    if (!itemForm.contractId) {
      message.item = '请选择合同';
      return;
    }
    await createContractItems(itemForm.contractId, [
      {
        itemCode: itemForm.itemCode,
        itemName: itemForm.itemName,
        unit: itemForm.unit,
        quantity: itemForm.quantity,
        unitPriceExclTax: itemForm.unitPriceExclTax,
        taxRate: itemForm.taxRate,
        costCode: itemForm.costCode || undefined,
      },
    ]);
    itemForm.itemCode = '';
    itemForm.itemName = '';
    itemForm.unit = '';
    itemForm.quantity = '';
    itemForm.unitPriceExclTax = '';
    itemForm.taxRate = '0.09';
    itemForm.costCode = '';
    message.item = '合同清单项已添加';
  } catch (err: any) {
    message.item = err?.message || '添加失败';
  } finally {
    saving.item = false;
  }
};

const projectName = (projectId: string) =>
  projects.value.find((item) => item.id === projectId)?.name || '-';

const sectionName = (sectionId: string) =>
  [...filterSections.value, ...formSections.value].find((item) => item.id === sectionId)?.name ||
  '-';

watch(
  () => filters.projectId,
  async (value) => {
    filters.sectionId = '';
    await loadSectionsForFilter(value);
  },
);

watch(
  () => contractForm.projectId,
  async (value) => {
    contractForm.sectionId = '';
    await loadSectionsForForm(value);
  },
);

watch(
  () => contracts.value.items,
  (items) => {
    if (!itemForm.contractId && items.length) {
      itemForm.contractId = items[0].id;
    }
  },
  { immediate: true },
);

onMounted(async () => {
  await loadProjects();
  await loadContracts();
});
</script>
