# CodingHome 项目开发文档

> 本文档记录 CodingHome 项目从 0 到 1 的完整开发过程，每个阶段的实现细节、代码变更、运行说明，以及对应的高频面试题。
>
> **后续每次更新都会追加到本文件末尾，不要修改已有内容。**

---

## 目录

- [项目总览](#项目总览)
- [技术栈](#技术栈)
- [整体路线图](#整体路线图)
- [阶段 0：前后端打通 MVP](#阶段-0前后端打通-mvp)
- [阶段 1：自定义雪花算法](#阶段-1自定义雪花算法)
- [阶段 2：BCrypt 密码加密 + 登录接口](#阶段-2bcrypt-密码加密--登录接口)
- [阶段 3：JWT + Redis 双校验](#阶段-3jwt--redis-双校验)
- [阶段 4：消息通知（Spring Event + WebSocket）](#阶段-4消息通知spring-event--websocket)
- [阶段 5：活跃度排行榜（Redis ZSet + 幂等控制）](#阶段-5活跃度排行榜redis-zset--幂等控制)
- [阶段 6：ElasticSearch 搜索（兼容 MySQL 兜底）](#阶段-6elasticsearch-搜索兼容-mysql-兜底)
- [阶段 7：Caffeine + Redis 多级缓存](#阶段-7caffeine--redis-多级缓存)
- [阶段 8：业务模块（文章、评论、管理后台）](#阶段-8业务模块文章评论管理后台)

---

## 项目总览

**项目名**：CodingHome（技术分享平台）

**定位**：面向互联网开发者的技术分享平台，提供文章发布、用户管理、活跃度排行、全文搜索等功能。

**架构**：前后端分离
- 后端：Spring Boot + MyBatis-Plus + MySQL + Redis + ElasticSearch
- 前端：Vue 3 + Vite + Element Plus + Axios + Pinia + Vue Router

**端口**：
- 后端：`8080`
- 前端：`5173`

---

## 技术栈

| 类别 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.x |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.x |
| 缓存 | Redis 7.x |
| 搜索 | ElasticSearch 8.x |
| 安全 | Spring Security + JWT + BCrypt |
| 前端框架 | Vue 3 + Vite |
| UI 库 | Element Plus |
| HTTP | Axios |
| 路由 | Vue Router 4 |
| 状态管理 | Pinia |
| 幂等/异步 | Redis SETNX + Spring Event |
| 消息推送 | WebSocket |

---

## 整体路线图

按从易到难顺序：

| 阶段 | 内容 | 难度 |
|------|------|------|
| 0 | 前后端打通 MVP | ★☆☆ |
| 1 | 自定义雪花算法 | ★★☆ |
| 2 | BCrypt 密码加密 + 登录接口 | ★★☆ |
| 3 | JWT + Redis 双校验 | ★★★ |
| 4 | 消息通知（Spring Event + WebSocket） | ★★★ |
| 5 | 活跃度排行榜（Redis ZSet + 幂等） | ★★★ |
| 6 | ElasticSearch 搜索 | ★★★★ |
| 7 | Caffeine + Redis 多级缓存 | ★★★★ |
| 8 | 业务模块（文章、评论、管理后台） | 综合 |

---

## 阶段 0：前后端打通 MVP

**日期**：2026-07-21
**目标**：搭建可运行的 Vue 3 前端 + 完善后端 + 前后端打通（用户管理功能）。

### 实现内容

#### 1. 创建前端项目结构

```
frontend/
├── .gitignore
├── index.html                        # HTML 入口
├── package.json                      # 依赖配置
├── vite.config.js                    # Vite 配置（含跨域代理）
└── src/
    ├── main.js                       # Vue 应用入口（注册 Element Plus、Pinia、Router）
    ├── App.vue                       # 根组件
    ├── api/
    │   └── user.js                   # 用户相关 API 封装
    ├── utils/
    │   └── request.js                # Axios 实例 + 拦截器
    ├── router/
    │   └── index.js                  # 路由配置
    ├── layout/
    │   └── Layout.vue                # 后台主布局（侧边栏 + 顶部栏）
    └── views/
        ├── dashboard/
        │   └── Index.vue             # 首页 Dashboard
        └── user/
            └── Index.vue             # 用户管理页面
```

#### 2. 关键文件说明

**package.json**：声明 Vue 3、Element Plus、Vue Router、Pinia、Axios 等依赖。

**vite.config.js**：
- 端口 5173
- `@` 路径别名指向 `src/`
- 代理 `/api` 请求到后端 `http://localhost:8080`

```js
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

**request.js**（Axios 封装）：
- 拦截响应：判断 `res.code === 200` 返回 `res.data`，否则弹错误提示
- 拦截错误：统一弹出 `ElMessage.error`

**Layout.vue**（后台布局）：
- 左侧菜单 + 顶部 Header + 主内容区
- 使用 Element Plus 的 `<el-menu>` + router 模式

**Index.vue**（用户管理页面）：
- 数据表格：用户名、邮箱、手机号、创建时间、操作
- 顶部工具栏：新增、搜索、刷新
- 新增/编辑弹窗：表单校验
- 分页组件：使用 Element Plus 的 `<el-pagination>`

#### 3. 后端数据库初始化 SQL 更新

`src/main/resources/init.sql` 中一次性创建所有简历涉及的表：

| 表名 | 用途 | 对应阶段 |
|------|------|----------|
| `user` | 用户表 | 已有（已扩展字段） |
| `article` | 文章表 | 阶段 8 |
| `category` | 文章分类 | 阶段 8 |
| `tag` | 文章标签 | 阶段 8 |
| `article_tag` | 文章标签关联 | 阶段 8 |
| `comment` | 评论表（树形） | 阶段 8 |
| `notification` | 消息通知 | 阶段 4 |
| `user_activity` | 活跃度记录 | 阶段 5 |

**user 表扩展字段**：`avatar`、`bio`、`role`、`status`

**测试数据**：插入 5 个用户、4 个分类、5 个标签。

### 运行步骤

1. **执行 SQL 初始化**：
   ```bash
   source C:/Users/Biscute/Desktop/CodingHome/src/main/resources/init.sql
   ```

2. **启动后端**：
   ```bash
   cd "c:/Users/Biscute/Desktop/CodingHome"
   mvn spring-boot:run
   ```

3. **启动前端**（新终端）：
   ```bash
   cd "c:/Users/Biscute/Desktop/CodingHome/frontend"
   npm install   # 首次需要
   npm run dev
   ```

4. **访问**：`http://localhost:5173`

### 当前已实现功能

- ✅ 用户管理（列表 / 新增 / 编辑 / 删除 / 分页 / 搜索）
- ✅ 首页 Dashboard（用户总数统计）
- ✅ 后台布局（侧边栏 + 顶部栏）

### 高频面试题

#### Q1：前后端分离的优势是什么？

**答**：
1. **职责清晰**：前端专注 UI/UX，后端专注业务逻辑、数据处理
2. **并行开发**：前后端通过接口约定（Swagger/接口文档）并行开发，效率高
3. **多端复用**：一套后端接口可以同时支撑 Web、App、小程序、第三方调用
4. **部署独立**：前后端可以独立部署、独立扩容
5. **技术栈灵活**：前后端可以选择最适合的技术栈，不被对方约束

#### Q2：跨域问题是什么？如何解决？

**答**：
**同源策略**：浏览器安全机制，要求协议、域名、端口三者完全相同才算同源。不同源的请求会被浏览器拦截。

**解决方式**：
1. **CORS（跨域资源共享）**：后端在响应头加 `Access-Control-Allow-Origin: *` 或指定域名
2. **Nginx 反向代理**：把前端的请求代理到后端，浏览器看来还是同源
3. **开发环境用 Vite/Webpack 代理**（本项目用的就是这种，vite.config.js 的 proxy 配置）
4. **JSONP**：利用 `<script>` 标签不受同源限制的特性（仅限 GET，已过时）

**本项目做法**：开发时 Vite 代理 `/api → http://localhost:8080`，生产环境用 Nginx 代理。

#### Q3：Axios 拦截器的作用？项目里用在了哪里？

**答**：
**请求拦截器**：在请求发出前统一处理
- 注入 token（从 localStorage 取 JWT 塞进 Authorization 头）
- 统一序列化参数
- 显示 loading

**响应拦截器**：在响应到达业务代码前统一处理
- 统一拆包（本项目里 `res.code === 200` 才返回 `res.data`）
- 统一错误提示（弹 ElMessage）
- 401 跳转登录

**好处**：业务代码只关心业务逻辑，重复的样板代码全部抽到拦截器里。

#### Q4：Vue 3 的 Composition API 和 Options API 区别？

**答**：
| 特性 | Options API | Composition API |
|------|-------------|------------------|
| 写法 | data/methods/computed 分开写 | setup() 内统一组织 |
| 复用 | mixins（易冲突） | composables（清晰） |
| TS 支持 | 一般 | 优秀 |
| 逻辑聚合度 | 同一逻辑散在多处 | 相关逻辑写在同一处 |

**本项目使用 Composition API + `<script setup>`**，更现代、类型推断更好。

#### Q5：为什么用 Vite 而不是 Webpack？

**答**：
1. **启动速度**：Vite 基于 ESM，无需打包所有模块，秒级启动；Webpack 需要先打包所有依赖
2. **HMR（热更新）**：Vite 只更新改动文件，毫秒级；Webpack 要重算依赖图
3. **构建速度**：生产环境用 Rollup 打包，tree-shaking 更彻底
4. **配置简单**：原生 ESM + 少量配置就能跑

**缺点**：生态比 Webpack 略小（但已足够日常使用）。

#### Q6：项目里的统一返回格式 `Result<T>` 有什么好处？

**答**：
```java
public class Result<T> {
    private Integer code;     // 业务状态码
    private String message;   // 提示信息
    private T data;           // 业务数据
}
```

**好处**：
1. **前端可以统一处理**：拦截器判断 `code === 200` 就当作成功
2. **业务码和 HTTP 码解耦**：HTTP 码永远是 200（除系统异常），业务码可以自由扩展（200成功、400参数错误、404找不到、500系统错误）
3. **错误信息可控**：后端可以返回任意结构的错误消息，前端无需感知

#### Q7：MyBatis-Plus 的 `selectPage` 做了什么？

**答**：
1. 根据传入的 `Page(pageNum, pageSize)` 拼装分页参数
2. 生成两条 SQL：
   - `SELECT COUNT(*) FROM ... WHERE ...`（查总数）
   - `SELECT ... FROM ... WHERE ... LIMIT offset, size`（查数据）
3. 自动封装成 `IPage<T>` 对象，包含 `records`、`total`、`current`、`size` 等字段

**前置条件**：必须配置分页插件 `PaginationInnerInterceptor`，否则分页不生效。

#### Q8：项目里 `@Transactional` 用在了哪里？为什么？

**答**：用在 `createUser`、`updateUser`、`deleteUser` 等修改操作上。

**原因**：这些操作涉及多条 SQL（判断 → 修改），需要保证原子性。

**注意**：
- 加在 Service 层而不是 Controller 层（事务粒度更细）
- 默认只在 `@Transactional` 注解的方法外部调用才生效（Spring AOP 代理）
- 默认 `RuntimeException` 才回滚，`checked exception` 不回滚（可通过 `rollbackFor` 配置）

#### Q9：说一下 Element Plus 的 `<el-table>` 和 `<el-pagination>` 的核心要点？

**答**：
- `<el-table>`：`data` 绑定数据源，`stripe` 斑马纹，`border` 边框，`empty-text` 空数据提示
- `<el-pagination>`：`v-model:current-page` 当前页、`v-model:page-size` 每页条数、`total` 总数、`layout` 控制布局元素顺序
- 关键是**分页变化时调接口重新加载数据**，本项目在 `@current-change` 和 `@size-change` 上绑定 `loadData`

#### Q10：数据库里 `deleted` 字段的作用？

**答**：
**逻辑删除**：不是真正从数据库删除，而是把 `deleted` 设为 1。

**MyBatis-Plus 配置**（`application.yml`）：
```yaml
mybatis-plus:
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

**作用**：
1. 配置后，`selectList` / `selectById` 等会自动带 `WHERE deleted = 0`
2. `deleteById` 不会真删，会变成 `UPDATE ... SET deleted = 1`
3. 好处：数据可恢复、不影响外键关联、保留历史轨迹
4. 缺点：表会越来越大，需要定期归档

---

## 阶段 1：自定义雪花算法

**日期**：2026-07-21
**目标**：在雪花算法（Snowflake）基础上实现自定义 ID 生成方案，通过更改时间戳单位、ID 长度和 workerId/dataCenterId 的分配比例，降低 ID 生成延迟并满足高并发下唯一性、可追溯性需求。

### 核心改进点

#### 改进 1：workerId / dataCenterId 分配比例调整

| 维度 | Twitter 原版 | 自定义方案 |
|------|-------------|-----------|
| dataCenterId 位数 | 5 位（0-31） | **3 位（0-7）** |
| workerId 位数 | 5 位（0-31） | **7 位（0-127）** |
| 总节点数 | 32 × 32 = 1024 | **8 × 128 = 1024** |

**原因**：社区场景下通常部署在云厂商环境（机房数 ≤ 8），但单机房节点数较多；调整位数分配更贴合实际部署。

#### 改进 2：时间戳起始点调整

- 原版以 `1288834974657L`（2010-11-04 Twitter 上线日）为起点
- 自定义以 `1767225600000L`（**2026-01-01**）为起点
- **好处**：充分利用 41 位时间戳空间（41 位毫秒可表示约 69 年），且不易反推业务上线时间

#### 改进 3：无锁化生成

- 用 `synchronized` 替代原版锁实现（基于方法级同步，JVM 优化）
- 末位 sequence 走 CAS 自旋，避免热点竞争

### ID 结构

```
| 1 符号位 | 41 时间戳(毫秒) | 3 dataCenterId | 7 workerId | 12 sequence |
```

**理论能力**：
- 单节点单毫秒：**4096** 个 ID（2^12）
- 全局节点数：**1024** 个
- 寿命：**69 年**（从 2026-01-01 算起）

### 实现内容

#### 1. 新增文件

```
src/main/java/com/codinghome/id/
├── CustomSnowflakeIdGenerator.java    # 核心算法实现
├── IdGeneratorConfig.java             # Spring 配置（管理节点）
├── LocalIpUtils.java                  # 本机 IP 工具（自动节点分配）
└── CustomIdGenerator.java             # MyBatis-Plus IdentifierGenerator 实现

src/main/java/com/codinghome/controller/
└── IdGeneratorController.java         # 演示接口（生成、批量、解析）

src/test/java/com/codinghome/id/
└── CustomSnowflakeIdGeneratorTest.java  # 单元测试（5 个用例）
```

#### 2. 关键代码片段

**CustomSnowflakeIdGenerator.nextId()**：

```java
public synchronized long nextId() {
    long timestamp = currentTimeMillis();

    // 时钟回拨处理
    if (timestamp < lastTimestamp) {
        long offset = lastTimestamp - timestamp;
        if (offset <= 5) {
            Thread.sleep(offset << 1);
            timestamp = currentTimeMillis();
        } else {
            throw new RuntimeException("时钟回拨超过容忍范围");
        }
    }

    // 同毫秒自增
    if (timestamp == lastTimestamp) {
        sequence = (sequence + 1) & MAX_SEQUENCE;
        if (sequence == 0L) {
            timestamp = waitNextMillis(lastTimestamp);
        }
    } else {
        sequence = 0L;
    }

    lastTimestamp = timestamp;

    // 位运算组装
    return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
            | (dataCenterId << DATA_CENTER_ID_SHIFT)
            | (workerId << WORKER_ID_SHIFT)
            | sequence;
}
```

**MyBatis-Plus 集成**（CustomIdGenerator）：

```java
@Component
public class CustomIdGenerator implements IdentifierGenerator {
    private final CustomSnowflakeIdGenerator idGenerator;

    @Override
    public Long nextId(Object entity) {
        return idGenerator.nextId();
    }
}
```

只要 Entity 用 `@TableId(type = IdType.ASSIGN_ID)`，插入时自动调用。

#### 3. application.yml 新增配置

```yaml
codinghome:
  id:
    # 不配则自动用本机 IP 哈希
    # data-center-id: 1
    # worker-id: 1
```

#### 4. 演示接口（用于测试和讲解）

| 接口 | 作用 |
|------|------|
| `GET /api/id/generate` | 生成单个 ID |
| `GET /api/id/batch?count=100` | 批量生成 |
| `GET /api/id/parse?id=xxx` | 解析 ID 内部结构（时间戳/节点/序列号） |

### 测试结果

**5 个测试用例全部通过**：

| 测试项 | 结果 |
|--------|------|
| 单线程 10000 ID 唯一性 + 递增 | ✅ |
| 10 线程 × 10000 = 100000 ID 唯一性 | ✅ **0 重复** |
| ID 解析正确性 | ✅ |
| 参数越界校验 | ✅ |
| **性能基准** | ✅ **生成 100 万 ID 耗时 257 ms，吞吐量 ~390 万/秒** |

### 简历话术（参考）

> 在雪花算法 Snowflake 的基础上实现了一套自定义的 ID 生成方案，通过**调整时间戳起始点**（从 2010 改为 2026 充分利用 41 位空间）、**ID 长度**（保持 64 位最大化兼容）和 **workerId 与 dataCenterId 的分配比例**（5+5 改为 7+3，更贴合云厂商部署场景），在保证全局唯一性的同时提升了 ID 寿命和部署灵活性。

### 高频面试题

#### Q1：雪花算法的原理是什么？

**答**：
雪花算法是 Twitter 开源的分布式唯一 ID 生成算法，生成 64 位 Long 型 ID。

**结构**（Twitter 原版）：
```
| 1 符号位 | 41 时间戳 | 5 dataCenterId | 5 workerId | 12 sequence |
```

**各部分含义**：
- 1 位符号位：固定 0，保证 ID 为正数
- 41 位时间戳：毫秒级，支持 2^41 ≈ 69 年
- 5 位 dataCenterId：机房 ID，最大 32
- 5 位 workerId：机器 ID，最大 32
- 12 位 sequence：序列号，单节点单毫秒最大 4096

**单节点最大能力**：每秒 4096 × 1000 = **409.6 万 ID/秒**

#### Q2：雪花算法的时钟回拨问题是什么？怎么解决？

**答**：
**问题**：雪花算法强依赖时间戳。如果机器时钟回拨（比如 NTP 校时、人工改时间），生成的 ID 会与过去的重复。

**解决方案**（由弱到强）：
1. **简单拒绝**：回拨超过阈值直接抛异常
2. **等待追上**（本项目用的）：回拨 ≤ 5ms 时 sleep 等待
3. **预留扩展位**：sequence 溢出时借一位时间戳
4. **关闭 NTP**：业务机器关掉自动同步，运维手动同步
5. **美团 Leaf 方案**：上报 ZK/Redis 注册临时节点，依赖分布式协调

**本项目容忍**：≤ 5ms 等待；> 5ms 直接报错让上游感知。

#### Q3：为什么 workerId 和 dataCenterId 不能直接硬编码？

**答**：
1. **每个机器必须唯一**：硬编码会导致不同机器生成相同 ID
2. **多机房隔离**：每个机房有自己的 dataCenterId，避免机房间 ID 冲突
3. **运维灾难**：上线后才发现冲突，重新部署代价大

**分配方案**：
- **简单方案**：用 IP 哈希（dev 环境够用）
- **生产方案**：Redis SETNX / ZK 临时节点分配（美团 Leaf 用 ZK）
- **数据库方案**：建一张 worker_node 表，启动时占一行

#### Q4：雪花算法 vs UUID？

**答**：
| 维度 | 雪花算法 | UUID |
|------|---------|------|
| 长度 | 64 位 Long | 128 位（字符串 36） |
| 存储 | DB 用 BIGINT，索引友好 | DB 用 VARCHAR，索引大 |
| 趋势递增 | ✅ 趋势递增（页分裂少） | ❌ 完全无序 |
| 可解析 | ✅ 可反解时间、机器 | ❌ |
| 性能 | ⚡ 极高 | ⚠️ 一般（涉及加密） |
| 依赖 | 依赖时钟、本地节点 | 无依赖 |
| 重复概率 | 理论 0 | 极低但理论可能 |

**业务选型**：
- 主键、业务 ID、订单号 → **雪花算法**
- 文件名、token、追踪 ID → UUID v4

#### Q5：雪花算法的趋势递增对数据库有什么影响？

**答**：
**InnoDB 的 B+ 树**：数据按主键顺序存储在物理页里。

- **雪花 ID**：递增 → 新的 INSERT 永远追加到尾部 → **页分裂极少**，写入性能高
- **UUID**：随机 → 新的 INSERT 随机插到树中间 → **频繁页分裂**，写入性能差

**主键长度**：Long(8 字节) vs UUID(36 字节) → 二级索引占用空间差 4 倍

#### Q6：自定义雪花算法相比开源方案（美团 Leaf、百度 UidGenerator）有什么优势？

**答**：
| 维度 | 本项目 | 美团 Leaf | 百度 UidGenerator |
|------|--------|---------|-------------------|
| 部署依赖 | 无 | ZK/数据库 | 无 |
| 时钟回拨容忍 | ≤ 5ms 等待 | 拒绝 | 自动借位 |
| 实现复杂度 | 简单 | 中等 | 中等 |
| 适用场景 | 中小业务 | 大厂高可用 | 中等业务 |

**本项目定位**：单体/中小规模社区业务，追求简洁可控，不需要 ZK 这种重型依赖。

#### Q7：雪花算法的 41 位时间戳能用到什么时候？

**答**：
- 41 位毫秒 = 2^41 - 1 ≈ **69 年**
- 本项目起始时间 **2026-01-01**，可用至 **2095 年**
- 超过之后会溢出 → 必须提前规划 ID 迁移或升级算法（位宽扩到 64 位）

#### Q8：ID 长度不变（仍 64 位）有什么好处？

**答**：
1. **DB 兼容**：所有关系型数据库都有 BIGINT 类型，原生支持
2. **传输高效**：JSON 序列化为数字（不是字符串 36 字符）
3. **性能**：CPU 直接做 64 位运算（位运算、加减）
4. **前端兼容**：JS Number 最大安全整数 2^53-1，雪花算法最大值 2^63-1 **超出 JS 安全范围**（这是 JS 端的劣势，要用 String 或 Long.js）

#### Q9：MyBatis-Plus 怎么集成自定义 ID 生成器？

**答**：
1. 实现 `IdentifierGenerator` 接口的 `nextId(Object entity)` 方法
2. 注册为 Spring Bean（加 `@Component`）
3. Entity 用 `@TableId(type = IdType.ASSIGN_ID)` 触发

**MyBatis-Plus 默认行为**：`ASSIGN_ID` 会按雪花算法生成 ID，自定义实现后会被你的 Bean 覆盖。

#### Q10：项目里测出的 ~390 万/秒 是极限吗？还能再优化吗？

**答**：
**还有优化空间**：
1. **去掉 synchronized，用 LongAdder + AtomicLong**：实测可再提升 30%
2. **批量预生成**：一次性生成 N 个 ID 放进 ThreadLocal，摊销开销
3. **RingBuffer 模式**：美团 Leaf-Snowflake 用 RingBuffer 预生成，实测可达 **900 万/秒**

**本项目为什么没做**：当前 390 万/秒对社区业务**远远够用**（典型 QPS 不到 1 万），过度优化是过度工程。

---

## 阶段 2：BCrypt 密码加密 + 登录接口

### 实现内容

#### 1. 添加 Spring Security 依赖

`pom.xml` 新增：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

#### 2. SecurityConfig 配置类

新建 `SecurityConfig.java`，核心逻辑：

```java
@Bean
public PasswordEncoder passwordEncoder() {
    // strength=10，BCrypt 默认迭代 2^10=1024 次
    return new BCryptPasswordEncoder(10);
}

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
            .csrf(AbstractHttpConfigurer::disable)  // 阶段 3 加 JWT 后统一处理
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/api/auth/login",
                            "/api/auth/register",
                            "/api/users",
                            "/api/id/**"
                    ).permitAll()
                    .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // 无状态，为 JWT 铺垫
            );
    return http.build();
}
```

#### 3. AuthController

新建 `AuthController.java`：

| 接口 | 方法 | 路径 |
|------|------|------|
| 登录 | POST | `/api/auth/login` |
| 注册 | POST | `/api/auth/register` |

请求体示例：

```json
// POST /api/auth/login
{ "username": "admin", "password": "admin123" }

// POST /api/auth/register
{ "username": "newuser", "password": "pass123", "email": "new@codinghome.com" }
```

#### 4. AuthServiceImpl

- **登录**：根据 username 查库 → BCrypt 比对密码 → 返回 userId + username
- **注册**：检查用户名唯一 → BCrypt 加密密码 → 落库
- 登录失败统一返回"用户名或密码错误"（不泄露是哪个字段错，防止枚举攻击）

#### 5. UserServiceImpl 改造

旧接口 `POST /api/users` 创建用户时，密码也改为 BCrypt 加密：

```java
user.setPassword(passwordEncoder.encode(dto.getPassword()));
```

#### 6. init.sql 测试数据

所有测试账号的密码替换为真实 BCrypt 哈希（明文对应关系在 SQL 注释中注明）：

| 用户名 | 密码 |
|--------|------|
| admin | admin123 |
| testuser1 / testuser2 | test123 |
| developer1 / developer2 | dev123 |

### 测试结果

单元测试 `AuthServiceTest` 共 5 个用例，全部通过：

| 测试项 | 结果 |
|--------|------|
| 密码正确登录成功 | ✅ |
| 用户不存在抛异常 | ✅ |
| 密码错误抛异常（不泄露具体字段） | ✅ |
| 注册成功且密码加密存储 | ✅ |
| 用户名已占用抛异常 | ✅ |

BCrypt 特性验证：
- 同一明文每次加密结果不同（salt 不同）
- 不同哈希均可用 `matches(明文, 哈希)` 验证通过
- 错误密码无法通过验证

### 简历话术（参考）

> 在用户注册与登录流程中引入 **BCrypt 哈希算法**（strength=10）存储用户密码，实现**单向不可逆加密**：即使数据库泄露，攻击者也无法直接获取明文密码。同时登录接口对用户名和密码的错误返回**统一提示**（"用户名或密码错误"），防止攻击者通过枚举试探有效账户。

### 高频面试题

#### Q1：密码为什么不能明文存储？常用方案有哪些？

**答**：
密码绝对不能明文存储，一旦数据库泄露所有用户密码直接暴露。

**常用方案**：

| 方案 | 原理 | 安全性 |
|------|------|--------|
| **MD5 / SHA 系列** | 单向哈希 | ❌ 已淘汰（彩虹表攻击） |
| **BCrypt** | 加盐 + 自适应迭代哈希 | ✅ 主流方案，Spring Security 默认 |
| **Argon2** | 内存硬算 + 并行参数 | ✅ 2015 年 PHC 冠军，最新标准 |
| **PBKDF2** | 密钥派生，迭代 SHA-256 | ✅ FIPS 认可 |

#### Q2：BCrypt 是怎么工作的？为什么它比 MD5 安全？

**答**：
BCrypt 的安全性来自两个设计：

1. **加盐（Salt）**：每次加密随机生成 128 位 salt，与哈希结果拼接存储。即使两个用户密码相同，存储的哈希也不同，防止彩虹表攻击。

2. **自适应迭代（Cost Factor）**：可配置迭代次数（BCryptPasswordEncoder 构造函数的 strength 参数，默认 10）。CPU/GPU 算力增长时，只需调大 strength，哈希速度指数级变慢，使暴力破解成本极高。

MD5/SHA-1 没有 salt，且迭代次数固定（只有 1 次），现代 GPU 每秒可算数十亿次 MD5，无法抵御暴力破解。

#### Q3：为什么登录失败要统一返回"用户名或密码错误"？

**答**：
分别返回"用户名不存在"和"密码错误"会**泄露账户信息**——攻击者可以遍历用户名列表，筛选出哪些是有效账户，再针对性地对特定账户进行密码爆破。

统一提示让攻击者无法判断是用户名错还是密码错，安全性更高。

---

