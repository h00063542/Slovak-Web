/**
 * 管理员提交记录列表组件
 * 显示所有提交记录，支持搜索、筛选、下载
 */

import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Table, Card, Input, DatePicker, Space, Button, Tag, message } from 'antd'
import { SearchOutlined, DownloadOutlined, ReloadOutlined } from '@ant-design/icons'
import type { ColumnsType } from 'antd/es/table'
import { adminApi } from '@/services/api'
import type { SubmissionRecord } from '@/types/submission'
import dayjs from 'dayjs'
import './AdminSubmissionList.css'

const { RangePicker } = DatePicker

function AdminSubmissionList() {
  const [filters, setFilters] = useState({
    page: 0,
    size: 20,
    referenceId: '',
    startDate: '',
    endDate: '',
  })

  // 获取提交记录
  const { data: submissionsData, isLoading, refetch } = useQuery({
    queryKey: ['admin-submissions', filters],
    queryFn: () => adminApi.getSubmissions(filters),
    select: (res) => res.data,
  })

  // 处理搜索
  const handleSearch = (key: string, value: string) => {
    setFilters((prev) => ({
      ...prev,
      [key]: value,
      page: 0,
    }))
  }

  // 处理日期范围变化
  const handleDateRangeChange = (dates: any) => {
    if (dates && dates[0] && dates[1]) {
      setFilters((prev) => ({
        ...prev,
        startDate: dates[0].format('YYYY-MM-DD'),
        endDate: dates[1].format('YYYY-MM-DD'),
        page: 0,
      }))
    } else {
      setFilters((prev) => ({
        ...prev,
        startDate: '',
        endDate: '',
      }))
    }
  }

  // 处理下载
  const handleDownload = async (record: SubmissionRecord) => {
    try {
      const blob = await adminApi.downloadSubmission(record.id)
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${record.referenceId}_${record.name}.${record.format.toLowerCase()}`
      document.body.appendChild(a)
      a.click()
      window.URL.revokeObjectURL(url)
      document.body.removeChild(a)
      message.success('下载成功')
    } catch (error) {
      message.error('下载失败')
    }
  }

  // 表格列定义
  const columns: ColumnsType<SubmissionRecord> = [
    {
      title: '参考编号',
      dataIndex: 'referenceId',
      key: 'referenceId',
      render: (ref: string) => <Tag color="blue">{ref}</Tag>,
    },
    {
      title: '提交名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '项目数量',
      dataIndex: 'itemCount',
      key: 'itemCount',
      width: 100,
      render: (count: number) => <Tag>{count}</Tag>,
    },
    {
      title: '文件格式',
      dataIndex: 'format',
      key: 'format',
      width: 100,
      render: (format: string) => <Tag>{format}</Tag>,
    },
    {
      title: '提交时间',
      dataIndex: 'submittedAt',
      key: 'submittedAt',
      render: (date: string) => new Date(date).toLocaleString('zh-CN'),
    },
    {
      title: '操作',
      key: 'actions',
      width: 120,
      render: (_, record) => (
        <Button
          type="link"
          icon={<DownloadOutlined />}
          onClick={() => handleDownload(record)}
        >
          下载
        </Button>
      ),
    },
  ]

  const submissions = submissionsData?.content || []
  const pagination = {
    current: (filters.page || 0) + 1,
    pageSize: filters.size,
    total: submissionsData?.totalElements || 0,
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
    <div className="admin-submission-list">
      <Card
        title="提交记录管理"
        extra={
          <Button icon={<ReloadOutlined />} onClick={() => refetch()}>
            刷新
          </Button>
        }
      >
        {/* 搜索和筛选 */}
        <Space style={{ marginBottom: 16 }} wrap>
          <Input
            placeholder="搜索参考编号"
            prefix={<SearchOutlined />}
            style={{ width: 200 }}
            value={filters.referenceId}
            onChange={(e) => setFilters((prev) => ({ ...prev, referenceId: e.target.value }))}
            onPressEnter={() => refetch()}
            allowClear
          />
          <RangePicker
            placeholder={['开始日期', '结束日期']}
            value={filters.startDate ? [dayjs(filters.startDate), dayjs(filters.endDate)] : null}
            onChange={handleDateRangeChange}
          />
          <Button type="primary" onClick={() => refetch()}>
            搜索
          </Button>
        </Space>

        {/* 表格 */}
        <Table
          columns={columns}
          dataSource={submissions}
          rowKey="id"
          loading={isLoading}
          pagination={pagination}
        />
      </Card>
    </div>
  )
}

export default AdminSubmissionList
