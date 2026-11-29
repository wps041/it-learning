<script setup>
defineProps({
  href: String,
  type: { type: String, default: 'button' },
  disabled: Boolean,
})
</script>

<template>
  <a v-if="href" class="button" :href="href"><slot /></a>
  <button v-else class="button" :type="type" :disabled="disabled"><slot /></button>
</template>
