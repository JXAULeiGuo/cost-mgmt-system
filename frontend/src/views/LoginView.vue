<template>
  <div class="grid grid-2" style="align-items: center; min-height: 70vh;">
    <div>
      <h1 class="section-title">构建可审计的成本管控</h1>
      <p class="subtitle">
        登录后即可统一管理清单组价、合同、变更与月度计量。
      </p>
      <div class="notice">
        提示：使用初始化时生成的组织 ID。密码采用 BCrypt 加密存储。
      </div>
    </div>
    <div class="card">
      <h2 class="section-title" style="font-size: 22px;">登录</h2>
      <p class="subtitle">使用组织 ID 和账号密码登录。</p>
      <form @submit.prevent="handleLogin" class="grid" style="gap: 12px;">
        <input v-model="form.orgId" class="input" placeholder="组织 ID" required />
        <input v-model="form.username" class="input" placeholder="用户名" required />
        <input v-model="form.password" type="password" class="input" placeholder="密码" required />
        <button class="button" :disabled="auth.state.loading">
          {{ auth.state.loading ? '正在登录...' : '登录' }}
        </button>
        <p v-if="error" style="color: #b42318; margin: 0;">{{ error }}</p>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../store';

const router = useRouter();
const auth = useAuthStore();
const error = ref('');

const form = reactive({
  orgId: '',
  username: '',
  password: '',
});

const handleLogin = async () => {
  error.value = '';
  try {
    await auth.login(form);
    router.push('/projects');
  } catch (err: any) {
    error.value = err?.response?.data?.message || err?.message || '登录失败';
  }
};
</script>
