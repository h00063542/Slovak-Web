/**
 * 编辑购物清单项目弹窗组件
 * 修改已添加项目的属性、数量、备注
 */

import { useState, useEffect } from 'react'
import { Modal, message, Form, Input, InputNumber, Select } from 'antd'
import { useQuery } from '@tanstack/react-query'
import { productApi, shoppingListApi } from '@/services/api'
import type { Product, ShoppingListItem } from '@/types'
import type { UpdateItemRequest } from '@/types/shoppingList'
import './EditItemModal.css'

const { TextArea } = Input
const { Option } = Select

interface EditItemModalProps {
  shoppingListId: number
  item: ShoppingListItem
  open: boolean
  onClose: () => void
  onSuccess: () => void
}

function EditItemModal({
  shoppingListId,
  item,
  open,
  onClose,
  onSuccess,
}: EditItemModalProps) {
  const [form] = Form.useForm()
  const [selectedAttributes, setSelectedAttributes] = useState<Record<string, string>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)

  // 获取产品信息
  const { data: product } = useQuery({
    queryKey: ['product', item.productId],
    queryFn: () => productApi.getProduct(item.productId),
    select: (res) => res.data,
    enabled: open,
  })

  // 初始化表单数据
  useEffect(() => {
    if (open && item) {
      form.setFieldsValue({
        quantity: item.quantity,
        notes: item.notes || '',
      })
      setSelectedAttributes(item.selectedAttributes || {})
    }
  }, [open, item, form])

  // 处理属性选择
  const handleAttributeChange = (key: string, value: string) => {
    setSelectedAttributes((prev) => ({
      ...prev,
      [key]: value,
    }))
  }

  // 处理提交
  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()

      setIsSubmitting(true)

      const request: UpdateItemRequest = {
        selectedAttributes,
        quantity: values.quantity,
        notes: values.notes || '',
      }

      await shoppingListApi.updateItem(shoppingListId, item.id, request)
      message.success('项目已更新')
      onSuccess()
    } catch (error) {
      message.error('更新项目失败')
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <Modal
      title="编辑项目"
      open={open}
      onCancel={onClose}
      onOk={handleSubmit}
      confirmLoading={isSubmitting}
      width={600}
      okText="保存"
      cancelText="取消"
    >
      <Form form={form} layout="vertical">
        {/* 产品信息（只读） */}
        <Form.Item label="产品">
          <Input value={product?.displayName} disabled />
        </Form.Item>

        {/* 属性选择 */}
        {product?.attributeMap && Object.keys(product.attributeMap).length > 0 && (
          <Form.Item label="产品属性">
            <div className="edit-item-attributes">
              {Object.entries(product.attributeMap).map(([key, values]) => (
                <div key={key} className="edit-item-attribute-row">
                  <span className="attribute-label">{key}：</span>
                  <Select
                    placeholder={`选择${key}`}
                    style={{ flex: 1 }}
                    value={selectedAttributes[key]}
                    onChange={(value) => handleAttributeChange(key, value)}
                    allowClear
                  >
                    {Array.isArray(values) ? (
                      values.map((value) => (
                        <Option key={value} value={value}>
                          {value}
                        </Option>
                      ))
                    ) : (
                      <Option key={values} value={values}>
                        {values}
                      </Option>
                    )}
                  </Select>
                </div>
              ))}
            </div>
          </Form.Item>
        )}

        {/* 数量 */}
        <Form.Item
          label="数量"
          name="quantity"
          rules={[{ required: true, message: '请输入数量' }]}
        >
          <InputNumber min={1} max={9999} style={{ width: '100%' }} />
        </Form.Item>

        {/* 备注 */}
        <Form.Item label="备注" name="notes">
          <TextArea
            placeholder="可选备注信息"
            rows={3}
            maxLength={500}
            showCount
          />
        </Form.Item>
      </Form>
    </Modal>
  )
}

export default EditItemModal
