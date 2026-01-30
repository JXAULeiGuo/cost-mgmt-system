<template>
  <header class="topbar">
    <div class="topbar-inner">
      <div class="brand">
        <div class="brand-badge">C</div>
        <div>
          <div>成本管控</div>
          <div style="font-size: 12px; color: var(--muted)">项目成本系统</div>
        </div>
      </div>
      <nav class="nav">
        <RouterLink to="/projects">项目</RouterLink>
        <RouterLink to="/master">基础数据</RouterLink>
        <RouterLink to="/contracts">合同</RouterLink>
        <RouterLink to="/reports">报表</RouterLink>
        <RouterLink to="/search">搜索</RouterLink>
      </nav>
      <div class="topbar-actions">
        <span v-if="userLabel" class="badge">{{ userLabel }}</span>
        <button v-if="isAuthed" class="button secondary" @click="logout">退出登录</button>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../store';

const router = useRouter();
const auth = useAuthStore();

const isAuthed = computed(() => Boolean(auth.state.token));
const userLabel = computed(() =>
  auth.state.user?.displayName || auth.state.user?.username || '',
);

const logout = () => {
  auth.logout();
  router.push('/login');
};
</script>
