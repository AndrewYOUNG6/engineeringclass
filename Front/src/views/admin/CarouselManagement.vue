<template>
  <div class="carousel-management">
    <div class="page-header">
      <h2>轮播图管理</h2>
      <p>管理首页轮播图，支持上传、删除和排序</p>
    </div>
    
    <div class="management-content">
      <!-- 操作按钮 -->
      <div class="action-bar">
        <button class="btn btn-primary" @click="showUploadModal = true">
          <i class="fas fa-plus"></i> 上传轮播图
        </button>
      </div>
      
      <!-- 轮播图列表 -->
      <div class="carousel-list-container">
        <div v-if="loading" class="loading-state">
          <i class="fas fa-spinner fa-spin"></i>
          <p>加载中...</p>
        </div>
        
        <div v-else-if="carouselImages.length === 0" class="empty-state">
          <i class="fas fa-images"></i>
          <p>暂无轮播图，点击"上传轮播图"添加</p>
        </div>
        
        <div v-else class="carousel-list">
          <div 
            v-for="(image, index) in carouselImages" 
            :key="image.id"
            class="carousel-item-manage"
          >
            <div class="carousel-item-preview">
              <img :src="getImageUrl(image.url)" :alt="image.title || '轮播图'" />
              <div class="carousel-item-info">
                <h4>{{ image.title || '未命名' }}</h4>
                <p v-if="image.description">{{ image.description }}</p>
                <p v-if="image.linkUrl" class="link-url">
                  <i class="fas fa-link"></i> {{ image.linkUrl }}
                </p>
              </div>
            </div>
            <div class="carousel-item-actions">
              <button class="btn-icon" @click="moveCarouselUp(index)" :disabled="index === 0" title="上移">
                <i class="fas fa-arrow-up"></i>
              </button>
              <button class="btn-icon" @click="moveCarouselDown(index)" :disabled="index === carouselImages.length - 1" title="下移">
                <i class="fas fa-arrow-down"></i>
              </button>
              <button class="btn-icon btn-danger" @click="deleteCarouselImage(image.id)" title="删除">
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 保存按钮 -->
      <div v-if="carouselImages.length > 0" class="save-bar">
        <button class="btn btn-primary" @click="saveCarouselOrder">
          <i class="fas fa-save"></i> 保存排序
        </button>
      </div>
    </div>
    
    <!-- 上传弹窗 -->
    <div v-if="showUploadModal" class="modal-overlay" @click.self="closeUploadModal">
      <div class="modal-content carousel-upload-modal">
        <div class="modal-header">
          <h2>上传轮播图</h2>
          <button class="modal-close" @click="closeUploadModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="uploadCarouselImage">
            <div class="form-group">
              <label>图片文件 <span class="required">*</span></label>
              <input 
                type="file" 
                ref="carouselFileInput"
                @change="handleCarouselFileSelect" 
                accept="image/*"
                required
              />
              <p class="form-hint">支持 JPG、PNG、GIF 格式，建议尺寸 1920x600px，大小不超过 5MB</p>
              <div v-if="carouselPreviewUrl" class="image-preview">
                <img :src="carouselPreviewUrl" alt="预览" />
              </div>
            </div>
            <div class="form-group">
              <label>标题</label>
              <input type="text" v-model="carouselForm.title" placeholder="可选，轮播图标题" />
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea v-model="carouselForm.description" rows="3" placeholder="可选，轮播图描述"></textarea>
            </div>
            <div class="form-group">
              <label>链接地址</label>
              <input type="url" v-model="carouselForm.linkUrl" placeholder="可选，点击轮播图跳转的链接" />
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closeUploadModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="uploadingCarousel || !carouselForm.file">
                {{ uploadingCarousel ? '上传中...' : '上传' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import apiClient from '@/api/request'

export default {
  name: 'CarouselManagement',
  setup() {
    const carouselImages = ref([])
    const loading = ref(false)
    const showUploadModal = ref(false)
    const uploadingCarousel = ref(false)
    const carouselFileInput = ref(null)
    const carouselPreviewUrl = ref('')
    const carouselForm = ref({
      file: null,
      title: '',
      description: '',
      linkUrl: ''
    })
    
    // 获取用户信息
    const getUserInfo = () => {
      try {
        const userStr = localStorage.getItem('userInfo') || localStorage.getItem('user')
        if (userStr) {
          return JSON.parse(userStr)
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
      return null
    }
    
    // 加载轮播图列表
    const loadCarouselImages = async () => {
      loading.value = true
      try {
        const response = await apiClient.get('/api/carousel')
        if (response.data.success) {
          carouselImages.value = response.data.data || []
        } else {
          console.error('加载轮播图失败:', response.data.message)
          carouselImages.value = []
        }
      } catch (error) {
        console.error('加载轮播图错误:', error)
        carouselImages.value = []
      } finally {
        loading.value = false
      }
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
      }
      if (url.startsWith('/api/')) {
        return url
      }
      return '/api' + url
    }
    
    // 处理文件选择
    const handleCarouselFileSelect = (event) => {
      const file = event.target.files[0]
      if (file) {
        if (!file.type.startsWith('image/')) {
          alert('请选择图片文件')
          return
        }
        if (file.size > 5 * 1024 * 1024) {
          alert('图片大小不能超过 5MB')
          return
        }
        carouselForm.value.file = file
        const reader = new FileReader()
        reader.onload = (e) => {
          carouselPreviewUrl.value = e.target.result
        }
        reader.readAsDataURL(file)
      }
    }
    
    // 上传轮播图
    const uploadCarouselImage = async () => {
      if (!carouselForm.value.file) {
        alert('请选择图片文件')
        return
      }
      
      uploadingCarousel.value = true
      try {
        const formData = new FormData()
        formData.append('file', carouselForm.value.file)
        
        const uploadResponse = await apiClient.post('/api/simple-upload/image', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        if (!uploadResponse.data.success) {
          alert('图片上传失败: ' + uploadResponse.data.message)
          return
        }
        
        const imageUrl = uploadResponse.data.url
        const userInfo = getUserInfo()
        
        const carouselData = {
          url: imageUrl,
          title: carouselForm.value.title || '',
          description: carouselForm.value.description || '',
          linkUrl: carouselForm.value.linkUrl || '',
          order: carouselImages.value.length
        }
        
        const response = await apiClient.post('/api/carousel', carouselData, {
          headers: {
            'X-User-Id': userInfo?.id,
            'X-User-Role': userInfo?.role
          }
        })
        
        if (response.data.success) {
          alert('轮播图上传成功！')
          closeUploadModal()
          await loadCarouselImages()
        } else {
          alert('保存轮播图失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('上传轮播图错误:', error)
        alert('上传失败: ' + (error.response?.data?.message || error.message))
      } finally {
        uploadingCarousel.value = false
      }
    }
    
    // 关闭上传弹窗
    const closeUploadModal = () => {
      showUploadModal.value = false
      carouselForm.value = {
        file: null,
        title: '',
        description: '',
        linkUrl: ''
      }
      carouselPreviewUrl.value = ''
      if (carouselFileInput.value) {
        carouselFileInput.value.value = ''
      }
    }
    
    // 删除轮播图
    const deleteCarouselImage = async (id) => {
      if (!confirm('确定要删除这张轮播图吗？')) {
        return
      }
      
      try {
        const userInfo = getUserInfo()
        const response = await apiClient.delete(`/api/carousel/${id}`, {
          headers: {
            'X-User-Id': userInfo?.id,
            'X-User-Role': userInfo?.role
          }
        })
        
        if (response.data.success) {
          alert('删除成功！')
          await loadCarouselImages()
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除轮播图错误:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 上移
    const moveCarouselUp = (index) => {
      if (index > 0) {
        const temp = carouselImages.value[index]
        carouselImages.value[index] = carouselImages.value[index - 1]
        carouselImages.value[index - 1] = temp
      }
    }
    
    // 下移
    const moveCarouselDown = (index) => {
      if (index < carouselImages.value.length - 1) {
        const temp = carouselImages.value[index]
        carouselImages.value[index] = carouselImages.value[index + 1]
        carouselImages.value[index + 1] = temp
      }
    }
    
    // 保存排序
    const saveCarouselOrder = async () => {
      try {
        const userInfo = getUserInfo()
        const orders = carouselImages.value.map((img, index) => ({
          id: img.id,
          order: index
        }))
        
        const response = await apiClient.put('/api/carousel/order', { orders }, {
          headers: {
            'X-User-Id': userInfo?.id,
            'X-User-Role': userInfo?.role
          }
        })
        
        if (response.data.success) {
          alert('排序保存成功！')
          await loadCarouselImages()
        } else {
          alert('保存排序失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('保存排序错误:', error)
        alert('保存排序失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    onMounted(() => {
      loadCarouselImages()
    })
    
    return {
      carouselImages,
      loading,
      showUploadModal,
      uploadingCarousel,
      carouselFileInput,
      carouselPreviewUrl,
      carouselForm,
      loadCarouselImages,
      getImageUrl,
      handleCarouselFileSelect,
      uploadCarouselImage,
      closeUploadModal,
      deleteCarouselImage,
      moveCarouselUp,
      moveCarouselDown,
      saveCarouselOrder
    }
  }
}
</script>

<style scoped>
.carousel-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e8e8e8;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #2c3e50;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.management-content {
  max-width: 1200px;
}

.action-bar {
  margin-bottom: 20px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background-color: #3498db;
  color: white;
}

.btn-primary:hover {
  background-color: #2980b9;
}

.btn-outline {
  background-color: transparent;
  color: #3498db;
  border: 1px solid #3498db;
}

.btn-outline:hover {
  background-color: #3498db;
  color: white;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.loading-state i,
.empty-state i {
  font-size: 48px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.carousel-list-container {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  overflow: hidden;
}

.carousel-list {
  padding: 20px;
}

.carousel-item-manage {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 15px;
  transition: all 0.3s ease;
}

.carousel-item-manage:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.carousel-item-preview {
  flex: 1;
  display: flex;
  gap: 20px;
  align-items: center;
}

.carousel-item-preview img {
  width: 200px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.carousel-item-info {
  flex: 1;
}

.carousel-item-info h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #2c3e50;
}

.carousel-item-info p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}

.link-url {
  color: #3498db;
  font-size: 12px;
}

.carousel-item-actions {
  display: flex;
  gap: 10px;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border: 1px solid #e8e8e8;
  background: white;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  transition: all 0.3s ease;
}

.btn-icon:hover:not(:disabled) {
  background: #f8f9fa;
  border-color: #3498db;
  color: #3498db;
}

.btn-icon:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-icon.btn-danger:hover:not(:disabled) {
  background: #e74c3c;
  border-color: #e74c3c;
  color: white;
}

.save-bar {
  margin-top: 20px;
  text-align: right;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  max-width: 600px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2);
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
  color: #2c3e50;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.modal-close:hover {
  background: #f8f9fa;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #2c3e50;
}

.form-group .required {
  color: #e74c3c;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  font-size: 14px;
}

.form-group textarea {
  resize: vertical;
}

.form-hint {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.image-preview {
  margin-top: 15px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  max-height: 300px;
  object-fit: contain;
}

.modal-footer {
  padding: 20px;
  border-top: 1px solid #e8e8e8;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>

