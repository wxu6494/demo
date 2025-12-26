import React, { useState, useEffect } from 'react';
import {
  Table,
  Button,
  Modal,
  Form,
  Input,
  message,
  Popconfirm,
  Space,
} from 'antd';
import { shareholderApi } from '../api';

const ShareholderManager = ({ active }) => {
  // === State ===
  const [shareholders, setShareholders] = useState([]);
  const [loading, setLoading] = useState(false);

  // 增改弹窗 State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [form] = Form.useForm();

  // 查看持仓弹窗 State
  const [portfolio, setPortfolio] = useState([]);
  const [isPortfolioModalOpen, setIsPortfolioModalOpen] = useState(false);
  const [currentHolder, setCurrentHolder] = useState({});

  const fetchList = async () => {
    setLoading(true);
    try {
      const res = await shareholderApi.list();
      setShareholders(res.data);
      message.success('加载成功');
    } catch (e) {
      message.error('加载失败');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (value) => {
    if (!value) return fetchList();
    setLoading(true);
    try {
      const res = await shareholderApi.getById(value);
      setShareholders(res.data ? [res.data] : []);
    } catch (e) {
      setShareholders([]);
    } finally {
      setLoading(false);
    }
  };

  const handleFinish = async (values) => {
    try {
      if (isEditing) await shareholderApi.update(values.id, values);
      else await shareholderApi.add(values);
      message.success('操作成功');
      setIsModalOpen(false);
      fetchList();
    } catch (e) {
      message.error('操作失败');
    }
  };

  const handleDelete = async (id) => {
    try {
      await shareholderApi.delete(id);
      message.success('删除成功');
      fetchList();
    } catch (e) {
      message.error('删除失败');
    }
  };

  const handleShowPortfolio = async (record) => {
    setCurrentHolder(record);
    const res = await shareholderApi.getPortfolio(record.id);
    setPortfolio(res.data);
    setIsPortfolioModalOpen(true);
  };

  const openAdd = () => {
    setIsEditing(false);
    form.resetFields();
    setIsModalOpen(true);
  };
  const openEdit = (record) => {
    setIsEditing(true);
    form.setFieldsValue(record);
    setIsModalOpen(true);
  };

  // 当 Tab 切换到这里时(active变为true)，自动刷新
  useEffect(() => {
    if (active) fetchList();
  }, [active]);

  // === Columns ===
  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id' },
    { title: '姓名', dataIndex: 'name', key: 'name' },
    {
      title: '操作',
      render: (_, record) => (
        <Space>
          <Button size="small" onClick={() => handleShowPortfolio(record)}>
            持仓
          </Button>
          <Button size="small" type="primary" onClick={() => openEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="删?" onConfirm={() => handleDelete(record.id)}>
            <Button size="small" danger>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      {/* 顶部工具栏 */}
      <div
        style={{
          marginBottom: 16,
          display: 'flex',
          justifyContent: 'space-between',
        }}
      >
        <Space>
          <Button type="primary" onClick={openAdd}>
            + 新增
          </Button>
          <Button onClick={fetchList}>刷新</Button>
        </Space>
        <Input.Search
          placeholder="搜ID"
          onSearch={handleSearch}
          style={{ width: 200 }}
        />
      </div>

      {/* 主表格 */}
      <Table
        dataSource={shareholders}
        columns={columns}
        rowKey="id"
        loading={loading}
      />

      {/* 弹窗1：新增/编辑 */}
      <Modal
        title={isEditing ? '编辑' : '新增'}
        open={isModalOpen}
        onCancel={() => setIsModalOpen(false)}
        onOk={form.submit}
      >
        <Form form={form} onFinish={handleFinish} layout="vertical">
          {isEditing && (
            <Form.Item name="id" label="ID">
              <Input disabled />
            </Form.Item>
          )}
          <Form.Item name="name" label="姓名" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
        </Form>
      </Modal>

      {/* 弹窗2：持仓列表 */}
      <Modal
        title={`${currentHolder.name} - 持仓`}
        open={isPortfolioModalOpen}
        onCancel={() => setIsPortfolioModalOpen(false)}
        footer={null}
      >
        <Table
          dataSource={portfolio}
          rowKey="companyCode"
          columns={[
            { title: '公司', dataIndex: 'companyName' },
            {
              title: '持股',
              dataIndex: 'shareCount',
              render: (t) => `${t} 股`,
            },
          ]}
        />
      </Modal>
    </div>
  );
};

export default ShareholderManager;
