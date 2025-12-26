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
import { companyApi } from '../api';

const CompanyManager = () => {
  // === State ===
  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(false);

  // 增改弹窗 State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [form] = Form.useForm();

  // 查看股东弹窗 State
  const [holders, setHolders] = useState([]);
  const [isHolderModalOpen, setIsHolderModalOpen] = useState(false);
  const [currentCompany, setCurrentCompany] = useState({});

  const fetchCompanies = async () => {
    setLoading(true);
    try {
      const res = await companyApi.list();
      setCompanies(res.data);
      message.success('加载成功');
    } catch (e) {
      message.error('加载失败');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (value) => {
    if (!value) return fetchCompanies();
    setLoading(true);
    try {
      const res = await companyApi.get(value);
      setCompanies(res.data ? [res.data] : []);
    } catch (e) {
      setCompanies([]);
    } finally {
      setLoading(false);
    }
  };

  const handleFinish = async (values) => {
    try {
      if (isEditing) await companyApi.update(values.code, values);
      else await companyApi.add(values);
      message.success('操作成功');
      setIsModalOpen(false);
      fetchCompanies();
    } catch (e) {
      message.error('操作失败');
    }
  };

  const handleDelete = async (code) => {
    try {
      await companyApi.delete(code);
      message.success('删除成功');
      fetchCompanies();
    } catch (e) {
      message.error('删除失败');
    }
  };

  const handleShowHolders = async (record) => {
    setCurrentCompany(record);
    const res = await companyApi.getShareholders(record.code);
    setHolders(res.data);
    setIsHolderModalOpen(true);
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

  useEffect(() => {
    fetchCompanies();
  }, []);

  // === Columns ===
  const columns = [
    { title: '代码', dataIndex: 'code', key: 'code' },
    { title: '名称', dataIndex: 'name', key: 'name' },
    {
      title: '操作',
      render: (_, record) => (
        <Space>
          <Button size="small" onClick={() => handleShowHolders(record)}>
            股东
          </Button>
          <Button size="small" type="primary" onClick={() => openEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="删?" onConfirm={() => handleDelete(record.code)}>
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
          <Button onClick={fetchCompanies}>刷新</Button>
        </Space>
        <Input.Search
          placeholder="搜代码"
          onSearch={handleSearch}
          style={{ width: 200 }}
        />
      </div>

      {/* 主表格 */}
      <Table
        dataSource={companies}
        columns={columns}
        rowKey="code"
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
          <Form.Item name="code" label="代码" rules={[{ required: true }]}>
            <Input disabled={isEditing} />
          </Form.Item>
          <Form.Item name="name" label="名称" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
        </Form>
      </Modal>

      {/* 弹窗2：股东列表 */}
      <Modal
        title={`${currentCompany.name} - 股东`}
        open={isHolderModalOpen}
        onCancel={() => setIsHolderModalOpen(false)}
        footer={null}
      >
        <Table
          dataSource={holders}
          rowKey="shareholderId"
          columns={[
            { title: '姓名', dataIndex: 'shareholderName' },
            { title: '持股', dataIndex: 'shareCount' },
          ]}
        />
      </Modal>
    </div>
  );
};

export default CompanyManager;
