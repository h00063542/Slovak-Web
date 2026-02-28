/**
 * 管理员仪表板页面
 * 包含提交记录管理和用户管理功能
 */

import { useState } from 'react'
import { Tabs } from 'antd'
import { FileTextOutlined, UserOutlined } from '@ant-design/icons'
import AdminSubmissionList from '@/components/admin/AdminSubmissionList'
import AdminUserList from '@/components/admin/AdminUserList'
import './Page.css'

function AdminDashboardPage() {
  const [activeTab, setActiveTab] = useState('submissions')

  const tabItems = [
    {
      key: 'submissions',
      label: (
        <span>
          <FileTextOutlined />
          提交记录
        </span>
      ),
      children: <AdminSubmissionList />,
    },
    {
      key: 'users',
      label: (
        <span>
          <UserOutlined />
          用户管理
        </span>
      ),
      children: <AdminUserList />,
    },
  ]

  return (
    <div className="page-container">
      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={tabItems}
        size="large"
      />
    </div>
  )
}

export default AdminDashboardPage
