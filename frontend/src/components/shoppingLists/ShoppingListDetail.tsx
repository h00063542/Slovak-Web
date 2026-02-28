/**
 * 购物清单详情组件
 * 显示购物清单的所有项目，支持添加、编辑、删除
 */

import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useParams, useNavigate, Link } from 'react-router-dom'
import {
  Card,
  Table,
  Button,
  Space,
  Modal,
  message,
  Tag,
  Tooltip,
  Popconfirm,
  Alert,
} from 'antd'
import {
  ArrowLeftOutlined,
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ShoppingOutlined,
  CheckCircleOutlined,
  ImportOutlined,
} from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import { shoppingListApi } from '@/services/api'
import type { ShoppingListDetail, ShoppingListItem, Product } from '@/types'
import AddProductModal from './AddProductModal'
import EditItemModal from './EditItemModal'
import ConfirmSubmitModal from './ConfirmSubmitModal'
import ImportItemsModal from './ImportItemsModal'
import './ShoppingListDetail.css'

interface AttributeDisplayProps {
  attributes?: Record<string, string>
}

function AttributeDisplay({ attributes }: AttributeDisplayProps) {
  if (!attributes || Object.keys(attributes).length === 0) {
    return <span style={{ color: '#999' }}>-</span>
  }

  return (
    <Space direction="vertical" size="small">
      {Object.entries(attributes).map(([key, value]) => (
        <div key={key}>
          <span style={{ color: '#666' }}>{key}：</span>
          <span>{value}</span>
        </div>
      ))}
    </Space>
  )
}

function ShoppingListDetail() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  // 弹窗状态
  const [isAddModalOpen, setIsAddModalOpen] = useState(false)
  const [editingItem, setEditingItem] = useState<ShoppingListItem | null>(null)
  const [isEditModalOpen, setIsEditModalOpen] = useState(false)
  const [isSubmitModalOpen, setIsSubmitModalOpen] = useState(false)
  const [isImportModalOpen, setIsImportModalOpen] = useState(false)

  // 获取清单详情
  const { data: detail, isLoading, error } = useQuery({
    queryKey: ['shopping-list-detail', id],
    queryFn: () => shoppingListApi.getShoppingListDetail(Number(id)),
    select: (res) => res.data,
    enabled: !!id,
    retry: 1,
  })

  // 删除项目
  const deleteMutation = useMutation({
    mutationFn: (itemId: number) =>
      shoppingListApi.deleteItem(Number(id), itemId),
    onSuccess: () => {
      message.success('项目已删除')
      queryClient.invalidateQueries({ queryKey: ['shopping-list-detail', id] })
    },
    onError: () => {
      message.error('删除项目失败')
    },
  })

  // 处理添加成功
  const handleAddSuccess = () => {
    queryClient.invalidateQueries({ queryKey: ['shopping-list-detail', id] })
    setIsAddModalOpen(false)
  }

  // 处理编辑
  const handleEdit = (item: ShoppingListItem) => {
    setEditingItem(item)
    setIsEditModalOpen(true)
  }

  // 处理编辑成功
  const handleEditSuccess = () => {
    queryClient.invalidateQueries({ queryKey: ['shopping-list-detail', id] })
    setIsEditModalOpen(false)
    setEditingItem(null)
  }

  // 处理提交成功
  const handleSubmitSuccess = (response: import('@/types/submission').SubmissionResponse) => {
    setIsSubmitModalOpen(false)
    // 可选：跳转到下载页面或显示下载链接
    message.success(`提交成功！参考编号：${response.referenceId}`)
  }

  // 表格列定义
  const columns: ColumnsType<ShoppingListItem> = [
    {
      title: '产品',
      dataIndex: 'product',
      key: 'product',
      width: '30%',
      render: (product: Product) => (
        <div>
          <div style={{ fontWeight: 500 }}>{product?.displayName || '-'}</div>
          {product?.productUrl && (
            <a
              href={product.productUrl}
              target="_blank"
              rel="noopener noreferrer"
              onClick={(e) => e.stopPropagation()}
            >
              查看原文
            </a>
          )}
        </div>
      ),
    },
    {
      title: '属性',
      dataIndex: 'selectedAttributes',
      key: 'selectedAttributes',
      width: '25%',
      render: (attributes: Record<string, string>) => (
        <AttributeDisplay attributes={attributes} />
      ),
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
      width: 80,
      align: 'center',
      render: (quantity: number) => <Tag color="blue">{quantity}</Tag>,
    },
    {
      title: '备注',
      dataIndex: 'notes',
      key: 'notes',
      width: '20%',
      render: (notes: string) => notes || <span style={{ color: '#999' }}>-</span>,
    },
    {
      title: '操作',
      key: 'actions',
      width: 120,
      align: 'center',
      render: (_, record) => (
        <Space>
          <Button
            type="text"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          />
          <Popconfirm
            title="确认删除"
            description="确定要删除这个项目吗？"
            onConfirm={(e) => {
              e?.stopPropagation()
              deleteMutation.mutate(record.id)
            }}
            onCancel={(e) => e?.stopPropagation()}
          >
            <Button
              type="text"
              danger
              icon={<DeleteOutlined />}
              onClick={(e) => e.stopPropagation()}
            />
          </Popconfirm>
        </Space>
      ),
    },
  ]

  if (isLoading) {
    return (
      <div className="shopping-list-detail-loading">
        <ShoppingOutlined style={{ fontSize: 48, color: '#ddd' }} />
        <p>加载中...</p>
      </div>
    )
  }

  if (error) {
    return (
      <Card>
        <div className="shopping-list-detail-empty">
          <ShoppingOutlined style={{ fontSize: 64, color: '#ddd' }} />
          <p>加载购物清单失败</p>
          <Alert
            message="错误信息"
            description={error instanceof Error ? error.message : '未知错误'}
            type="error"
            style={{ marginTop: 16, maxWidth: 500 }}
          />
          <Button onClick={() => navigate('/shopping-lists')} style={{ marginTop: 16 }}>
            返回列表
          </Button>
        </div>
      </Card>
    )
  }

  if (!detail) {
    return (
      <Card>
        <div className="shopping-list-detail-empty">
          <ShoppingOutlined style={{ fontSize: 64, color: '#ddd' }} />
          <p>购物清单不存在</p>
          <Button onClick={() => navigate('/shopping-lists')}>
            返回列表
          </Button>
        </div>
      </Card>
    )
  }

  const { shoppingList, items } = detail

  return (
    <div className="shopping-list-detail">
      {/* 头部 */}
      <Card className="shopping-list-detail-header">
        <Space style={{ width: '100%', justifyContent: 'space-between' }}>
          <Space>
            <Button
              icon={<ArrowLeftOutlined />}
              type="text"
              onClick={() => navigate('/shopping-lists')}
            >
              返回
            </Button>
            <div>
              <h2 style={{ margin: 0 }}>{shoppingList.name}</h2>
              <span style={{ color: '#999' }}>
                {items.length} 个项目 ·
                更新于 {new Date(shoppingList.updatedAt).toLocaleString('zh-CN')}
              </span>
            </div>
          </Space>
          <Space>
            <Button
              type="primary"
              icon={<PlusOutlined />}
              onClick={() => setIsAddModalOpen(true)}
            >
              添加产品
            </Button>
            <Button
              icon={<ImportOutlined />}
              onClick={() => setIsImportModalOpen(true)}
            >
              导入清单
            </Button>
            {items.length > 0 && (
              <Button
                type="default"
                icon={<CheckCircleOutlined />}
                onClick={() => setIsSubmitModalOpen(true)}
              >
                提交采购请求
              </Button>
            )}
          </Space>
        </Space>
      </Card>

      {/* 项目列表 */}
      <Card className="shopping-list-detail-content">
        {items.length > 0 ? (
          <Table
            columns={columns}
            dataSource={items}
            rowKey="id"
            pagination={false}
            className="shopping-list-table"
            scroll={{ y: 'calc(100vh - 350px)' }}
          />
        ) : (
          <div className="shopping-list-detail-empty">
            <ShoppingOutlined style={{ fontSize: 64, color: '#ddd' }} />
            <p>暂无项目</p>
            <Button
              type="primary"
              icon={<PlusOutlined />}
              onClick={() => setIsAddModalOpen(true)}
            >
              添加产品
            </Button>
          </div>
        )}
      </Card>

      {/* 添加产品弹窗 */}
      {isAddModalOpen && (
        <AddProductModal
          shoppingListId={Number(id)}
          open={isAddModalOpen}
          onClose={() => setIsAddModalOpen(false)}
          onSuccess={handleAddSuccess}
        />
      )}

      {/* 编辑项目弹窗 */}
      {isEditModalOpen && editingItem && (
        <EditItemModal
          shoppingListId={Number(id)}
          item={editingItem}
          open={isEditModalOpen}
          onClose={() => {
            setIsEditModalOpen(false)
            setEditingItem(null)
          }}
          onSuccess={handleEditSuccess}
        />
      )}

      {/* 提交确认弹窗 */}
      {detail && (
        <ConfirmSubmitModal
          shoppingList={detail}
          open={isSubmitModalOpen}
          onClose={() => setIsSubmitModalOpen(false)}
          onSuccess={handleSubmitSuccess}
        />
      )}

      {/* 导入清单弹窗 */}
      <ImportItemsModal
        shoppingListId={Number(id)}
        open={isImportModalOpen}
        onClose={() => setIsImportModalOpen(false)}
        onSuccess={() => {
          queryClient.invalidateQueries({ queryKey: ['shopping-list-detail', id] })
        }}
      />
    </div>
  )
}

export default ShoppingListDetail
