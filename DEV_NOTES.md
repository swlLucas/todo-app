# 开发规范 & 经验日志

## 部署规范

### 文件上传流程
```bash
# 1. 本地打包（排除 node_modules / src 等不必要目录）
tar czf /tmp/toDo_v3.3.tar.gz \
  --exclude='toDo_v3.6/todo-vue/node_modules' \
  --exclude='toDo_v3.6/todo-vue/src' \
  --exclude='toDo_v3.6/todo-backend/src' \
  --exclude='toDo_v3.6/.git' \
  toDo_v3.6

# 2. 上传到服务器临时目录（不污染 /usr/todo/）
scp /tmp/toDo_v3.3.tar.gz root@115.190.233.2:/tmp/toDo_v3.3.tar.gz

# 3. 服务器上解压覆盖（--strip-components=1 去掉顶层目录）
tar xzf /tmp/toDo_v3.3.tar.gz --strip-components=1 -C /usr/todo/

# 4. 执行部署脚本（在服务器上构建镜像 + 启动容器）
cd /usr/todo && bash deploy.sh
```

### 本地构建前提
```bash
# 后端
cd todo-backend && mvn clean package -DskipTests

# 前端
cd todo-vue && npm run build
```

### 服务器信息
- IP：`115.190.233.2`
- 项目目录：`/usr/todo/`
- 访问地址：`http://115.190.233.2:3000`

### Docker 容器名称（docker-compose 管理）
| 容器 | 名称 |
|------|------|
| PostgreSQL | `todo-postgres` |
| Redis | `todo-redis` |
| RabbitMQ | `todo-rabbitmq` |
| 后端 | `todo-backend` |
| 前端 | `todo-frontend` |

---

## 环境变量规范

### 本地开发（IDEA Run Configuration → Environment variables）
```
DB_PASSWORD=QOo?BiAy?7*6
REDIS_PASSWORD=QOo?BiAy?7*6
JWT_SECRET=todo-app-production-jwt-secret-key-2026-must-be-long-enough
OSS_ACCESS_KEY=...
OSS_SECRET_KEY=...
RABBITMQ_PASSWORD=QOo?BiAy?7*6
```

### 服务器生产（`/usr/todo/.env`）
- 与 `.env.example` 对应，敏感值直接写入，不提交 Git
- 新增中间件时同步更新 `.env`、`.env.example`、`docker-compose.yml`（环境变量注入 + healthcheck + depends_on）

---

## 前端规范

### Bootstrap Modal 控制方式
```typescript
// ✅ 正确：ES 模块方式导入
import { Modal } from 'bootstrap'
const el = document.getElementById('myModal')
Modal.getOrCreateInstance(el).show()
Modal.getInstance(el)?.hide()

// ❌ 错误：window.bootstrap 在 ES 模块环境下为 undefined
window.bootstrap?.Modal?.getOrCreateInstance(el)
```

### SSE 连接
- `EventSource` 不支持自定义 Header，token 通过 query param 传递
- 连接地址：`/api/sse/stream?token=<accessToken>`

---

## 后端规范

### MyBatis-Plus + PostgreSQL 注意事项

**BOOLEAN 列映射**
- PostgreSQL `BOOLEAN` 列对应 Java `Boolean` 字段
- XML 中比较写法：`AND t.done = true`（不能写 `= 1`）
- 过滤参数：`AND t.done = (#{done}::int = 1)`（前端传 "0"/"1" 字符串时）

**generate_series 返回类型**
- `generate_series(date, date, interval)` 返回 `TIMESTAMPTZ`，不是 `DATE`
- JOIN 和 SELECT 都必须加 `::date` 强制转换：
```sql
SELECT gs.d::date AS date ...
FROM generate_series(#{since}::date, CURRENT_DATE, '1 day'::interval) AS gs(d)
LEFT JOIN tasks t ON t.task_date = gs.d::date
```

**@TableField 列名映射**
- MyBatis-Plus 默认驼峰转下划线：`entityType` → `entity_type`
- 若实体字段名与 DB 列名不对应，必须显式声明：
```java
@TableField("target_type")
private String targetType;
```

**逻辑删除字段**
- `deleted` 保持 `Integer` 类型 + `@TableLogic`，不要改成 `Boolean`
- MyBatis-Plus 逻辑删除依赖 `0`/`1` 整数值

### RabbitMQ 消息体
- 使用 `Jackson2JsonMessageConverter` 序列化，消息体为 JSON
- Consumer 方法参数直接写具体 DTO 类型，Spring AMQP 自动反序列化

### 审计日志调用
```java
// TaskService 内使用
auditService.log(userId, SecurityUtils.currentUser().getUsername(),
        "TASK_CREATE", "task", taskId, detail, clientIp());
```

---

## 数据库规范

### 新增表时的完整流程
1. 在 `schema.sql` 添加 `CREATE TABLE IF NOT EXISTS` DDL
2. 在**生产数据库**手动执行同样的 SQL（schema.sql 仅用于初始化新库）
3. 在**开发数据库**同样手动执行

### 修改已有列类型（PostgreSQL ALTER）
```sql
-- SMALLINT → BOOLEAN 的正确步骤（直接 ALTER 会报类型转换错误）
ALTER TABLE t ALTER COLUMN c DROP DEFAULT;
ALTER TABLE t ALTER COLUMN c TYPE BOOLEAN USING (c = 1);
ALTER TABLE t ALTER COLUMN c SET DEFAULT false;
```

### 密码含特殊字符时的 URL 编码
连接串中密码 `QOo?BiAy?7*6` 需编码为 `QOo%3FBiAy%3F7%2A6`：
- `?` → `%3F`
- `*` → `%2A`

---

## 中间件经验

### Redis
- 注册开关存在 Redis key `registration:open`，值为 `"true"`/`"false"`
- 若 Redis 有脏数据导致行为异常，直接 `DEL registration:open` 恢复 `application.yml` 默认值
- 开发库用 `database: 1`，生产库用 `database: 0`，避免互相污染

### PostgreSQL
- 开发库：`todo_db_dev`，生产库：`todo_db`
- Docker volume 挂载到宿主机 `/data/postgres`，重建容器数据不丢失

### RabbitMQ
- 管理界面：`http://115.190.233.2:15672`，账号 `todo`
- 队列：`todo.audit.log`（审计日志）、`todo.reminder`（任务提醒）
- Exchange：`todo.topic`（TopicExchange，持久化）

---

## MySQL → PostgreSQL 数据迁移经验

### pgloader 的坑
- **不支持 MySQL 8.0 `caching_sha2_password` 认证**，需创建 `mysql_native_password` 用户仍无效时，改用 Python 脚本迁移
- 密码含特殊字符需 URL 编码，否则连接失败

### Python 迁移脚本要点
- MySQL TINYINT(1) 的 `0`/`1` 插入 PostgreSQL BOOLEAN 列前需转为 Python `bool`
- 通过 `information_schema.columns` 查询目标表的 boolean 列列表，自动处理转换
- 迁移完成后执行 `setval(pg_get_serial_sequence(...), MAX(id))` 重置自增序列

### 不可直接迁移的表
- `anime`：v3.6 列结构完全重写（旧：`title/total_episodes/watched_episodes`，新：`name/total_ep/current_ep`）
- `audit_logs`：旧列名为 `entity_type/entity_id`，新列名为 `target_type/target_id`
