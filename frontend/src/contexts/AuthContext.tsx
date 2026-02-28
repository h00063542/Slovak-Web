/**
 * 认证上下文
 * 管理用户登录状态和认证信息
 */

import { createContext, useContext, useState, useCallback, ReactNode } from 'react'
import type { User, LoginRequest, LoginResponse } from '@/types'
import { post } from '@/services/api'

/**
 * 认证上下文类型
 */
interface AuthContextType {
  user: User | null
  token: string | null
  isAuthenticated: boolean
  isLoading: boolean
  login: (credentials: LoginRequest) => Promise<void>
  logout: () => Promise<void>
  getCurrentUser: () => Promise<void>
}

/**
 * 认证上下文
 */
const AuthContext = createContext<AuthContextType | undefined>(undefined)

/**
 * 认证 Provider Props
 */
interface AuthProviderProps {
  children: ReactNode
}

/**
 * 认证 Provider 组件
 */
export function AuthProvider({ children }: AuthProviderProps) {
  const [user, setUser] = useState<User | null>(null)
  const [token, setToken] = useState<string | null>(null)
  const [isLoading, setIsLoading] = useState(false)

  /**
   * 初始化：从 localStorage 恢复认证状态
   */
  const initializeAuth = useCallback(() => {
    const savedToken = localStorage.getItem('auth_token')
    const savedUser = localStorage.getItem('auth_user')

    if (savedToken && savedUser) {
      setToken(savedToken)
      setUser(JSON.parse(savedUser))
    }
  }, [])

  // 在组件挂载时初始化
  useState(() => {
    initializeAuth()
  })

  /**
   * 用户登录
   */
  const login = useCallback(async (credentials: LoginRequest) => {
    setIsLoading(true)
    try {
      const response = await post<LoginResponse>('/auth/login', credentials)

      if (response.code === 200 && response.data) {
        const { user: userData, token: userToken } = response.data

        // 保存到状态
        setUser(userData)
        setToken(userToken)

        // 保存到 localStorage
        localStorage.setItem('auth_token', userToken)
        localStorage.setItem('auth_user', JSON.stringify(userData))
      } else {
        throw new Error(response.message || '登录失败')
      }
    } finally {
      setIsLoading(false)
    }
  }, [])

  /**
   * 用户登出
   */
  const logout = useCallback(async () => {
    setIsLoading(true)
    try {
      await post('/auth/logout')

      // 清除状态
      setUser(null)
      setToken(null)

      // 清除 localStorage
      localStorage.removeItem('auth_token')
      localStorage.removeItem('auth_user')
    } finally {
      setIsLoading(false)
    }
  }, [])

  /**
   * 获取当前用户信息
   */
  const getCurrentUser = useCallback(async () => {
    if (!token) {
      return
    }

    setIsLoading(true)
    try {
      const response = await post<{ user: User }>('/auth/me')

      if (response.code === 200 && response.data) {
        const currentUser = response.data.user

        // 更新状态
        setUser(currentUser)

        // 更新 localStorage
        localStorage.setItem('auth_user', JSON.stringify(currentUser))
      }
    } catch (error) {
      // 如果获取失败，清除认证状态
      setUser(null)
      setToken(null)
      localStorage.removeItem('auth_token')
      localStorage.removeItem('auth_user')
    } finally {
      setIsLoading(false)
    }
  }, [token])

  /**
   * 认证状态值
   */
  const value: AuthContextType = {
    user,
    token,
    isAuthenticated: !!user && !!token,
    isLoading,
    login,
    logout,
    getCurrentUser,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

/**
 * 使用认证上下文的 Hook
 */
export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth 必须在 AuthProvider 内部使用')
  }
  return context
}
