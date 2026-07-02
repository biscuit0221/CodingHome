# CodingHome 基础框架搭建计划

## 上下文

从零开始搭建一个 Spring Boot 3.x 后端项目基础框架，目标是建立规范、易于扩展的项目骨架。后续会逐步添加 JWT、Redis、ElasticSearch 等高级功能。当前阶段只搭建基础，通过一个简单的 User CRUD 功能演示完整的分层架构。

## 技术选型

| 组件              | 版本         | 说明                                     |
| --------------- | ---------- | -------------------------------------- |
| JDK             | 17         | LTS 版本，Spring Boot 3.x 最低要求            |
| Spring Boot     | 3.5.16     | 3.x 系列最新稳定版                            |
| MyBatis-Plus    | 3.5.15     | 使用 `mybatis-plus-spring-boot3-starter` |
| MySQL Connector | 8.0.33     | MySQL 8.x 官方驱动                         |
| Lombok          | (父 POM 管理) | 减少样板代码                                 |
| Maven           | 3.9+       | 构建工具                                   |

## 项目结构

```
C:\Users\Biscute\Desktop\CodingHome\
├── pom.xml
├── src\
│   ├── main\
│   │   ├── java\com\codinghome\
│   │   │   ├── CodingHomeApplication.java          # 启动类
│   │   │   ├── common\
│   │   │   │   ├── Result.java                     # 统一响应体
│   │   │   │   └── ResultCode.java                 # 错误码枚举
│   │   │   ├── config\
│   │   │   │   └── MyBatisPlusConfig.java          # MyBatis-Plus 配置
│   │   │   ├── controller\
│   │   │   │   └── UserController.java             # 用户接口
│   │   │   ├── service\
│   │   │   │   └── UserService.java                # 用户服务接口
│   │   │   ├── service\impl\
│   │   │   │   └── UserServiceImpl.java            # 用户服务实现
│   │   │   ├── mapper\
│   │   │   │   └── UserMapper.java                 # 用户数据访问
│   │   │   ├── entity\
│   │   │   │   └── User.java                       # 用户实体
│   │   │   ├── dto\
│   │   │   │   └── UserCreateDTO.java              # 创建用户请求体
│   │   │   ├── vo\
│   │   │   │   └── UserVO.java                     # 用户视图对象
│   │   │   ├── exception\
│   │   │   │   ├── BusinessException.java          # 业务异常
│   │   │   │   └── GlobalExceptionHandler.java     # 全局异常处理器
│   │   │   └── utils\                              # 工具类（预留）
│   │   └── resources\
│   │       ├── application.yml                     # 核心配置
│   │       └── logback-spring.xml                  # 日志配置
│   └── test\java\com\codinghome\
│       └── CodingHomeApplicationTests.java         # 测试类
```

## 实施步骤

### 步骤 1：创建 Maven 目录结构

* 创建完整的 Maven 标准目录树

* 一次性创建所有包路径（controller/service/mapper/entity/dto/vo/common/config/exception/utils）

### 步骤 2：编写 pom.xml

* 配置父 POM：spring-boot-starter-parent 3.5.16

* 依赖：spring-boot-starter-web、mybatis-plus-spring-boot3-starter、mysql-connector-j、lombok、spring-boot-starter-validation、spring-boot-starter-test

* 配置 spring-boot-maven-plugin

### 步骤 3：创建启动类 CodingHomeApplication.java

* @SpringBootApplication + @MapperScan

* 解释为什么启动类必须放在根包下

### 步骤 4：编写 application.yml

* 服务端口、数据源连接、MyBatis-Plus 配置（逻辑删除、雪花ID、SQL日志）

* 详细解释每个配置项的含义

### 步骤 5：创建统一响应类 Result.java

* 泛型设计，静态工厂方法（success/fail）

* @JsonInclude(NON\_NULL) 优化响应体积

### 步骤 6：创建错误码枚举 ResultCode.java

* 集中管理错误码，避免硬编码

* 预留扩展分段（1000-1999 用户模块等）

### 步骤 7：创建业务异常类 BusinessException.java

* 继承 RuntimeException，携带错误码

* 支持默认消息和自定义消息两种构造方式

### 步骤 8：创建全局异常处理器 GlobalExceptionHandler.java

* @RestControllerAdvice 统一拦截

* 处理 BusinessException（200）、参数校验异常（400）、兜底异常（500）

### 步骤 9：创建 MyBatisPlusConfig 配置类

* 注册分页插件 PaginationInnerInterceptor

* 预留乐观锁、防全表更新等扩展点

### 步骤 10：创建 logback-spring.xml

* 控制台输出 + 按日期滚动的文件输出

* 使用 springProperty 读取应用名称

### 步骤 11：创建 User 实体类 + 建表 SQL

* @TableName、@TableId(ASSIGN\_ID)、@TableLogic

* 提供完整的 MySQL 建表语句

### 步骤 12：创建 UserMapper 接口

* 继承 BaseMapper<User>，无需写 SQL 即可完成单表 CRUD

### 步骤 13：创建 UserCreateDTO

* Jakarta Validation 注解（@NotBlank、@Email、@Size）

* 解释为什么不能直接用 Entity 接收参数

### 步骤 14：创建 UserVO

* 不包含 password、deleted 等敏感字段

* 解释 VO 与 Entity 的职责分离

### 步骤 15：创建 UserService 接口

* 定义 CRUD 方法签名，按业务语义命名

### 步骤 16：创建 UserServiceImpl 实现类

* DTO -> Entity -> DB -> Entity -> VO 完整数据流

* LambdaQueryWrapper 构造查询条件

* @Transactional 事务控制

* 构造器注入（@RequiredArgsConstructor）

### 步骤 17：创建 UserController

* RESTful API 设计（POST/GET/PUT/DELETE）

* @Valid 触发参数校验

* Controller 只做三件事：接收参数、调用 Service、返回 Result

### 步骤 18：创建测试类 + 验证

* @SpringBootTest 集成测试

* 测试 CRUD 全流程

* 使用 Postman/curl 验证接口

## 验证方式

1. `mvn spring-boot:run` 启动项目，确认无报错
2. 使用 curl 测试 CRUD 接口：

   * `POST /api/users` 创建用户

   * `GET /api/users/{id}` 查询用户

   * `GET /api/users?page=1&size=10` 分页查询

   * `PUT /api/users/{id}` 更新用户

   * `DELETE /api/users/{id}` 删除用户
3. 测试异常场景（空用户名、不存在的ID），验证统一错误响应格式
4. `mvn test` 运行测试用例

