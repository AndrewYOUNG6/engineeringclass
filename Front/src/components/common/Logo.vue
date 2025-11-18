<template>
  <router-link class="logo" to="/model">
    <div class="logo-icon">
      <svg width="40" height="40" viewBox="0 0 32 32">
        <path d="M16 2L2 10.6667L16 19.3333L30 10.6667L16 2Z" class="book"/>
        <path d="M2 10.6667V21.3333L16 30L30 21.3333V10.6667" stroke="#1a1a1a" stroke-width="2" fill="none"/>
        <path d="M16 19.3333V30" stroke="#1a1a1a" stroke-width="2" fill="none"/>
      </svg>
    </div>
    <span>研途</span>
  </router-link>
</template>

<script>
export default {
  name: 'Logo'
}
</script>

<style scoped>
.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-dark);
  font-weight: 700;
  font-size: 2.8rem;
  margin-bottom: 2rem;
}

.logo-icon {
  margin-right: 1.2rem;
}

.logo-icon .book {
  fill: var(--primary-color);
}
</style>