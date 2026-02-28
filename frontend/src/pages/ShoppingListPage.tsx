/**
 * 购物清单页面
 * 集成购物清单列表和详情功能
 */

import { Routes, Route } from 'react-router-dom'
import ShoppingListList from '@/components/shoppingLists/ShoppingListList'
import ShoppingListDetail from '@/components/shoppingLists/ShoppingListDetail'
import './Page.css'

function ShoppingListPage() {
  return (
    <div className="page-container">
      <Routes>
        {/* 默认显示列表 */}
        <Route index element={<ShoppingListList />} />
        {/* 清单详情 */}
        <Route path=":id" element={<ShoppingListDetail />} />
      </Routes>
    </div>
  )
}

export default ShoppingListPage
