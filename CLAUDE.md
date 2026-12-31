# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目架构

### 模块结构
多模块 Maven 项目，采用分层架构：

- **bom** - 基础依赖版本管理（依赖 BOM）
- **common** - 基础公共服务模块，包含：
  - `service` - 核心服务接口（ApiService, ICacheService, ICipherService 等）
  - `exception` - 异常体系（BaseRuntimeException, SysRuntimeException 等）
  - `util` - 工具类（DateUtils, HttpUtil, FileUtils 等）
  - `service/decorator` - 装饰器模式实现
- **core** - 框架核心模块，包含：
  - `model` - 实体类基类（Entity 接口、BaseEntity 抽象类）
  - `transfer/request` - 请求对象基类（BaseRequest, TransPageBaseRequest）
  - `util` - Spring 工具类（SpringContextUtil）
- **pojo** - 对象模型模块，包含领域对象（domain）、常量定义
- **sdk** - 对外工具包，提供给外部使用的工具类和常量
- **api** - 接口网关实现，包含：
  - 主启动类：`com.tynet.App`
  - 配置类：config/ 目录下
  - Controller 层：web/ 目录下
  - Service 层：module/ 目录下
  - DAO/Mapper 层：module/**/dao/ 或 module/**/mapper/

### 核心技术栈
- Spring Boot 2.7.x
- MyBatis-Plus 3.5.x（主 ORM 框架）
- Druid 1.2+（数据库连接池）
- Redis + Spring Cache（缓存）
- Redisson 4.0+（分布式锁）
- Quartz 2.4+（定时任务）
- Arthas 4.x（Java 诊断工具）

### MyBatis 配置
- Mapper 扫描：`com.tynet.**.dao*`, `com.tynet.**.mapper*`
- XML 位置：`classpath*:/mapper/**/*.xml`
- 实体类包：`com.tynet.module.**.model,com.tynet.module.**.domain`
- 实体类基类：`com.tynet.frame.prj.model.Entity`
- 分页插件：MyBatis-Plus PaginationInnerInterceptor

### 实体类设计
所有实体类应继承 `BaseEntity`，并实现 `Entity` 接口：
```java
public class YourEntity extends BaseEntity {
    @Override
    public String getModule() {
        return "your.module.name";
    }
}
```
BaseEntity 提供：
- `id` - 主键（String 类型）
- `enabled` - 是否有效（Boolean，带 @Enabled 注解）
- `isNew()` - 判断是否为新数据
- `getModule()` - 获取所属模块（子类必须重写）

### 异常体系
所有自定义异常应继承 `BaseRuntimeException`：
- `SysRuntimeException` - 系统运行时异常
- `SysIllegalArgumentException` - 系统参数非法异常
- `MyException` 接口定义错误码和错误消息

### 启动初始化
实现 `IStartUp` 接口的 Bean 会在应用启动完成后自动执行 `startUp()` 方法，支持通过 `@Order` 或实现 `ISortAble` 接口控制执行顺序。启动事件使用 `ApplicationReadyEvent`。

### 缓存服务
自定义缓存需实现 `ICacheService` 接口：
- `getCacheName()` - 缓存名称
- `getCacheTime()` - 缓存过期时间（Duration）
- `getCachePrefix()` - 缓存 Key 前缀（默认为 cacheName）

### 应用配置
- `ApplicationProperties` - 主配置属性类（`com.tynet.frame.prj`）
- `IAppProperties` - 应用配置接口（`com.tynet.saas.common.hessian`）
- 配置文件：`application.yml`，支持通过 profile 切换环境
- 默认端口：8767

### 过滤器与拦截器
- `XssFilter` - XSS 防护过滤器
- `GlobalCorsConfig` - 使用 Spring 的 `CorsFilter` 处理跨域请求
- `MyHandlerInterceptor` - 自定义拦截器接口

### 分布式 ID 生成器
使用 Snowflake 算法，配置在 `application.prj.sequence`：
- `work-id` - 工作机器 ID（默认 0）
- `data-center-id` - 数据中心 ID（默认 0）

## 开发规范

### 包命名约定
- Controller: `com.tynet.module.*.web.*Controller`
- Service: `com.tynet.module.*.service.*Service`
- DAO/Mapper: `com.tynet.module.*.dao.*Mapper` 或 `com.tynet.module.*.mapper.*Mapper`
- Domain/Model: `com.tynet.module.*.domain.*`
- Config: `com.tynet.config.*`

### 配置加载
Maven 资源过滤已启用，支持在 YAML 中读取 pom.xml 变量：
- `@project.artifactId@`
- `@project.version@`
- `@project.basedir@`

### 监控与诊断
- Druid 监控：`/druid/*`（默认用户名/密码：admin/www.hztywl.cn）
- Actuator 端点：`/actuator/health`, `/actuator/info`, `/actuator/metrics` 等
- Arthas 诊断：集成 `arthas-spring-boot-starter`

### 依赖管理注意点
- JCache API 被排除以避免缓存顺序加载问题
- JPA API 已移除，如需使用需手动添加
- `hutool-all` 不推荐使用，建议按需引入具体模块
- Spring Boot dependencies 默认 scope 为 `provided`（通过 `spring-boot.dependencies.scope` 控制）
