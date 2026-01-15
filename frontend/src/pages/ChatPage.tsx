import { useMemo, useState } from 'react'
import { Card, Input, List, Avatar, Typography, Flex, Tag, Space, Badge, Button } from 'antd'
import { SendOutlined, UserOutlined } from '@ant-design/icons'

const { Title, Text } = Typography

interface ChatItem {
  id: string
  name: string
  lastMessage: string
  unread: number
  time: string
}

interface MessageItem {
  id: string
  from: 'me' | 'other'
  content: string
  time: string
}

const mockChats: ChatItem[] = [
  { id: '1', name: '项目组', lastMessage: '今晚 8 点开会讨论接口', unread: 3, time: '20:30' },
  { id: '2', name: '小王', lastMessage: '好的，收到', unread: 0, time: '19:12' },
  { id: '3', name: '产品组', lastMessage: '新需求文档在共享盘', unread: 1, time: '18:02' },
]

const mockMessages: MessageItem[] = [
  { id: 'm1', from: 'other', content: '今天的接口文档更新了吗？', time: '20:21' },
  { id: 'm2', from: 'me', content: '刚补充完，发你链接', time: '20:22' },
  { id: 'm3', from: 'other', content: '收到，辛苦！', time: '20:23' },
]

const ChatPage = () => {
  const [activeChat, setActiveChat] = useState<string>('1')
  const [input, setInput] = useState('')

  const currentChat = useMemo(() => mockChats.find((c) => c.id === activeChat), [activeChat])

  return (
    <Flex gap={16} style={{ height: 'calc(100vh - 120px)' }}>
      <Card className="glass-panel" style={{ width: 320, height: '100%', overflow: 'hidden' }} bodyStyle={{ padding: 0 }}>
        <div style={{ padding: '12px 16px' }}>
          <Title level={5} style={{ margin: 0 }}>
            会话列表
          </Title>
        </div>
        <Input.Search placeholder="搜索会话" style={{ padding: '0 12px 12px' }} allowClear />
        <div className="scroll-shadow" style={{ height: 'calc(100% - 120px)' }}>
          <List
            itemLayout="horizontal"
            dataSource={mockChats}
            renderItem={(item) => (
              <List.Item
                onClick={() => setActiveChat(item.id)}
                style={{
                  cursor: 'pointer',
                  background: item.id === activeChat ? '#eef5ff' : 'transparent',
                  padding: '12px 16px',
                }}
              >
                <List.Item.Meta
                  avatar={<Avatar icon={<UserOutlined />} />}
                  title={
                    <Flex align="center" gap={8}>
                      <Text strong>{item.name}</Text>
                      {item.unread > 0 && <Badge count={item.unread} size="small" />}{}
                    </Flex>
                  }
                  description={
                    <Space split={<Tag color="blue" style={{ marginLeft: 4 }}>{item.time}</Tag>} size={0}>
                      <Text type="secondary" ellipsis style={{ maxWidth: 160 }}>
                        {item.lastMessage}
                      </Text>
                    </Space>
                  }
                />
              </List.Item>
            )}
          />
        </div>
      </Card>

      <Card
        className="glass-panel"
        style={{ flex: 1, height: '100%', display: 'flex', flexDirection: 'column' }}
        bodyStyle={{ display: 'flex', flexDirection: 'column', padding: 0 }}
      >
        <div style={{ padding: '12px 16px', borderBottom: '1px solid #f0f0f0' }}>
          <Flex align="center" justify="space-between">
            <Flex align="center" gap={8}>
              <Avatar icon={<UserOutlined />} />
              <div>
                <Title level={5} style={{ margin: 0 }}>
                  {currentChat?.name || '选择会话'}
                </Title>
                <Text type="secondary">在线 · 安全加密</Text>
              </div>
            </Flex>
            <Tag color="green">进行中</Tag>
          </Flex>
        </div>

        <div className="scroll-shadow" style={{ flex: 1, padding: '16px 20px', gap: 12, display: 'flex', flexDirection: 'column' }}>
          {mockMessages.map((msg) => (
            <div
              key={msg.id}
              style={{
                display: 'flex',
                justifyContent: msg.from === 'me' ? 'flex-end' : 'flex-start',
              }}
            >
              <div
                style={{
                  maxWidth: '70%',
                  padding: '10px 14px',
                  borderRadius: 12,
                  background: msg.from === 'me' ? '#1677ff' : '#f5f6fa',
                  color: msg.from === 'me' ? '#fff' : '#1f2937',
                }}
              >
                <Text style={{ display: 'block', marginBottom: 4 }}>{msg.content}</Text>
                <Text type="secondary" style={{ fontSize: 12 }}>
                  {msg.time}
                </Text>
              </div>
            </div>
          ))}
        </div>

        <div style={{ padding: '12px 16px', borderTop: '1px solid #f0f0f0' }}>
          <Input.TextArea
            autoSize={{ minRows: 2, maxRows: 4 }}
            placeholder="输入消息按 Enter 发送"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onPressEnter={(e) => {
              if (!e.shiftKey) {
                e.preventDefault()
                setInput('')
              }
            }}
          />
          <Flex justify="flex-end" style={{ marginTop: 8 }}>
            <Button type="primary" icon={<SendOutlined />}>
              发送
            </Button>
          </Flex>
        </div>
      </Card>
    </Flex>
  )
}

export default ChatPage

