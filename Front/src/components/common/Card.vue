<template>
  <div :class="['card', { 'card-shadow': shadow, 'card-bordered': bordered }]">
    <div v-if="header" class="card-header">
      <slot name="header">
        <h3 class="card-title">{{ header }}</h3>
      </slot>
    </div>
    <div class="card-body">
      <slot></slot>
    </div>
    <div v-if="footer" class="card-footer">
      <slot name="footer">
        <p class="card-footer-text">{{ footer }}</p>
      </slot>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Card',
  props: {
    header: {
      type: String,
      default: ''
    },
    footer: {
      type: String,
      default: ''
    },
    shadow: {
      type: Boolean,
      default: true
    },
    bordered: {
      type: Boolean,
      default: false
    }
  }
}
</script>

<style scoped>
.card {
  background: var(--white);
  border-radius: 1.2rem;
  overflow: hidden;
}

.card-shadow {
  box-shadow: var(--shadow);
}

.card-bordered {
  border: 1px solid var(--border-color);
}

.card-header {
  padding: 2rem;
  border-bottom: 1px solid var(--border-color);
}

.card-title {
  margin: 0;
  font-size: 2rem;
  font-weight: 600;
  color: var(--text-dark);
}

.card-body {
  padding: 2rem;
}

.card-footer {
  padding: 2rem;
  border-top: 1px solid var(--border-color);
  background: var(--bg-soft);
}

.card-footer-text {
  margin: 0;
  font-size: 1.4rem;
  color: var(--text-medium);
}
</style>