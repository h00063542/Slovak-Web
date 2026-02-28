/**
 * API 客户端
 * 使用 Axios 进行 HTTP 请求
 */

import axios, { AxiosInstance, AxiosError } from 'axios'
import type { ApiResponse } from '@/types'

// API 基础 URL
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

// 防止重复重定向的标志
let isRedirecting = false

/**
 * 创建 Axios 实例
 */
const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

/**
 * 请求拦截器
 * 添加认证令牌到请求头
 */
apiClient.interceptors.request.use(
  (config) => {
    // 从 localStorage 获取 token
    const token = localStorage.getItem('auth_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 处理错误和统一响应格式
 */
apiClient.interceptors.response.use(
  (response) => {
    // 请求成功，重置标志
    isRedirecting = false
    // 直接返回响应数据
    return response.data
  },
  (error: AxiosError<ApiResponse>) => {
    // 防止循环重定向的标志
    const isRedirectingToLogin = window.location.pathname === '/login'

    // 处理 401 未认证错误
    if (error.response?.status === 401) {
      // 防止多个请求同时触发重定向
      if (!isRedirecting && !isRedirectingToLogin) {
        isRedirecting = true
        // 清除所有认证状态
        localStorage.removeItem('auth_token')
        localStorage.removeItem('auth_user')
        // 延迟重定向以确保其他请求能看到标志
        setTimeout(() => {
          window.location.href = '/login'
        }, 100)
      }
      // 静默失败，不抛出错误
      return Promise.reject({ code: 401, message: '用户未登录' } as ApiResponse)
    }

    // 处理 403 禁止访问错误（未登录或权限不足）
    if (error.response?.status === 403) {
      // 检查是否有认证 token
      const token = localStorage.getItem('auth_token')

      // 如果没有 token，说明未登录，清除状态并重定向
      if (!token && !isRedirecting && !isRedirectingToLogin) {
        isRedirecting = true
        localStorage.removeItem('auth_user')
        setTimeout(() => {
          window.location.href = '/login'
        }, 100)
        return Promise.reject({ code: 403, message: '用户未登录' } as ApiResponse)
      }
      // 如果有 token 但收到 403，可能是 token 无效（服务器重启）
      // 也清除认证状态并重定向
      else if (token && !isRedirecting && !isRedirectingToLogin) {
        // 检查响应消息是否包含"未登录"相关内容
        const errorMsg = error.response?.data?.message || ''
        if (errorMsg.includes('未登录') || errorMsg.includes('未认证') || errorMsg.includes('登录')) {
          isRedirecting = true
          localStorage.removeItem('auth_token')
          localStorage.removeItem('auth_user')
          setTimeout(() => {
            window.location.href = '/login'
          }, 100)
          return Promise.reject({ code: 403, message: '用户未登录' } as ApiResponse)
        }
      }
    }

    // 返回错误响应
    const errorResponse = error.response?.data || {
      code: error.response?.status || 500,
      message: error.message || '网络请求失败',
    }

    return Promise.reject(errorResponse)
  }
)

/**
 * GET 请求
 */
export function get<T = any>(url: string, params?: any): Promise<ApiResponse<T>> {
  return apiClient.get(url, { params })
}

/**
 * POST 请求
 */
export function post<T = any>(url: string, data?: any, params?: any): Promise<ApiResponse<T>> {
  return apiClient.post(url, data, { params })
}

/**
 * PUT 请求
 */
export function put<T = any>(url: string, data?: any): Promise<ApiResponse<T>> {
  return apiClient.put(url, data)
}

/**
 * DELETE 请求
 */
export function del<T = any>(url: string): Promise<ApiResponse<T>> {
  return apiClient.delete(url)
}

/**
 * 文件下载请求
 */
export function download(url: string): Promise<Blob> {
  return apiClient.get(url, {
    responseType: 'blob',
  })
}

// =============================================================================
// 认证 API
// =============================================================================

import type { LoginRequest, LoginResponse, UserResponse } from '@/types'

export const authApi = {
  /** 登录 */
  login: (data: LoginRequest): Promise<ApiResponse<LoginResponse>> =>
    post('/auth/login', data),

  /** 登出 */
  logout: (): Promise<ApiResponse<void>> =>
    post('/auth/logout'),

  /** 获取当前用户信息 */
  me: (): Promise<ApiResponse<UserResponse>> =>
    get('/auth/me'),
}

// =============================================================================
// 产品 API
// =============================================================================

import type { Product, Category, ProductListParams, ProductListResponse } from '@/types/product'
import type { PaginationResponse } from '@/types'

export const productApi = {
  /** 获取产品列表 */
  getProducts: (params: ProductListParams): Promise<ApiResponse<PaginationResponse<Product>>> =>
    get('/products', params),

  /** 获取产品详情 */
  getProduct: (id: number): Promise<ApiResponse<Product>> =>
    get(`/products/${id}`),

  /** 获取所有分类 */
  getCategories: (): Promise<ApiResponse<Category[]>> =>
    get('/products/categories'),

  /** 刷新产品数据（仅管理员） */
  refreshProducts: (force?: boolean): Promise<ApiResponse<void>> =>
    post('/products/refresh', null, { params: { force } }),
}

// =============================================================================
// 购物清单 API
// =============================================================================

import type {
  ShoppingList,
  ShoppingListDetail,
  CreateShoppingListRequest,
  AddItemRequest,
  UpdateItemRequest,
  ShoppingListItem,
} from '@/types/shoppingList'

export const shoppingListApi = {
  /** 获取所有购物清单 */
  getShoppingLists: (): Promise<ApiResponse<ShoppingList[]>> =>
    get('/shopping-lists'),

  /** 创建购物清单 */
  createShoppingList: (data: CreateShoppingListRequest): Promise<ApiResponse<ShoppingList>> =>
    post('/shopping-lists', data),

  /** 获取购物清单详情 */
  getShoppingListDetail: (id: number): Promise<ApiResponse<ShoppingListDetail>> =>
    get(`/shopping-lists/${id}`),

  /** 添加项目到购物清单 */
  addItem: (id: number, data: AddItemRequest): Promise<ApiResponse<ShoppingListItem>> =>
    post(`/shopping-lists/${id}/items`, data),

  /** 更新购物清单项目 */
  updateItem: (listId: number, itemId: number, data: UpdateItemRequest): Promise<ApiResponse<ShoppingListItem>> =>
    put(`/shopping-lists/${listId}/items/${itemId}`, data),

  /** 删除购物清单项目 */
  deleteItem: (listId: number, itemId: number): Promise<ApiResponse<void>> =>
    del(`/shopping-lists/${listId}/items/${itemId}`),

  /** 删除购物清单 */
  deleteShoppingList: (id: number): Promise<ApiResponse<void>> =>
    del(`/shopping-lists/${id}`),

  /** 批量导入项目到购物清单 */
  importItems: (id: number, items: { productUrl: string; quantity: number; notes?: string }[]): Promise<ApiResponse<{ successCount: number; failCount: number; failMessages: string }>> =>
    post(`/shopping-lists/${id}/import`, { items }),
}

// =============================================================================
// 提交 API
// =============================================================================

import type { SubmissionRecord, SubmissionRequest, SubmissionResponse } from '@/types/submission'

export const submissionApi = {
  /** 提交购物清单 */
  submit: (
    shoppingListId: number,
    submissionName: string,
    format: 'EXCEL' | 'CSV'
  ): Promise<ApiResponse<SubmissionResponse>> =>
    post('/submissions', {
      shoppingListId: String(shoppingListId),
      submissionName,
      format,
    }),

  /** 获取当前用户的提交记录 */
  getSubmissions: (): Promise<ApiResponse<SubmissionRecord[]>> =>
    get('/submissions'),

  /** 获取提交记录详情 */
  getSubmission: (id: number): Promise<ApiResponse<SubmissionRecord>> =>
    get(`/submissions/${id}`),

  /** 下载提交文件 */
  download: (id: number): Promise<Blob> =>
    download(`/submissions/${id}/download`),
}

// =============================================================================
// 管理员 API
// =============================================================================

import type { User } from '@/types'

export const adminApi = {
  // 提交记录管理
  /** 获取所有提交记录（管理员分页） */
  getSubmissions: (params: {
    page?: number
    size?: number
    referenceId?: string
    startDate?: string
    endDate?: string
  }): Promise<ApiResponse<{ content: SubmissionRecord[]; pageNumber: number; pageSize: number; totalElements: number; totalPages: number }>> =>
    get('/admin/submissions', params),

  /** 下载提交文件（管理员） */
  downloadSubmission: (id: number): Promise<Blob> =>
    download(`/admin/submissions/${id}/download`),

  // 用户管理
  /** 获取所有用户（分页） */
  getUsers: (params: { page?: number; size?: number; keyword?: string }): Promise<ApiResponse<{ content: User[]; pageNumber: number; pageSize: number; totalElements: number; totalPages: number }>> =>
    get('/admin/users', params),

  /** 根据 ID 获取用户 */
  getUser: (id: number): Promise<ApiResponse<User>> =>
    get(`/admin/users/${id}`),

  /** 创建用户 */
  createUser: (data: { username: string; password: string; role: string }): Promise<ApiResponse<User>> =>
    post('/admin/users', data),

  /** 更新用户 */
  updateUser: (id: number, data: { password?: string; role?: string; status?: string }): Promise<ApiResponse<User>> =>
    put(`/admin/users/${id}`, data),

  /** 删除用户（软删除） */
  deleteUser: (id: number): Promise<ApiResponse<void>> =>
    del(`/admin/users/${id}`),

  /** 重置用户密码 */
  resetPassword: (id: number, newPassword: string): Promise<ApiResponse<void>> =>
    post(`/admin/users/${id}/reset-password`, { newPassword }),

  /** 锁定/解锁用户 */
  toggleUserLock: (id: number, locked: boolean): Promise<ApiResponse<void>> =>
    post(`/admin/users/${id}/toggle-lock`, { locked }),
}

export default apiClient
