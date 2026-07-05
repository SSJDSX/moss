# Smart Recruit 后端功能交接说明

本文档面向继续开发本项目的同学，重点说明：当前后端已经实现了哪些能力、前端或后续后端开发如何调用、哪些配置必须先处理，以及哪些地方最容易踩坑。

## 1. 当前交付结论

本项目后端已经完成从登录鉴权、简历 OCR/AI 解析、岗位发布、候选人投递、申请流转、面试、Offer、入职、HC、人才库到数据看板的一整套核心业务闭环。

当前交付物包括：

| 文件 | 用途 |
| --- | --- |
| `README.md` | 本地启动说明、环境依赖、数据库导入、OCR/AI 配置、API 调用规则 |
| `smart_recruit_full_2026-06-03.sql` | 当前 MySQL 完整库导出，包含表结构和测试数据 |
| `smart_recruit_backend_postman_collection.json` | Postman Collection，含登录、简历上传解析等接口 |
| `tessdata/chi_sim.traineddata` | 中文 OCR 训练数据 |
| `tessdata/eng.traineddata` | 英文 OCR 训练数据 |
| `API_CONTRACT_SUMMARY.md` | 全量 API 路径、角色权限、参数概要 |
| `API_CONTRACT_SNAPSHOT.json` | 机器可读 API 合同快照 |
| `scripts/*.ps1` | 本地 smoke/regression/contract 验证脚本 |

## 2. 统一调用规则

### 2.1 基础地址

```text
http://localhost:8080
```

### 2.2 登录接口不需要 token

```http
POST /sys/user/login
Content-Type: application/json
```

Body:

```json
{
  "username": "admin",
  "password": "123456"
}
```

返回结果中的 `data` 是 JWT token。

### 2.3 除登录外，所有业务接口都必须带请求头

```http
Authorization: Bearer <token>
```

前端调接口时不要只传 token 字符串，必须带 `Bearer ` 前缀。

### 2.4 统一响应格式

后端接口统一返回 `ResultDTO`：

```json
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```

常见业务/合同状态码：

| code | 含义 |
| ---: | --- |
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未登录、token 缺失、token 无效 |
| 403 | 登录了但角色/权限不足 |
| 404 | 数据不存在 |
| 409 | 业务状态冲突，例如重复投递、重复 Offer |
| 503 | AI/OCR 上游不可用或 DeepSeek 调用失败 |

## 3. 测试账号

导入 `smart_recruit_full_2026-06-03.sql` 后可直接使用：

| 角色 | 用户名 | 密码 | 典型用途 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `123456` | 所有后台管理、审批、合同验证 |
| HR | `hr_lead` | `123456` | 岗位、申请、面试、Offer、人才库 |
| 候选人 | `candidate_zhang` | `123456` | 简历、投递、Offer 确认、入职 |
| 候选人 | `candidate_li` | `123456` | 备用候选人测试 |
| 面试官 | `interviewer_wang` | `123456` | 面试确认、面试相关读写 |

## 4. 已实现功能清单

### 4.1 登录、鉴权与权限控制

已实现：

- `POST /sys/user/login`
- `GET /sys/user/info`
- JWT 生成与解析
- token 写入 Redis，key 格式为 `login_token:<userId>`
- `AuthInterceptor` 对业务接口做统一鉴权
- `PermissionGuard` 做角色权限判断
- `RoleType` 区分 Admin、HR、Candidate 等角色
- 统一错误码和异常处理：`ApiErrorCode`、`BizException`、`GlobalExceptionHandler`

开发依赖点：

- 前端登录后保存返回的 `data` token。
- 业务请求统一加 `Authorization: Bearer <token>`。
- Redis 没启动时登录后 token 存储会失败，所以 Redis 必须后台运行。

### 4.2 简历 OCR + AI 解析

核心接口：

```http
POST /sys/resume/uploadAndParse
```

Headers:

```http
Authorization: Bearer <token>
```

Body:

```text
multipart/form-data
file: PDF/JPG/JPEG/PNG
```

已实现能力：

- 支持 PDF/JPG/JPEG/PNG 简历上传。
- 使用 Tess4J/Tesseract 做 OCR 文本提取。
- 使用 DeepSeek 对简历文本做结构化解析。
- 保存解析后的 `aiParsedJson`、`coreSkills`、原始文件路径等字段到 `cv_resume`。
- 文件为空、文件名非法、文件类型不支持、OCR 未提取到有效文本都会返回明确错误。

相关接口：

| 接口 | 用途 |
| --- | --- |
| `POST /sys/resume/uploadAndParse` | 上传并解析简历 |
| `POST /sys/resume/matchScore` | 简历和岗位匹配评分 |
| `GET /sys/resume/matchHistory` | 查询某份简历的匹配历史 |
| `GET /sys/resume/myList` | 当前用户自己的简历列表 |
| `GET /sys/resume/poolSearch` | HR/Admin 搜索简历池 |

配置重点：

```properties
resume.ocr.tessdata-path=本机 tessdata 绝对路径
resume.ocr.language=chi_sim+eng
ai.deepseek.api-key=自己的 DeepSeek key
```

必须注意：

- `tessdata/chi_sim.traineddata` 和 `tessdata/eng.traineddata` 已经打包进项目。
- 每个同学都要把 `resume.ocr.tessdata-path` 改成自己电脑上的绝对路径。
- DeepSeek key 没填时，涉及 AI 的接口无法正常完成。

### 4.3 岗位管理

核心接口前缀：

```text
/sys/job
```

已实现：

- 创建岗位：`POST /sys/job/create`
- 更新岗位：`POST /sys/job/update/{id}`
- 删除岗位：`POST /sys/job/delete/{id}`
- 岗位详情：`GET /sys/job/detail/{id}`
- 岗位列表：`GET /sys/job/list`
- 修改岗位状态：`POST /sys/job/changeStatus/{id}`
- 标记紧急岗位：`POST /sys/job/markUrgent/{id}`
- 岗位匹配 Top 简历：`GET /sys/job/matchTop/{jobPostId}`

业务点：

- HR/Admin 可以维护岗位。
- 候选人侧不会看到暂停状态的岗位。
- 已验证暂停岗位在 HR 列表可见，但候选人列表不可见。

### 4.4 候选人职位浏览与快速投递

核心接口前缀：

```text
/sys/candidate
```

已实现：

- 候选人岗位列表：`GET /sys/candidate/jobs`
- 候选人岗位详情：`GET /sys/candidate/jobDetail/{jobPostId}`
- 推荐岗位：`GET /sys/candidate/recommendJobs`
- 快速投递：`POST /sys/candidate/quickApply`

快速投递 Body 示例：

```json
{
  "jobPostId": 3,
  "resumeId": 1,
  "remark": "投递备注"
}
```

业务点：

- 重复投递同一岗位会返回 `409`。
- 已有 smoke 脚本专门验证 quick apply duplicate `409`。

### 4.5 申请流转

核心接口前缀：

```text
/sys/application
```

已实现：

- 普通申请：`POST /sys/application/apply`
- 我的申请：`GET /sys/application/myList`
- 看板：`GET /sys/application/kanban`
- 单个状态流转：`POST /sys/application/move`
- 批量状态流转：`POST /sys/application/batchMove`
- 时间线：`GET /sys/application/timeline/{applicationId}`
- AI 协作建议：`POST /sys/application/generateCopilot`

业务点：

- 申请状态使用统一状态枚举。
- 状态流转会写入申请日志。
- 看板、时间线、我的申请都已做 smoke 验证。

### 4.6 面试评价与面试排期

核心接口前缀：

```text
/sys/interview
```

已实现面试评价：

- `POST /sys/interview/evaluate`
- `GET /sys/interview/detail/{applicationId}`
- `GET /sys/interview/list`

已实现面试排期：

- 创建排期：`POST /sys/interview/schedule/create`
- 更新排期：`POST /sys/interview/schedule/update/{scheduleId}`
- 取消排期：`POST /sys/interview/schedule/cancel/{scheduleId}`
- 候选人/面试官确认：`POST /sys/interview/schedule/confirm/{scheduleId}`
- 完成面试：`POST /sys/interview/schedule/complete/{scheduleId}`
- 通知候选人/面试官：`POST /sys/interview/schedule/notify/{scheduleId}`
- 排期详情：`GET /sys/interview/schedule/detail/{scheduleId}`
- 我的排期：`GET /sys/interview/schedule/myList`
- 排期列表：`GET /sys/interview/schedule/list`
- 即将开始提醒：`POST /sys/interview/schedule/remindUpcoming`
- 待确认提醒：`POST /sys/interview/schedule/remindPendingConfirm`
- 日历文件：`GET /sys/interview/schedule/calendar/{scheduleId}`

业务点：

- 面试评价会保存技术、沟通、潜力等评分。
- 已验证评价写入后可以从 detail/list 读回。
- 面试排期支持通知、候选人确认、面试官确认、完成。
- 日历接口会返回 ICS 内容。

### 4.7 Offer 流程

核心接口前缀：

```text
/sys/offer
```

已实现：

- 创建 Offer：`POST /sys/offer/create`
- 提交审批：`POST /sys/offer/submit/{offerId}`
- 审批通过：`POST /sys/offer/approve/{offerId}`
- 审批拒绝：`POST /sys/offer/reject/{offerId}`
- 发放 Offer：`POST /sys/offer/issue/{offerId}`
- 候选人确认：`POST /sys/offer/candidateConfirm/{offerId}`
- Offer 详情：`GET /sys/offer/detail/{offerId}`
- 我的 Offer：`GET /sys/offer/myList`
- Offer 列表：`GET /sys/offer/list`

业务点：

- Offer 状态机已串通：创建、提交、审批、发放、候选人确认。
- 重复创建/重复状态操作会返回业务冲突，例如 `409`。
- 已有 idempotency smoke 验证重复 Offer 行为。

### 4.8 入职管理

核心接口前缀：

```text
/sys/onboarding
```

已实现：

- 候选人提交入职资料：`POST /sys/onboarding/submit/{offerId}`
- 审核通过：`POST /sys/onboarding/verify/{onboardingId}`
- 审核拒绝：`POST /sys/onboarding/reject/{onboardingId}`
- 入职详情：`GET /sys/onboarding/detail/{onboardingId}`
- 按 Offer 查询详情：`GET /sys/onboarding/detailByOffer/{offerId}`
- 我的入职资料：`GET /sys/onboarding/myList`
- 入职列表：`GET /sys/onboarding/list`

业务点：

- 候选人接受 Offer 后可以提交入职资料。
- HR/Admin 可以审核。
- 已验证 submit -> verify -> detail 的读写链路。

### 4.9 HC 编制申请与审批

核心接口前缀：

```text
/sys/hc
```

已实现：

- 创建 HC：`POST /sys/hc/create`
- 更新 HC：`POST /sys/hc/update/{requestId}`
- 提交审批：`POST /sys/hc/submit/{requestId}`
- 审批通过：`POST /sys/hc/approve/{requestId}`
- 审批拒绝：`POST /sys/hc/reject/{requestId}`
- 撤销：`POST /sys/hc/cancel/{requestId}`
- 详情：`GET /sys/hc/detail/{requestId}`
- 我的 HC：`GET /sys/hc/myList`
- HC 列表：`GET /sys/hc/list`

业务点：

- 支持 manager -> HRBP 两级审批。
- 已验证最终状态可到 `APPROVED`。

### 4.10 人才库

核心接口前缀：

```text
/sys/talent
```

已实现：

- 加入/更新人才库：`POST /sys/talent/upsert`
- 移动状态：`POST /sys/talent/moveStatus/{poolId}`
- 加入黑名单：`POST /sys/talent/blacklist/{poolId}`
- 移出黑名单：`POST /sys/talent/removeBlacklist/{poolId}`
- 详情：`GET /sys/talent/detail/{poolId}`
- 列表：`GET /sys/talent/list`

业务点：

- 支持储备、沟通中、黑名单等状态。
- 已验证 blacklist/removeBlacklist/detail/list 一致性。

### 4.11 字典与部门

字典接口前缀：

```text
/sys/dict
```

部门接口前缀：

```text
/sys/department
```

已实现：

- 字典 items/create/update/delete/refresh
- 部门 create/update/delete/list/tree

业务点：

- 字典用于维护岗位、生命周期等通用选项。
- 部门树可给岗位、HC 等模块复用。

### 4.12 数据看板

核心接口前缀：

```text
/sys/dashboard
```

已实现：

- `GET /sys/dashboard/summary`
- `GET /sys/dashboard/interviewStats`
- `GET /sys/dashboard/jobFunnel`
- `GET /sys/dashboard/conversionMetrics`
- `GET /sys/dashboard/interviewerLeaderboard`
- `GET /sys/dashboard/interviewerScoreDispersion`
- `GET /sys/dashboard/jobOfferConversionRanking`
- `GET /sys/dashboard/offerQualitySummary`
- `GET /sys/dashboard/applicationAgingBuckets`

业务点：

- HR/Admin 可以直接拿这些接口做首页数据面板。
- dashboard smoke 已验证所有 endpoint code 都返回 `200`。

## 5. 本地启动步骤

### 5.1 必备依赖

- JDK 17
- MySQL 8.x
- Redis，必须后台开启
- DeepSeek API key
- OCR tessdata 绝对路径

### 5.2 导入数据库

在项目根目录执行：

```powershell
cmd /c "mysql -uroot -p < smart_recruit_full_2026-06-03.sql"
```

然后按自己电脑修改：

```properties
spring.datasource.username=root
spring.datasource.password=自己的 MySQL 密码
```

### 5.3 配置 OCR

必须修改：

```properties
resume.ocr.tessdata-path=自己的绝对路径/tessdata
```

示例：

```properties
resume.ocr.tessdata-path=D:/bigdata/smart-recruit/tessdata
```

### 5.4 配置 AI key

推荐使用环境变量：

```powershell
$env:DEEPSEEK_API_KEY="your_deepseek_key"
```

也可以直接写入：

```properties
ai.deepseek.api-key=your_deepseek_key
```

### 5.5 启动

```powershell
cmd /c mvnw.cmd -q -DskipTests compile
cmd /c mvnw.cmd spring-boot:run
```

## 6. 前端建议开发顺序

建议前端按以下顺序联调：

1. 登录：`POST /sys/user/login`
2. 用户信息：`GET /sys/user/info`
3. 候选人岗位列表：`GET /sys/candidate/jobs`
4. 简历上传解析：`POST /sys/resume/uploadAndParse`
5. 快速投递：`POST /sys/candidate/quickApply`
6. HR 申请看板：`GET /sys/application/kanban`
7. 申请流转：`POST /sys/application/move`
8. 面试排期：`POST /sys/interview/schedule/create`
9. 面试评价：`POST /sys/interview/evaluate`
10. Offer 流程：`/sys/offer/*`
11. 入职流程：`/sys/onboarding/*`
12. 人才库：`/sys/talent/*`
13. Dashboard：`/sys/dashboard/*`

## 7. 后端验证脚本

常用 smoke：

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backend-process-guard-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/post-seed-readiness-bundle-smoke.ps1 -ApplySeed 1
powershell -ExecutionPolicy Bypass -File scripts/quick-apply-duplicate-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/interview-evaluation-smoke.ps1
powershell -ExecutionPolicy Bypass -File scripts/full-regression-with-contract-smoke.ps1 -IncludeNegativeContract 1
```

接口合同：

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-matrix.ps1
powershell -ExecutionPolicy Bypass -File scripts/generate-api-contract-summary.ps1
powershell -ExecutionPolicy Bypass -File scripts/contract-snapshot-review-smoke.ps1
```

## 8. 已知注意点

- 当前项目目录没有前端工程，浏览器 UI 自动化一直处于缺 `FrontendUrl` 的阻塞态。
- 后端 API、数据库、合同、业务 smoke 都已经验证过。
- Redis 不开会影响登录 token。
- OCR 路径必须是绝对路径。
- DeepSeek key 必须由每个同学自己配置，不能共用提交里的真实密钥。
- 简历上传字段名必须叫 `file`。
- 除 `/sys/user/login` 外，业务接口必须带 `Authorization: Bearer <token>`。

## 9. 继续开发建议

- 前端开发优先导入 `smart_recruit_backend_postman_collection.json`，先跑登录拿 token。
- 新增后端接口后同步更新 `API_CONTRACT_SUMMARY.md` 或重新跑合同生成脚本。
- 新增业务状态时要同步更新枚举、service 状态机、smoke 脚本和前端按钮状态。
- 如果 AI/OCR 失败，先排查 `resume.ocr.tessdata-path` 和 `ai.deepseek.api-key`，再看业务代码。
- 如果接口返回 401，先确认 header 是完整的 `Authorization: Bearer <token>`。
