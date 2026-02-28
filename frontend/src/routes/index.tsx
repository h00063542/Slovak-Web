import { lazy } from 'react'

// 懒加载页面组件
const LoginPage = lazy(() => import('../pages/LoginPage'))
const ProductCatalogPage = lazy(() => import('../pages/ProductCatalogPage'))
const ShoppingListPage = lazy(() => import('../pages/ShoppingListPage'))

function AppRouter() {
  // TODO: 实现路由配置
  return (
    <div>
      <h1>SpionSvet 产品采购系统</h1>
      <p>正在初始化...</p>
    </div>
  )
}

export default AppRouter
