# API 接口文档（MVP）

## 1. 通用约定
- Base URL：`/api`
- Auth：`Authorization: Bearer <token>`
- 幂等：`Idempotency-Key: <uuid>`（导入、提交、生成等写操作建议带）
- 分页：`page`（从 1 开始）、`pageSize`（默认 20）
- 排序：`sort=field,asc|desc`（可选）
- 通用响应：

```json
{ "code": 0, "message": "ok", "data": { }, "traceId": "..." }
```

通用错误码（建议）：
- 40001 参数错误
- 40101 未登录/令牌无效
- 40301 无权限
- 40401 不存在
- 40901 状态冲突（如已冻结仍修改）

> 字段完整定义见 `openapi/openapi.yaml`。

## 2. 认证与用户
### 2.1 登录
POST /api/auth/login

```json
{ "username": "qs01", "password": "******", "orgId": "..." }
```

Response：
```json
{ "code": 0, "data": { "token": "...", "expiresIn": 3600, "user": { "id": "...", "displayName": "..." } } }
```

### 2.2 当前用户
GET /api/auth/me

## 3. 项目与标段
### 3.1 项目列表
GET /api/projects?page=1&pageSize=20&keyword=xx

### 3.2 项目详情
GET /api/projects/{projectId}

### 3.3 创建项目
POST /api/projects

```json
{ "code": "P-2026-001", "name": "XX综合体", "location": "江西", "ownerUnit": "甲方", "contractorUnit": "总包" }
```

### 3.4 标段列表
GET /api/projects/{projectId}/sections

### 3.5 创建标段
POST /api/projects/{projectId}/sections

```json
{ "code": "S1", "name": "土建一标段" }
```

## 4. 基础库
### 4.1 成本科目
GET /api/master/cost-codes

POST /api/master/cost-codes
```json
{ "code": "A.01", "name": "土建工程", "parentCode": null, "level": 1 }
```

### 4.2 资源
GET /api/master/resources?type=MATERIAL&keyword=水泥&page=1&pageSize=20

POST /api/master/resources
```json
{ "type": "MATERIAL", "code": "MAT-001", "name": "水泥", "spec": "P.O 42.5", "unit": "t" }
```

### 4.3 价格库
POST /api/master/price-books
```json
{ "region": "江西-南昌", "priceMonth": "2026-01", "source": "INFO" }
```

POST /api/master/price-books/{priceBookId}/items/batch
```json
[
  { "resourceId": "...", "unitPriceExclTax": 420.00, "taxRate": 0.13 }
]
```

## 5. 清单与组价
### 5.1 清单版本
POST /api/boq/versions
```json
{ "projectId": "...", "sectionId": "...", "versionNo": "V1", "name": "招标控制价V1", "feeRuleId": "...", "taxRuleId": "..." }
```

GET /api/boq/versions?projectId=...&sectionId=...

### 5.2 清单项
GET /api/boq/versions/{versionId}/items?page=1&pageSize=50&keyword=混凝土

POST /api/boq/versions/{versionId}/items
```json
{ "parentId": null, "itemCode": "010101001", "itemName": "现浇混凝土基础", "unit": "m3", "quantity": 120.50, "costCode": "A.01" }
```

PUT /api/boq/items/{itemId}（仅 DRAFT 状态允许）

### 5.3 组价资源行
POST /api/boq/items/{itemId}/resource-lines
```json
{ "resourceId": "...", "consumeQty": 1.0500, "priceSource": "PRICE_BOOK", "priceRefId": "..." }
```

### 5.4 重新计算汇总
POST /api/boq/versions/{versionId}/recalc

### 5.5 版本对比
GET /api/boq/versions/compare?baseId=...&targetId=...

## 6. 合同
POST /api/contracts
```json
{ "projectId": "...", "sectionId": "...", "contractNo": "HT-2026-001", "name": "土建施工合同", "partyA": "甲方公司", "partyB": "总包公司", "pricingMode": "UNIT_PRICE", "taxIncluded": true, "taxRate": 0.09, "signDate": "2026-01-10" }
```

POST /api/contracts/{contractId}/items/batch
```json
[
  { "refBoqItemId": "...", "itemCode": "010101001", "itemName": "现浇混凝土基础", "unit": "m3", "quantity": 120.5, "unitPriceExclTax": 500.00, "taxRate": 0.09, "costCode": "A.01" }
]
```

## 7. 变更
POST /api/variations
```json
{ "projectId": "...", "sectionId": "...", "contractId": "...", "variationNo": "BG-001", "title": "基础加深", "reason": "设计变更", "type": "DESIGN" }
```

POST /api/variations/{variationId}/items
```json
{ "refContractItemId": "...", "quantityDelta": 10.0, "unitPriceExclTax": 500.0, "taxRate": 0.09, "costCode": "A.01" }
```

POST /api/variations/{variationId}/recalc

## 8. 计量
POST /api/measurements
```json
{ "projectId": "...", "sectionId": "...", "contractId": "...", "periodNo": "2026-01", "startDate": "2026-01-01", "endDate": "2026-01-31" }
```

POST /api/measurements/{measurementId}/lines
```json
{ "refContractItemId": "...", "qtyPeriod": 20.0, "unitPriceExclTax": 500.0, "taxRate": 0.09 }
```

POST /api/measurements/{measurementId}/recalc

## 9. 付款与发票
POST /api/payments/applications
```json
{ "projectId": "...", "contractId": "...", "measurementId": "...", "applyNo": "FK-2026-01", "amountApplyInclTax": 200000.00, "remark": "1月进度款" }
```

POST /api/payments
```json
{ "projectId": "...", "contractId": "...", "paymentApplicationId": "...", "payDate": "2026-02-10", "payee": "总包公司", "bankAccountMasked": "****1234", "amountInclTax": 200000.00 }
```

POST /api/invoices
```json
{ "projectId": "...", "contractId": "...", "invoiceNo": "12345678", "invoiceDate": "2026-02-12", "amountExclTax": 183486.24, "taxAmount": 16513.76, "amountInclTax": 200000.00 }
```

## 10. 附件
POST /api/files/presign
```json
{ "filename": "变更图纸.pdf", "contentType": "application/pdf", "size": 123456 }
```

Response：
```json
{ "code": 0, "data": { "fileId": "...", "uploadUrl": "...", "headers": { } } }
```

POST /api/attachments
```json
{ "bizType": "VARIATION", "bizId": "...", "fileId": "..." }
```

## 11. 审批流
POST /api/workflow/submit
```json
{ "bizType": "BOQ_VERSION", "bizId": "...", "comment": "提交审批" }
```

POST /api/workflow/approve
```json
{ "taskId": "...", "comment": "同意" }
```

POST /api/workflow/reject
```json
{ "taskId": "...", "comment": "请补齐取费依据" }
```

## 12. 审计
GET /api/audit/logs?bizType=MEASUREMENT&bizId=...&page=1&pageSize=50
