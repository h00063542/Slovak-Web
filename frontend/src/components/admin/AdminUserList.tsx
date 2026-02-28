/**
 * 管理员用户管理组件
 * 显示所有用户，支持创建、编辑、删除、锁定用户
 */

import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Table, Card, Input, Space, Button, Modal, Form, message, Tag, Popconfirm, Select, InputNumber } from 'antd'
import { PlusOutlined, EditOutlined, LockOutlined, UnlockOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import { adminApi } from '@/services/api'
import type { User } from '@/types'
import './AdminUserList.css'

function AdminUserList() {
  const queryClient = useQueryClient()
  const [filters, setFilters] = useState({ page: 0, size: 20, keyword: '' })
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false)
  const [isEditModalOpen, setIsEditModalOpen] = useState(false)
  const [editingUser, setEditingUser] = useState<User | null>(null)
  const [form] = Form.useForm()

  // 获取用户列表
  const { data: usersData, isLoading, refetch } = useQuery({
    queryKey: ['admin-users', filters],
    queryFn: () => adminApi.getUsers(filters),
    select: (res) => res.data,
  })

  // 创建用户
  const createMutation = useMutation({
    mutationFn: (data: { username: string; password: string; role: string }) =>
      adminApi.createUser(data),
    onSuccess: () => {
      message.success('用户创建成功')
      setIsCreateModalOpen(false)
      form.resetFields()
      queryClient.invalidateQueries({ queryKey: ['admin-users'] })
    },
    onError: () => {
      message.error('创建用户失败')
    },
  })

  // 更新用户
  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: { password?: string; role?: string; status?: string } }) =>
      adminApi.updateUser(id, data),
    onSuccess: () => {
      message.success('用户更新成功')
      setIsEditModalOpen(false)
      setEditingUser(null)
      form.resetFields()
      queryClient.invalidateQueries({ queryKey: ['admin-users'] })
    },
    onError: () => {
      message.error('更新用户失败')
    },
  })

  // 删除用户
  const deleteMutation = useMutation({
    mutationFn: (id: number) => adminApi.deleteUser(id),
    onSuccess: () => {
      message.success('用户已删除')
      queryClient.invalidateQueries({ queryKey: ['admin-users'] })
    },
    onError: () => {
      message.error('删除用户失败')
    },
  })

  // 锁定/解锁用户
  const toggleLockMutation = useMutation({
    mutationFn: ({ id, locked }: { id: number; locked: boolean }) =>
      adminApi.toggleUserLock(id, locked),
    onSuccess: () => {
      message.success('操作成功')
      queryClient.invalidateQueries({ queryKey: ['admin-users'] })
    },
    onError: () => {
      message.error('操作失败')
    },
  })

  // 处理创建用户
  const handleCreate = () => {
    form.validateFields().then((values) => {
      createMutation.mutate(values)
    })
  }

  // 处理编辑用户
  const handleEdit = (user: User) => {
    setEditingUser(user)
    form.setFieldsValue({
      role: user.role,
      status: user.status,
    })
    setIsEditModalOpen(true)
  }

  // 处理更新用户
  const handleUpdate = () => {
    form.validateFields().then((values) => {
      if (editingUser) {
        updateMutation.mutate({
          id: editingUser.id,
          data: values,
        })
      }
    })
  }

  // 处理删除用户
  const handleDelete = (id: number) => {
    deleteMutation.mutate(id)
  }

  // 处理锁定/解锁
  const handleToggleLock = (user: User) => {
    const locked = user.status === 'LOCKED'
    toggleLockMutation.mutate({ id: user.id, locked: !locked })
  }

  // 表格列定义
  const columns: ColumnsType<User> = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
    {
      title: '用户名',
      dataIndex: 'username',
      key: 'username',
    },
    {
      title: '角色',
      dataIndex: 'role',
      key: 'role',
      width: 100,
      render: (role: string) => (
        <Tag color={role === 'ADMIN' ? 'red' : 'blue'}>{role === 'ADMIN' ? '管理员' : '普通用户'}</Tag>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (status: string) => {
        const config = {
          ACTIVE: { color: 'green', text: '正常' },
          LOCKED: { color: 'orange', text: '已锁定' },
          DELETED: { color: 'red', text: '已删除' },
        }
        const { color, text } = config[status as keyof typeof config] || { color: 'default', text: status }
        return <Tag color={color}>{text}</Tag>
      },
    },
    {
      title: '最后登录',
      dataIndex: 'lastLoginTime',
      key: 'lastLoginTime',
      render: (time: string | null) => time ? new Date(time).toLocaleString('zh-CN') : '-',
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
      render: (time: string) => new Date(time).toLocaleString('zh-CN'),
    },
    {
      title: '操作',
      key: 'actions',
      width: 200,
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          {record.status === 'LOCKED' ? (
            <Button type="link" size="small" icon={<UnlockOutlined />} onClick={() => handleToggleLock(record)}>
              解锁
            </Button>
          ) : (
            <Button type="link" size="small" icon={<LockOutlined />} onClick={() => handleToggleLock(record)}>
              锁定
            </Button>
          )}
          <Popconfirm
            title="确认删除"
            description="确定要删除这个用户吗？"
            onConfirm={() => handleDelete(record.id)}
          >
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  const users = usersData?.content || []
  const pagination = {
    current: (filters.page || 0) + 1,
    pageSize: filters.size,
    total: usersData?.totalElements || 0,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
    onChange: (page: number, pageSize: number) => {
      setFilters((prev) => ({
        ...prev,
        page: page - 1,
        size: pageSize,
      }))
    },
  }

  return (
    <div className="admin-user-list">
      <Card
        title="用户管理"
        extra={
          <Space>
            <Input
              placeholder="搜索用户名"
              prefix={<SearchOutlined />}
              style={{ width: 200 }}
              value={filters.keyword}
              onChange={(e) => setFilters((prev) => ({ ...prev, keyword: e.target.value }))}
              onPressEnter={() => refetch()}
              allowClear
            />
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsCreateModalOpen(true)}>
              新建用户
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={users}
          rowKey="id"
          loading={isLoading}
          pagination={pagination}
        />
      </Card>

      {/* 创建用户弹窗 */}
      <Modal
        title="新建用户"
        open={isCreateModalOpen}
        onOk={handleCreate}
        onCancel={() => {
          setIsCreateModalOpen(false)
          form.resetFields()
        }}
        confirmLoading={createMutation.isPending}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            label="用户名"
            name="username"
            rules={[{ required: true, message: '请输入用户名' }]}
          >
            <Input placeholder="请输入用户名" />
          </Form.Item>
          <Form.Item
            label="密码"
            name="password"
            rules={[
              { required: true, message: '请输入密码' },
              { min: 6, message: '密码至少 6 位' },
            ]}
          >
            <Input.Password placeholder="请输入密码" />
          </Form.Item>
          <Form.Item
            label="角色"
            name="role"
            rules={[{ required: true, message: '请选择角色' }]}
          >
            <Select placeholder="请选择角色">
              <Select.Option value="USER">普通用户</Select.Option>
              <Select.Option value="ADMIN">管理员</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>

      {/* 编辑用户弹窗 */}
      <Modal
        title="编辑用户"
        open={isEditModalOpen}
        onOk={handleUpdate}
        onCancel={() => {
          setIsEditModalOpen(false)
          setEditingUser(null)
          form.resetFields()
        }}
        confirmLoading={updateMutation.isPending}
      >
        <Form form={form} layout="vertical">
          <Form.Item label="新密码（可选）" name="password">
            <Input.Password placeholder="留空则不修改" />
          </Form.Item>
          <Form.Item label="角色" name="role" rules={[{ required: true, message: '请选择角色' }]}>
            <Select placeholder="请选择角色">
              <Select.Option value="USER">普通用户</Select.Option>
              <Select.Option value="ADMIN">管理员</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item label="状态" name="status" rules={[{ required: true, message: '请选择状态' }]}>
            <Select placeholder="请选择状态">
              <Select.Option value="ACTIVE">正常</Select.Option>
              <Select.Option value="LOCKED">锁定</Select.Option>
              <Select.Option value="DELETED">已删除</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default AdminUserList
