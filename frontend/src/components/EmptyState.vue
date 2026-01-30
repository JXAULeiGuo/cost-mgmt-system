<template>
  <div class="empty-state">
    <div class="empty-icon">◎</div>
    <div class="empty-title">{{ title }}</div>
    <div class="empty-subtitle" v-if="subtitle">{{ subtitle }}</div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ title: string; subtitle?: string }>();
</script>
