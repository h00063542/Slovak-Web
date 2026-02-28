/**
 * 导入清单项目弹窗组件
 * 支持从 CSV 文件导入产品到购物清单
 * CSV 格式: 数量 x URL
 */

import { useState } from 'react'
import { Modal, Upload, Button, message, Alert, Space, Table, Tag } from 'antd'
import { UploadOutlined, FileTextOutlined, DeleteOutlined } from '@ant-design/icons'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { shoppingListApi } from '@/services/api'
import type { UploadFile } from 'antd/es/upload/interface'

interface ImportItemsModalProps {
  shoppingListId: number
  open: boolean
  onClose: () => void
  onSuccess: () => void
}

interface ParsedItem {
  key: string
  productUrl: string
  quantity: number
  notes: string
}

function ImportItemsModal({ shoppingListId, open, onClose, onSuccess }: ImportItemsModalProps) {
  const queryClient = useQueryClient()
  const [parsedItems, setParsedItems] = useState<ParsedItem[]>([])
  const [parseError, setParseError] = useState<string>('')

  // 导入 mutation
  const importMutation = useMutation({
    mutationFn: (items: { productUrl: string; quantity: number; notes?: string }[]) =>
      shoppingListApi.importItems(shoppingListId, items),
    onSuccess: (res) => {
      const result = res.data
      if (result) {
        if (result.failCount === 0) {
          message.success(`成功导入 ${result.successCount} 个产品`)
        } else {
          message.warning(`导入完成: 成功 ${result.successCount} 个, 失败 ${result.failCount} 个`)
          if (result.failMessages) {
            console.warn('导入失败详情:', result.failMessages)
          }
        }
      }
      queryClient.invalidateQueries({ queryKey: ['shopping-list-detail', String(shoppingListId)] })
      handleClose()
      onSuccess()
    },
    onError: (error: any) => {
      message.error(error?.message || '导入失败')
    },
  })

  // 解析 CSV 文件
  const parseCSV = (content: string): ParsedItem[] => {
    const lines = content.split('\n').filter(line => line.trim())
    const items: ParsedItem[] = []

    for (let i = 0; i < lines.length; i++) {
      const line = lines[i].trim()
      if (!line) continue

      // 格式: 数量 x URL 或 数量 x URL (备注)
      const match = line.match(/^(\d+)\s*x\s*(https?:\/\/[^\s]+)(?:\s*\(([^)]*)\))?$/i)
      if (match) {
        items.push({
          key: `${i}`,
          quantity: parseInt(match[1], 10),
          productUrl: match[2].trim(),
          notes: match[3]?.trim() || '',
        })
      } else {
        // 尝试其他格式: URL,数量 或 URL 数量
        const altMatch = line.match(/^(https?:\/\/[^\s,]+)[,\s]+(\d+)$/i)
        if (altMatch) {
          items.push({
            key: `${i}`,
            productUrl: altMatch[1].trim(),
            quantity: parseInt(altMatch[2], 10),
            notes: '',
          })
        }
      }
    }

    return items
  }

  // 处理文件上传
  const handleFileUpload = (file: File) => {
    const reader = new FileReader()
    reader.onload = (e) => {
      try {
        const content = e.target?.result as string
        const items = parseCSV(content)
        if (items.length === 0) {
          setParseError('未能解析任何有效的产品数据。请确保格式为: 数量 x URL')
          setParsedItems([])
        } else {
          setParseError('')
          setParsedItems(items)
        }
      } catch (err) {
        setParseError('文件解析失败，请检查文件格式')
        setParsedItems([])
      }
    }
    reader.onerror = () => {
      setParseError('文件读取失败')
      setParsedItems([])
    }
    reader.readAsText(file)
    return false // 阻止自动上传
  }

  // 删除解析的项目
  const handleDeleteItem = (key: string) => {
    setParsedItems(prev => prev.filter(item => item.key !== key))
  }

  // 处理导入
  const handleImport = () => {
    if (parsedItems.length === 0) {
      message.warning('没有可导入的项目')
      return
    }
    importMutation.mutate(parsedItems.map(item => ({
      productUrl: item.productUrl,
      quantity: item.quantity,
      notes: item.notes,
    })))
  }

  // 关闭弹窗
  const handleClose = () => {
    setParsedItems([])
    setParseError('')
    onClose()
  }

  // 表格列定义
  const columns = [
    {
      title: '产品 URL',
      dataIndex: 'productUrl',
      key: 'productUrl',
      ellipsis: true,
      render: (url: string) => (
        <a href={url} target="_blank" rel="noopener noreferrer" style={{ fontSize: 12 }}>
          {url}
        </a>
      ),
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
      width: 80,
      render: (qty: number) => <Tag color="blue">{qty}</Tag>,
    },
    {
      title: '备注',
      dataIndex: 'notes',
      key: 'notes',
      width: 120,
      render: (notes: string) => notes || '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 60,
      render: (_: any, record: ParsedItem) => (
        <Button
          type="text"
          danger
          size="small"
          icon={<DeleteOutlined />}
          onClick={() => handleDeleteItem(record.key)}
        />
      ),
    },
  ]

  return (
    <Modal
      title="导入产品清单"
      open={open}
      onCancel={handleClose}
      width={700}
      footer={
        <Space>
          <Button onClick={handleClose}>取消</Button>
          <Button
            type="primary"
            onClick={handleImport}
            loading={importMutation.isPending}
            disabled={parsedItems.length === 0}
          >
            导入 ({parsedItems.length} 项)
          </Button>
        </Space>
      }
    >
      <div style={{ marginBottom: 16 }}>
        <Alert
          message="支持的格式"
          description={
            <div>
              <div>每行一个产品，格式: <code>数量 x URL</code></div>
              <div>示例: <code>15 x https://www.spionsvet.sk/product-name/</code></div>
            </div>
          }
          type="info"
          showIcon
          style={{ marginBottom: 16 }}
        />

        <Upload
          accept=".csv,.txt"
          beforeUpload={handleFileUpload}
          showUploadList={false}
          maxCount={1}
        >
          <Button icon={<UploadOutlined />}>选择文件 (.csv / .txt)</Button>
        </Upload>
      </div>

      {parseError && (
        <Alert
          message="解析错误"
          description={parseError}
          type="error"
          showIcon
          style={{ marginBottom: 16 }}
        />
      )}

      {parsedItems.length > 0 && (
        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>
            <FileTextOutlined /> 解析结果 ({parsedItems.length} 项)
          </div>
          <Table
            columns={columns}
            dataSource={parsedItems}
            size="small"
            pagination={false}
            scroll={{ y: 300 }}
          />
        </div>
      )}
    </Modal>
  )
}

export default ImportItemsModal
