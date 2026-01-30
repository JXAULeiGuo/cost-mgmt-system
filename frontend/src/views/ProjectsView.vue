<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">项目</h1>
      <p class="subtitle">统一跟踪合同、变更与计量周期的成本动态。</p>
      <div class="grid grid-2" style="gap: 16px;">
        <input v-model="filters.keyword" class="input" placeholder="按名称或编码搜索" />
        <button class="button secondary" @click="loadProjects">搜索</button>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新建项目</h2>
        <form @submit.prevent="create" class="grid" style="gap: 12px;">
          <input v-model="form.code" class="input" placeholder="项目编码" required />
          <input v-model="form.name" class="input" placeholder="项目名称" required />
          <input v-model="form.location" class="input" placeholder="地点" />
          <input v-model="form.ownerUnit" class="input" placeholder="业主单位" />
          <input v-model="form.contractorUnit" class="input" placeholder="施工单位" />
          <button class="button" :disabled="saving">
            {{ saving ? '保存中...' : '创建项目' }}
          </button>
        </form>
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">项目列表</h2>
        <p class="subtitle">{{ projects.total }} 个项目</p>
        <table v-if="projects.items.length" class="table">
          <thead>
            <tr>
              <th>编码</th>
              <th>名称</th>
              <th>状态</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="project in projects.items" :key="project.id">
              <td>{{ project.code }}</td>
              <td>{{ project.name }}</td>
              <td><span class="badge">{{ project.status }}</span></td>
              <td>
                <RouterLink :to="`/projects/${project.id}`" class="button secondary">
                  查看
                </RouterLink>
              </td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无项目"
          subtitle="创建第一个项目以开始成本跟踪。"
        />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { createProject, fetchProjects } from '../api/projects';
import type { PageResponse, Project } from '../api/types';
import EmptyState from '../components/EmptyState.vue';

const filters = reactive({ keyword: '' });
const form = reactive({
  code: '',
  name: '',
  location: '',
  ownerUnit: '',
  contractorUnit: '',
});

const saving = ref(false);
const projects = ref<PageResponse<Project>>({ items: [], total: 0, page: 1, pageSize: 20 });

const loadProjects = async () => {
  projects.value = await fetchProjects({
    page: 1,
    pageSize: 20,
    keyword: filters.keyword || undefined,
  });
};

const create = async () => {
  saving.value = true;
  try {
    await createProject(form);
    form.code = '';
    form.name = '';
    form.location = '';
    form.ownerUnit = '';
    form.contractorUnit = '';
    await loadProjects();
  } finally {
    saving.value = false;
  }
};

onMounted(loadProjects);
</script>
