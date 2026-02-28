/**
 * 添加到购物清单弹窗组件
 * 选择或创建购物清单并添加产品
 */

import { useState } from 'react'
import { Modal, message, Input, InputNumber, List, Button, Space, Tag, Empty, Spin } from 'antd'
import { PlusOutlined, ShoppingOutlined, CheckCircleOutlined } from '@ant-design/icons'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { shoppingListApi } from '@/services/api'
import type { ShoppingList } from '@/types/shoppingList'
import type { AddItemRequest } from '@/types/shoppingList'
import type { Product } from '@/types/product'
import './AddToListModal.css'

interface AddToListModalProps {
  product: Product
  open: boolean
  onClose: () => void
}

function AddToListModal({ product, open, onClose }: AddToListModalProps) {
  const queryClient = useQueryClient()
  const [newListName, setNewListName] = useState('')
  const [isCreating, setIsCreating] = useState(false)
  const [selectedListId, setSelectedListId] = useState<number | null>(null)
  const [addingToListId, setAddingToListId] = useState<number | null>(null)
  const [quantity, setQuantity] = useState<number>(1)
  const [notes, setNotes] = useState('')

  // 获取购物清单列表
  const { data: lists, isLoading, error } = useQuery({
    queryKey: ['shopping-lists'],
    queryFn: () => shoppingListApi.getShoppingLists(),
    select: (res) => res.data,
    enabled: open,
    retry: (failureCount, error) => {
      // 如果是认证错误（401），不重试
      if (error && typeof error === 'object' && 'code' in error) {
        return error.code !== 401
      }
      return failureCount < 3
    },
  })

  // 创建新清单
  const createMutation = useMutation({
    mutationFn: (name: string) => shoppingListApi.createShoppingList({ name }),
    onSuccess: (res) => {
      message.success('购物清单创建成功')
      queryClient.invalidateQueries({ queryKey: ['shopping-lists'] })
      setNewListName('')
      // 添加产品到新创建的清单
      if (res.data?.id) {
        addToList(res.data.id)
      }
    },
    onError: () => {
      message.error('创建购物清单失败')
    },
  })

  // 添加到指定清单
  const addToList = async (listId: number) => {
    setAddingToListId(listId)
    try {
      const request: AddItemRequest = {
        productId: product.id,
        selectedAttributes: {},
        quantity: quantity,
        notes: notes,
      }
      await shoppingListApi.addItem(listId, request)
      message.success('产品已添加到购物清单')
      // 重置状态
      setQuantity(1)
      setNotes('')
      setSelectedListId(null)
      onClose()
    } catch (error) {
      message.error('添加产品失败')
    } finally {
      setAddingToListId(null)
    }
  }

  // 处理创建新清单
  const handleCreate = () => {
    if (!newListName.trim()) {
      message.warning('请输入清单名称')
      return
    }
    setIsCreating(true)
    createMutation.mutate(newListName.trim(), {
      onSettled: () => setIsCreating(false),
    })
  }

  // 处理选择清单
  const handleSelectList = (listId: number) => {
    setSelectedListId(listId)
  }

  // 处理确认添加
  const handleConfirmAdd = () => {
    if (selectedListId) {
      addToList(selectedListId)
    }
  }

  return (
    <Modal
      title="添加到购物清单"
      open={open}
      onCancel={onClose}
      footer={null}
      width={500}
      destroyOnClose
      getContainer={() => document.body}
    >
      <div
        className="add-to-list-modal-content"
        onClick={(e) => e.stopPropagation()}
        onMouseDown={(e) => e.stopPropagation()}
      >
        {/* 当前产品 */}
        <div className="current-product" style={{ marginBottom: 16, padding: 12, background: '#f5f5f5', borderRadius: 8 }}>
          <div style={{ fontWeight: 500 }}>{product.displayName}</div>
          <div style={{ color: '#666', fontSize: 14 }}>€{product.price.toFixed(2)}</div>
        </div>

        {/* 购物清单列表 */}
        <div className="shopping-lists">
          <div style={{ marginBottom: 8, fontWeight: 500 }}>选择购物清单</div>
          {isLoading ? (
            <div style={{ textAlign: 'center', padding: 20 }}>
              <Spin />
            </div>
          ) : lists && lists.length > 0 ? (
            <List
              dataSource={lists}
              renderItem={(list) => (
                <List.Item
                  className={`shopping-list-item ${selectedListId === list.id ? 'selected' : ''}`}
                  onClick={() => handleSelectList(list.id)}
                  style={{
                    cursor: 'pointer',
                    padding: '8px 12px',
                    borderRadius: 6,
                    marginBottom: 8,
                    border: '1px solid #d9d9d9',
                    background: selectedListId === list.id ? '#e6f7ff' : 'transparent',
                  }}
                  actions={
                    addingToListId === list.id ? [
                      <Spin size="small" key="loading" />
                    ] : selectedListId === list.id ? [
                      <CheckCircleOutlined key="checked" style={{ color: '#52c41a' }} />
                    ] : undefined
                  }
                >
                  <List.Item.Meta
                    avatar={<ShoppingOutlined style={{ fontSize: 18, color: '#1890ff' }} />}
                    title={list.name}
                    description={
                      <Tag>{list.itemCount} 个项目</Tag>
                    }
                  />
                </List.Item>
              )}
            />
          ) : (
            <Empty
              description="暂无购物清单"
              image={Empty.PRESENTED_IMAGE_SIMPLE}
            />
          )}
        </div>

        {/* 数量和备注 */}
        <div style={{ marginTop: 16, padding: 12, background: '#fafafa', borderRadius: 8 }}>
          <div style={{ marginBottom: 12 }}>
            <div style={{ marginBottom: 4, fontWeight: 500 }}>数量</div>
            <InputNumber
              min={1}
              max={9999}
              value={quantity}
              onChange={(val) => setQuantity(val || 1)}
              style={{ width: 120 }}
            />
          </div>
          <div>
            <div style={{ marginBottom: 4, fontWeight: 500 }}>备注</div>
            <Input.TextArea
              placeholder="输入备注信息（可选）"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              maxLength={500}
              rows={2}
              showCount
            />
          </div>
        </div>

        {/* 创建新清单 */}
        <div className="create-new-list" style={{ marginTop: 16 }}>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>或创建新清单</div>
          <Space.Compact style={{ width: '100%' }}>
            <Input
              placeholder="输入新清单名称"
              value={newListName}
              onChange={(e) => setNewListName(e.target.value)}
              onPressEnter={handleCreate}
              maxLength={100}
            />
            <Button
              type="primary"
              icon={<PlusOutlined />}
              onClick={handleCreate}
              loading={isCreating}
              disabled={!newListName.trim()}
            >
              创建
            </Button>
          </Space.Compact>
        </div>

        {/* 底部按钮 */}
        <div style={{ marginTop: 24, textAlign: 'right' }}>
          <Space>
            <Button onClick={(e) => { e.stopPropagation(); onClose(); }}>
              取消
            </Button>
            <Button
              type="primary"
              disabled={!selectedListId}
              loading={addingToListId !== null}
              onClick={(e) => {
                e.stopPropagation()
                handleConfirmAdd()
              }}
            >
              添加
            </Button>
          </Space>
        </div>
      </div>
    </Modal>
  )
}

export default AddToListModal
