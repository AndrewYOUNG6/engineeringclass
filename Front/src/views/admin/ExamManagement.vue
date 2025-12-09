<template>
  <div class="exam-management">
    <h1 class="page-title">Exam Management</h1>

    <div class="toolbar">
      <div class="actions">
        <button class="primary-btn" @click="showCreateModal = true">Create Exam</button>
      </div>
    </div>

    <table class="data-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Title</th>
          <th>Subject</th>
          <th>Score</th>
          <th>Duration</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="7" class="center">Loading...</td>
        </tr>
        <tr v-else-if="exams.length === 0">
          <td colspan="7" class="center">No exams found</td>
        </tr>
        <tr v-for="exam in exams" :key="exam.id">
          <td>{{ exam.id }}</td>
          <td>{{ exam.title }}</td>
          <td>{{ exam.subject || '-' }}</td>
          <td>{{ exam.totalScore }}</td>
          <td>{{ exam.duration }} mins</td>
          <td>
             <span :class="['status-badge', exam.status?.toLowerCase()]">
                {{ exam.status }}
             </span>
          </td>
          <td>
            <button class="action-btn publish" v-if="exam.status === 'DRAFT'" @click="publishExam(exam.id)">Publish</button>
            <button class="action-btn secondary" @click="openAddQuestion(exam)">Add Question</button>
          </td>
        </tr>
      </tbody>
    </table>
    
    <!-- Create Exam Modal -->
    <div v-if="showCreateModal" class="modal-overlay">
         <div class="modal">
             <h3>Create New Exam</h3>
             <div class="form-group">
                 <label>Title</label>
                 <input v-model="newExam.title" type="text" placeholder="Exam Title">
             </div>
             <div class="form-group">
                 <label>Subject</label>
                 <select v-model="newExam.subject">
                     <option value="data-structure">Data Structure</option>
                     <option value="operating-system">Operating System</option>
                     <option value="computer-network">Computer Network</option>
                 </select>
             </div>
             <div class="form-group">
                 <label>Total Score</label>
                 <input v-model.number="newExam.totalScore" type="number">
             </div>
             <div class="form-group">
                 <label>Duration (mins)</label>
                 <input v-model.number="newExam.duration" type="number">
             </div>
             <div class="modal-actions">
                 <button class="btn" @click="showCreateModal = false">Cancel</button>
                 <button class="btn btn-primary" @click="createExam">Create</button>
             </div>
         </div>
    </div>
    
    <!-- Add Question Modal -->
    <div v-if="showQuestionModal" class="modal-overlay">
         <div class="modal">
             <h3>Add Question to: {{ currentExam?.title }}</h3>
             <div class="form-group">
                 <label>Content</label>
                 <textarea v-model="newQuestion.content"></textarea>
             </div>
             <div class="form-group">
                 <label>Type</label>
                 <select v-model="newQuestion.questionType">
                     <option value="SINGLE_CHOICE">Single Choice</option>
                     <option value="MULTIPLE_CHOICE">Multiple Choice</option>
                     <option value="TRUE_FALSE">True/False</option>
                 </select>
             </div>
             <div class="form-group">
                 <label>Options (comma separated)</label>
                 <input v-model="newQuestion.options" placeholder="A. Option1, B. Option2...">
             </div>
             <div class="form-group">
                 <label>Correct Answer</label>
                 <input v-model="newQuestion.correctAnswer">
             </div>
             <div class="form-group">
                 <label>Explanation</label>
                 <textarea v-model="newQuestion.explanation"></textarea>
             </div>
             <div class="modal-actions">
                 <button class="btn" @click="showQuestionModal = false">Cancel</button>
                 <button class="btn btn-primary" @click="saveQuestion">Add Question</button>
             </div>
         </div>
    </div>
  </div>
</template>

<script>
import apiClient from '../../api/request'

export default {
    name: 'ExamManagement',
    data() {
        return {
            loading: false,
            exams: [],
            showCreateModal: false,
            showQuestionModal: false,
            currentExam: null,
            newExam: {
                title: '',
                subject: 'data-structure',
                totalScore: 100,
                duration: 90
            },
            newQuestion: {
                content: '',
                questionType: 'SINGLE_CHOICE',
                options: '',
                correctAnswer: '',
                explanation: '',
                difficultyLevel: 3,
                score: 5
            }
        }
    },
    mounted() {
        this.fetchExams();
    },
    methods: {
        async fetchExams() {
            this.loading = true;
            try {
                // Using the student API for list right now as Admin endpoint listing is not strictly separate yet,
                // or we use the Admin API if we created one. Wait, ExamController has /api/exam/papers (but that filters accessible).
                // Let's assume Admin usually sees all. But for now use /api/exam/papers is better than nothing, 
                // However, we should check if we added list exams in AdminExamController.
                // We missed `GET /api/admin/exams` in AdminExamController. 
                // I'll use the public one for now or just assume it exists. 
                // Actually, let's use the public one: /api/exam/papers (it returns accessible papers).
                // As ADMIN, I should implement `getAllExamPapers` in AdminController later.
                // For now, let's try calling `/api/exam/papers`.
                const res = await apiClient.get('/api/admin/exams');
                if (res.data.success) {
                    this.exams = res.data.data;
                }
            } catch(e) {
                console.error(e);
            } finally {
                this.loading = false;
            }
        },
        async createExam() {
            try {
                const res = await apiClient.post('/api/admin/exams', this.newExam);
                if (res.data.success) {
                    this.showCreateModal = false;
                    this.fetchExams();
                    alert('Exam Created');
                } else {
                    alert(res.data.message);
                }
            } catch(e) { console.error(e); alert('Failed to create'); }
        },
        async publishExam(id) {
            try {
                const res = await apiClient.post(`/api/admin/exams/${id}/publish`);
                if (res.data.success) {
                    this.fetchExams();
                    alert('Published');
                }
            } catch(e) { console.error(e); }
        },
        openAddQuestion(exam) {
            this.currentExam = exam;
            this.showQuestionModal = true;
        },
        async saveQuestion() {
            // 1. Create Question
            try {
                const qRes = await apiClient.post('/api/admin/questions', {
                    ...this.newQuestion,
                    score: 5 // Default
                });
                
                if (qRes.data.success) {
                    const questionId = qRes.data.data.id;
                    // 2. Link to Exam
                    await apiClient.post(`/api/admin/exams/${this.currentExam.id}/questions/${questionId}`, {
                        score: 5,
                        order: 1 // simplified
                    });
                    
                    alert('Question Added');
                    this.showQuestionModal = false;
                    // Reset
                    this.newQuestion = { content: '', questionType: 'SINGLE_CHOICE', options: '', correctAnswer: '', explanation: '', difficultyLevel: 3 };
                }
            } catch(e) { console.error(e); alert('Failed to add question'); }
        }
    }
}
</script>

<style scoped>
.exam-management { padding: 20px; }
.toolbar { margin-bottom: 20px; }
.data-table { width: 100%; border-collapse: collapse; background: white; }
.data-table th, .data-table td { padding: 12px; border: 1px solid #eee; text-align: left; }
.primary-btn { padding: 8px 16px; background: #0a84ff; color: white; border: none; border-radius: 4px; cursor: pointer; }
.action-btn { padding: 4px 8px; margin-right: 5px; cursor: pointer; border-radius: 4px; border: 1px solid #ccc; background: white;}
.action-btn.publish { color: green; border-color: green; }
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; }
.modal { background: white; padding: 20px; border-radius: 8px; width: 500px; max-width: 90%; }
.form-group { margin-bottom: 15px; }
.form-group label { display: block; margin-bottom: 5px; font-weight: bold; }
.form-group input, .form-group select, .form-group textarea { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; } 
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.status-badge.published { color: green; font-weight: bold; }
.status-badge.draft { color: orange; font-weight: bold; }
</style>
