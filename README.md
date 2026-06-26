# 社区门诊预约挂号系统

基于 Spring Boot 3 + MyBatis Plus + Redis + RabbitMQ 的医疗预约挂号系统。

## 技术栈

| 层次 | 技术 | 
|------|------|
| 框架 | Spring Boot 3.2.x |
| 持久层 | MyBatis Plus 3.5.5 |
| 数据库 | MySQL 8.0+ |
| 缓存 | Redis (Lettuce) |
| 消息队列 | RabbitMQ |
| 认证 | JWT (jjwt 0.12.x) |
| 文档 | Knife4j (SpringDoc OpenAPI) |
| 构建 | Maven 3.8+ |

## 功能模块

- **用户管理** — 注册、登录、JWT 认证鉴权
- **科室管理** — 科室的 CRUD（管理员）
- **医生管理** — 医生信息管理（管理员）
- **排班管理** — 医生排班，基于乐观锁防超卖
- **预约挂号** — 患者预约，Redis 分布式锁 + 乐观锁双重保障防重复
- **就诊记录** — 医生填写病历
- **定时任务** — 自动取消超时未就诊的预约

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis
- RabbitMQ (可选，不配置也能运行)

### 2. 数据库初始化

```sql
-- 执行 SQL 脚本创建数据库和表
source src/main/resources/sql/init.sql
```

### 3. 配置

复制模板文件，并填入环境变量：

```bash
# 复制配置模板
cp src/main/resources/application-template.properties src/main/resources/application.properties
cp src/main/resources/application-template.yml src/main/resources/application.yml
```

编辑 `application.properties`：
- 修改 `spring.datasource.url` 中的数据库地址
- 设置 `spring.datasource.password=${DB_PASSWORD}` 对应的数据库密码
- 设置 `jwt.secret=${JWT_SECRET}` 对应的 JWT 密钥

### 4. 启动

```bash
mvn spring-boot:run
```

或运行 `MedicalAppointmentSystemApplication.java`。

### 5. 访问文档

启动后访问：http://localhost:8080/doc.html

## API 概览

### 认证接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/user/login` | 登录 | 无需认证 |
| POST | `/api/user/register` | 注册 | 无需认证 |
| GET | `/api/user/info` | 获取当前用户信息 | 登录用户 |

### 科室接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/department/list` | 科室列表 | 登录用户 |
| GET | `/api/department/{id}` | 科室详情 | 登录用户 |
| POST | `/api/department` | 新增科室 | admin |
| PUT | `/api/department/{id}` | 更新科室 | admin |
| DELETE | `/api/department/{id}` | 删除科室 | admin |

### 医生接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/doctor/list` | 医生列表 | 登录用户 |
| GET | `/api/doctor/{id}` | 医生详情 | 登录用户 |
| GET | `/api/doctor/department/{deptId}` | 按科室查医生 | 登录用户 |
| POST | `/api/doctor` | 添加医生 | admin |
| DELETE | `/api/doctor/{id}` | 删除医生 | admin |

### 排班接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/schedule/doctor/{doctorId}` | 医生排班 | 登录用户 |
| GET | `/api/schedule/query` | 按日期查排班 | 登录用户 |
| GET | `/api/schedule/available` | 可预约排班 | 登录用户 |
| POST | `/api/schedule` | 创建排班 | admin/doctor |

### 预约接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/appointment` | 创建预约 | patient |
| GET | `/api/appointment/my` | 我的预约 | patient |
| GET | `/api/appointment/doctor/list` | 患者列表 | doctor |
| PUT | `/api/appointment/{id}/cancel` | 取消预约 | patient |

### 就诊记录接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/api/record` | 填写病历 | doctor |
| GET | `/api/record/my` | 我的病历 | patient |
| GET | `/api/record/doctor/list` | 诊疗记录 | doctor |

## 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| zhangsan | 123456 | 医生（内科） |
| lisi | 123456 | 医生（外科） |
| wangwu | 123456 | 患者 |

## 项目结构

```
src/main/java/com/medical/appointment/
├── common/          # 通用类（Result, BusinessException, GlobalExceptionHandler）
├── config/          # 配置类（MyBatis Plus, Redis, RabbitMQ, Knife4j, WebMvc）
├── controller/      # 控制器层
├── dto/             # 数据传输对象
├── entity/          # 实体类
├── mapper/          # MyBatis Plus Mapper
├── service/         # 服务层接口与实现
├── utils/           # 工具类（JWT, 拦截器）
└── MedicalAppointmentSystemApplication.java
```

## 关键设计

### 防超卖机制（预约）

```
1. Redis 分布式锁 (setIfAbsent, 10s过期) 防止同一用户重复点击
2. 乐观锁 (MyBatis Plus @Version) 防止并发扣减号源
3. 事务回滚保证数据一致性
```

### 定时任务

每 60 秒检查预约表中超过 30 分钟未就诊的预约，自动取消并恢复号源。

## License

MIT
