import axios from 'axios';

// 创建axios实例
const apiClient = axios.create({
  baseURL: '', // 使用相对路径，由vite代理处理
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器
apiClient.interceptors.request.use(
  (config) => {
    // 从localStorage获取用户信息
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');

    // 如果有用户信息，设置X-User-Id请求头
    if (userInfo && userInfo.id) {
      config.headers['X-User-Id'] = userInfo.id;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
apiClient.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      // 处理未授权错误，清除用户信息并跳转到登录页
      localStorage.removeItem('userInfo');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;