<template>
  <div class="grid" style="gap: 24px;">
    <section class="card">
      <h1 class="section-title">{{ project?.name || '项目' }}</h1>
      <p class="subtitle">编码：{{ project?.code }} · 状态：{{ project?.status }}</p>
      <div class="grid grid-2" style="gap: 12px;">
        <div>
          <div style="font-weight: 600;">地点</div>
          <div>{{ project?.location || '-' }}</div>
        </div>
        <div>
          <div style="font-weight: 600;">业主 / 施工</div>
          <div>{{ project?.ownerUnit || '-' }} / {{ project?.contractorUnit || '-' }}</div>
        </div>
      </div>
    </section>

    <section class="grid grid-2">
      <StatCard label="标段" :value="sections.length" hint="有效范围" />
      <StatCard label="地点" :value="project?.location || '—'" hint="项目区域" />
      <StatCard label="业主" :value="project?.ownerUnit || '—'" hint="业主单位" />
      <StatCard label="施工" :value="project?.contractorUnit || '—'" hint="施工单位" />
    </section>

    <section class="grid grid-2">
      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">标段</h2>
        <p class="subtitle">管理项目标段与范围边界。</p>
        <table v-if="sections.length" class="table">
          <thead>
            <tr>
              <th>编码</th>
              <th>名称</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="section in sections" :key="section.id">
              <td>{{ section.code }}</td>
              <td>{{ section.name }}</td>
              <td><span class="badge">{{ section.status }}</span></td>
            </tr>
          </tbody>
        </table>
        <EmptyState
          v-else
          title="暂无标段"
          subtitle="添加标段以控制范围与权限。"
        />
      </div>

      <div class="card">
        <h2 class="section-title" style="font-size: 20px;">新建标段</h2>
        <form @submit.prevent="create" class="grid" style="gap: 12px;">
          <input v-model="form.code" class="input" placeholder="标段编码" required />
          <input v-model="form.name" class="input" placeholder="标段名称" required />
          <button class="button" :disabled="saving">
            {{ saving ? '保存中...' : '创建标段' }}
          </button>
        </form>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { createSection, fetchProject, fetchSections } from '../api/projects';
import type { Project, Section } from '../api/types';
import EmptyState from '../components/EmptyState.vue';
import StatCard from '../components/StatCard.vue';

const route = useRoute();
const projectId = route.params.id as string;

const project = ref<Project | null>(null);
const sections = ref<Section[]>([]);
const saving = ref(false);

const form = reactive({
  code: '',
  name: '',
});

const load = async () => {
  project.value = await fetchProject(projectId);
  sections.value = await fetchSections(projectId);
};

const create = async () => {
  saving.value = true;
  try {
    await createSection(projectId, form);
    form.code = '';
    form.name = '';
    sections.value = await fetchSections(projectId);
  } finally {
    saving.value = false;
  }
};

onMounted(load);
</script>
