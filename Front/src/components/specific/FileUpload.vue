<template>
  <div class="file-upload-container">
    <h2 class="upload-title">大文件上传</h2>
    
    <!-- 权限提示：学习者不能上传 -->
    <div v-if="!canUpload" class="permission-warning">
      <i class="fas fa-exclamation-triangle"></i>
      <p>您当前没有文件上传权限，仅教师和管理者可以上传文件。</p>
    </div>
    
    <div v-if="canUpload" class="upload-area" @dragover.prevent @drop="handleDrop">
      <input 
        type="file" 
        ref="fileInput" 
        @change="handleFileSelect" 
        class="file-input"
        :disabled="uploading"
      />
      <label for="fileInput" class="upload-label">
        <span v-if="!selectedFile">点击选择文件或拖放文件到此处</span>
        <span v-else class="selected-file-name">{{ selectedFile.name }}</span>
      </label>
    </div>

    <div v-if="canUpload && selectedFile" class="file-info">
      <p>文件名: {{ selectedFile.name }}</p>
      <p>文件大小: {{ formatFileSize(selectedFile.size) }}</p>
      <p>分片大小: {{ formatFileSize(chunkSize) }}</p>
      <p>总分片数: {{ totalChunks }}</p>
    </div>

    <div v-if="canUpload" class="upload-controls">
      <button 
        @click="startUpload" 
        class="primary-button" 
        :disabled="!selectedFile || uploading"
      >
        {{ uploading ? '上传中...' : '开始上传' }}
      </button>
      <button 
        @click="pauseUpload" 
        class="outline-button" 
        :disabled="!uploading"
      >
        暂停上传
      </button>
      <button 
        @click="cancelUpload" 
        class="outline-button" 
        :disabled="!selectedFile && !uploading"
      >
        取消上传
      </button>
    </div>

    <div v-if="canUpload && uploadProgress > 0" class="progress-container">
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
      </div>
      <div class="progress-info">
        <span>{{ uploadProgress.toFixed(2) }}%</span>
        <span>{{ currentChunk }}/{{ totalChunks }} 分片</span>
      </div>
    </div>

    <div v-if="canUpload && message" class="message" :class="{ 'success': messageType === 'success', 'error': messageType === 'error' }">
      {{ message }}
    </div>

    <!-- 上传成功后的文件访问区域 -->
    <div v-if="canUpload && uploadedFileUrl" class="upload-success">
      <h3>文件上传成功！</h3>
      <div class="file-access">
        <p><strong>文件名：</strong>{{ selectedFile?.name }}</p>
        <a :href="uploadedFileUrl" target="_blank" class="file-link">查看/下载文件</a>
        
        <!-- 视频文件播放器 -->
        <div v-if="isVideoFile" class="video-player-container">
          <h4>视频预览：</h4>
          <video :src="uploadedFileUrl" controls class="video-player">
            您的浏览器不支持视频播放。
          </video>
        </div>
        
        <!-- 图片文件预览 -->
        <div v-if="isImageFile" class="image-preview-container">
          <h4>图片预览：</h4>
          <img :src="uploadedFileUrl" :alt="selectedFile?.name" class="image-preview" />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue';

export default {
  name: 'FileUpload',
  setup() {
    const fileInput = ref(null);
    const selectedFile = ref(null);
    const uploading = ref(false);
    const paused = ref(false);
    const uploadProgress = ref(0);
    const currentChunk = ref(0);
    const chunkSize = ref(2 * 1024 * 1024); // 2MB，减小分片大小以避免413错误
    const fileIdentifier = ref('');
    const message = ref('');
    const messageType = ref('');
    const canUpload = ref(false); // 是否有上传权限
    const currentUser = ref(null); // 当前用户信息
    const uploadedFileUrl = ref(''); // 上传成功后的文件访问URL

    // 检查用户是否有上传权限
    const checkUploadPermission = () => {
      try {
        // 从localStorage获取用户信息 - 优先使用userInfo键（与登录保持一致）
        let userStr = localStorage.getItem('userInfo');
        if (!userStr) {
          // 如果userInfo不存在，尝试使用user键（向后兼容）
          userStr = localStorage.getItem('user');
        }
        
        if (userStr) {
          const user = JSON.parse(userStr);
          currentUser.value = user;
          // 检查角色：TEACHER和ADMIN可以上传，STUDENT不能上传
          const role = user.role?.toUpperCase();
          canUpload.value = role === 'TEACHER' || role === 'ADMIN';
        } else {
          canUpload.value = false;
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        canUpload.value = false;
      }
    };

    // 组件挂载时检查权限
    onMounted(() => {
      checkUploadPermission();
    });

    const totalChunks = computed(() => {
      if (!selectedFile.value) return 0;
      return Math.ceil(selectedFile.value.size / chunkSize.value);
    });

    const handleFileSelect = (event) => {
      const file = event.target.files[0];
      if (file) {
        selectedFile.value = file;
        generateFileIdentifier(file);
      }
    };

    const handleDrop = (event) => {
      event.preventDefault();
      const file = event.dataTransfer.files[0];
      if (file) {
        selectedFile.value = file;
        generateFileIdentifier(file);
      }
    };

    const generateFileIdentifier = (file) => {
      // 生成文件标识符，可以基于文件名、大小和修改时间
      fileIdentifier.value = `${file.name}_${file.size}_${file.lastModified}_${Date.now()}`;
    };

    const formatFileSize = (bytes) => {
      if (bytes === 0) return '0 Bytes';
      const k = 1024;
      const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
    };

    const startUpload = async () => {
      if (!selectedFile.value) return;

      uploading.value = true;
      paused.value = false;
      message.value = '';

      try {
        // 检查是否存在已上传的进度
        const progress = await checkUploadProgress();
        if (progress && progress.completedChunks.length > 0) {
          currentChunk.value = progress.completedChunks.length;
          uploadProgress.value = (currentChunk.value / totalChunks.value) * 100;
          showMessage('检测到未完成的上传，将继续上次的上传进度', 'info');
        }

        // 逐个上传分片
        while (currentChunk.value < totalChunks.value && uploading.value) {
          if (paused.value) {
            await new Promise(resolve => {
              const checkInterval = setInterval(() => {
                if (!paused.value) {
                  clearInterval(checkInterval);
                  resolve();
                }
              }, 500);
            });
          }

          await uploadChunkWithRetry(currentChunk.value);
          currentChunk.value++;
          uploadProgress.value = (currentChunk.value / totalChunks.value) * 100;
        }

        if (currentChunk.value >= totalChunks.value) {
          // 后端会自动在所有分片上传完成后合并文件
          // 最后一个分片上传完成后，响应中会包含fileUrl
          // 由于我们在uploadChunk中已经保存了fileUrl，这里不需要再次获取
          showMessage('文件上传成功！', 'success');
        }
      } catch (error) {
        console.error('上传失败:', error);
        showMessage(`上传失败: ${error.message || '未知错误'}`, 'error');
      } finally {
        uploading.value = false;
      }
    };

    const pauseUpload = () => {
      paused.value = true;
      uploading.value = false;
      showMessage('上传已暂停', 'info');
    };

    const cancelUpload = () => {
      uploading.value = false;
      paused.value = false;
      currentChunk.value = 0;
      uploadProgress.value = 0;
      selectedFile.value = null;
      uploadedFileUrl.value = '';
      message.value = '';
      if (fileInput.value) {
        fileInput.value.value = '';
      }
    };

    // 判断是否为视频文件
    const isVideoFile = computed(() => {
      if (!selectedFile.value) return false;
      const videoExtensions = ['mp4', 'webm', 'ogg', 'avi', 'mov', 'wmv', 'flv', 'mkv'];
      const extension = selectedFile.value.name.split('.').pop()?.toLowerCase();
      return extension && videoExtensions.includes(extension);
    });

    // 判断是否为图片文件
    const isImageFile = computed(() => {
      if (!selectedFile.value) return false;
      const imageExtensions = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg'];
      const extension = selectedFile.value.name.split('.').pop()?.toLowerCase();
      return extension && imageExtensions.includes(extension);
    });

    // 使用相对路径，通过 Vite 代理或 Nginx 转发到后端
    // 开发模式：通过 vite.config.js 的 proxy 配置转发到后端
    // 生产模式：通过 Nginx 转发到后端
    const API_BASE_URL = ''; // 使用相对路径，自动适配开发/生产环境
    
    const checkUploadProgress = async () => {
      try {
        const response = await fetch(`${API_BASE_URL}/api/upload/progress/${fileIdentifier.value}`);
        const data = await response.json();
        return data.success ? data.data : null;
      } catch (error) {
        console.warn('检查上传进度失败，将重新开始上传:', error);
        return null;
      }
    };

    const uploadChunkWithRetry = async (chunkIndex) => {
      let retries = 0;
      const maxRetries = 3;

      while (retries < maxRetries) {
        try {
          return await uploadChunk(chunkIndex);
        } catch (error) {
          retries++;
          if (retries >= maxRetries) {
            throw new Error(`分片 ${chunkIndex + 1} 上传失败，已重试 ${maxRetries} 次`);
          }
          // 指数退避策略
          const delay = Math.pow(2, retries) * 1000;
          console.log(`重试上传分片 ${chunkIndex + 1}，等待 ${delay}ms`);
          await new Promise(resolve => setTimeout(resolve, delay));
        }
      }
    };

    const uploadChunk = async (chunkIndex) => {
      const start = chunkIndex * chunkSize.value;
      const end = Math.min(start + chunkSize.value, selectedFile.value.size);
      const chunk = selectedFile.value.slice(start, end);
      const chunkNumber = chunkIndex + 1;

      const formData = new FormData();
      formData.append('file', chunk);
      formData.append('fileName', selectedFile.value.name);
      formData.append('fileIdentifier', fileIdentifier.value);
      formData.append('chunkNumber', chunkNumber.toString());
      formData.append('totalChunks', totalChunks.value.toString());
      formData.append('fileSize', selectedFile.value.size.toString());

      // 构建请求头，添加用户ID
      const headers = {};
      if (currentUser.value && currentUser.value.id) {
        headers['X-User-Id'] = currentUser.value.id.toString();
      }

      const response = await fetch(`${API_BASE_URL}/api/upload/chunk`, {
        method: 'POST',
        headers: headers,
        body: formData
      });

      const data = await response.json();
      if (!data.success) {
        throw new Error(data.message || '分片上传失败');
      }

      // 如果上传完成，保存文件URL
      if (data.fileUrl) {
        uploadedFileUrl.value = data.fileUrl;
      }

      return data;
    };



    const showMessage = (msg, type = 'info') => {
      message.value = msg;
      messageType.value = type;
      
      // 3秒后自动清除消息
      if (type !== 'error') {
        setTimeout(() => {
          if (message.value === msg) {
            message.value = '';
          }
        }, 3000);
      }
    };

    return {
      fileInput,
      selectedFile,
      uploading,
      paused,
      uploadProgress,
      currentChunk,
      chunkSize,
      totalChunks,
      message,
      messageType,
      canUpload,
      uploadedFileUrl,
      isVideoFile,
      isImageFile,
      handleFileSelect,
      handleDrop,
      startUpload,
      pauseUpload,
      cancelUpload,
      formatFileSize
    };
  }
};
</script>

<style scoped>
.file-upload-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.upload-title {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

.upload-area {
  position: relative;
  border: 2px dashed #ccc;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  margin-bottom: 20px;
  transition: border-color 0.3s;
  cursor: pointer;
}

.upload-area:hover {
  border-color: #007bff;
}

.file-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.upload-label {
  display: block;
  font-size: 16px;
  color: #666;
}

.selected-file-name {
  font-weight: bold;
  color: #007bff;
}

.file-info {
  background-color: #fff;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.file-info p {
  margin: 5px 0;
  color: #555;
}

.upload-controls {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  justify-content: center;
}

.primary-button {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.primary-button:hover {
  background-color: #0056b3;
}

.primary-button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.outline-button {
  background-color: transparent;
  color: #007bff;
  border: 1px solid #007bff;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.outline-button:hover {
  background-color: #007bff;
  color: white;
}

.outline-button:disabled {
  color: #ccc;
  border-color: #ccc;
  cursor: not-allowed;
}

.progress-container {
  margin-bottom: 20px;
}

.progress-bar {
  width: 100%;
  height: 20px;
  background-color: #e9ecef;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 5px;
}

.progress-fill {
  height: 100%;
  background-color: #28a745;
  transition: width 0.3s;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #666;
}

.message {
  padding: 10px;
  border-radius: 4px;
  text-align: center;
  font-weight: bold;
}

.message.success {
  background-color: #d4edda;
  color: #155724;
}

.message.error {
  background-color: #f8d7da;
  color: #721c24;
}

.message.info {
  background-color: #cce5ff;
  color: #004085;
}

.permission-warning {
  background-color: #fff3cd;
  border: 1px solid #ffc107;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  text-align: center;
  color: #856404;
}

.permission-warning i {
  font-size: 24px;
  margin-bottom: 10px;
  display: block;
  color: #ffc107;
}

.permission-warning p {
  margin: 0;
  font-size: 16px;
  line-height: 1.5;
}

.upload-success {
  margin-top: 20px;
  padding: 20px;
  background-color: #d4edda;
  border: 1px solid #c3e6cb;
  border-radius: 8px;
}

.upload-success h3 {
  margin-top: 0;
  color: #155724;
}

.file-access {
  margin-top: 15px;
}

.file-access p {
  margin: 10px 0;
  color: #155724;
}

.file-link {
  display: inline-block;
  margin: 10px 0;
  padding: 10px 20px;
  background-color: #007bff;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.file-link:hover {
  background-color: #0056b3;
}

.video-player-container {
  margin-top: 20px;
}

.video-player-container h4 {
  margin-bottom: 10px;
  color: #155724;
}

.video-player {
  width: 100%;
  max-width: 800px;
  height: auto;
  border-radius: 4px;
  background-color: #000;
}

.image-preview-container {
  margin-top: 20px;
}

.image-preview-container h4 {
  margin-bottom: 10px;
  color: #155724;
}

.image-preview {
  max-width: 100%;
  max-height: 500px;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>