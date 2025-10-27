<template>
  <div class="logo">
    <img src="/logo.png" alt="Logo" class="logo-image" />
    <h1 class="logo-text">考试平台</h1>
  </div>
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
  justify-content: center;
  margin-bottom: 2rem;
}

.logo-image {
  width: 48px;
  height: 48px;
  margin-right: 1rem;
}

.logo-text {
  font-size: 2rem;
  font-weight: bold;
  color: #409EFF;
  margin: 0;
}
</style>