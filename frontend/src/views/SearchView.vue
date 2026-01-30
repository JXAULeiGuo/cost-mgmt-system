<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">搜索</h1>
      <p class="subtitle">跨项目、资源与合同快速检索。</p>
      <div class="grid grid-2" style="gap: 12px;">
        <input v-model="keyword" class="input" placeholder="输入关键字" />
        <button class="button secondary" @click="handleSearch">搜索</button>
      </div>
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">项目结果</h2>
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
          :title="searched ? '暂无项目结果' : '请输入关键字搜索'"
          subtitle="可搜索项目名称或编码。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">资源结果</h2>
        <table v-if="resources.items.length" class="table">
          <thead>
            <tr>
              <th>编码</th>
              <th>名称</th>
              <th>单位</th>
              <th>类型</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in resources.items" :key="item.id">
              <td>{{ item.code }}</td>
              <td>{{ item.name }}</td>
              <td>{{ item.unit }}</td>
              <td><span class="badge">{{ item.type }}</span></td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          :title="searched ? '暂无资源结果' : '请输入关键字搜索'"
          subtitle="可搜索资源名称或编码。"
        />
      </div>
    </section>

    <section class="card">
      <h2 class="section-title" style="font-size: 20px;">合同结果</h2>
      <table v-if="contracts.items.length" class="table">
        <thead>
          <tr>
            <th>合同编号</th>
            <th>名称</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="contract in contracts.items" :key="contract.id">
            <td>{{ contract.contractNo }}</td>
            <td>{{ contract.name }}</td>
            <td><span class="badge">{{ contract.status }}</span></td>
          </tr>
        </tbody>
      </table>
      <EmptyState
        v-else
        :title="searched ? '暂无合同结果' : '请输入关键字搜索'"
        subtitle="可搜索合同编号或名称。"
      />
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import EmptyState from '../components/EmptyState.vue';
import { fetchProjects } from '../api/projects';
import { fetchResources } from '../api/master';
import { fetchContracts } from '../api/contracts';
import type { Contract, PageResponse, Project, Resource } from '../api/types';

const keyword = ref('');
const searched = ref(false);

const projects = reactive<PageResponse<Project>>({ items: [], total: 0, page: 1, pageSize: 20 });
const resources = reactive<PageResponse<Resource>>({ items: [], total: 0, page: 1, pageSize: 20 });
const contracts = reactive<PageResponse<Contract>>({ items: [], total: 0, page: 1, pageSize: 20 });

const handleSearch = async () => {
  searched.value = true;
  const key = keyword.value.trim();
  if (!key) {
    projects.items = [];
    resources.items = [];
    contracts.items = [];
    return;
  }
  const [projectPage, resourcePage, contractPage] = await Promise.all([
    fetchProjects({ page: 1, pageSize: 20, keyword: key }),
    fetchResources({ page: 1, pageSize: 20, keyword: key }),
    fetchContracts({ page: 1, pageSize: 20, keyword: key }),
  ]);
  Object.assign(projects, projectPage);
  Object.assign(resources, resourcePage);
  Object.assign(contracts, contractPage);
};
</script>
