import axios from 'axios';

// 创建axios实例
const apiClient = axios.create({
  baseURL: '', // 使用相对路径，由vite代理处理
  timeout: 10000, // 10秒超时，提升响应速度
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求去重：存储正在进行的请求
const pendingRequests = new Map();

// 请求拦截器
apiClient.interceptors.request.use(
  (config) => {
    // 请求去重：生成请求唯一标识（GET请求使用URL+参数，POST等使用URL+数据）
    const requestKey = config.method === 'get' 
      ? `${config.method}_${config.url}_${JSON.stringify(config.params || {})}`
      : `${config.method}_${config.url}_${JSON.stringify(config.data || {})}`;
    
    // 如果已有相同请求在进行，取消新请求
    if (pendingRequests.has(requestKey)) {
      const cancelToken = pendingRequests.get(requestKey);
      config.cancelToken = cancelToken.token;
    } else {
      // 创建新的取消token
      const cancelToken = axios.CancelToken.source();
      pendingRequests.set(requestKey, cancelToken);
      config.cancelToken = cancelToken.token;
      
      // 存储requestKey用于响应时清除
      config.metadata = { requestKey };
    }
    
    // 从localStorage获取用户信息
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');

    // 如果有用户信息，设置X-User-Id和X-User-Role请求头
    if (userInfo && userInfo.id) {
      config.headers['X-User-Id'] = userInfo.id;
    }
    if (userInfo && userInfo.role) {
      // 将角色转换为后端期望的格式（ADMIN, TEACHER, STUDENT）
      const role = userInfo.role.toUpperCase();
      config.headers['X-User-Role'] = role;
    }

    // 如果请求数据是 FormData，删除 Content-Type，让浏览器自动设置（包括 boundary）
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type'];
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
    // 请求完成后清除pending请求
    if (response.config.metadata?.requestKey) {
      pendingRequests.delete(response.config.metadata.requestKey);
    }
    return response;
  },
  (error) => {
    // 请求失败后也清除pending请求
    if (error.config?.metadata?.requestKey) {
      pendingRequests.delete(error.config.metadata.requestKey);
    }
    
    // 如果是取消请求，直接返回
    if (axios.isCancel(error)) {
      return Promise.reject(error);
    }
    
    if (error.response && error.response.status === 401) {
      // 对于资源查询接口，401不应该退出登录（因为资源是公开的）
      const url = error.config?.url || '';
      if (url.includes('/api/resources') && 
          !url.includes('/api/resources/upload') && 
          !url.match(/\/api\/resources\/\d+$/) && // 排除 PUT/DELETE /api/resources/{id}
          error.config?.method === 'get') {
        // 资源查询接口的401错误，不退出登录，只记录错误
        console.warn('资源查询接口返回401，但不退出登录:', url);
        return Promise.reject(error);
      }
      
      // 其他接口的401错误，清除用户信息并跳转到登录页
      localStorage.removeItem('userInfo');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;