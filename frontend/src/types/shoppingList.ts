/**
 * 购物清单相关类型定义
 */

export interface ShoppingList {
  id: number
  name: string
  userId: number
  itemCount: number
  createdAt: string
  updatedAt: string
}

export interface ShoppingListItem {
  id: number
  shoppingListId: number
  productId: number
  selectedAttributes?: Record<string, string>
  quantity: number
  notes?: string
  createdAt: string
  updatedAt: string
  product?: import('./product').Product
}

export interface ShoppingListDetail {
  shoppingList: ShoppingList
  items: ShoppingListItem[]
}

export interface CreateShoppingListRequest {
  name: string
}

export interface AddItemRequest {
  productId: number
  selectedAttributes?: Record<string, string>
  quantity: number
  notes?: string
}

export interface UpdateItemRequest {
  selectedAttributes?: Record<string, string>
  quantity?: number
  notes?: string
}
