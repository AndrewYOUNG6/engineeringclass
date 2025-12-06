<template>
  <ul class="feature-list">
    <li v-for="(feature, index) in features" :key="index" class="feature-item">
      <i :class="getIconClass(feature)" class="feature-icon"></i>
      <span class="feature-text">{{ getFeatureText(feature) }}</span>
    </li>
  </ul>
</template>

<script>
export default {
  name: 'FeatureList',
  props: {
    features: {
      type: Array,
      default: () => []
    }
  },
  methods: {
    getIconClass(feature) {
      if (typeof feature === 'object' && feature.icon) {
        return feature.icon
      }
      return 'fas fa-check-circle'
    },
    getFeatureText(feature) {
      if (typeof feature === 'object' && feature.text) {
        return feature.text
      }
      return feature
    }
  }
}
</script>

<style scoped>
.feature-list {
  list-style: none;
  margin: 3rem 0;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

.feature-icon {
  color: var(--success-green);
  font-size: 1.8rem;
  margin-right: 1rem;
  margin-top: 0.2rem;
}

.feature-text {
  font-size: 1.6rem;
  color: var(--text-medium);
  line-height: 1.6;
}
</style>