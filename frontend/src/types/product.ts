/**
 * 产品相关类型定义
 */

export interface Product {
  id: number
  nameSk: string
  nameCn: string
  displayName: string
  price: number
  categoryPath: string
  categories?: CategoryItem[]
  attributes: string
  attributeMap?: Record<string, string[]>
  productUrl: string
  imageUrl: string
  stockStatus: 'in_stock' | 'out_of_stock' | 'discontinued' | 'unknown'
  lastUpdated?: string
  createdAt?: string
  updatedAt?: string
}

export interface CategoryItem {
  sk: string
  cn: string
}

export interface Category {
  path: string
  nameSk: string
  nameCn: string
  displayName: string
  fullPath?: CategoryPathItem[]
}

export interface CategoryPathItem {
  sk: string
  cn: string
}

export interface ProductListParams {
  page?: number
  size?: number
  keyword?: string
  categoryPath?: string
}

export interface ProductListResponse {
  content: Product[]
  pageNumber: number
  pageSize: number
  totalElements: number
  totalPages: number
}
