/**
 * 产品列表组件
 * 包含搜索框、两级分类筛选器（大类+小类）、分页功能
 */

import { useState, useMemo } from 'react'
import { Input, Select, Row, Col, Card, Empty, Spin, Pagination, Space, Tag, Button, message, Tooltip } from 'antd'
import { SearchOutlined, ReloadOutlined, CloudDownloadOutlined, ThunderboltOutlined } from '@ant-design/icons'
import { useQuery, useMutation } from '@tanstack/react-query'
import { productApi } from '@/services/api'
import { useAuth } from '@/contexts/AuthContext'
import { UserRole } from '@/types'
import type { Product } from '@/types/product'
import type { Category } from '@/types'
import ProductCard from './ProductCard'
import ProductDetailModal from './ProductDetailModal'
import './ProductList.css'

const { Search } = Input

interface ProductListProps {
  onProductSelect?: (product: Product) => void
}

interface MainCategory {
  nameSk: string
  nameCn: string
  displayName: string
  subCategories: Category[]
}

function ProductList({ onProductSelect }: ProductListProps) {
  const { user } = useAuth()

  // 分页状态
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(20)

  // 搜索和筛选状态
  const [keyword, setKeyword] = useState('')
  const [mainCategory, setMainCategory] = useState<string | undefined>()
  const [subCategory, setSubCategory] = useState<string | undefined>()

  // 选中的产品（用于详情弹窗）
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null)
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false)

  // 获取分类列表
  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: () => productApi.getCategories(),
    select: (res) => res.data,
  })

  // 构建主分类和子分类结构
  const { mainCategories, subCategoriesOptions } = useMemo(() => {
    if (!categories || categories.length === 0) {
      return { mainCategories: [], subCategoriesOptions: [] }
    }

    // 主分类映射（用于去重）
    const mainCatMap = new Map<string, MainCategory>()

    // 遍历所有分类，构建主分类和子分类结构
    categories.forEach((cat) => {
      if (cat.fullPath && cat.fullPath.length > 0) {
        const firstLevel = cat.fullPath[0]
        const mainKey = firstLevel.sk

        if (!mainCatMap.has(mainKey)) {
          mainCatMap.set(mainKey, {
            nameSk: firstLevel.sk,
            nameCn: firstLevel.cn || '',
            displayName: firstLevel.cn ? `${firstLevel.sk} (${firstLevel.cn})` : firstLevel.sk,
            subCategories: [],
          })
        }

        // 添加子分类（排除主分类本身）
        if (cat.fullPath.length > 1 || cat.path !== mainKey) {
          mainCatMap.get(mainKey)!.subCategories.push(cat)
        }
      }
    })

    const mainCats = Array.from(mainCatMap.values()).sort((a, b) =>
      a.nameSk.localeCompare(b.nameSk, 'sk')
    )

    // 获取当前选中主分类的子分类
    const selectedMainCat = mainCats.find(
      (mc) => mc.nameSk === mainCategory || mc.displayName === mainCategory
    )
    const subCats = selectedMainCat?.subCategories || []

    return {
      mainCategories: mainCats,
      subCategoriesOptions: subCats.map((cat) => ({
        label: cat.displayName,
        value: cat.path,
      })),
    }
  }, [categories, mainCategory])

  // 获取产品列表
  const { data, isLoading, refetch } = useQuery({
    queryKey: ['products', page, pageSize, keyword, subCategory],
    queryFn: () =>
      productApi.getProducts({
        page: page - 1, // 后端从 0 开始
        size: pageSize,
        keyword: keyword || undefined,
        categoryPath: subCategory || mainCategory,
      }),
    select: (res) => res.data,
  })

  // 产品爬取 mutation
  const crawlMutation = useMutation({
    mutationFn: () => productApi.refreshProducts(false),
    onSuccess: () => {
      message.success('产品爬取任务已启动（跳过今天已爬取的产品），请稍后刷新查看结果')
      refetch()
    },
    onError: (error: any) => {
      message.error(error?.response?.data?.message || '启动产品爬取失败')
    },
  })

  // 强制重新爬取 mutation
  const forceCrawlMutation = useMutation({
    mutationFn: () => productApi.refreshProducts(true),
    onSuccess: () => {
      message.success('强制重新爬取任务已启动（将重新爬取所有产品），请稍后刷新查看结果')
      refetch()
    },
    onError: (error: any) => {
      message.error(error?.response?.data?.message || '启动强制重新爬取失败')
    },
  })

  // 处理搜索
  const handleSearch = (value: string) => {
    setKeyword(value)
    setPage(1) // 重置到第一页
  }

  // 处理主分类筛选
  const handleMainCategoryChange = (value: string | undefined) => {
    setMainCategory(value)
    setSubCategory(undefined) // 重置子分类
    setPage(1) // 重置到第一页
  }

  // 处理子分类筛选
  const handleSubCategoryChange = (value: string | undefined) => {
    setSubCategory(value)
    setPage(1) // 重置到第一页
  }

  // 处理分页变化
  const handlePageChange = (newPage: number, newPageSize?: number) => {
    setPage(newPage)
    if (newPageSize && newPageSize !== pageSize) {
      setPageSize(newPageSize)
    }
  }

  // 处理产品卡片点击
  const handleProductClick = (product: Product) => {
    if (onProductSelect) {
      onProductSelect(product)
    } else {
      setSelectedProduct(product)
      setIsDetailModalOpen(true)
    }
  }

  // 处理详情弹窗关闭
  const handleDetailModalClose = () => {
    setIsDetailModalOpen(false)
    setSelectedProduct(null)
  }

  return (
    <div className="product-list">
      {/* 搜索和筛选栏 */}
      <Card className="product-list-filter">
        <Space size="middle" wrap>
          <Search
            placeholder="搜索产品名称（斯洛伐克语/中文）"
            allowClear
            style={{ width: 280 }}
            onSearch={handleSearch}
            enterButton={<SearchOutlined />}
          />
          <Select
            placeholder="选择大类"
            allowClear
            style={{ width: 180 }}
            value={mainCategory}
            onChange={handleMainCategoryChange}
            options={mainCategories.map((mc) => ({
              label: mc.displayName,
              value: mc.nameSk,
            }))}
          />
          <Select
            placeholder="选择小类"
            allowClear
            style={{ width: 220 }}
            value={subCategory}
            onChange={handleSubCategoryChange}
            options={subCategoriesOptions}
            disabled={!mainCategory}
          />
          <Tag color="blue">
            共 {data?.totalElements || 0} 个产品
          </Tag>
          <ReloadOutlined
            className="refresh-button"
            onClick={() => refetch()}
            title="刷新列表"
          />
          {user?.role === UserRole.ADMIN && (
            <Space>
              <Button
                type="primary"
                icon={<CloudDownloadOutlined />}
                onClick={() => crawlMutation.mutate()}
                loading={crawlMutation.isPending}
                size="small"
              >
                开始爬取
              </Button>
              <Tooltip title="强制重新爬取所有产品（忽略每日限制）">
                <Button
                  type="default"
                  danger
                  icon={<ThunderboltOutlined />}
                  onClick={() => forceCrawlMutation.mutate()}
                  loading={forceCrawlMutation.isPending}
                  size="small"
                >
                  强制重新爬取
                </Button>
              </Tooltip>
            </Space>
          )}
        </Space>
      </Card>

      {/* 产品列表 */}
      {isLoading ? (
        <div className="product-list-loading">
          <Spin size="large" tip="加载中..." />
        </div>
      ) : data?.content && data.content.length > 0 ? (
        <>
          <Row gutter={[16, 16]} className="product-list-grid">
            {data.content.map((product) => (
              <Col key={product.id} xs={24} sm={12} md={8} lg={6} xl={4}>
                <ProductCard product={product} onClick={() => handleProductClick(product)} />
              </Col>
            ))}
          </Row>

          {/* 分页 */}
          <div className="product-list-pagination">
            <Pagination
              current={page}
              pageSize={pageSize}
              total={data?.totalElements || 0}
              pageSizeOptions={['10', '20', '50', '100']}
              showSizeChanger
              showTotal={(total) => `共 ${total} 个产品`}
              onChange={handlePageChange}
            />
          </div>
        </>
      ) : (
        <Empty description="暂无产品数据" />
      )}

      {/* 产品详情弹窗 */}
      {selectedProduct && (
        <ProductDetailModal
          product={selectedProduct}
          open={isDetailModalOpen}
          onClose={handleDetailModalClose}
        />
      )}
    </div>
  )
}

export default ProductList
