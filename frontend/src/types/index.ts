/**
 * TypeScript 类型定义
 * SpionSvet 产品采购系统
 */

// =============================================================================
// 通用类型
// =============================================================================

/**
 * API 响应结构
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data?: T
}

/**
 * 分页元数据
 */
export interface PaginationMeta {
  page: number
  size: number
  total: number
  totalPages: number
}

/**
 * 分页响应
 */
export interface PaginationResponse<T> {
  content: T[]
  pageNumber: number
  pageSize: number
  totalElements: number
  totalPages: number
}

// =============================================================================
// 用户相关类型
// =============================================================================

/**
 * 用户角色枚举
 */
export enum UserRole {
  USER = 'USER',
  ADMIN = 'ADMIN',
}

/**
 * 用户状态枚举
 */
export enum UserStatus {
  ACTIVE = 'ACTIVE',
  LOCKED = 'LOCKED',
  DELETED = 'DELETED',
}

/**
 * 用户实体
 */
export interface User {
  id: number
  username: string
  role: UserRole
  status: UserStatus
  lastLoginTime: string | null
  createdAt: string
}

/**
 * 用户响应（用于 API 返回）
 */
export interface UserResponse {
  id: number
  username: string
  role: string
  status: string
  lastLoginTime: string | null
  createdAt: string
}

/**
 * 登录请求
 */
export interface LoginRequest {
  username: string
  password: string
}

/**
 * 登录响应
 */
export interface LoginResponse {
  user: User
  token: string
}

// =============================================================================
// 产品相关类型
// =============================================================================

// 导出产品类型
export * from './product'

/**
 * 产品库存状态
 */
export enum StockStatus {
  IN_STOCK = 'in_stock',
  LOW_STOCK = 'low_stock',
  OUT_OF_STOCK = 'out_of_stock',
  DISCONTINUED = 'discontinued',
}

/**
 * 分类路径项
 */
export interface CategoryPathItem {
  sk: string  // 斯洛伐克语
  cn: string  // 中文翻译
}

/**
 * 产品实体
 */
export interface Product {
  id: number
  nameSk: string
  nameCn: string
  displayName: string
  price: number
  categoryPath: CategoryPathItem[]
  attributes: Record<string, string[]>
  productUrl: string
  imageUrl: string
  stockStatus: StockStatus
  lastUpdated: string | null
  createdAt: string
}

/**
 * 分类响应
 */
export interface Category {
  path: string
  nameSk: string
  nameCn: string
  displayName: string
  fullPath?: CategoryPathItem[]
  productCount?: number
}

/**
 * 产品列表查询参数
 */
export interface ProductQuery {
  page?: number
  size?: number
  category?: string
  search?: string
}

// =============================================================================
// 购物清单相关类型
// =============================================================================

// 导出购物清单类型
export * from './shoppingList'

// =============================================================================
// 采购提交相关类型
// =============================================================================

// 导出提交类型
export * from './submission'

// =============================================================================
// 管理员相关类型
// =============================================================================

/**
 * 管理员提交查询参数
 */
export interface AdminSubmissionQuery {
  page?: number
  size?: number
  startDate?: string
  endDate?: string
  referenceId?: string
}

/**
 * 创建用户请求
 */
export interface CreateUserRequest {
  username: string
  password: string
  role: UserRole
}

/**
 * 更新用户请求
 */
export interface UpdateUserRequest {
  password?: string
  role?: UserRole
  status?: UserStatus
}
