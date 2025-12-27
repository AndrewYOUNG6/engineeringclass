/**
 * WebSocket 通知服务
 * 用于建立和维护与后端的 WebSocket 连接，接收实时通知
 */

class NotificationWebSocket {
  constructor() {
    this.ws = null
    this.userId = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000 // 3秒
    this.reconnectTimer = null
    this.heartbeatTimer = null
    this.heartbeatInterval = 30000 // 30秒心跳
    this.listeners = new Map() // 存储事件监听器
    this.isConnecting = false
  }

  /**
   * 连接 WebSocket
   * @param {number} userId - 用户ID
   * @param {function} onMessage - 消息处理回调函数
   * @param {function} onError - 错误处理回调函数
   */
  connect(userId, onMessage, onError) {
    if (!userId) {
      console.warn('WebSocket连接失败: 用户ID为空')
      return
    }

    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket已经连接')
      return
    }

    if (this.isConnecting) {
      console.log('WebSocket正在连接中...')
      return
    }

    this.userId = userId
    this.isConnecting = true

    try {
      // 构建 WebSocket URL
      // 根据后端配置，WebSocket 端点是 /ws/notifications，需要传递 userId 作为查询参数
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      
      // 开发环境：使用相对路径，Vite 代理会转发到后端
      // 生产环境：直接使用当前主机
      // 如果代理不工作，可以尝试直接连接后端（开发环境）
      let host = window.location.host
      
      // 检测是否为开发环境（通过 hostname 或端口判断）
      const isDev = window.location.hostname === 'localhost' || 
                    window.location.hostname === '127.0.0.1' || 
                    window.location.hostname === '0.0.0.0'
      
      // 开发环境：直接连接后端服务器（绕过 Vite 代理，因为 WebSocket 代理可能不稳定）
      // 生产环境：使用当前主机（假设前后端部署在同一域名下）
      if (isDev && window.location.port === '3000') {
        // 开发环境，前端在 3000 端口，后端在 8081 端口
        host = '127.0.0.1:8081'
      }
      
      const wsUrl = `${protocol}//${host}/ws/notifications?userId=${userId}`

      console.log('正在连接 WebSocket:', wsUrl, '(开发环境:', isDev, ', 端口:', window.location.port, ', host:', host, ')')

      this.ws = new WebSocket(wsUrl)

      // 连接成功
      this.ws.onopen = () => {
        console.log('WebSocket连接成功')
        this.isConnecting = false
        this.reconnectAttempts = 0
        this.startHeartbeat()

        // 触发连接成功事件
        this.emit('open')
      }

      // 接收消息
      this.ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)

          // 处理心跳响应
          if (message === 'pong' || event.data === 'pong') {
            return
          }

          // 处理通知消息
          if (message.type === 'notification' && message.data) {
            console.log('收到通知:', message.data)
            if (onMessage) {
              onMessage(message.data)
            }
            this.emit('notification', message.data)
          } else {
            console.log('收到其他消息:', message)
            this.emit('message', message)
          }
        } catch (error) {
          console.error('解析WebSocket消息失败:', error, event.data)
          if (onError) {
            onError(error)
          }
        }
      }

      // 连接错误
      this.ws.onerror = (error) => {
        console.error('WebSocket连接错误:', error)
        this.isConnecting = false
        if (onError) {
          onError(error)
        }
        this.emit('error', error)
      }

      // 连接关闭
      this.ws.onclose = (event) => {
        console.log('WebSocket连接关闭:', event.code, event.reason)
        this.isConnecting = false
        this.stopHeartbeat()
        this.emit('close', event)

        // 如果不是正常关闭（code !== 1000），尝试重连
        if (event.code !== 1000 && this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnect(userId, onMessage, onError)
        }
      }
    } catch (error) {
      console.error('WebSocket连接异常:', error)
      this.isConnecting = false
      if (onError) {
        onError(error)
      }
    }
  }

  /**
   * 重连 WebSocket
   */
  reconnect(userId, onMessage, onError) {
    if (this.reconnectTimer) {
      return
    }

    this.reconnectAttempts++
    const delay = this.reconnectDelay * Math.min(this.reconnectAttempts, 5) // 指数退避，最多5倍延迟

    console.log(`WebSocket将在 ${delay}ms 后尝试重连 (第 ${this.reconnectAttempts} 次)`)

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this.connect(userId, onMessage, onError)
    }, delay)
  }

  /**
   * 发送心跳包
   */
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        try {
          this.ws.send('ping')
        } catch (error) {
          console.error('发送心跳失败:', error)
        }
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 断开连接
   */
  disconnect() {
    console.log('断开 WebSocket 连接')
    this.stopHeartbeat()

    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }

    if (this.ws) {
      // 正常关闭连接（code 1000 表示正常关闭）
      if (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING) {
        this.ws.close(1000, '用户主动断开')
      }
      this.ws = null
    }

    this.userId = null
    this.isConnecting = false
    this.reconnectAttempts = 0
    this.listeners.clear()
  }

  /**
   * 获取连接状态
   */
  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }

  /**
   * 添加事件监听器
   * @param {string} event - 事件名称 ('open', 'close', 'error', 'notification', 'message')
   * @param {function} callback - 回调函数
   */
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  /**
   * 移除事件监听器
   */
  off(event, callback) {
    if (this.listeners.has(event)) {
      const callbacks = this.listeners.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    }
  }

  /**
   * 触发事件
   */
  emit(event, data) {
    if (this.listeners.has(event)) {
      this.listeners.get(event).forEach(callback => {
        try {
          callback(data)
        } catch (error) {
          console.error(`事件监听器执行失败 (${event}):`, error)
        }
      })
    }
  }
}

// 创建单例
const notificationWebSocket = new NotificationWebSocket()

export default notificationWebSocket

