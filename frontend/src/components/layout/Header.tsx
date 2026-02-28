/**
 * Header 组件
 * 显示用户信息和登出按钮
 */

import { Layout, Dropdown, Avatar, Button, Space } from 'antd'
import { UserOutlined, LogoutOutlined, ShoppingOutlined, DashboardOutlined, FileTextOutlined, AppstoreOutlined, UnorderedListOutlined } from '@ant-design/icons'
import { useAuth } from '@/contexts/AuthContext'
import { useNavigate, useLocation } from 'react-router-dom'
import { useEffect, useState } from 'react'
import './Header.css'

const { Header: AntHeader } = Layout

interface HeaderProps {
  title?: string
}

function Header({ title = 'SpionSvet 采购系统' }: HeaderProps) {
  const { user, logout, isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [activeTab, setActiveTab] = useState('products')

  // 根据当前路径设置激活的标签
  useEffect(() => {
    const path = location.pathname
    if (path.startsWith('/products')) {
      setActiveTab('products')
    } else if (path.startsWith('/shopping-lists')) {
      setActiveTab('shopping-lists')
    } else if (path.startsWith('/admin')) {
      setActiveTab('admin')
    }
  }, [location.pathname])

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  const menuItems = [
    // 管理员菜单
    ...(user?.role === 'ADMIN' ? [
      {
        key: 'admin-submissions',
        icon: <FileTextOutlined />,
        label: '提交记录',
        onClick: () => navigate('/admin'),
      },
      {
        key: 'admin-users',
        icon: <UserOutlined />,
        label: '用户管理',
        onClick: () => navigate('/admin'),
      },
      {
        key: 'admin-divider',
        type: 'divider' as const,
      },
    ] : []),
    // 普通菜单
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人资料',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ]

  const navItems = [
    {
      key: 'products',
      label: (
        <span>
          <AppstoreOutlined /> 产品目录
        </span>
      ),
      onClick: () => navigate('/products'),
    },
    {
      key: 'shopping-lists',
      label: (
        <span>
          <UnorderedListOutlined /> 购物清单
        </span>
      ),
      onClick: () => navigate('/shopping-lists'),
    },
    ...(user?.role === 'ADMIN' ? [
      {
        key: 'admin',
        label: (
          <span>
            <DashboardOutlined /> 管理后台
          </span>
        ),
        onClick: () => navigate('/admin'),
      },
    ] : []),
  ]

  return (
    <AntHeader className="app-header">
      <div className="header-left">
        <ShoppingOutlined className="logo-icon" />
        <span className="header-title">{title}</span>
      </div>
      {isAuthenticated && user && (
        <>
          <div className="header-center">
            <Space size="middle">
              <Button
                type={activeTab === 'products' ? 'link' : 'text'}
                icon={<AppstoreOutlined />}
                onClick={() => navigate('/products')}
                className={activeTab === 'products' ? 'nav-btn active' : 'nav-btn'}
              >
                产品目录
              </Button>
              <Button
                type={activeTab === 'shopping-lists' ? 'link' : 'text'}
                icon={<UnorderedListOutlined />}
                onClick={() => navigate('/shopping-lists')}
                className={activeTab === 'shopping-lists' ? 'nav-btn active' : 'nav-btn'}
              >
                购物清单
              </Button>
              {user?.role === 'ADMIN' && (
                <Button
                  type={activeTab === 'admin' ? 'link' : 'text'}
                  icon={<DashboardOutlined />}
                  onClick={() => navigate('/admin')}
                  className={activeTab === 'admin' ? 'nav-btn active' : 'nav-btn'}
                >
                  管理后台
                </Button>
              )}
            </Space>
          </div>
          <div className="header-right">
            <Dropdown menu={{ items: menuItems }} placement="bottomRight">
              <Space className="user-info">
                <Avatar icon={<UserOutlined />} />
                <span className="username">{user.username}</span>
              </Space>
            </Dropdown>
          </div>
        </>
      )}
    </AntHeader>
  )
}

export default Header
