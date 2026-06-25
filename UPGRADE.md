# Spring Cloud 项目升级说明

## 升级版本

### 升级前
- **Spring Boot**: 1.5.3
- **Spring Cloud**: Dalston.RELEASE (2017年)
- **Java**: 1.7

### 升级后
- **Spring Boot**: 3.4.5
- **Spring Cloud**: 2024.0.0
- **Java**: 17

## 主要变更

### 1. 依赖更新

#### Spring Boot 依赖
- 所有模块的 `spring-boot-starter-parent` 版本更新为 `3.4.5`
- Java 版本更新为 `17` (Spring Boot 3.x 最低要求)

#### Spring Cloud 依赖
- 所有模块的 `spring-cloud.version` 更新为 `2024.0.0`

#### 废弃的依赖
以下依赖已更新为新的名称：
- `spring-cloud-starter-feign` → `spring-cloud-starter-openfeign`
- `spring-cloud-starter-eureka` → `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-hystrix` → `spring-cloud-starter-circuitbreaker-resilience4j`
- `spring-cloud-starter-hystrix-dashboard` → 移除，使用 Resilience4j

#### 新增依赖
- `spring-cloud-starter-bootstrap` - 支持 bootstrap.properties 配置

### 2. 代码变更

#### 注解更新
- `@EnableEurekaClient` 已废弃，统一使用 `@EnableDiscoveryClient`
- `@HystrixCommand` → `@CircuitBreaker` (Resilience4j)

#### Fallback 方法签名
Resilience4j 要求 fallback 方法必须包含异常参数：
```java
// 旧版本 (Hystrix)
public String fallback(String name) {
    return "Fallback message";
}

// 新版本 (Resilience4j)
public String fallback(String name, Exception e) {
    return "Fallback message due to: " + e.getMessage();
}
```

### 3. 配置变更

#### application.properties
```properties
# 旧版本
eureka.client.serviceUrl.defaultZone=http://localhost:8000/eureka/

# 新版本
spring.cloud.client.service-url.defaultZone=http://localhost:8000/eureka/
```

#### Feign Hystrix 配置
```properties
# 旧版本
feign.hystrix.enabled=true

# 新版本
spring.cloud.openfeign.hystrix.enabled=true
```

#### Hystrix Dashboard 配置
```properties
# 已移除
# spring.cloud.netflix.hystrix.dashboard.enabled=true

# 新版本
management.endpoints.web.exposure.include=health,info,circuitbreakers,circuitbreakerevents
management.endpoint.health.show-details=always
resilience4j.circuitbreaker.metrics.enable-custom-timers=true
```

### 4. Resilience4j 替代 Hystrix

Hystrix 在 Spring Cloud 2023.0.0 中已被弃用，以下为迁移指南：

#### 简单服务降级
```java
@CircuitBreaker(name = "helloService", fallbackMethod = "fallback")
public String hello(String name) {
    return "Hello " + name;
}

public String fallback(String name, Exception e) {
    return "Error: " + e.getMessage();
}
```

#### 配置文件
```properties
resilience4j.circuitbreaker.configs.default
    slidingWindowSize: 10
    failureRateThreshold: 50
    waitDurationInOpenState: 5s
```

## 需要修改的文件列表

### POM 文件
- `consumer/pom.xml` - 更新依赖和版本
- `producer/pom.xml` - 更新依赖和版本
- `Eureka/pom.xml` - 更新依赖和版本
- `config-git-server/pom.xml` - 更新依赖和版本
- `config-git-client/pom.xml` - 更新依赖和版本
- `consumer-Hystrix/pom.xml` - 更新依赖和版本
- `consumer-Hystrix-dashboard/pom.xml` - 更新依赖和版本
- `zull/gateway-service-zuul/pom.xml` - 更新依赖和版本

### Java 源文件
- `consumer/src/main/java/com/goodrain/ConsumerApplication.java` - 移除 `@EnableEurekaClient`
- `consumer-Hystrix/src/main/java/com/goodrain/ConsumerApplication.java` - 移除 `@EnableEurekaClient`
- `consumer-Hystrix-dashboard/src/main/java/com/goodrain/ConsumerApplication.java` - 更新为 Resilience4j
- `consumer-Hystrix/src/main/java/com/goodrain/remote/HelloRemoteHystrix.java` - 更新 fallback 方法
- `consumer-Hystrix-dashboard/src/main/java/com/goodrain/remote/HelloRemoteHystrix.java` - 更新 fallback 方法

### 配置文件
- `consumer/src/main/resources/application.properties` - 更新 Eureka 配置
- `producer/src/main/resources/application.properties` - 更新 Eureka 配置
- `Eureka/src/main/resources/application.properties` - 更新 Eureka 配置
- `consumer-Hystrix/src/main/resources/application.properties` - 更新 Feign Hystrix 配置
- `consumer-Hystrix-dashboard/src/main/resources/application.properties` - 更新为 Resilience4j 配置
- `config-git-client/src/main/resources/bootstrap.properties` - 更新配置中心配置

## 构建和运行

### 清理和重新构建
```bash
# 清理旧的构建
find . -name "target" -type d -exec rm -rf {} + 2>/dev/null || true

# 重新构建所有模块
mvn clean install
```

### 运行服务
```bash
# 按顺序启动
cd Eureka && mvn spring-boot:run
cd ../config-git-server && mvn spring-boot:run
cd ../config-git-client && mvn spring-boot:run
cd ../producer && mvn spring-boot:run
cd ../consumer && mvn spring-boot:run
cd ../consumer-Hystrix && mvn spring-boot:run
cd ../consumer-Hystrix-dashboard && mvn spring-boot:run
```

## 注意事项

1. **Spring Boot 3.x 不再支持 JPA 1.0/2.0** - 如果使用旧版 JPA，需要升级到 2.x/3.x
2. **Spring Cloud 2024.0.x 不再支持 Eureka Server 1.x** - Eureka 版本已更新
3. **Hystrix Dashboard 已废弃** - 建议使用 Resilience4j 或 Micrometer Tracing
4. **Java 17 必须要求** - 所有模块现在使用 Java 17
5. **HTTP 客户端变更** - 默认使用 RestTemplate，如需使用 WebClient 需要配置

## 测试清单

- [ ] Eureka 服务注册中心正常启动
- [ ] Config Server 配置中心正常工作
- [ ] Config Client 能从 Config Server 读取配置
- [ ] Producer 服务能注册到 Eureka
- [ ] Consumer 能通过 Feign 调用 Producer
- [ ] Hystrix Fallback 正常工作
- [ ] Resilience4j Circuit Breaker 正常工作
- [ ] Feign Hystrix 集成正常
- [ ] Health Endpoint 正常暴露

## 回滚方案

如需回滚到旧版本：

```bash
git revert <commit-hash>
# 或
git checkout <previous-branch>
```

## 参考资料

- [Spring Boot 3.4 Release Notes](https://github.com/spring-projects/spring-boot/wiki)
- [Spring Cloud 2024.0 Release Guide](https://spring.io/projects/spring-cloud#overview)
- [Resilience4j Documentation](https://resilience4j.readme.io/docs)
