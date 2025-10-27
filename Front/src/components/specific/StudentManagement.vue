<template>
  <div class="student-management">
    <div class="page-header">
      <h2 class="section-title">学生管理</h2>
      <p class="section-description">管理您的学生列表，查看学习进度和表现</p>
    </div>

    <!-- 学生统计 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon bg-blue">
          <i class="fas fa-users"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">142</div>
          <div class="stat-label">总学生数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-green">
          <i class="fas fa-chart-line"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">86%</div>
          <div class="stat-label">平均完成率</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-orange">
          <i class="fas fa-question-circle"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">24</div>
          <div class="stat-label">待答疑</div>
        </div>
      </div>
    </div>

    <!-- 学生列表 -->
    <div class="student-list-container">
      <div class="list-header">
        <h3>学生列表</h3>
        <div class="header-actions">
          <div class="search-box">
            <i class="fas fa-search"></i>
            <input type="text" placeholder="搜索学生..." v-model="searchQuery">
          </div>
          <button class="btn btn-primary" @click="addStudent">
            <i class="fas fa-plus"></i> 添加学生
          </button>
        </div>
      </div>

      <div class="table-container">
        <table class="student-table">
          <thead>
            <tr>
              <th>学生姓名</th>
              <th>学号</th>
              <th>注册时间</th>
              <th>学习进度</th>
              <th>最近活动</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in filteredStudents" :key="student.id">
              <td>
                <div class="student-info">
                  <div class="avatar">{{ student.name.charAt(0) }}</div>
                  <span>{{ student.name }}</span>
                </div>
              </td>
              <td>{{ student.studentId }}</td>
              <td>{{ student.registerDate }}</td>
              <td>
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: student.progress + '%' }"></div>
                  <span class="progress-text">{{ student.progress }}%</span>
                </div>
              </td>
              <td>{{ student.lastActivity }}</td>
              <td>
                <div class="action-buttons">
                  <button class="btn btn-outline btn-small" @click="viewDetails(student)">
                    <i class="fas fa-eye"></i> 查看
                  </button>
                  <button class="btn btn-danger btn-small" @click="removeStudent(student)">
                    <i class="fas fa-trash"></i> 移除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 添加学生模态框 -->
    <div class="modal" v-if="showAddModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>添加学生</h3>
          <button class="close-button" @click="closeAddModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitAddStudent">
            <div class="form-group">
              <label>学生姓名</label>
              <input type="text" v-model="newStudent.name" required>
            </div>
            <div class="form-group">
              <label>学号</label>
              <input type="text" v-model="newStudent.studentId" required>
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input type="email" v-model="newStudent.email" required>
            </div>
            <div class="form-actions">
              <button type="button" class="btn btn-outline" @click="closeAddModal">取消</button>
              <button type="submit" class="btn btn-primary">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  name: 'StudentManagement',
  setup() {
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const newStudent = ref({
      name: '',
      studentId: '',
      email: ''
    })

    // 模拟学生数据
    const students = ref([
      {
        id: 1,
        name: '张三',
        studentId: '2021001',
        registerDate: '2023-09-01',
        progress: 75,
        lastActivity: '2小时前'
      },
      {
        id: 2,
        name: '李四',
        studentId: '2021002',
        registerDate: '2023-09-02',
        progress: 68,
        lastActivity: '1天前'
      },
      {
        id: 3,
        name: '王五',
        studentId: '2021003',
        registerDate: '2023-09-03',
        progress: 82,
        lastActivity: '3小时前'
      },
      {
        id: 4,
        name: '赵六',
        studentId: '2021004',
        registerDate: '2023-09-04',
        progress: 45,
        lastActivity: '2天前'
      },
      {
        id: 5,
        name: '钱七',
        studentId: '2021005',
        registerDate: '2023-09-05',
        progress: 91,
        lastActivity: '1小时前'
      }
    ])

    const filteredStudents = computed(() => {
      if (!searchQuery.value) {
        return students.value
      }
      const query = searchQuery.value.toLowerCase()
      return students.value.filter(student => 
        student.name.toLowerCase().includes(query) ||
        student.studentId.includes(query)
      )
    })

    const addStudent = () => {
      showAddModal.value = true
    }

    const closeAddModal = () => {
      showAddModal.value = false
      newStudent.value = { name: '', studentId: '', email: '' }
    }

    const submitAddStudent = () => {
      // 这里应该调用API添加学生
      const student = {
        id: students.value.length + 1,
        name: newStudent.value.name,
        studentId: newStudent.value.studentId,
        registerDate: new Date().toISOString().split('T')[0],
        progress: 0,
        lastActivity: '刚刚注册'
      }
      
      students.value.push(student)
      closeAddModal()
      console.log('添加学生:', student)
    }

    const removeStudent = (student) => {
      if (confirm(`确定要移除学生 ${student.name} 吗？`)) {
        const index = students.value.findIndex(s => s.id === student.id)
        if (index !== -1) {
          students.value.splice(index, 1)
        }
        console.log('移除学生:', student)
      }
    }

    const viewDetails = (student) => {
      console.log('查看学生详情:', student)
      alert(`查看学生 ${student.name} 的详细信息`)
    }

    return {
      searchQuery,
      showAddModal,
      newStudent,
      students,
      filteredStudents,
      addStudent,
      closeAddModal,
      submitAddStudent,
      removeStudent,
      viewDetails
    }
  }
}
</script>

<style scoped>
.student-management {
  padding: 2rem;
}

.page-header {
  margin-bottom: 3rem;
}

.section-title {
  font-size: 2.4rem;
  font-weight: 700;
  color: var(--text-dark);
  margin-bottom: 1rem;
}

.section-description {
  font-size: 1.6rem;
  color: var(--text-light);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.stat-card {
  background: var(--white);
  border-radius: 1.2rem;
  padding: 2rem;
  box-shadow: var(--card-shadow);
  display: flex;
  align-items: center;
  gap: 2rem;
}

.stat-icon {
  width: 6rem;
  height: 6rem;
  border-radius: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  color: var(--white);
}

.bg-blue {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
}

.bg-green {
  background: linear-gradient(135deg, var(--success-green), #389e0d);
}

.bg-orange {
  background: linear-gradient(135deg, var(--warning-yellow), #fa8c16);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 2.8rem;
  font-weight: 700;
  color: var(--text-dark);
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 1.4rem;
  color: var(--text-light);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.list-header h3 {
  font-size: 2rem;
  font-weight: 600;
  color: var(--text-dark);
}

.header-actions {
  display: flex;
  gap: 1.5rem;
  align-items: center;
  flex-wrap: wrap;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
}

.search-box i {
  position: absolute;
  left: 1.2rem;
  color: var(--text-light);
  font-size: 1.4rem;
}

.search-box input {
  padding: 1rem 1rem 1rem 3.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  width: 25rem;
  transition: var(--transition);
}

.search-box input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(10, 132, 255, 0.2);
}

.table-container {
  background: var(--white);
  border-radius: 1.2rem;
  box-shadow: var(--card-shadow);
  overflow: hidden;
}

.student-table {
  width: 100%;
  border-collapse: collapse;
}

.student-table th {
  background: var(--bg-light);
  padding: 1.5rem 2rem;
  text-align: left;
  font-weight: 600;
  color: var(--text-medium);
  font-size: 1.4rem;
  border-bottom: 1px solid var(--border-color);
}

.student-table td {
  padding: 1.5rem 2rem;
  border-bottom: 1px solid var(--border-color);
  font-size: 1.4rem;
}

.student-table tbody tr:last-child td {
  border-bottom: none;
}

.student-table tbody tr:hover {
  background: var(--bg-light);
}

.student-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.avatar {
  width: 3.6rem;
  height: 3.6rem;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 1.6rem;
}

.progress-bar {
  position: relative;
  height: 0.8rem;
  background: var(--bg-soft);
  border-radius: 0.4rem;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--accent-color));
  border-radius: 0.4rem;
  transition: width 0.3s ease;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 1.2rem;
  font-weight: 500;
  color: var(--text-medium);
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.btn-small {
  padding: 0.6rem 1.2rem;
  font-size: 1.2rem;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: var(--white);
  border-radius: 1.2rem;
  width: 90%;
  max-width: 50rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2rem;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h3 {
  font-size: 2rem;
  font-weight: 600;
  color: var(--text-dark);
}

.close-button {
  background: none;
  border: none;
  font-size: 2.4rem;
  color: var(--text-light);
  cursor: pointer;
  padding: 0;
  width: 3rem;
  height: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: var(--transition);
}

.close-button:hover {
  background: var(--bg-soft);
  color: var(--text-dark);
}

.modal-body {
  padding: 2rem;
}

.form-group {
  margin-bottom: 2rem;
}

.form-group label {
  display: block;
  font-size: 1.4rem;
  font-weight: 500;
  color: var(--text-medium);
  margin-bottom: 0.8rem;
}

.form-group input {
  width: 100%;
  padding: 1.2rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  transition: var(--transition);
}

.form-group input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(10, 132, 255, 0.2);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1.5rem;
  margin-top: 3rem;
}

@media (max-width: 768px) {
  .student-management {
    padding: 1.5rem;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .list-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions {
    justify-content: space-between;
  }
  
  .search-box input {
    width: 100%;
  }
  
  .student-table {
    font-size: 1.2rem;
  }
  
  .student-table th,
  .student-table td {
    padding: 1rem;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .btn-small {
    width: 100%;
  }
}
</style>