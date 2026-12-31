---
applyTo: "**/*.java"
---

# Copilot Instructions

本仓库为 Java 多模块项目，生成代码时需遵循以下规范。

## 技术栈
- Java 8+
- Spring Boot 2.7+
- MyBatis-Plus 3.5.x
- Redis + Spring Cache
- Redisson
- Quartz 2.4+

## 模块结构
- bom：依赖版本管理
- common：公共服务、工具、异常
- core：框架核心
- pojo：领域对象
- sdk：对外工具包
- api：接口网关

## 开发规范

## 编码风格
- 使用构造函数注入（Constructor Injection）。
- 避免使用字段注入（Field Injection）。
- 使用 Lombok 减少样板代码（boilerplate）。

### 包命名
- Controller: `com.tynet.module.*.web.*Controller`
- Service: `com.tynet.module.*.service.*Service`
- DAO/Mapper: `com.tynet.module.*.dao.*Mapper`
- Domain: `com.tynet.module.*.domain.*`
- Config: `com.tynet.config.*`

### 实体类
- 继承 `BaseEntity`，实现 `Entity` 接口
- 必须重写 `getModule()` 方法

### 异常处理
- 自定义异常继承 `BaseRuntimeException`
- 使用 `SysRuntimeException`, `SysIllegalArgumentException`

### 缓存
- 实现 `ICacheService` 接口
- 定义缓存名称、过期时间和前缀

## 最佳实践
1. 遵循分层架构，职责分离
2. 使用统一异常体系
3. 实现缓存接口规范
4. 编写测试用例
5. 使用分页和缓存优化

## 依赖管理
- JCache API已排除
- JPA API已移除
- 避免使用`hutool-all`，按需引入模块
