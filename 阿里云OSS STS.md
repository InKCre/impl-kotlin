---
title: core
language_tabs:
  - shell: Shell
  - http: HTTP
  - javascript: JavaScript
  - ruby: Ruby
  - python: Python
  - php: PHP
  - java: Java
  - go: Go
toc_footers: []
includes: []
search: true
code_clipboard: true
highlight_theme: darkula
headingLevel: 2
generator: "@tarslib/widdershins v4.0.30"

---

# core



Base URLs:

# Authentication

# thrid-party

<a id="opIdv1-tp-get_aliyun_sts"></a>

## GET 获取阿里云STS

GET /thrid_party/aliyun/sts/{role}

### 请求参数

|名称|位置|类型|必选|说明|
|---|---|---|---|---|
|role|path|string| 是 |none|
|duration|query|integer| 否 |none|

#### 枚举值

|属性|值|
|---|---|
|role|oss_normal_op|

> 返回示例

> 200 Response

```json
{
  "SecurityToken": "string",
  "Expiration": "string",
  "AccessKeySecret": "string",
  "AccessKeyId": "string"
}
```

### 返回结果

|状态码|状态码含义|说明|数据模型|
|---|---|---|---|
|200|[OK](https://tools.ietf.org/html/rfc7231#section-6.3.1)|none|Inline|
|404|[Not Found](https://tools.ietf.org/html/rfc7231#section-6.5.4)|none|Inline|

### 返回数据结构

状态码 **200**

|名称|类型|必选|约束|中文名|说明|
|---|---|---|---|---|---|
|» SecurityToken|string|true|none||none|
|» Expiration|string|true|none||none|
|» AccessKeySecret|string|true|none||none|
|» AccessKeyId|string|true|none||none|

状态码 **404**

|名称|类型|必选|约束|中文名|说明|
|---|---|---|---|---|---|
|» resource|string|false|none|请求的资源|none|
|» errmsg|string|true|none||none|

# 数据模型

