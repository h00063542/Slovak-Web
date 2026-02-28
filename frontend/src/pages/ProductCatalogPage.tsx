/**
 * 产品目录页面
 * 集成产品列表功能
 */

import ProductList from '@/components/products/ProductList'
import './Page.css'

function ProductCatalogPage() {
  return (
    <div className="page-container">
      <ProductList />
    </div>
  )
}

export default ProductCatalogPage
