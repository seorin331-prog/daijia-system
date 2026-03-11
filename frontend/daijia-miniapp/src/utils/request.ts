import { mockResponse } from './mock'

const getBaseUrl = (): string => {
  try {
    const saved = uni.getStorageSync('baseUrl')
    return saved || 'http://localhost:8800'
  } catch {
    return 'http://localhost:8800'
  }
}

const getToken = () => uni.getStorageSync('token') || ''

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
}

export const request = <T = any>(options: RequestOptions): Promise<T> => {
  return new Promise((resolve, reject) => {
    const token   = getToken()
    const method  = options.method || 'GET'
    const fullUrl = getBaseUrl() + options.url

    // 演示模式判断：token 以 demo- 开头 或 无 token 时，优先尝试 mock
    const isDemoToken = !token || token.startsWith('demo-')

    uni.request({
      url:    fullUrl,
      method: method as any,
      data:   options.data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        ...options.header
      },
      success: (res: any) => {
        // 401：演示 token 不跳转登录，直接走 mock
        if (res.statusCode === 401) {
          if (isDemoToken) {
            const mock = mockResponse(method, options.url, options.data)
            if (mock !== undefined) { resolve(mock as T); return }
          }
          uni.removeStorageSync('token')
          uni.removeStorageSync('role')
          uni.reLaunch({ url: '/pages/login/index' })
          reject(new Error('登录已过期，请重新登录'))
          return
        }

        if (res.statusCode === 200) {
          const body = res.data
          if (body?.code === 200) {
            resolve(body.data as T)
          } else if (body?.code === 401) {
            if (isDemoToken) {
              const mock = mockResponse(method, options.url, options.data)
              if (mock !== undefined) { resolve(mock as T); return }
            }
            uni.removeStorageSync('token')
            uni.removeStorageSync('role')
            uni.reLaunch({ url: '/pages/login/index' })
            reject(new Error(body.message || '请重新登录'))
          } else {
            // 后端返回业务错误时也尝试 mock
            const mock = mockResponse(method, options.url, options.data)
            if (mock !== undefined) { resolve(mock as T); return }
            reject(new Error(body?.message || '请求失败'))
          }
        } else {
          // 4xx / 5xx → 尝试 mock
          const mock = mockResponse(method, options.url, options.data)
          if (mock !== undefined) { resolve(mock as T); return }
          reject(new Error(`HTTP ${res.statusCode}`))
        }
      },
      fail: () => {
        // 网络不通 → 直接走 mock
        const mock = mockResponse(method, options.url, options.data)
        if (mock !== undefined) {
          resolve(mock as T)
          return
        }
        reject(new Error('网络请求失败，请检查网络'))
      }
    })
  })
}

export const get  = <T = any>(url: string, data?: any) => request<T>({ url, method: 'GET',  data })
export const post = <T = any>(url: string, data?: any) => request<T>({ url, method: 'POST', data })
export const put  = <T = any>(url: string, data?: any) => request<T>({ url, method: 'PUT',  data })

/**
 * 上传文件到后端（uni.uploadFile 封装）
 * @param url      接口路径
 * @param filePath 本地临时文件路径
 * @param name     表单字段名（默认 file）
 * @param formData 附加表单数据
 */
export const uploadFile = <T = any>(
  url: string,
  filePath: string,
  name = 'file',
  formData?: Record<string, any>
): Promise<T> => {
  return new Promise((resolve, reject) => {
    const token = getToken()
    uni.uploadFile({
      url: getBaseUrl() + url,
      filePath,
      name,
      formData: formData || {},
      header: token ? { Authorization: `Bearer ${token}` } : {},
      success: (res: any) => {
        try {
          const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
          if (body?.code === 200) {
            resolve(body.data as T)
          } else {
            reject(new Error(body?.message || '上传失败'))
          }
        } catch {
          reject(new Error('响应解析失败'))
        }
      },
      fail: (err: any) => {
        reject(new Error(err.errMsg || '文件上传失败'))
      }
    })
  })
}
