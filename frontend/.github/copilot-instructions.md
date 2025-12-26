# Copilot Instructions - 综合管理系统前端

## 项目概述·

这是一个基于 **React 19 + Vite 7 + Ant Design 6** 的公司/股东管理系统前端，与后端 API (`localhost:8080`) 通信。

## 架构设计

```
src/
├── App.jsx           # 入口组件，使用 Tabs 管理两个核心模块
├── api/index.js      # 统一的 API 层，基于 axios
├── components/       # 功能组件
│   ├── CompanyManager.jsx    # 公司管理（完整 CRUD）
│   └── ShareholderManager.jsx # 股东管理（只读 + 持仓查询）
```

### 数据流

- **API 基地址**: `http://localhost:8080/api`
- **公司模块**: `/api/company/*` (list, get, add, update, delete, shareholders)
- **股东模块**: `/api/shareholder/*` (list, getById, portfolio)

## 开发命令

```bash
npm run dev      # 启动开发服务器 (Vite HMR)
npm run build    # 生产构建
npm run lint     # ESLint 检查
```

## 代码规范

### 组件模式

- 使用 **函数式组件 + Hooks**，不使用 Class 组件
- 状态管理使用 `useState`，副作用使用 `useEffect`
- 表单使用 Ant Design 的 `Form.useForm()` 模式

```jsx
// 标准组件结构（参考 CompanyManager.jsx）
const [data, setData] = useState([]);
const [loading, setLoading] = useState(false);
const [form] = Form.useForm();

useEffect(() => {
  fetchData();
}, []);
```

### API 调用模式

- 所有 API 调用集中在 `src/api/index.js`
- 使用 `try/catch` 配合 `message.success/error` 反馈

```jsx
try {
  const res = await companyApi.list();
  setData(res.data);
  message.success('操作成功');
} catch (e) {
  message.error('操作失败');
}
```

### UI 组件使用

- **表格**: `Table` + `columns` 配置，`rowKey` 必填
- **弹窗**: `Modal` + `open/onCancel/onOk` 模式
- **删除确认**: 使用 `Popconfirm` 包裹删除按钮
- **操作按钮**: 使用 `Space` 包裹多个按钮

### Tab 懒加载模式

`ShareholderManager` 通过 `active` prop 控制数据加载：

```jsx
useEffect(() => {
  if (active) fetchList();
}, [active]);
```

## 注意事项

1. **API 变量错误**: `src/api/index.js` 中 `shareholderApi` 使用了未定义的 `BASE_URL`（应为 `API_BASE_URL + '/shareholder'`）
2. **后端依赖**: 需要 `localhost:8080` 后端服务运行
3. **中文界面**: 所有用户提示和标签使用中文
