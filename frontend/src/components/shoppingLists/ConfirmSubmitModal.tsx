/**
 * 确认提交弹窗组件
 * 显示购物清单摘要供用户最终确认
 */

import { useState } from 'react'
import { Modal, Descriptions, Radio, Space, message } from 'antd'
import { useMutation } from '@tanstack/react-query'
import { submissionApi } from '@/services/api'
import type { ShoppingListDetail, SubmissionResponse } from '@/types'

interface ConfirmSubmitModalProps {
  shoppingList: ShoppingListDetail
  open: boolean
  onClose: () => void
  onSuccess: (response: SubmissionResponse) => void
}

function ConfirmSubmitModal({
  shoppingList,
  open,
  onClose,
  onSuccess,
}: ConfirmSubmitModalProps) {
  const [submissionName, setSubmissionName] = useState('')
  const [format, setFormat] = useState<'EXCEL' | 'CSV'>('EXCEL')
  const [isSubmitting, setIsSubmitting] = useState(false)

  // 提交购物清单
  const submitMutation = useMutation({
    mutationFn: (data: { shoppingListId: number; submissionName: string; format: string }) =>
      submissionApi.submit(data.shoppingListId, data.submissionName, data.format as 'EXCEL' | 'CSV'),
    onSuccess: (res) => {
      message.success('提交成功！')
      setIsSubmitting(false)
      if (res.data) onSuccess(res.data)
    },
    onError: () => {
      message.error('提交失败')
      setIsSubmitting(false)
    },
  })

  // 处理提交
  const handleSubmit = () => {
    if (!submissionName.trim()) {
      message.warning('请输入提交名称')
      return
    }

    setIsSubmitting(true)
    submitMutation.mutate({
      shoppingListId: shoppingList.shoppingList.id,
      submissionName: submissionName.trim(),
      format,
    })
  }

  // 处理关闭
  const handleClose = () => {
    setSubmissionName('')
    setFormat('EXCEL')
    onClose()
  }

  // 计算总数量
  const totalQuantity = shoppingList.items.reduce((sum, item) => sum + item.quantity, 0)

  return (
    <Modal
      title="确认提交采购请求"
      open={open}
      onCancel={handleClose}
      onOk={handleSubmit}
      confirmLoading={isSubmitting}
      width={600}
      okText="确认提交"
      cancelText="取消"
    >
      <Space direction="vertical" size="large" style={{ width: '100%' }}>
        {/* 购物清单摘要 */}
        <Descriptions bordered column={1} size="small">
          <Descriptions.Item label="清单名称">
            {shoppingList.shoppingList.name}
          </Descriptions.Item>
          <Descriptions.Item label="项目数量">
            {shoppingList.items.length} 个产品
          </Descriptions.Item>
          <Descriptions.Item label="总数量">
            {totalQuantity} 件
          </Descriptions.Item>
        </Descriptions>

        {/* 提交信息 */}
        <Descriptions bordered column={1} size="small">
          <Descriptions.Item label="提交名称">
            <input
              type="text"
              value={submissionName}
              onChange={(e) => setSubmissionName(e.target.value)}
              placeholder="请输入提交名称"
              maxLength={200}
              style={{
                width: '100%',
                padding: '4px 8px',
                border: '1px solid #d9d9d9',
                borderRadius: '4px',
              }}
            />
          </Descriptions.Item>
          <Descriptions.Item label="文件格式">
            <Radio.Group value={format} onChange={(e) => setFormat(e.target.value)}>
              <Radio value="EXCEL">Excel (.xlsx)</Radio>
              <Radio value="CSV">CSV (.csv)</Radio>
            </Radio.Group>
          </Descriptions.Item>
        </Descriptions>

        {/* 项目列表预览 */}
        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>包含的产品：</div>
          <div
            style={{
              maxHeight: 200,
              overflowY: 'auto',
              border: '1px solid #d9d9d9',
              borderRadius: 4,
              padding: 8,
            }}
          >
            {shoppingList.items.map((item, index) => (
              <div
                key={item.id}
                style={{
                  padding: '8px 0',
                  borderBottom: index < shoppingList.items.length - 1 ? '1px solid #f0f0f0' : 'none',
                }}
              >
                <div style={{ fontWeight: 500 }}>{item.product?.displayName}</div>
                <div style={{ fontSize: 12, color: '#666' }}>
                  数量: {item.quantity}
                  {item.notes && ` · 备注: ${item.notes}`}
                </div>
              </div>
            ))}
          </div>
        </div>
      </Space>
    </Modal>
  )
}

export default ConfirmSubmitModal
