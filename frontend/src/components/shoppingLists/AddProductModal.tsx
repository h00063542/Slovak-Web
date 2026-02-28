/**
 * 添加产品弹窗组件
 * 从产品列表中选择产品并添加到购物清单
 */

import { useState } from 'react'
import { Modal, message, Form, Input, InputNumber, Select } from 'antd'
import { useQuery } from '@tanstack/react-query'
import { productApi, shoppingListApi } from '@/services/api'
import type { Product } from '@/types/product'
import type { AddItemRequest } from '@/types/shoppingList'
import './AddProductModal.css'

const { TextArea } = Input
const { Option } = Select

interface AddProductModalProps {
  shoppingListId: number
  open: boolean
  onClose: () => void
  onSuccess: () => void
}

function AddProductModal({
  shoppingListId,
  open,
  onClose,
  onSuccess,
}: AddProductModalProps) {
  const [form] = Form.useForm()
  const [selectedProductId, setSelectedProductId] = useState<number | null>(null)
  const [selectedAttributes, setSelectedAttributes] = useState<Record<string, string>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)

  // 获取产品列表（简化版，实际可集成产品选择组件）
  const { data: products } = useQuery({
    queryKey: ['products'],
    queryFn: () => productApi.getProducts({ page: 0, size: 100 }),
    select: (res) => res.data?.content ?? [],
    enabled: open,
  })

  // 重置表单
  const handleReset = () => {
    form.resetFields()
    setSelectedProductId(null)
    setSelectedAttributes({})
  }

  // 处理关闭
  const handleClose = () => {
    handleReset()
    onClose()
  }

  // 处理产品选择
  const handleProductChange = (productId: number) => {
    setSelectedProductId(productId)
    setSelectedAttributes({})
  }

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

      if (!selectedProductId) {
        message.warning('请选择产品')
        return
      }

      setIsSubmitting(true)

      const request: AddItemRequest = {
        productId: selectedProductId,
        selectedAttributes,
        quantity: values.quantity || 1,
        notes: values.notes || '',
      }

      await shoppingListApi.addItem(shoppingListId, request)
      message.success('产品已添加到购物清单')
      handleReset()
      onSuccess()
    } catch (error) {
      message.error('添加产品失败')
    } finally {
      setIsSubmitting(false)
    }
  }

  // 获取选中产品的属性
  const selectedProduct = products?.find((p) => p.id === selectedProductId)

  return (
    <Modal
      title="添加产品到购物清单"
      open={open}
      onCancel={handleClose}
      onOk={handleSubmit}
      confirmLoading={isSubmitting}
      width={600}
      okText="添加"
      cancelText="取消"
    >
      <Form form={form} layout="vertical">
        {/* 产品选择 */}
        <Form.Item label="产品" required>
          <Select
            placeholder="请选择产品"
            value={selectedProductId}
            onChange={handleProductChange}
            showSearch
            filterOption={(input, option) =>
              String(option?.label ?? '').toLowerCase().includes(input.toLowerCase())
            }
          >
            {products?.map((product) => (
              <Option
                key={product.id}
                value={product.id}
                label={product.displayName}
              >
                {product.displayName} - €{product.price.toFixed(2)}
              </Option>
            ))}
          </Select>
        </Form.Item>

        {/* 属性选择 */}
        {selectedProduct?.attributeMap &&
          Object.keys(selectedProduct.attributeMap).length > 0 && (
            <Form.Item label="产品属性">
              <div className="add-product-attributes">
                {Object.entries(selectedProduct.attributeMap).map(([key, values]) => (
                  <div key={key} className="add-product-attribute-row">
                    <span className="attribute-label">{key}：</span>
                    <Select
                      placeholder={`选择${key}`}
                      style={{ flex: 1 }}
                      value={selectedAttributes[key]}
                      onChange={(value) => handleAttributeChange(key, value)}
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
          initialValue={1}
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

export default AddProductModal
