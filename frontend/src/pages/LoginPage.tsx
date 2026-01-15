import { Card, Typography, Form, Input, Button, Flex } from 'antd'
import { LockOutlined, UserOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'

const { Title, Text } = Typography

const LoginPage = () => {
  const navigate = useNavigate()

  const onFinish = () => {
    // TODO: 调用后端登录接口，拿到 token 保存
    navigate('/chats')
  }

  return (
    <Flex align="center" justify="center" style={{ minHeight: '100vh', padding: 24 }}>
      <Card className="glass-panel" style={{ width: 380 }}>
        <Flex vertical gap={10} style={{ marginBottom: 16 }}>
          <Title level={3} style={{ margin: 0 }}>
            登录云聊
          </Title>
          <Text type="secondary">请输入账号密码继续</Text>
        </Flex>
        <Form layout="vertical" onFinish={onFinish} requiredMark={false}>
          <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input prefix={<UserOutlined />} placeholder="username" autoComplete="username" />
          </Form.Item>
          <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="password" autoComplete="current-password" />
          </Form.Item>
          <Button type="primary" htmlType="submit" block>
            登录
          </Button>
        </Form>
      </Card>
    </Flex>
  )
}

export default LoginPage

