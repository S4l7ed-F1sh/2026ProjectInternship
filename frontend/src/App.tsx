import { Layout, Menu, Avatar, Typography, Badge, Button, theme, Flex } from 'antd'
import {
  MessageOutlined,
  TeamOutlined,
  BellOutlined,
  SettingOutlined,
  UserOutlined,
  ThunderboltOutlined,
} from '@ant-design/icons'
import { Outlet, Link, useLocation, BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import './App.css'
import './index.css'
import ChatPage from './pages/ChatPage'
import FriendsPage from './pages/FriendsPage'
import NotificationsPage from './pages/NotificationsPage'
import SettingsPage from './pages/SettingsPage'
import LoginPage from './pages/LoginPage'
import AuthGuard from './components/AuthGuard'

const { Header, Sider, Content } = Layout
const { Title, Text } = Typography

const MainLayout = () => {
  const { token } = theme.useToken()
  const location = useLocation()
  const selected = location.pathname === '/' ? ['/chats'] : [location.pathname]

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        width={240}
        style={{ padding: '20px 16px', background: 'transparent' }}
        breakpoint="lg"
        collapsedWidth={0}
      >
        <div className="glass-panel" style={{ padding: 16, borderRadius: 16, marginBottom: 16 }}>
          <Flex align="center" gap={12}>
            <Avatar size={44} icon={<UserOutlined />} />
            <div>
              <Title level={5} style={{ margin: 0 }}>
                云聊用户
              </Title>
              <Text type="secondary">在线</Text>
            </div>
          </Flex>
        </div>
        <div className="glass-panel" style={{ borderRadius: 16 }}>
          <Menu
            mode="inline"
            selectedKeys={selected}
            style={{ borderInlineEnd: 'none', padding: '12px 8px', background: 'transparent' }}
          >
            <Menu.Item key="/chats" icon={<MessageOutlined />}>
              <Link to="/chats">会话</Link>
            </Menu.Item>
            <Menu.Item key="/friends" icon={<TeamOutlined />}>
              <Link to="/friends">好友</Link>
            </Menu.Item>
            <Menu.Item key="/notifications" icon={<BellOutlined />}>
              <Link to="/notifications">
                <Flex align="center" gap={8}>
                  通知
                  <Badge count={3} size="small" />
                </Flex>
              </Link>
            </Menu.Item>
            <Menu.Item key="/settings" icon={<SettingOutlined />}>
              <Link to="/settings">设置</Link>
            </Menu.Item>
          </Menu>
        </div>
      </Sider>

      <Layout style={{ padding: 24 }}>
        <Header
          className="glass-panel"
          style={{
            marginBottom: 16,
            borderRadius: 16,
            padding: '12px 18px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            background: token.colorBgContainer,
          }}
        >
          <Flex align="center" gap={10}>
            <ThunderboltOutlined style={{ color: token.colorPrimary }} />
            <Title level={4} style={{ margin: 0 }}>
              云聊控制台
            </Title>
          </Flex>
          <Flex align="center" gap={12}>
            <Badge dot>
              <BellOutlined style={{ fontSize: 18 }} />
            </Badge>
            <Avatar size={36} icon={<UserOutlined />} />
          </Flex>
        </Header>

        <Content>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}

const App = () => {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          element={
            <AuthGuard>
              <MainLayout />
            </AuthGuard>
          }
        >
          <Route index element={<Navigate to="/chats" replace />} />
          <Route path="/chats" element={<ChatPage />} />
          <Route path="/friends" element={<FriendsPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/settings" element={<SettingsPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
