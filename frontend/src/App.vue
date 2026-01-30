<template>
  <div class="app" :class="{ 'auth-layout': isAuthLayout }">
    <AppTopbar v-if="!isAuthLayout" />
    <main class="main">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import AppTopbar from './components/AppTopbar.vue';
import { useAuthStore } from './store';

const route = useRoute();
const auth = useAuthStore();

const isAuthLayout = computed(() => Boolean(route.meta.hideNav));

onMounted(() => {
  auth.loadMe();
});
</script>
