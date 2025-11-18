<template>
  <div class="file-upload-container">
    <h2 class="upload-title">大文件上传</h2>
    
    <div class="upload-area" @dragover.prevent @drop="handleDrop">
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

    <div v-if="selectedFile" class="file-info">
      <p>文件名: {{ selectedFile.name }}</p>
      <p>文件大小: {{ formatFileSize(selectedFile.size) }}</p>
      <p>分片大小: {{ formatFileSize(chunkSize) }}</p>
      <p>总分片数: {{ totalChunks }}</p>
    </div>

    <div class="upload-controls">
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

    <div v-if="uploadProgress > 0" class="progress-container">
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
      </div>
      <div class="progress-info">
        <span>{{ uploadProgress.toFixed(2) }}%</span>
        <span>{{ currentChunk }}/{{ totalChunks }} 分片</span>
      </div>
    </div>

    <div v-if="message" class="message" :class="{ 'success': messageType === 'success', 'error': messageType === 'error' }">
      {{ message }}
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue';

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
        if (fileInput.value) {
          fileInput.value.files = event.dataTransfer.files;
        }
      }
    };

    const generateFileIdentifier = (file) => {
      // 使用文件名、大小和最后修改时间生成唯一标识符
      fileIdentifier.value = `${file.name}-${file.size}-${file.lastModified}`;
    };

    const formatFileSize = (size) => {
      if (size < 1024) return size + ' B';
      if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB';
      if (size < 1024 * 1024 * 1024) return (size / (1024 * 1024)).toFixed(2) + ' MB';
      return (size / (1024 * 1024 * 1024)).toFixed(2) + ' GB';
    };

    const startUpload = async () => {
      if (!selectedFile.value) return;

      uploading.value = true;
      paused.value = false;
      message.value = '';

      try {
        console.log(`开始上传文件: ${selectedFile.value.name}, 大小: ${selectedFile.value.size} 字节`);
        console.log(`文件标识符: ${fileIdentifier.value}`);
        console.log(`分片总数: ${totalChunks.value}`);
        
        // 尝试检查已上传的分片，但如果失败则从0开始
        let existingChunks = [];
        try {
          existingChunks = await checkUploadedChunks();
          console.log(`已上传的分片数量: ${existingChunks.length}`);
          
          if (existingChunks.length > 0) {
            currentChunk.value = Math.max(...existingChunks) + 1;
            console.log(`从分片 ${currentChunk.value} 继续上传`);
          } else {
            currentChunk.value = 0;
            console.log('从头开始上传');
          }
        } catch (checkError) {
          console.warn('检查已上传分片失败，将从头开始上传:', checkError.message);
          currentChunk.value = 0;
          // 显示警告但继续上传
          message.value = '无法检查续传状态，将从头开始上传';
          messageType.value = 'success';
        }

        // 开始上传分片
        while (currentChunk.value < totalChunks.value && uploading.value && !paused.value) {
          try {
            await uploadChunk(currentChunk.value);
            currentChunk.value++;
            uploadProgress.value = (currentChunk.value / totalChunks.value) * 100;
            console.log(`上传进度: ${uploadProgress.value.toFixed(2)}%`);
          } catch (chunkError) {
            console.error(`上传分片 ${currentChunk.value} 失败:`, chunkError.message);
            // 如果是HTML响应错误，提供友好提示并允许重试
            if (chunkError.message.includes('HTML') || chunkError.message.includes('Unexpected token')) {
              message.value = `分片上传暂时失败: ${chunkError.message.substring(0, 50)}... 正在重试...`;
              messageType.value = 'error';
              // 等待后重试当前分片
              await new Promise(resolve => setTimeout(resolve, 2000));
              // 不增加currentChunk，继续重试当前分片
            } else {
              throw chunkError; // 其他错误直接抛出
            }
          }
        }

        if (currentChunk.value === totalChunks.value) {
          message.value = '文件上传完成！';
          messageType.value = 'success';
          uploading.value = false;
          console.log('文件上传成功完成');
        }
      } catch (error) {
        message.value = '上传失败: ' + error.message;
        messageType.value = 'error';
        uploading.value = false;
        console.error('上传过程中发生错误:', error);
      }
    };

    const pauseUpload = () => {
      paused.value = true;
      uploading.value = false;
      message.value = '上传已暂停';
      messageType.value = 'success';
    };

    const cancelUpload = () => {
      uploading.value = false;
      paused.value = false;
      selectedFile.value = null;
      uploadProgress.value = 0;
      currentChunk.value = 0;
      fileIdentifier.value = '';
      message.value = '上传已取消';
      messageType.value = 'success';
      if (fileInput.value) {
        fileInput.value.value = '';
      }
    };

    const checkUploadedChunks = async () => {
      try {
        console.log(`检查已上传分片，文件标识符: ${fileIdentifier.value}`);
        // 使用相对路径通过Vite代理
        const apiUrl = `/api/upload/progress/${fileIdentifier.value}`;
        console.log('发送请求到:', apiUrl);
        
        // 发送请求，添加Accept头确保接收JSON响应
        const response = await fetch(apiUrl, {
          method: 'GET',
          headers: {
            'Accept': 'application/json',
            'X-Requested-With': 'XMLHttpRequest'
          },
          credentials: 'include'
        });
        
        console.log('检查已上传分片响应状态:', response.status);
        
        if (!response.ok) {
          // 如果获取进度失败，可能是因为文件不存在，这是正常情况
          console.warn(`检查已上传分片返回非成功状态: ${response.status}，将从头开始上传`);
          return [];
        }
        
        // 使用统一的响应解析函数
        const data = await parseResponse(response);
        console.log('检查已上传分片响应数据:', data);
        
        if (data.success && data.progress) {
          return data.progress.uploadedChunks || [];
        }
        return [];
      } catch (error) {
        console.error('检查已上传分片失败:', error);
        // 不设置全局message，避免干扰上传流程
        // message.value = '检查上传状态失败: ' + error.message;
        // messageType.value = 'error';
        // 抛出错误让上层处理
        throw error;
      }
    };

    // 解析响应的辅助函数
const parseResponse = async (response) => {
      const contentType = response.headers.get('content-type');
      console.log('响应状态:', response.status, '响应类型:', contentType);
      
      const text = await response.text();
      console.log('响应内容前200字符:', text.substring(0, 200));
      
      // 先检查是否是HTML响应
      if (text.trim().startsWith('<!DOCTYPE') || text.trim().startsWith('<html>')) {
        // 尝试提取HTML中的错误信息
        const errorMatch = text.match(/<title>([^<]*)<\/title>/);
        const errorMessage = errorMatch ? errorMatch[1] : `服务器返回HTML错误页面: ${response.status}`;
        // 详细记录HTML响应内容
        console.error('收到HTML响应:', text.substring(0, 500));
        throw new Error(errorMessage);
      }
      
      // 然后尝试解析JSON
      try {
        const json = JSON.parse(text);
        console.log('JSON解析成功:', JSON.stringify(json).substring(0, 100));
        return json;
      } catch (e) {
        console.error('JSON解析失败，响应内容:', text);
        throw new Error(`服务器响应格式错误: ${text.substring(0, 100)}`);
      }
    };

// 带重试机制的分片上传函数
const uploadChunkWithRetry = async (chunkIndex, retries = 3) => {
      const start = chunkIndex * chunkSize.value;
      const end = Math.min(start + chunkSize.value, selectedFile.value.size);
      const chunk = selectedFile.value.slice(start, end);

      const formData = new FormData();
      formData.append('fileIdentifier', fileIdentifier.value);
      formData.append('file', chunk);
      formData.append('chunkNumber', chunkIndex);
      formData.append('totalChunks', totalChunks.value);
      formData.append('fileName', selectedFile.value.name);
      formData.append('fileSize', selectedFile.value.size);

      // 使用相对路径通过Vite代理
          const apiUrl = '/api/upload/chunk';
          
          for (let attempt = 0; attempt < retries; attempt++) {
            try {
              console.log(`开始上传分片 ${chunkIndex}/${totalChunks.value} (尝试 ${attempt + 1}/${retries})`);
              console.log('发送分片请求到:', apiUrl);
              
              // 发送请求，对于FormData不需要设置Content-Type，浏览器会自动设置
              const response = await fetch(apiUrl, {
                method: 'POST',
                headers: {
                  'Accept': 'application/json',
                  'X-Requested-With': 'XMLHttpRequest'
                },
                body: formData,
                credentials: 'include'
              });

          console.log(`分片 ${chunkIndex} 上传响应状态:`, response.status);
          
          if (!response.ok) {
            // 处理HTTP错误
            if (response.status === 403) {
              throw new Error(`权限错误 (403): 服务器拒绝了上传请求。请检查权限配置。`);
            } else if (response.status === 413) {
              throw new Error(`请求体过大 (413): 分片大小可能仍然超过服务器限制。`);
            }
            throw new Error(`上传失败，HTTP状态码: ${response.status}`);
          }

          const data = await parseResponse(response);
          console.log(`分片 ${chunkIndex} 上传响应数据:`, data);
          
          if (!data.success) {
            throw new Error(data.message || '分片上传失败');
          }
          
          console.log(`分片 ${chunkIndex} 上传成功`);
          return data;
        } catch (error) {
          console.error(`上传分片 ${chunkIndex} 失败 (尝试 ${attempt + 1}/${retries}):`, error);
          
          if (attempt === retries - 1) {
            message.value = `分片 ${chunkIndex} 上传失败: ${error.message}`;
            messageType.value = 'error';
            throw error;
          }
          
          // 等待后重试
          const delay = 1000 * (attempt + 1);
          console.log(`等待 ${delay}ms 后重试...`);
          await new Promise(resolve => setTimeout(resolve, delay));
        }
      }
    };

const uploadChunk = async (chunkIndex) => {
      return await uploadChunkWithRetry(chunkIndex, 3);
    };

    return {
      fileInput,
      selectedFile,
      uploading,
      uploadProgress,
      currentChunk,
      chunkSize,
      totalChunks,
      message,
      messageType,
      handleFileSelect,
      handleDrop,
      formatFileSize,
      startUpload,
      pauseUpload,
      cancelUpload,
      parseResponse,
      uploadChunkWithRetry,
      uploadChunk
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
</style>