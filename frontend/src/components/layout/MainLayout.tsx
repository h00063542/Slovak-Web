/**
 * 主布局组件
 * 包含 Header 和内容区域
 */

import { Layout } from 'antd'
import { Outlet } from 'react-router-dom'
import Header from './Header'

const { Content } = Layout

function MainLayout() {
  return (
    <Layout className="main-layout">
      <Header />
      <Content className="main-content">
        <Outlet />
      </Content>
    </Layout>
  )
}

export default MainLayout
