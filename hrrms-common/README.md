# HRRMS 公共模块

## 模块简介

HRRMS公共模块提供了系统中所有微服务共用的基础组件，包括统一响应格式、全局异常处理、Redis配置、系统常量等核心功能。

## 主要组件

### 1. 统一响应格式

#### Result<T> 类
提供统一的API响应格式，包含状态码、消息和数据。

```java
// 成功响应
Result<User> result = Result.success(user);

// 失败响应
Result<Void> result = Result.error("操作失败");

// 自定义响应
Result<String> result = Result.build(200, "操作成功", "数据");
```

#### ResultCode 枚举
定义了系统中所有的响应状态码和消息。

```java
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    // ... 更多状态码
}
```

### 2. 全局异常处理

#### GlobalExceptionHandler
统一处理系统中的各种异常，自动转换为标准的Result响应格式。

- 业务异常处理
- 参数校验异常处理
- 系统异常处理
- 文件上传异常处理

#### BusinessException
自定义业务异常类，支持错误码和错误消息。

```java
// 抛出业务异常
throw new BusinessException("用户不存在");
throw new BusinessException(ResultCode.USER_NOT_FOUND);
```

### 3. 本地缓存工具

#### RedisUtil
提供本地内存缓存操作的工具方法，包括：
- String操作
- Hash操作
- Set操作
- List操作
- 基于ConcurrentHashMap实现

```java
@Autowired
private RedisUtil redisUtil;

// 设置缓存
redisUtil.set("key", "value", 3600);

// 获取缓存
Object value = redisUtil.get("key");

// Hash操作
redisUtil.hset("user:1", "name", "张三");
```

### 4. 系统常量

#### SystemConstants
定义了系统中使用的各种常量：

- 用户类型常量
- 岗位状态常量
- 面试状态常量
- 缓存Key前缀
- 文件相关常量
- 分页常量
- 时间格式常量
- 正则表达式常量

```java
// 用户类型判断
if (SystemConstants.UserType.HR.equals(userType)) {
    // HR用户逻辑
}

// Redis Key生成
String key = SystemConstants.RedisKey.USER_INFO + userId;
```

### 5. 分页组件

#### PageRequest
分页请求基类，包含页码、页大小、排序等参数。

#### PageResponse<T>
分页响应类，包含分页数据和分页信息。

```java
// 分页请求
PageRequest pageRequest = new PageRequest();
pageRequest.setPageNum(1);
pageRequest.setPageSize(10);

// 分页响应
PageResponse<User> pageResponse = PageResponse.of(1, 10, 100L, userList);
```

### 6. 通用工具类

#### CommonUtil
提供常用的工具方法：

- 数据验证（手机号、邮箱、身份证）
- 用户类型判断
- 状态描述获取
- 数据脱敏
- 文件类型检查

```java
// 数据验证
boolean isValidPhone = CommonUtil.isValidPhone("13800000000");
boolean isValidEmail = CommonUtil.isValidEmail("test@example.com");

// 数据脱敏
String maskedPhone = CommonUtil.maskPhone("13800000000"); // 138****8000

// 用户类型判断
boolean isHR = CommonUtil.isHR(userType);
```

## 配置说明

### 本地缓存配置
本模块使用内存缓存替代Redis，基于ConcurrentHashMap实现，无需额外配置。

## 使用方式

### 1. 添加依赖

在需要使用公共模块的微服务中添加依赖：

```xml
<dependency>
    <groupId>com.hrrms</groupId>
    <artifactId>hrrms-common</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 启用组件扫描

在Spring Boot启动类上添加组件扫描：

```java
@SpringBootApplication
@ComponentScan(basePackages = {"com.hrrms"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 3. 配置文件

本模块使用内存缓存，无需在application.yml中添加额外配置。

## 注意事项

1. Redis配置需要根据实际环境调整
2. 异常处理器会自动处理所有异常，无需手动处理
3. 使用Result类统一返回格式，保持API响应的一致性
4. 常量类中的值不要随意修改，可能影响业务逻辑

## 版本信息

- 版本：1.0.0
- 作者：Zhengyang
- 创建时间：2025-7-7
