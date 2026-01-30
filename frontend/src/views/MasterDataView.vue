<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">基础数据</h1>
      <p class="subtitle">维护成本科目、资源库与价格库，作为业务单据的统一数据源。</p>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">成本科目</h2>
        <p class="subtitle">已维护 {{ costCodes.length }} 条</p>
        <table v-if="costCodes.length" class="table">
          <thead>
            <tr>
              <th>编码</th>
              <th>名称</th>
              <th>上级</th>
              <th>级别</th>
              <th>启用</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="code in costCodes" :key="code.id">
              <td>{{ code.code }}</td>
              <td>{{ code.name }}</td>
              <td>{{ code.parentCode || '-' }}</td>
              <td>{{ code.level }}</td>
              <td><span class="badge">{{ code.isEnabled ? '启用' : '停用' }}</span></td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无成本科目"
          subtitle="先创建成本科目，再用于清单与合同。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新增成本科目</h2>
        <form @submit.prevent="createCostCodeAction" class="grid" style="gap: 12px;">
          <input v-model="costCodeForm.code" class="input" placeholder="科目编码" required />
          <input v-model="costCodeForm.name" class="input" placeholder="科目名称" required />
          <input v-model="costCodeForm.parentCode" class="input" placeholder="上级编码（可选）" />
          <input v-model.number="costCodeForm.level" class="input" type="number" min="1" placeholder="级别" />
          <button class="button" :disabled="saving.costCode">
            {{ saving.costCode ? '保存中...' : '保存科目' }}
          </button>
          <p v-if="message.costCode" class="notice">{{ message.costCode }}</p>
        </form>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">资源库</h2>
        <div class="grid grid-2" style="gap: 12px;">
          <select v-model="resourceFilters.type" class="input">
            <option value="">全部类型</option>
            <option value="LABOR">人工</option>
            <option value="MATERIAL">材料</option>
            <option value="MACHINE">机械</option>
          </select>
          <input v-model="resourceFilters.keyword" class="input" placeholder="搜索资源名称或编码" />
        </div>
        <button class="button secondary" style="margin-top: 12px;" @click="loadResources">
          查询
        </button>
        <table v-if="resources.items.length" class="table" style="margin-top: 12px;">
          <thead>
            <tr>
              <th>编码</th>
              <th>名称</th>
              <th>规格</th>
              <th>单位</th>
              <th>类型</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in resources.items" :key="item.id">
              <td>{{ item.code }}</td>
              <td>{{ item.name }}</td>
              <td>{{ item.spec || '-' }}</td>
              <td>{{ item.unit }}</td>
              <td><span class="badge">{{ typeLabel(item.type) }}</span></td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无资源"
          subtitle="请先创建资源或调整搜索条件。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新增资源</h2>
        <form @submit.prevent="createResourceItem" class="grid" style="gap: 12px;">
          <select v-model="resourceForm.type" class="input">
            <option value="MATERIAL">材料</option>
            <option value="LABOR">人工</option>
            <option value="MACHINE">机械</option>
          </select>
          <input v-model="resourceForm.code" class="input" placeholder="资源编码" required />
          <input v-model="resourceForm.name" class="input" placeholder="资源名称" required />
          <input v-model="resourceForm.spec" class="input" placeholder="规格（可选）" />
          <input v-model="resourceForm.unit" class="input" placeholder="单位" required />
          <button class="button" :disabled="saving.resource">
            {{ saving.resource ? '保存中...' : '保存资源' }}
          </button>
          <p v-if="message.resource" class="notice">{{ message.resource }}</p>
        </form>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">价格库</h2>
        <p class="subtitle">已维护 {{ priceBooks.total }} 条</p>
        <table v-if="priceBooks.items.length" class="table">
          <thead>
            <tr>
              <th>地区</th>
              <th>月份</th>
              <th>来源</th>
              <th>币种</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="book in priceBooks.items" :key="book.id">
              <td>{{ book.region }}</td>
              <td>{{ book.priceMonth }}</td>
              <td>{{ sourceLabel(book.source) }}</td>
              <td>{{ book.currency || 'CNY' }}</td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无价格库"
          subtitle="先创建价格库，再录入价格条目。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新建价格库</h2>
        <form @submit.prevent="createPriceBookItem" class="grid" style="gap: 12px;">
          <input v-model="priceBookForm.region" class="input" placeholder="地区，如：江西-南昌" required />
          <input v-model="priceBookForm.priceMonth" class="input" placeholder="月份，如：2026-01" required />
          <select v-model="priceBookForm.source" class="input">
            <option value="INFO">信息价</option>
            <option value="CONTRACT">合同价</option>
            <option value="INQUIRY">询价</option>
            <option value="MANUAL">手工录入</option>
          </select>
          <button class="button" :disabled="saving.priceBook">
            {{ saving.priceBook ? '保存中...' : '创建价格库' }}
          </button>
          <p v-if="message.priceBook" class="notice">{{ message.priceBook }}</p>
        </form>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">录入价格条目</h2>
        <p class="subtitle">向指定价格库录入资源单价。</p>
        <form @submit.prevent="createPriceItem" class="grid" style="gap: 12px;">
          <select v-model="priceItemForm.priceBookId" class="input" required>
            <option value="" disabled>选择价格库</option>
            <option v-for="book in priceBooks.items" :key="book.id" :value="book.id">
              {{ book.region }} · {{ book.priceMonth }} · {{ sourceLabel(book.source) }}
            </option>
          </select>
          <select v-model="priceItemForm.resourceId" class="input" required>
            <option value="" disabled>选择资源</option>
            <option v-for="res in resources.items" :key="res.id" :value="res.id">
              {{ res.code }} - {{ res.name }}
            </option>
          </select>
          <input v-model="priceItemForm.unitPriceExclTax" class="input" placeholder="不含税单价" required />
          <input v-model="priceItemForm.taxRate" class="input" placeholder="税率，如 0.13" required />
          <button class="button" :disabled="saving.priceItem">
            {{ saving.priceItem ? '保存中...' : '保存条目' }}
          </button>
          <p v-if="message.priceItem" class="notice">{{ message.priceItem }}</p>
        </form>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue';
import EmptyState from '../components/EmptyState.vue';
import {
  createCostCode as createCostCodeApi,
  createPriceBook,
  createPriceItems,
  createResource as createResourceApi,
  fetchCostCodes,
  fetchPriceBooks,
  fetchResources,
} from '../api/master';
import type { CostCode, PageResponse, PriceBook, Resource } from '../api/types';

const costCodes = ref<CostCode[]>([]);
const resources = ref<PageResponse<Resource>>({ items: [], total: 0, page: 1, pageSize: 20 });
const priceBooks = ref<PageResponse<PriceBook>>({ items: [], total: 0, page: 1, pageSize: 20 });

const resourceFilters = reactive({ type: '', keyword: '' });

const costCodeForm = reactive({
  code: '',
  name: '',
  parentCode: '',
  level: 1,
});

const resourceForm = reactive({
  type: 'MATERIAL',
  code: '',
  name: '',
  spec: '',
  unit: '',
});

const priceBookForm = reactive({
  region: '',
  priceMonth: '',
  source: 'INFO',
});

const priceItemForm = reactive({
  priceBookId: '',
  resourceId: '',
  unitPriceExclTax: '',
  taxRate: '0.13',
});

const saving = reactive({
  costCode: false,
  resource: false,
  priceBook: false,
  priceItem: false,
});

const message = reactive({
  costCode: '',
  resource: '',
  priceBook: '',
  priceItem: '',
});

const loadCostCodes = async () => {
  costCodes.value = await fetchCostCodes();
};

const loadResources = async () => {
  resources.value = await fetchResources({
    page: 1,
    pageSize: 20,
    type: resourceFilters.type || undefined,
    keyword: resourceFilters.keyword || undefined,
  });
};

const loadPriceBooks = async () => {
  priceBooks.value = await fetchPriceBooks({ page: 1, pageSize: 20 });
};

const createCostCodeAction = async () => {
  saving.costCode = true;
  message.costCode = '';
  try {
    await createCostCodeApi({
      code: costCodeForm.code,
      name: costCodeForm.name,
      parentCode: costCodeForm.parentCode || null,
      level: Number(costCodeForm.level) || 1,
    });
    costCodeForm.code = '';
    costCodeForm.name = '';
    costCodeForm.parentCode = '';
    costCodeForm.level = 1;
    await loadCostCodes();
    message.costCode = '成本科目已保存';
  } catch (err: any) {
    message.costCode = err?.message || '保存失败';
  } finally {
    saving.costCode = false;
  }
};

const createResourceItem = async () => {
  saving.resource = true;
  message.resource = '';
  try {
    await createResourceApi(resourceForm);
    resourceForm.code = '';
    resourceForm.name = '';
    resourceForm.spec = '';
    resourceForm.unit = '';
    await loadResources();
    message.resource = '资源已保存';
  } catch (err: any) {
    message.resource = err?.message || '保存失败';
  } finally {
    saving.resource = false;
  }
};

const createPriceBookItem = async () => {
  saving.priceBook = true;
  message.priceBook = '';
  try {
    await createPriceBook(priceBookForm);
    priceBookForm.region = '';
    priceBookForm.priceMonth = '';
    priceBookForm.source = 'INFO';
    await loadPriceBooks();
    message.priceBook = '价格库已创建';
  } catch (err: any) {
    message.priceBook = err?.message || '创建失败';
  } finally {
    saving.priceBook = false;
  }
};

const createPriceItem = async () => {
  saving.priceItem = true;
  message.priceItem = '';
  try {
    if (!priceItemForm.priceBookId || !priceItemForm.resourceId) {
      message.priceItem = '请选择价格库与资源';
      return;
    }
    await createPriceItems(priceItemForm.priceBookId, [
      {
        resourceId: priceItemForm.resourceId,
        unitPriceExclTax: priceItemForm.unitPriceExclTax,
        taxRate: priceItemForm.taxRate,
      },
    ]);
    priceItemForm.unitPriceExclTax = '';
    message.priceItem = '价格条目已保存';
  } catch (err: any) {
    message.priceItem = err?.message || '保存失败';
  } finally {
    saving.priceItem = false;
  }
};

const typeLabel = (type: string) => {
  switch (type) {
    case 'LABOR':
      return '人工';
    case 'MACHINE':
      return '机械';
    default:
      return '材料';
  }
};

const sourceLabel = (source: string) => {
  switch (source) {
    case 'CONTRACT':
      return '合同价';
    case 'INQUIRY':
      return '询价';
    case 'MANUAL':
      return '手工录入';
    default:
      return '信息价';
  }
};

watch(
  () => priceBooks.value.items,
  (items) => {
    if (!priceItemForm.priceBookId && items.length) {
      priceItemForm.priceBookId = items[0].id;
    }
  },
  { immediate: true },
);

watch(
  () => resources.value.items,
  (items) => {
    if (!priceItemForm.resourceId && items.length) {
      priceItemForm.resourceId = items[0].id;
    }
  },
  { immediate: true },
);

onMounted(async () => {
  await Promise.all([loadCostCodes(), loadResources(), loadPriceBooks()]);
});
</script>
