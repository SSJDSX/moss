# Smart Recruit 双端前端

本项目是智能招聘系统前端，基于后端：

```text
C:\Users\942939\Documents\Codex\2026-06-05\hi\work\personal-cloude-master\personal-cloude-master
```

前端包含求职者 C 端和企业 B 端后台。除 MySQL 密码/DeepSeek 配置外，不需要修改后端业务代码。

## 启动

后端运行在 `http://localhost:8080`，前端通过 Vite 代理 `/api` 转发。

```powershell
cd C:\Users\942939\Documents\Codex\2026-06-05\hi\work\candidate-portal
npm install
npm run dev
```

访问：

```text
http://127.0.0.1:5173
```

演示账号：

```text
candidate_zhang / 123456  求职者端
hr_lead / 123456          HR 后台
admin / 123456            管理员后台
```

## 已实现的前端功能

- C 端职位大厅：岗位列表、关键词搜索、城市/薪资/类别/技术栈复合筛选、急招与已投递状态展示。
- C 端简历解析：拖拽上传 PDF/JPG/PNG，调用后端 AI 解析，解析结果预填结构化表单。
- C 端 AI 推荐：基于最近简历展示 Top 3 高匹配岗位，并转换为中文推荐理由。
- C 端投递追踪：我的投递列表、状态标签、投递时间轴。
- C 端 Offer/入职：面试确认、Offer 接受/拒绝、接受后填写银行卡、紧急联系人、学历证明文件地址等资料。
- B 端角色视图：系统管理员、HRBP、部门主管、技术面试官四种前端视图和按钮隔离提示。
- B 端 HC 审批：创建、提交、审批、驳回、取消。
- B 端职位生命周期：创建/编辑职位，开启、暂停、下架、急招置顶。
- B 端简历池：按关键词、技能、学历、最近公司反向搜索简历。
- B 端 Kanban：投递状态看板、拖拽流转、批量初筛/淘汰。
- B 端面试排期：创建面试日程、模拟通知、完成面试。
- B 端 AI 面试副驾：生成探针问题、ECharts 雷达图、提交量化面评。
- B 端 Offer 流程：创建 Offer、提交审批、批准、下发、入职资料审核。
- B 端人才池：保存人才、状态筛选、黑名单操作。
- B 端数据驾驶舱：ECharts 漏斗图、饼图、近 30 天趋势图。
- B 端系统配置：数据字典和组织架构树展示。

## 后端限制需要如实说明

- 后端简历上传接口只允许 PDF/JPG/JPEG/PNG，不支持 Word。前端没有假装支持 Word。
- 后端服务端角色枚举实际是 Admin/HR/Candidate，没有独立的部门主管和技术面试官枚举。前端已做四角色视图和按钮隔离演示，但服务端强校验目前只能到 Admin/HR/Candidate。
- 城市、薪资、职位类别不是后端岗位表的独立字段，前端根据标题、描述、技能做派生筛选，后续如果后端加字段可直接改为真实字段筛选。

## 验证

```powershell
npm run build
```

当前已通过构建，并完成本地浏览器冒烟：C 端页签、B 端页签、Dashboard 和 Kanban 均可打开，无前端运行时错误。
