import React, { useState } from 'react';
import { Card, Tabs } from 'antd';
// 引入拆分出去的两个组件
import CompanyManager from './components/CompanyManager';
import ShareholderManager from './components/ShareholderManager';

function App() {
  const [activeTab, setActiveTab] = useState('1');

  const items = [
    {
      key: '1',
      label: '公司管理',
      children: <CompanyManager />,
    },
    {
      key: '2',
      label: '股东管理',
      // 传一个 active 属性进去，让它知道自己被选中了
      children: <ShareholderManager active={activeTab === '2'} />,
    },
  ];

  return (
    <div style={{ padding: '40px', background: '#f0f2f5', minHeight: '100vh' }}>
      <Card title="综合管理系统">
        <Tabs
          defaultActiveKey="1"
          items={items}
          onChange={(key) => setActiveTab(key)}
        />
      </Card>
    </div>
  );
}

export default App;
