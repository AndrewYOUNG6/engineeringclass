<template>
  <div class="file-upload-page">
    <Header />
    
    <main class="main-content">
      <h1>大文件上传</h1>
      <p class="page-description">
        支持大文件分片上传，可暂停、续传，显示上传进度和分片状态。
      </p>
      
      <FileUpload />
    </main>
    
    <Footer />
  </div>
</template>

<script>
import Header from '../components/layout/Header.vue';
import Footer from '../components/layout/Footer.vue';
import FileUpload from '../components/specific/FileUpload.vue';

export default {
  name: 'FileUploadPage',
  components: {
    Header,
    Footer,
    FileUpload
  }
};
</script>

<style scoped>
.file-upload-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
  padding: 40px 20px;
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

h1 {
  text-align: center;
  color: #333;
  margin-bottom: 10px;
}

.page-description {
  text-align: center;
  color: #666;
  margin-bottom: 40px;
  font-size: 16px;
}
</style>