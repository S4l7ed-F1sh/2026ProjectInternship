import { Card, Form, Input, Switch, Button, Typography, Flex } from 'antd'

const { Title, Text } = Typography

const SettingsPage = () => {
  return (
    <Card className="glass-panel" bodyStyle={{ padding: 20 }}>
      <Title level={4} style={{ marginTop: 0 }}>
        个人设置
      </Title>
      <Text type="secondary">修改昵称、状态与通知偏好</Text>
      <Form layout="vertical" style={{ marginTop: 16 }} requiredMark={false}>
        <Form.Item label="昵称" name="nickname">
          <Input placeholder="输入昵称" />
        </Form.Item>
        <Form.Item label="签名" name="bio">
          <Input placeholder="个性签名" />
        </Form.Item>
        <Form.Item label="消息免打扰" name="dnd" valuePropName="checked">
          <Switch />
        </Form.Item>
        <Form.Item label="新消息提醒" name="notify" valuePropName="checked">
          <Switch defaultChecked />
        </Form.Item>
        <Flex gap={12}>
          <Button type="primary">保存</Button>
          <Button>重置</Button>
        </Flex>
      </Form>
    </Card>
  )
}

export default SettingsPage

