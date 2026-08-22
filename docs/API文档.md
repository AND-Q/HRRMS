# HRRMS 系统 API 文档

## 基础信息

- **网关地址**: `http://localhost:8081`
- **API前缀**: `/api`
- **认证方式**: 登录后在请求头携带 `Authorization: Bearer <token>`
- **用户标识**: 由网关校验 token 后注入可信 `X-User-Id` / `X-User-Type`，客户端不要手动传递
- **响应格式**: 统一JSON格式

### 微服务端口分配

| 服务名称 | 端口 | 网关路由 | 描述 |
|---------|------|----------|------|
| hrrms-gateway | 8081 | - | 网关服务 |
| hrrms-user | 9001 | `/api/users/**`, `/api/auth/**` | 用户服务 |
| hrrms-job | 9002 | `/api/jobs/**` | 职位服务 |
| hrrms-resume | 9003 | `/api/resumes/**` | 简历服务 |
| hrrms-interview | 9004 | `/api/interviews/**` | 面试服务 |
| hrrms-hire | 9005 | `/api/offers/**` | 录用服务 |
| hrrms-statistics | 9006 | `/api/statistics/**` | 统计服务 |
| hrrms-application | 9007 | `/api/applications/**` | 申请服务 |

### 统一响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1704614400000
}
```

**字段说明：**
- `code`: 响应状态码（200=成功，500=失败，其他见错误码表）
- `message`: 响应消息
- `data`: 响应数据（可为null）
- `timestamp`: 时间戳（毫秒）

---

## 1. 用户服务 API (hrrms-user)

**服务信息**:
- 服务端口: 9001
- 网关路由: `/api/users/**`, `/api/auth/**`

### 1.1 认证相关 API

#### 1.1.1 用户注册
- **URL**: `POST /api/auth/register`
- **描述**: 用户注册（应聘者自己注册）
- **权限**: 无需权限
- **请求体** (RegisterRequest):
```json
{
  "username": "testuser2025",
  "password": "123456",
  "name": "TestUser2025",
  "email": "testuser2025@example.com",
  "phone": "13800000000"
}
```
- **字段验证**:
  - `username`: 必填，用户名不能为空
  - `password`: 必填，密码不能为空
  - `name`: 必填，姓名不能为空
  - `email`: 必填，邮箱格式验证
  - `phone`: 必填，手机号格式验证
- **响应**: 用户信息对象

#### 1.1.2 用户登录
- **URL**: `POST /api/auth/login`
- **描述**: 用户登录验证
- **权限**: 无需权限
- **请求体** (LoginRequest):
```json
{
  "username": "testuser2025",
  "password": "123456"
}
```
- **响应**: 用户信息对象

#### 1.1.3 获取当前用户信息
- **URL**: `GET /api/auth/info`
- **描述**: 获取当前登录用户信息
- **权限**: 需要登录
- **请求头**: `Authorization: Bearer <token>`
- **响应**: 用户信息对象

#### 1.1.4 用户登出
- **URL**: `POST /api/auth/logout`
- **描述**: 用户登出（主要由前端处理）
- **权限**: 无需权限
- **响应**: 操作成功信息

### 1.2 用户管理 API

#### 1.2.1 分页查询用户列表
- **URL**: `GET /api/users`
- **描述**: 分页查询用户列表
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `keyword`: 搜索关键词（可选）
- **响应**: 分页用户列表

#### 1.2.2 获取用户详情
- **URL**: `GET /api/users/{id}`
- **描述**: 根据ID获取用户详情
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 用户详细信息

#### 1.2.3 创建用户
- **URL**: `POST /api/users`
- **描述**: 创建新用户（HR创建）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**: 用户信息对象
- **响应**: 创建的用户信息

#### 1.2.4 更新用户信息
- **URL**: `PUT /api/users/{id}`
- **描述**: 更新用户信息
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**: 用户信息对象
- **响应**: 更新后的用户信息

#### 1.2.5 删除用户
- **URL**: `DELETE /api/users/{id}`
- **描述**: 删除用户（软删除）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 删除结果

#### 1.2.6 重置用户密码
- **URL**: `PUT /api/users/{id}/reset-password`
- **描述**: 重置用户密码并生成随机临时密码
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 随机临时密码

#### 1.2.7 获取HR用户列表
- **URL**: `GET /api/users/hr-list`
- **描述**: 获取所有HR用户列表（用于下拉选择）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: HR用户列表

#### 1.2.8 获取应聘者列表
- **URL**: `GET /api/users/candidates`
- **描述**: 分页查询应聘者列表（用于HR上传简历时选择关联的应聘者）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `name`: 应聘者姓名（可选）
  - `phone`: 应聘者电话（可选）
- **响应**: 分页应聘者列表

---

## 2. 职位服务 API (hrrms-job)

**服务信息**:
- 服务端口: 9002
- 网关路由: `/api/jobs/**`

### 2.1 职位管理 API

#### 2.1.1 分页查询职位列表
- **URL**: `GET /api/jobs`
- **描述**: 分页查询职位列表
- **权限**: HR管理员和应聘者都可访问
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `jobTitle`: 职位标题（可选）
  - `departmentName`: 部门名称（可选）
  - `workLocation`: 工作地点（可选）
  - `status`: 职位状态（可选）
- **响应**: 分页职位列表

#### 2.1.2 获取职位详情
- **URL**: `GET /api/jobs/{id}`
- **描述**: 根据ID获取职位详情
- **权限**: HR管理员和应聘者都可访问
- **响应**: 职位详细信息

#### 2.1.3 创建职位
- **URL**: `POST /api/jobs`
- **描述**: 创建新职位
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求头**: 由网关根据 Bearer token 注入，客户端无需传递
- **请求体** (JobCreateRequest):
```json
{
  "jobTitle": "Java开发工程师",
  "departmentName": "技术部",
  "jobResponsibilities": "负责Java后端开发",
  "jobRequirements": "3年以上Java开发经验",
  "workLocation": "北京",
  "salaryMin": 15000,
  "salaryMax": 25000,
  "recruitmentCount": 2
}
```
- **响应**: 创建的职位信息

#### 2.1.4 更新职位信息
- **URL**: `PUT /api/jobs/{id}`
- **描述**: 更新职位信息
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**: 职位信息对象
- **响应**: 更新后的职位信息

#### 2.1.5 更新职位状态
- **URL**: `PUT /api/jobs/{id}/status`
- **描述**: 更新职位状态
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**:
```json
{
  "status": 2
}
```
- **状态说明**: 1=草稿, 2=已发布, 3=已关闭
- **响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": {
    "id": 1,
    "jobTitle": "Java开发工程师",
    "departmentName": "技术部",
    "status": 2,
    "salaryMin": 15000,
    "salaryMax": 25000,
    "workLocation": "北京",
    "jobDescription": "负责Java后端开发工作",
    "requirements": "3年以上Java开发经验",
    "hrId": 1,
    "hrName": "张HR",
    "createTime": "2025-01-10 09:00:00",
    "updateTime": "2025-01-15 14:30:00"
  },
  "timestamp": 1704614400000
}
```

#### 2.1.6 删除职位
- **URL**: `DELETE /api/jobs/{id}`
- **描述**: 删除职位（硬删除）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 删除结果

#### 2.1.7 申请职位
- **URL**: `POST /api/jobs/{id}/apply`
- **描述**: 应聘者申请职位
- **权限**: 应聘者（Bearer token 中 userType=1）
- **请求头**: 由网关根据 Bearer token 注入，客户端无需传递
- **响应**: 申请结果

#### 2.1.8 获取所有职位
- **URL**: `GET /api/jobs/all`
- **描述**: 获取所有职位（供统计服务调用）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 所有职位列表

---

## 3. 简历服务 API (hrrms-resume)

**服务信息**:
- 服务端口: 9003
- 网关路由: `/api/resumes/**`

### 3.1 简历管理 API

#### 3.1.1 分页查询简历列表
- **URL**: `GET /api/resumes`
- **描述**: 分页查询简历列表
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `candidateName`: 应聘者姓名（可选）
  - `phone`: 联系电话（可选）
  - `jobId`: 申请职位ID（可选）
  - `parseStatus`: 解析状态（可选）
- **响应**: 分页简历列表

#### 3.1.2 获取简历详情
- **URL**: `GET /api/resumes/{id}`
- **描述**: 根据ID获取简历详情
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 简历详细信息

#### 3.1.3 上传简历文件
- **URL**: `POST /api/resumes/upload`
- **描述**: 上传简历文件（PDF、Word）
- **权限**: HR管理员和应聘者都可访问
- **请求类型**: `multipart/form-data`
- **请求参数**:
  - `file`: 简历文件
  - `candidateId`: 应聘者ID（可选，HR上传时需要）
  - `jobId`: 申请职位ID（可选）
- **响应**: 上传结果

#### 3.1.4 解析简历
- **URL**: `POST /api/resumes/{id}/parse`
- **描述**: 使用AI解析简历内容
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 解析结果

#### 3.1.5 更新简历信息
- **URL**: `PUT /api/resumes/{id}`
- **描述**: 更新简历信息
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**: 简历信息对象
- **响应**: 更新后的简历信息

#### 3.1.6 删除简历
- **URL**: `DELETE /api/resumes/{id}`
- **描述**: 删除简历记录
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 删除结果

#### 3.1.7 下载简历文件
- **URL**: `GET /api/resumes/{id}/download`
- **描述**: 下载简历文件
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 文件内容（二进制流）

#### 3.1.8 获取所有简历
- **URL**: `GET /api/resumes/all`
- **描述**: 获取所有简历（供统计服务调用）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 所有简历列表

---

## 4. 面试服务 API (hrrms-interview)

**服务信息**:
- 服务端口: 9004
- 网关路由: `/api/interviews/**`

### 4.1 面试管理 API

#### 4.1.1 分页查询面试列表
- **URL**: `GET /api/interviews`
- **描述**: 分页查询面试列表
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `candidateName`: 应聘者姓名（可选）
  - `jobTitle`: 职位标题（可选）
  - `interviewStatus`: 面试状态（可选）
  - `interviewResult`: 面试结果（可选）
- **响应**: 分页面试列表

#### 4.1.2 获取面试详情
- **URL**: `GET /api/interviews/{id}`
- **描述**: 根据ID获取面试详情
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 面试详细信息

#### 4.1.3 创建面试记录
- **URL**: `POST /api/interviews`
- **描述**: 创建面试记录
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体** (InterviewCreateRequest):
```json
{
  "resumeId": 1,
  "positionId": 1,
  "interviewerId": 1,
  "interviewTime": "2025-07-10T14:00:00",
  "interviewLocation": "会议室A"
}
```
- **响应**: 创建的面试信息

#### 4.1.4 更新面试记录
- **URL**: `PUT /api/interviews/{id}`
- **描述**: 更新面试记录
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体**: 面试信息对象
- **响应**: 更新后的面试信息

#### 4.1.5 获取HR用户列表
- **URL**: `GET /api/interviews/hr-users`
- **描述**: 获取HR用户列表（用于面试官选择）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: HR用户选项列表

#### 4.1.6 根据简历ID获取面试记录
- **URL**: `GET /api/interviews/by-resume/{resumeId}`
- **描述**: 根据简历ID获取面试记录（供其他服务调用）
- **权限**: 无需权限（内部服务调用）
- **响应**: 面试记录列表

#### 4.1.7 删除面试记录
- **URL**: `DELETE /api/interviews/{id}`
- **描述**: 删除面试记录
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 删除结果

#### 4.1.8 获取所有面试记录
- **URL**: `GET /api/interviews/all`
- **描述**: 获取所有面试记录（供统计服务调用）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 所有面试记录列表

---

## 5. 录用服务 API (hrrms-hire)

**服务信息**:
- 服务端口: 9005
- 网关路由: `/api/offers/**`

**状态码说明**:
- **录用状态 (offerStatus)**: 0=待确认, 1=已接受, 2=已拒绝
- **合同签署状态 (contractSigned)**: 0=未签署, 1=已签署
- **入职材料提交状态 (documentsSubmitted)**: 0=未提交, 1=已提交

### 5.1 录用管理 API

#### 5.1.1 分页查询录用列表
- **URL**: `GET /api/offers`
- **描述**: 分页查询录用列表
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**:
  - `pageNum`: 页码（默认1）
  - `pageSize`: 页大小（默认10）
  - `candidateName`: 应聘者姓名（可选）
  - `jobTitle`: 职位标题（可选）
  - `offerStatus`: 录用状态（可选）
- **响应**: 分页录用列表

#### 5.1.2 获取录用详情
- **URL**: `GET /api/offers/{id}`
- **描述**: 根据ID获取录用详情
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 录用详细信息

#### 5.1.3 创建录用记录
- **URL**: `POST /api/offers`
- **描述**: 创建录用记录
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求头**: `Authorization: Bearer <token>`
- **请求体** (OfferCreateRequest):
```json
{
  "offerId": 1,
  "idCard": "110101199001011234",
  "salary": 15000.00,
  "startDate": "2025-08-01"
}
```
- **字段说明**:
  - `offerId`: 面试ID（必填，注意字段名容易混淆，实际是面试ID不是录用ID）
  - `idCard`: 身份证号码（必填，格式验证）
  - `salary`: 录用薪资（必填，必须大于0）
  - `startDate`: 入职日期（必填，必须是未来日期）
- **字段验证**:
  - `offerId`: @NotNull
  - `idCard`: @NotBlank + @Pattern（身份证格式）
  - `salary`: @NotNull + @DecimalMin(0.01)
  - `startDate`: @NotNull + @Future
- **响应**: 创建的录用记录ID

#### 5.1.4 更新录用记录
- **URL**: `PUT /api/offers`
- **描述**: 更新录用记录信息
- **权限**: HR管理员（Bearer token 中 userType=0）
- **请求体** (OfferUpdateRequest):
```json
{
  "id": 1,
  "idCard": "110101199001011234",
  "salary": 16000.00,
  "startDate": "2025-08-15",
  "offerStatus": 1,
  "contractSigned": 1,
  "documentsSubmitted": 0
}
```
- **响应**: 更新结果

#### 5.1.5 删除录用记录
- **URL**: `DELETE /api/offers/{id}`
- **描述**: 删除录用记录（硬删除）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 删除结果

#### 5.1.6 更新录用状态
- **URL**: `PUT /api/offers/{id}/status`
- **描述**: 更新录用状态（HR和应聘者共用）
- **权限**: HR管理员和应聘者都可访问
- **查询参数**: `status` - 录用状态 (0=待确认, 1=已接受, 2=已拒绝)
- **请求示例**: `PUT /api/offers/1/status?status=1`
- **响应**: 更新结果

#### 5.1.7 更新合同签署状态
- **URL**: `PUT /api/offers/{id}/contract`
- **描述**: 更新合同签署状态
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**: `status` - 合同签署状态 (0=未签署, 1=已签署)
- **请求示例**: `PUT /api/offers/1/contract?status=1`
- **响应**: 更新结果

#### 5.1.8 更新入职材料提交状态
- **URL**: `PUT /api/offers/{id}/documents`
- **描述**: 更新入职材料提交状态
- **权限**: HR管理员（Bearer token 中 userType=0）
- **查询参数**: `status` - 入职材料提交状态 (0=未提交, 1=已提交)
- **请求示例**: `PUT /api/offers/1/documents?status=1`
- **响应**: 更新结果

#### 5.1.9 获取所有录用记录
- **URL**: `GET /api/offers/all`
- **描述**: 获取所有录用记录（供统计服务调用）
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应**: 所有录用记录列表

---

## 6. 统计服务 API (hrrms-statistics)

**服务信息**:
- 服务端口: 9006
- 网关路由: `/api/statistics/**`

### 6.1 统计报表 API

#### 6.1.1 获取招聘进度统计
- **URL**: `GET /api/statistics/recruitment-progress`
- **描述**: 获取招聘进度统计数据
- **权限**: HR管理员（Bearer token 中 userType=0）
- **响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "jobStatistics": [
      {
        "jobId": 1,
        "jobTitle": "Java开发工程师",
        "departmentName": "技术部",
        "resumeCount": 10,
        "interviewCount": 5,
        "offerCount": 2
      }
    ]
  },
  "timestamp": 1704614400000
}
```

---

## 7. 申请服务 API (hrrms-application)

**服务信息**:
- 服务端口: 9007
- 网关路由: `/api/applications/**`

### 7.1 申请管理 API

#### 7.1.1 获取申请列表
- **URL**: `GET /api/applications`
- **描述**: 获取申请列表（应聘者查看自己的申请状态）
- **权限**: 应聘者（Bearer token 中 userType=1）
- **请求头**: 由网关根据 Bearer token 注入，客户端无需传递
- **响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "resumeId": 1,
      "candidateId": 2,
      "candidateName": "张三",
      "positionId": 1,
      "positionTitle": "Java开发工程师",
      "departmentName": "技术部",
      "applicationStatus": "已申请",
      "interviewTime": "2025-01-15 14:00:00",
      "interviewResult": 1,
      "salary": 15000,
      "offerStatus": 0,
      "contractSigned": 0,
      "documentsSubmitted": 0,
      "createTime": "2025-01-10 09:00:00",
      "updateTime": "2025-01-15 16:00:00"
    }
  ],
  "timestamp": 1704614400000
}
```

#### 7.1.2 更新录用状态（申请服务）
- **URL**: `PUT /api/applications/offers/{id}/status`
- **描述**: 更新录用状态（应聘者接受/拒绝录用）
- **权限**: 应聘者（Bearer token 中 userType=1）
- **请求头**: 由网关根据 Bearer token 注入，客户端无需传递
- **查询参数**: `status` - 录用状态 (1=已接受, 2=已拒绝)
- **请求示例**: `PUT /api/applications/offers/1/status?status=1`
- **响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null,
  "timestamp": 1704614400000
}
```

**注意**: 申请服务中的OfferController实际路径为 `/api/applications/offers/**`，与录用服务的 `/api/offers/**` 不同。

---

## 8. 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权访问 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 9. 测试说明

### 9.1 权限说明
- 客户端通过 `Authorization: Bearer <token>` 访问受保护接口
- 网关验证 token 后向下游服务注入可信 `X-User-Type` / `X-User-Id`
- `userType=0` 为 HR 管理员，`userType=1` 为应聘者

### 9.2 测试工具推荐
- **Postman**: 图形化API测试工具
- **curl**: 命令行测试工具
- **前端页面**: 通过浏览器直接测试

### 9.3 示例测试命令

#### 基础查询测试
```bash
# 登录后保存 token
TOKEN="登录接口返回的token"

# 获取用户列表
curl -X GET "http://localhost:8081/api/users" -H "Authorization: Bearer $TOKEN"

# 获取岗位列表
curl -X GET "http://localhost:8081/api/jobs" -H "Authorization: Bearer $TOKEN"

# 获取简历列表
curl -X GET "http://localhost:8081/api/resumes?pageNum=1&pageSize=10" -H "Authorization: Bearer $TOKEN"

# 获取面试列表
curl -X GET "http://localhost:8081/api/interviews" -H "Authorization: Bearer $TOKEN"

# 获取录用列表
curl -X GET "http://localhost:8081/api/offers" -H "Authorization: Bearer $TOKEN"

# 获取统计数据
curl -X GET "http://localhost:8081/api/statistics/recruitment-progress" -H "Authorization: Bearer $TOKEN"

# 获取申请列表（应聘者）
curl -X GET "http://localhost:8081/api/applications" -H "Authorization: Bearer $TOKEN"
```

#### 创建数据测试
```bash
# 用户注册
curl -X POST "http://localhost:8081/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "name": "测试用户",
    "email": "test@example.com",
    "phone": "13800000000"
  }'

# 用户登录
curl -X POST "http://localhost:8081/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'

# 创建岗位
curl -X POST "http://localhost:8081/api/jobs" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "jobTitle": "Java开发工程师",
    "departmentName": "技术部",
    "jobResponsibilities": "负责Java后端开发",
    "jobRequirements": "3年以上Java开发经验",
    "workLocation": "北京",
    "salaryMin": 15000,
    "salaryMax": 25000,
    "recruitmentCount": 2
  }'

# 上传简历文件
curl -X POST "http://localhost:8081/api/resumes/upload" \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@resume.pdf"
```

#### 状态更新测试
```bash
# 更新岗位状态
curl -X PUT "http://localhost:8081/api/jobs/1/status" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"status": 2}'

# 更新录用状态
curl -X PUT "http://localhost:8081/api/offers/1/status?status=1" \
  -H "Authorization: Bearer $TOKEN"

# 应聘者接受录用
curl -X PUT "http://localhost:8081/api/applications/offers/1/status?status=1" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 10. 注意事项

1. **权限控制**: 严格按照API文档中的权限要求进行访问控制
2. **参数验证**: 所有请求参数都会进行严格验证
3. **文件上传**: 简历文件支持PDF、Word格式，最大10MB
4. **分页查询**: 默认页大小为10，最大不超过100
5. **状态管理**: 各种状态值都有严格的取值范围
6. **数据一致性**: 通过微服务间调用保证数据一致性
7. **错误处理**: 统一的错误响应格式和错误码

---

**文档版本**: v1.0.0
**更新时间**: 2025-07-07
**作者**: Zhengyang
