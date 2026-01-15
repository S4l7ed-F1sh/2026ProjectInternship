import { Card, List, Avatar, Button, Flex, Typography, Input, Tag } from 'antd'
import { UserAddOutlined, UserOutlined } from '@ant-design/icons'

const { Title, Text } = Typography

interface FriendItem {
  id: string
  name: string
  status: 'online' | 'offline'
  note?: string
}

const mockFriends: FriendItem[] = [
  { id: 'f1', name: '小李', status: 'online', note: '研发组' },
  { id: 'f2', name: '小张', status: 'offline', note: '产品组' },
  { id: 'f3', name: '小赵', status: 'online', note: '测试组' },
]

const FriendsPage = () => {
  return (
    <Card className="glass-panel" bodyStyle={{ padding: 20 }}>
      <Flex align="center" justify="space-between" style={{ marginBottom: 16 }}>
        <div>
          <Title level={4} style={{ margin: 0 }}>
            好友列表
          </Title>
          <Text type="secondary">管理联系人，添加、搜索、备注</Text>
        </div>
        <Button type="primary" icon={<UserAddOutlined />}>添加好友</Button>
      </Flex>

      <Input.Search placeholder="搜索好友" allowClear style={{ marginBottom: 16 }} />

      <List
        itemLayout="horizontal"
        dataSource={mockFriends}
        renderItem={(item) => (
          <List.Item actions={[<Button key="chat" type="link">发起聊天</Button>]}>
            <List.Item.Meta
              avatar={<Avatar icon={<UserOutlined />} />}
              title={
                <Flex align="center" gap={8}>
                  <Text strong>{item.name}</Text>
                  <Tag color={item.status === 'online' ? 'green' : 'default'}>
                    {item.status === 'online' ? '在线' : '离线'}
                  </Tag>
                </Flex>
              }
              description={item.note}
            />
          </List.Item>
        )}
      />
    </Card>
  )
}

export default FriendsPage

