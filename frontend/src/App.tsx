import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ConfigProvider, Spin } from 'antd'
import { lazy, Suspense } from 'react'
import { AuthProvider } from './contexts/AuthContext'
import ProtectedRoute from './components/auth/ProtectedRoute'
import MainLayout from './components/layout/MainLayout'
import ErrorBoundary from './components/ErrorBoundary'

// 懒加载页面组件
const LoginPage = lazy(() => import('./pages/LoginPage'))

// 暂时的占位页面
const ProductCatalogPage = lazy(() => import('./pages/ProductCatalogPage'))
const ShoppingListPage = lazy(() => import('./pages/ShoppingListPage'))
const AdminDashboardPage = lazy(() => import('./pages/AdminDashboardPage'))

// 创建 React Query 客户端
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
      staleTime: 5 * 60 * 1000, // 5 分钟
    },
  },
})

// 加载中组件
function LoadingFallback() {
  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      height: '100vh'
    }}>
      <Spin size="large" tip="加载中..." />
    </div>
  )
}

function App() {
  return (
    <ErrorBoundary>
      <QueryClientProvider client={queryClient}>
        <ConfigProvider>
          <AuthProvider>
            <BrowserRouter>
              <Suspense fallback={<LoadingFallback />}>
                <Routes>
                  {/* 公开路由 */}
                  <Route path="/login" element={<LoginPage />} />

                  {/* 受保护路由 */}
                  <Route
                    path="/"
                    element={
                      <ProtectedRoute>
                        <MainLayout />
                      </ProtectedRoute>
                    }
                  >
                    {/* 默认路由重定向到产品目录 */}
                    <Route index element={<Navigate to="products" replace />} />

                    {/* 产品目录 */}
                    <Route path="products" element={<ProductCatalogPage />} />

                    {/* 购物清单（统一由 ShoppingListPage 处理） */}
                    <Route path="shopping-lists/*" element={<ShoppingListPage />} />

                    {/* 管理员仪表板（仅管理员） */}
                    <Route path="admin" element={<AdminDashboardPage />} />
                  </Route>
                </Routes>
              </Suspense>
            </BrowserRouter>
          </AuthProvider>
        </ConfigProvider>
      </QueryClientProvider>
    </ErrorBoundary>
  )
}

export default App
