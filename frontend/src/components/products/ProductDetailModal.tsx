/**
 * 产品详情弹窗组件
 * 显示完整产品详情和属性
 */

import { Modal, Descriptions, Image, Tag, Space, Typography, Button } from 'antd'
import { LinkOutlined, EuroOutlined } from '@ant-design/icons'
import type { Product } from '@/types/product'

const { Text, Title, Paragraph } = Typography

interface ProductDetailModalProps {
  product: Product
  open: boolean
  onClose: () => void
}

function ProductDetailModal({ product, open, onClose }: ProductDetailModalProps) {
  // 格式化价格
  const formatPrice = (price: number) => {
    return `€${price.toFixed(2)}`
  }

  // 获取库存状态标签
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

  // 打开产品原始链接
  const openProductUrl = () => {
    if (product.productUrl) {
      window.open(product.productUrl, '_blank')
    }
  }

  return (
    <Modal
      open={open}
      onCancel={onClose}
      width={800}
      footer={[
        product.productUrl && (
          <Button key="link" icon={<LinkOutlined />} onClick={openProductUrl}>
            打开原网页
          </Button>
        ),
        <Button key="close" type="primary" onClick={onClose}>
          关闭
        </Button>
      ]}
    >
      <div className="product-detail">
        {/* 产品图片 */}
        <div className="product-detail-image">
          <Image
            src={product.imageUrl}
            alt={product.displayName}
            fallback="/placeholder-product.svg"
            style={{ maxWidth: '100%', maxHeight: 400 }}
          />
        </div>

        {/* 产品基本信息 */}
        <div className="product-detail-info">
          <Title level={3}>{product.displayName}</Title>

          <Space direction="vertical" size="middle" style={{ width: '100%' }}>
            {/* 价格和库存 */}
            <Space>
              <Text strong style={{ fontSize: 20 }}>
                <EuroOutlined /> {formatPrice(product.price)}
              </Text>
              {getStockStatusTag()}
            </Space>

            {/* 详细信息 */}
            <Descriptions bordered column={1} size="small">
              <Descriptions.Item label="产品名称（斯洛伐克语）">
                {product.nameSk}
              </Descriptions.Item>
              <Descriptions.Item label="产品名称（中文）">
                {product.nameCn || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="产品链接">
                {product.productUrl ? (
                  <Button
                    type="link"
                    icon={<LinkOutlined />}
                    onClick={openProductUrl}
                    style={{ padding: 0 }}
                  >
                    打开原网页
                  </Button>
                ) : (
                  '-'
                )}
              </Descriptions.Item>

              {/* 分类路径 */}
              {product.categories && product.categories.length > 0 && (
                <Descriptions.Item label="分类路径">
                  <Space direction="vertical" size="small">
                    {product.categories.map((cat, index) => (
                      <Text key={index}>
                        {cat.sk} {cat.cn && `(${cat.cn})`}
                      </Text>
                    ))}
                  </Space>
                </Descriptions.Item>
              )}

              {/* 产品属性 */}
              {product.attributeMap && Object.keys(product.attributeMap).length > 0 && (
                <Descriptions.Item label="产品属性">
                  <Space direction="vertical" size="small" style={{ width: '100%' }}>
                    {Object.entries(product.attributeMap).map(([key, values]) => (
                      <div key={key}>
                        <Text strong>{key}：</Text>
                        <Text>
                          {Array.isArray(values) ? values.join('、') : String(values)}
                        </Text>
                      </div>
                    ))}
                  </Space>
                </Descriptions.Item>
              )}

              {/* 更新时间 */}
              {product.lastUpdated && (
                <Descriptions.Item label="最后更新">
                  {new Date(product.lastUpdated).toLocaleString('zh-CN')}
                </Descriptions.Item>
              )}
            </Descriptions>
          </Space>
        </div>
      </div>
    </Modal>
  )
}

export default ProductDetailModal
