<template>
  <div class="divider">
    <div class="divider-line"></div>
    <div class="divider-text">{{ text }}</div>
    <div class="divider-line"></div>
  </div>
</template>

<script>
export default {
  name: 'Divider',
  props: {
    text: {
      type: String,
      default: ''
    }
  }
}
</script>

<style scoped>
.divider {
  display: flex;
  align-items: center;
  margin: 2rem 0;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.divider-text {
  padding: 0 1.5rem;
  font-size: 1.4rem;
  color: var(--text-light);
  white-space: nowrap;
}
</style>