/**
 * 产品卡片组件
 * 显示产品基本信息、价格、分类、图片和链接
 */

import { useState } from 'react'
import { Card, Tag, Image, Space, Typography, Button } from 'antd'
import { LinkOutlined, EuroOutlined, ShoppingCartOutlined } from '@ant-design/icons'
import type { Product } from '@/types/product'
import AddToListModal from './AddToListModal'
import './ProductCard.css'

const { Text, Paragraph } = Typography

interface ProductCardProps {
  product: Product
  onClick?: () => void
}

function ProductCard({ product, onClick }: ProductCardProps) {
  // 添加到购物清单弹窗状态
  const [isAddToListModalOpen, setIsAddToListModalOpen] = useState(false)

  // 使用图片代理获取外部图片（解决 CORS 问题）
  const getImageUrl = (url: string) => {
    if (!url || url.startsWith('/')) {
      return url || '/placeholder-product.svg'
    }
    // 使用后端代理获取外部图片
    return `http://localhost:8080/api/products/image-proxy?imageUrl=${encodeURIComponent(url)}`
  }

  // 库存状态标签
  const getStockStatusTag = () => {
    switch (product.stockStatus) {
      case 'in_stock':
        return <Tag color="green">有库存</Tag>
      case 'out_of_stock':
        return <Tag color="red">缺货</Tag>
      case 'discontinued':
        return <Tag color="default">已停产</Tag>
      default:
        return <Tag color="default">未知</Tag>
    }
  }

  // 格式化价格
  const formatPrice = (price: number) => {
    return `${price.toFixed(2)}`
  }

  // 处理图片加载错误
  const handleImageError = (e: React.SyntheticEvent<HTMLImageElement>) => {
    e.currentTarget.src = '/placeholder-product.svg'
  }

  // 打开产品原始链接
  const openProductUrl = () => {
    if (product.productUrl) {
      window.open(product.productUrl, '_blank')
    }
  }

  return (
    <Card
      hoverable
      className="product-card"
      onClick={onClick}
      cover={
        <div className="product-card-cover">
          <Image
            src={getImageUrl(product.imageUrl)}
            alt={product.displayName}
            preview={false}
            fallback="/placeholder-product.svg"
            onError={handleImageError}
            className="product-card-image"
          />
        </div>
      }
    >
      <div className="product-card-content">
        {/* 产品名称 */}
        <Paragraph
          ellipsis={{ rows: 2 }}
          className="product-card-name"
          title={product.displayName}
        >
          {product.displayName}
        </Paragraph>

        {/* 价格和库存状态 */}
        <Space className="product-card-meta">
          <Text type="secondary">
            <EuroOutlined /> {formatPrice(product.price)}
          </Text>
          {getStockStatusTag()}
        </Space>

        {/* 分类标签 */}
        {product.categories && product.categories.length > 0 && (
          <div className="product-card-categories">
            {product.categories.slice(-1).map((cat, index) => (
              <Tag key={index} color="blue">
                {cat.cn || cat.sk}
              </Tag>
            ))}
          </div>
        )}

        {/* 添加到购物清单按钮 */}
        <Button
          type="primary"
          size="small"
          icon={<ShoppingCartOutlined />}
          onClick={(e) => {
            e.stopPropagation()
            setIsAddToListModalOpen(true)
          }}
          block
        >
          添加到购物清单
        </Button>

        {/* 产品链接 */}
        {product.productUrl && (
          <Text
            type="secondary"
            className="product-card-link"
            onClick={(e) => {
              e.stopPropagation()
              openProductUrl()
            }}
          >
            <LinkOutlined /> 查看原文
          </Text>
        )}
      </div>

      {/* 添加到购物清单弹窗 */}
      <AddToListModal
        product={product}
        open={isAddToListModalOpen}
        onClose={() => setIsAddToListModalOpen(false)}
      />
    </Card>
  )
}

export default ProductCard
