[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://github.com/codingapi/springboot-framework/blob/main/LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/com.codingapi.springboot/springboot-starter.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22com.codingapi.springboot%22%20AND%20a:%22springboot-starter%22)
[![Build](https://img.shields.io/github/actions/workflow/status/codingapi/springboot-framework/ci.yml?label=Build&logo=github)](https://github.com/codingapi/springboot-framework/actions)
[![Codecov](https://codecov.io/gh/codingapi/springboot-framework/branch/8.2.x/graph/badge.svg)](https://codecov.io/gh/codingapi/springboot-framework)

# springboot-framework | Spring Boot 领域驱动开发框架

> 当你无意间推开这一扇门，将会感叹原来生活可以如此的美好。

springboot-framework 是基于 Spring Boot 的领域驱动设计（DDD）与事件风暴落地框架，提供统一响应封装、动态分页查询、领域事件、数据权限、认证授权等开箱即用能力。

## DDD 观点分享 | DDD Perspectives

本框架以领域驱动设计为核心方法论。我们沉淀了一篇关于 DDD 的实践思考，欢迎交流：

> **DDD 让业务决定模型，让模型组织软件，让数据与技术服务于业务。**

核心观点：

* DDD 不是技术框架、不是四层架构、也不是一套规范，而是一种以业务为出发点、以领域模型为核心组织软件设计的方法论；
* 通过业务、数据、技术解耦，让业务复杂度可控、软件质量可测、业务能力可复用；
* DDD 不是复杂系统的专属方案，项目大小决定的是落地深度，而不是是否需要业务建模与职责分离；
* 在 Vibe Coding 时代，代码可以快速生成，但经过验证、可以复用并能够持续演进的业务模型，才是软件真正能够长期积累的核心资产。

阅读完整文章：[中文版](./DDD_CN.md) | [English](./DDD_EN.md)

## 版本说明 | Versions

项目当前维护两条版本线：

| 版本线 | 最低 JDK 要求 | Spring Boot 版本 | 开发版本号 |
|--------|--------------|------------------|-----------|
| [17.3.x](https://github.com/codingapi/springboot-framework/tree/17.3.x) | JDK 17 | Spring Boot 3.x | `17.3.0-SNAPSHOT` |
| [8.2.x](https://github.com/codingapi/springboot-framework/tree/8.2.x) | JDK 8 | Spring Boot 2.x | `8.2.0-SNAPSHOT` |

版本号含义：第一位为最低 JDK 版本，第二位为 Spring Boot 大版本，第三位为补丁版本。项目采用 Maven `${revision}` CI-Friendly 版本机制，正式发布时通过 `-Drevision=x.y.z` 指定版本号，无需修改 pom。

Version lines: **17.3.x** requires JDK 17+ and Spring Boot 3.x; **8.2.x** requires JDK 8+ and Spring Boot 2.x.

## 核心模块 | Modules

| 模块 | 说明 |
|------|------|
| `springboot-starter` | DDD 核心：统一响应封装、动态分页查询、领域事件系统、国际化异常、事务管理 |
| `springboot-starter-data-fast` | JPA 增强，动态过滤查询与 HQL 构建 |
| `springboot-starter-data-authorization` | 数据权限，SQL 拦截透明注入行级/列级权限条件 |
| `springboot-starter-security` | JWT 无状态认证 / Redis 有状态认证 |

## 快速开始 | Getting Started

Maven 引入（以正式发布版本为例，最新版本见上方 Maven Central 徽章；开发快照请使用 `8.2.0-SNAPSHOT`）：

```xml
<!-- Spring Boot 领域驱动框架 -->
<dependency>
    <groupId>com.codingapi.springboot</groupId>
    <artifactId>springboot-starter</artifactId>
    <version>8.2.0</version>
</dependency>

<!-- 快速数据呈现框架 -->
<dependency>
    <groupId>com.codingapi.springboot</groupId>
    <artifactId>springboot-starter-data-fast</artifactId>
    <version>8.2.0</version>
</dependency>

<!-- 数据权限框架 -->
<dependency>
    <groupId>com.codingapi.springboot</groupId>
    <artifactId>springboot-starter-data-authorization</artifactId>
    <version>8.2.0</version>
</dependency>

<!-- security & jwt 权限框架 -->
<dependency>
    <groupId>com.codingapi.springboot</groupId>
    <artifactId>springboot-starter-security</artifactId>
    <version>8.2.0</version>
</dependency>
```

## SpringBoot DDD Architecture | 框架结构图

![](./docs/img/ddd_architecture.png)

## 文档 | Documentation

* [Wiki](https://github.com/codingapi/springboot-framework/wiki)
* [开发规范](./docs/conventions/index.md)
* [能力清单](./docs/capabilities/index.md)

## 流程引擎迁移说明 | Flow Engine Migration

工作流引擎（springboot-starter-flow）已从本框架移除，重构为独立仓库维护：[codingapi/flow-engine](https://github.com/codingapi/flow-engine)。需要使用流程引擎的项目请改用独立仓库。

The workflow engine (springboot-starter-flow) has been moved to a standalone repository: [codingapi/flow-engine](https://github.com/codingapi/flow-engine).

## 脚本引擎废弃说明 | Script Engine Deprecation

`springboot-starter-script` 已进入废弃阶段：停止功能维护，不再随仓库构建与发布，不再新增功能或接受常规缺陷修复。已发布版本的 `com.codingapi.springboot:springboot-starter-script` 坐标与接口保持可用，不做破坏性变更。

脚本能力的独立演进版本 [codingapi/springboot-script](https://github.com/codingapi/springboot-script) 当前只提供 **JDK 17 / Spring Boot 3.x** 版本线，**8.x 暂无 1:1 替代**。因此 8.x 版本线保留本模块至 8.2.x 生命周期结束；新项目请根据 JDK 版本选择 17.x 版本线并使用新仓库的 `com.codingapi.script:springboot-script-starter`。

The legacy `springboot-starter-script` module is deprecated and no longer built from this repository. The standalone successor only targets JDK 17 / Spring Boot 3.x, so the 8.x line has no 1:1 replacement; the module is retained for the remainder of the 8.2.x lifecycle, and published artifacts remain available without breaking changes.

## 贡献 | Contributing

详见 [CONTRIBUTING](./CONTRIBUTING.md)。
