import { Card, List, Typography, Tag, Flex, Button } from 'antd'
import { BellOutlined } from '@ant-design/icons'

const { Title, Text } = Typography

interface NoticeItem {
  id: string
  type: 'system' | 'friend' | 'chat'
  content: string
  time: string
}

const mockNotices: NoticeItem[] = [
  { id: 'n1', type: 'system', content: '系统维护将于明晚 23:00 进行', time: '今天 18:00' },
  { id: 'n2', type: 'friend', content: '小李请求添加好友', time: '今天 17:20' },
  { id: 'n3', type: 'chat', content: '产品组 @你 在「需求讨论」', time: '今天 15:02' },
]

const typeColor: Record<NoticeItem['type'], string> = {
  system: 'blue',
  friend: 'gold',
  chat: 'green',
}

const NotificationsPage = () => {
  return (
    <Card className="glass-panel" bodyStyle={{ padding: 20 }}>
      <Flex align="center" justify="space-between" style={{ marginBottom: 16 }}>
        <Flex align="center" gap={10}>
          <BellOutlined />
          <Title level={4} style={{ margin: 0 }}>
            通知中心
          </Title>
        </Flex>
        <Button type="link">全部已读</Button>
      </Flex>
      <List
        itemLayout="horizontal"
        dataSource={mockNotices}
        renderItem={(item) => (
          <List.Item actions={[<Text key="time" type="secondary">{item.time}</Text>]}>
            <List.Item.Meta
              title={
                <Flex align="center" gap={8}>
                  <Tag color={typeColor[item.type]}>{item.type.toUpperCase()}</Tag>
                  <Text>{item.content}</Text>
                </Flex>
              }
            />
          </List.Item>
        )}
      />
    </Card>
  )
}

export default NotificationsPage

