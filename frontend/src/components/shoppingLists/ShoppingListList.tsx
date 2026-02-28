/**
 * 购物清单列表组件
 * 显示用户的所有购物清单
 */

import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Card, List, Button, Modal, Input, message, Empty, Space, Tag } from 'antd'
import { PlusOutlined, DeleteOutlined, ShoppingOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import { shoppingListApi } from '@/services/api'
import type { ShoppingList } from '@/types/shoppingList'
import './ShoppingListList.css'

interface ShoppingListListProps {
  onListSelect?: (id: number) => void
}

function ShoppingListList({ onListSelect }: ShoppingListListProps) {
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  // 新建清单弹窗状态
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false)
  const [newListName, setNewListName] = useState('')

  // 获取购物清单列表
  const { data: lists, isLoading } = useQuery({
    queryKey: ['shopping-lists'],
    queryFn: () => shoppingListApi.getShoppingLists(),
    select: (res) => res.data,
  })

  // 创建清单
  const createMutation = useMutation({
    mutationFn: (name: string) => shoppingListApi.createShoppingList({ name }),
    onSuccess: (res) => {
      message.success('购物清单创建成功')
      queryClient.invalidateQueries({ queryKey: ['shopping-lists'] })
      setIsCreateModalOpen(false)
      setNewListName('')
      if (onListSelect) {
        onListSelect(res.data?.id ?? 0)
      } else {
        navigate(`/shopping-lists/${res.data?.id ?? ''}`)
      }
    },
    onError: () => {
      message.error('创建购物清单失败')
    },
  })

  // 删除清单
  const deleteMutation = useMutation({
    mutationFn: (id: number) => shoppingListApi.deleteShoppingList(id),
    onSuccess: () => {
      message.success('购物清单已删除')
      queryClient.invalidateQueries({ queryKey: ['shopping-lists'] })
    },
    onError: () => {
      message.error('删除购物清单失败')
    },
  })

  // 处理创建清单
  const handleCreate = () => {
    if (!newListName.trim()) {
      message.warning('请输入清单名称')
      return
    }
    createMutation.mutate(newListName.trim())
  }

  // 处理删除清单
  const handleDelete = (id: number, e: React.MouseEvent) => {
    e.stopPropagation()
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个购物清单吗？',
      onOk: () => deleteMutation.mutate(id),
    })
  }

  // 处理清单点击
  const handleListClick = (id: number) => {
    if (onListSelect) {
      onListSelect(id)
    } else {
      navigate(`/shopping-lists/${id}`)
    }
  }

  return (
    <div className="shopping-list-list">
      <Card
        title="我的购物清单"
        extra={
          <Button
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => setIsCreateModalOpen(true)}
          >
            新建清单
          </Button>
        }
      >
        {isLoading ? (
          <div className="shopping-list-list-loading">加载中...</div>
        ) : lists && lists.length > 0 ? (
          <List
            dataSource={lists}
            renderItem={(item) => (
              <List.Item
                className="shopping-list-item"
                onClick={() => handleListClick(item.id)}
                actions={[
                  <Button
                    type="text"
                    danger
                    icon={<DeleteOutlined />}
                    onClick={(e) => handleDelete(item.id, e)}
                  />,
                ]}
              >
                <List.Item.Meta
                  avatar={<ShoppingOutlined style={{ fontSize: 24, color: '#1890ff' }} />}
                  title={item.name}
                  description={
                    <Space>
                      <Tag>{item.itemCount} 个项目</Tag>
                      <span style={{ color: '#999' }}>
                        {new Date(item.updatedAt).toLocaleDateString('zh-CN')}
                      </span>
                    </Space>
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
      </Card>

      {/* 创建清单弹窗 */}
      <Modal
        title="新建购物清单"
        open={isCreateModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsCreateModalOpen(false)
          setNewListName('')
        }}
        confirmLoading={createMutation.isPending}
      >
        <Input
          placeholder="请输入清单名称"
          value={newListName}
          onChange={(e) => setNewListName(e.target.value)}
          onPressEnter={handleCreate}
          maxLength={200}
          showCount
        />
      </Modal>
    </div>
  )
}

export default ShoppingListList
