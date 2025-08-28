# ZOJ 后端项目说明文档

## 项目概述

ZOJ (ZLUOLAN Online Judge) 是一个在线判题系统，类似于 LeetCode、牛客网等在线编程练习平台。该项目基于 Spring Boot 构建，提供了用户管理、题目管理、代码提交、代码判题等核心功能。

## 技术栈

- **后端框架**: Spring Boot 2.7.2
- **数据库**: MySQL
- **ORM 框架**: MyBatis Plus 3.5.2
- **缓存**: Redis (可选)
- **搜索引擎**: Elasticsearch
- **API 文档**: Knife4j (OpenAPI 2)
- **对象存储**: 腾讯云 COS
- **微信集成**: 微信公众号和开放平台支持
- **工具库**: 
  - Hutool 5.8.8 (Java工具库)
  - Apache Commons Lang3
  - Lombok
  - EasyExcel

## 项目结构

```
src/main/java/com/yupi/zoj/
├── MainApplication.java          # 主应用启动类
├── annotation/                   # 自定义注解
├── aop/                          # 面向切面编程相关
├── common/                       # 通用类（返回结果、错误码等）
├── config/                       # 配置类
├── constant/                     # 常量定义
├── controller/                   # 控制器层
├── esdao/                        # Elasticsearch数据访问层
├── exception/                    # 异常处理
├── job/                          # 定时任务
├── judge/                        # 判题模块（核心功能）
├── manager/                      # 通用业务处理层
├── mapper/                       # 数据访问层接口
├── model/                        # 数据模型（entity, dto, vo, enums）
├── service/                      # 业务逻辑层
├── utils/                        # 工具类
└── wxmp/                         # 微信公众号相关
```

## 核心功能模块

### 1. 用户管理模块
- 用户注册、登录、注销
- 用户权限管理（普通用户、管理员）
- 用户信息维护
- 微信公众号集成登录

### 2. 题目管理模块
- 题目发布与维护
- 题目标签分类
- 题目搜索与分页展示
- 题目收藏、点赞功能

### 3. 判题模块（核心）
判题模块是整个系统的核心，负责处理用户提交的代码并进行判题：

#### 3.1 代码沙箱
- **ExampleCodeSandbox**: 示例沙箱（用于测试）
- **RemoteCodeSandbox**: 远程沙箱（实际执行代码）
- **ThirdPartyCodeSandbox**: 第三方沙箱
- **CodeSandboxProxy**: 沙箱代理（增强功能，如日志记录）

#### 3.2 判题策略
- **DefaultJudgeStrategy**: 默认判题策略
- **JavaLanguageJudgeStrategy**: Java语言特定判题策略

#### 3.3 判题流程
1. 用户提交代码
2. 系统异步执行判题逻辑
3. 调用代码沙箱执行代码
4. 根据执行结果进行判题
5. 更新题目统计信息

### 4. 提交记录模块
- 代码提交记录管理
- 提交状态跟踪
- 判题结果展示

## 配置说明

### 数据库配置
项目使用 MySQL 数据库，配置在 `application-dev.yml` 中：
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://192.168.213.128:3306/zoj
    username: root
    password: 123
```

### 代码沙箱配置
```yaml
codesandbox:
  default-type: remote  # 默认使用远程沙箱
  enabled-types:        # 启用的沙箱类型
    - example
    - remote
    - thirdParty
  timeout: 5000         # 超时时间（毫秒）
  max-memory: 128       # 最大内存限制（MB）
  remote:
    base-url: http://192.168.213.128:8080  # 远程沙箱服务地址
```

## 核心实体类

### 用户(User)
- 用户基本信息管理
- 权限控制

### 题目(Question)
- 题目内容、标签、难度等信息
- 判题用例和配置

### 题目提交(QuestionSubmit)
- 用户提交的代码记录
- 判题状态和结果

## API 接口

主要 RESTful API 接口：

### 用户相关
- `POST /user/register` - 用户注册
- `POST /user/login` - 用户登录
- `POST /user/logout` - 用户注销
- `GET /user/get/login` - 获取当前登录用户

### 题目相关
- `POST /question/add` - 创建题目
- `POST /question/update` - 更新题目
- `POST /question/delete` - 删除题目
- `GET /question/get/vo/{id}` - 获取题目详情
- `GET /question/list/page/vo` - 分页获取题目列表

### 题目提交相关
- `POST /question_submit/` - 提交题目
- `GET /question_submit/list/page/vo` - 分页获取提交记录

## 部署说明

1. 配置数据库连接信息
2. 配置远程代码沙箱服务地址
3. 构建项目：`mvn clean package`
4. 运行项目：`java -jar zoj-backend-0.0.1-SNAPSHOT.jar`

## 注意事项

1. 项目使用了循环引用支持，这是为了解决某些业务场景下的依赖问题
2. Redis 和 Elasticsearch 功能默认被禁用，如需使用需要移除配置中的 exclude 项
3. 代码沙箱的安全性需要特别关注，建议在生产环境中使用隔离环境执行用户代码