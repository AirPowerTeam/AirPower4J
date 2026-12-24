<p align="center">
  <!--suppress HtmlRequiredAltAttribute -->
<img width="300" src="docs/img/airpower-bg.svg"/> <b>4J</b>
</p>

<p align="center">
  <img src="https://svg.hamm.cn?key=Lang&value=Java17&bg=green"/>
  <img src="https://svg.hamm.cn?key=Base&value=SpringBoot3"/>
  <img src="https://svg.hamm.cn?key=ORM&value=JPA"/>
  <img src="https://svg.hamm.cn?key=DB&value=MySQL"/>
  <img src="https://img.shields.io/maven-metadata/v.svg?label=Maven%20Central&metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fcn%2Fhamm%2Fairpower%2Fmaven-metadata.xml"/>
</p>

<p align="center">
<a href="https://github.com/AirPowerTeam/AirPower4J">GitHub</a> / <a href="https://gitee.com/air-power/AirPower4J">Gitee</a> / <a href="https://central.sonatype.com/namespace/cn.hamm">Maven</a>
</p>

## 目录

- [一、这是个什么项目](#一这是个什么项目)
- [二、如何引入](#二如何引入)
- [三、模块与包结构总览](#三模块与包结构总览)
- [四、通用约定](#四通用约定)
- [五、功能使用说明](#五功能使用说明)
  - [5.1 统一响应与错误码](#51-统一响应与错误码)
  - [5.2 CURD 四件套](#52-curd-四件套)
  - [5.3 查询、分页与排序](#53-查询分页与排序)
  - [5.4 权限与访问校验](#54-权限与访问校验)
  - [5.5 请求、日志与链路追踪](#55-请求日志与链路追踪)
  - [5.6 异步导出](#56-异步导出)
  - [5.7 事务](#57-事务)
  - [5.8 Cookie](#58-cookie)
  - [5.9 Redis 缓存与分布式锁](#59-redis-缓存与分布式锁)
  - [5.10 邮件](#510-邮件)
  - [5.11 短信](#511-短信)
  - [5.12 文件存储](#512-文件存储)
  - [5.13 MQTT](#513-mqtt)
  - [5.14 开放接口 Open API](#514-开放接口-open-api)
- [六、完整接入示例](#六完整接入示例)
- [七、构建与测试](#七构建与测试)
- [八、注意事项](#八注意事项)
- [九、问题反馈与建议](#九问题反馈与建议)

---

## 一、这是个什么项目

**AirPower4J** 是 AirPower 系列的 Spring Boot 3 后端公共包，基于 **Java 17 + Spring Boot 3.5.x + JPA/MySQL**，底层依赖 `cn.hamm:airpower-core`（统一响应、异常、脱敏、字典、加解密等基础能力，详见 [AirPower-Core README](https://github.com/AirPowerTeam/AirPower-Core)）。

本仓库提供的是「开箱即用的 Spring 集成能力」，按模块拆分成 9 个 artifact，可按需引入：

| 能力 | 模块 |
| --- | --- |
| 标准 CURD 控制器/服务、查询分页、权限、请求日志、异步导出、事务 | `airpower-api` |
| 统一错误码字典 | `airpower-exception` |
| Cookie 助手 | `airpower-cookie` |
| 邮件发送 | `airpower-email` |
| 短信（阿里云 / 腾讯云） | `airpower-sms` |
| 文件存储（本地 / 阿里云 OSS / 腾讯云 COS） | `airpower-file` |
| Redis 缓存、分布式锁、发布订阅 | `airpower-redis` |
| MQTT 客户端 | `airpower-mqtt` |
| 开放接口（签名、验签、加密、防重放） | `airpower-open` |

所有模块都通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册了各自的 `cn.hamm.airpower.<模块>.Auto`，**引入依赖即自动装配**，业务侧无需手工 `@ComponentScan` 这些包。

## 二、如何引入

推荐把父 POM 设为 `airpower`，由它统一管理所有内部依赖与第三方库版本：

```xml
<parent>
    <groupId>cn.hamm</groupId>
    <artifactId>airpower</artifactId>
    <version>20.0.0</version>
</parent>

<dependencies>
    <!-- 按需引入，版本由父 POM 管理，不要写 <version> -->
    <dependency>
        <groupId>cn.hamm</groupId>
        <artifactId>airpower-api</artifactId>
    </dependency>
    <dependency>
        <groupId>cn.hamm</groupId>
        <artifactId>airpower-redis</artifactId>
    </dependency>
</dependencies>
```

也可以只把本仓库当作 BOM 用，保留你自己的父 POM：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>cn.hamm</groupId>
            <artifactId>airpower</artifactId>
            <version>20.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

版本配套关系（父 POM 锁定）：`airpower 20.0.0` / `airpower-core 20.0.0` / Spring Boot `3.5.16` / Jackson `2.22.3` / Java 17。各模块传递依赖已声明完整，例如 `airpower-open` 会带进 `api`、`redis`、`cookie`、`spring-boot-starter-aop`；`airpower-file` 会带进 OSS/COS SDK。

## 三、模块与包结构总览

| 模块 artifactId | 根包 | 关键类 / 注解 | 主要用途 |
| --- | --- | --- | --- |
| `airpower-api` | `cn.hamm.airpower.api` | `@Api`、`ApiController`、`CurdController`、`CurdService`、`CurdEntity`、`@Extends`、`QueryHelper`、`PermissionUtil`、`ExportHelper`、`RequestUtil`、`TransactionHelper` | REST 控制器基类、标准 CURD、查询分页、权限、请求处理、异步导出、事务 |
| `airpower-exception` | `cn.hamm.airpower.exception` | `Errors` | 全局错误码字典（实现 `IException` + `IDictionary`） |
| `airpower-cookie` | `cn.hamm.airpower.cookie` | `CookieHelper`、`CookieConfig` | 构造带默认安全属性的 Cookie |
| `airpower-email` | `cn.hamm.airpower.email` | `EmailHelper` | 发送 HTML 邮件与验证码 |
| `airpower-sms` | `cn.hamm.airpower.sms` | `SmsHelper`、`AbstractSmsFactory`、`@SmsPlatform` | 阿里云 / 腾讯云短信 |
| `airpower-file` | `cn.hamm.airpower.file` | `FileHelper`、`AbstractFilePlatformFactory`、`@FilePlatform` | 本地 / OSS / COS 文件上传、删除、预签名 URL |
| `airpower-redis` | `cn.hamm.airpower.redis` | `RedisHelper`、`RedisConfig`、`RedisConfigurer` | 缓存、分布式锁（看门狗）、发布订阅、Spring Cache 配置 |
| `airpower-mqtt` | `cn.hamm.airpower.mqtt` | `MqttHelper`、`MqttConfig` | 创建 MQTT 客户端、发布消息 |
| `airpower-open` | `cn.hamm.airpower.open` | `@OpenApi`、`OpenApiAspect`、`OpenRequest`、`OpenResponse`、`IOpenApp`、`IOpenAppService` | 对外接口签名校验、加解密、IP 白名单、防重放 |

`airpower-api` 内部按功能分包：

| 子包 | 内容 |
| --- | --- |
| `...api.annotation` | `@Api`、`@DisableRequestLog`、`@DisableResponseLog` |
| `...api.base` | `ApiConfig`（全局配置）、`ApiController`、`ApiService` |
| `...api.curd` | `Curd`、`CurdController`、`CurdService`、`CurdEntity`、`ICurdRepository`、`@Extends`、`@NullEnable`、`CurdUtil` |
| `...api.query` | `QueryHelper`，以及 `page` / `request` / `search` / `sort` 子包 |
| `...api.permission` | `@Permission`、`IPermission`、`PermissionUtil` |
| `...api.export` | `ExportConfig`、`ExportHelper`、`QueryExport` |
| `...api.interceptor` | 异常 / 请求 / 响应拦截器与 `RequestCacheFilter` |
| `...api.requestlog` | `IRequestLogWriter`、`RequestLogData`、`RequestLogCollector`、`RequestLogInterceptor`（采集与写入分离） |
| `...api.access` | `Access`、`AccessConfig` |
| `...api.transaction` | `TransactionHelper` |
| `...api`（根） | `RequestUtil`（IP 解析等） |

## 四、通用约定

1. **自动装配**：每个模块独立注册 `Auto` 配置类，引入依赖即生效；业务代码接管自己的包扫描即可。
2. **配置前缀**：一律以 `airpower.` 为根，例如 `airpower.api.*`、`airpower.file.*`、`airpower.sms.*`、`airpower.redis.*`、`airpower.open.*`。两个例外：`airpower.curd.access.*`（授权有效期）和 `airpower.curd.export.*`（导出目录）。
3. **配置同步时机**：`ApiConfig.apply()`、`OpenConfig.apply()` 在 `@PostConstruct` 把配置同步到静态工具类，运行期改配置不会自动生效。
4. **响应体**：控制器统一返回 `cn.hamm.airpower.core.Json`（`code` / `message` / `data` / `traceId`）。
5. **异常体系**：业务异常统一用 `ServiceException`（core）或本仓 `Errors` 枚举的 `whenXxx()`/`show()` 断言；缓存失败抛 `ServiceException(5022)`；邮件 `sendEmail` 抛受检 `MessagingException`；MQTT 抛受检 `MqttException`。
6. **实体四件套**：实体继承 `CurdEntity<E>`、仓储继承 `ICurdRepository<E>`、服务继承 `CurdService<E,R>`、控制器继承 `CurdController<E,S,R>` 并标注 `@Api` 与 `@Extends`。
7. **泛型必须写在直接父类第一段**：`CurdService` / `CurdController` / `ApiService` 都靠反射解析直接父类的第一段泛型拿实体类，中间插一层父类会导致解析失败。
8. **`@Extends` 必须写全**：这是破坏性约定，整条继承链都没标注时所有 CURD 接口都不可用（开发期即暴露，不会误开放），详见 5.2。
9. **钩子分两层**：`CurdController` 和 `CurdService` 各有一套同名的 `beforeXxx` / `afterXxx` 钩子，一次请求会分别执行，改扩展点前先确认改的是哪一层。
10. **原地修改**：多处工具与框架方法会直接改写传入对象（如 `excludeReadOnly()`、`CurdService.saveToDatabase`），需要保留原始值请先 `copy()`。

## 五、功能使用说明

### 5.1 统一响应与错误码

`Json` 来自 core，常用工厂方法：

| 方法 | 说明 |
| --- | --- |
| `Json.success(String message)` | 成功响应 |
| `Json.data(Object data)` / `Json.data(Object data, String message)` | 携带数据的成功响应 |
| `Json.error(String message[, int code[, Object data]])` | 错误响应 |
| `Json.error(IException<?> error[, String message[, Object data]])` | 由错误枚举生成响应 |
| `Json.show(int code, String message, Object data)` | 完全自定义三段内容 |
| `Json.create()` | 新建默认响应对象，可用 setter 灵活赋值 |

本仓 `Errors` 枚举实现了 `IException<ServiceException>` 与 `IDictionary`，因此可以直接当断言工具用（`whenNull` / `whenEmpty` / `when` / `show` 等，条件成立即抛异常），也可直接 `throw new ServiceException(Errors.XXX)`：

```java
import static cn.hamm.airpower.exception.Errors.*;

DATA_NOT_FOUND.whenNull(user);                       // user 为 null → 抛 code=404
PARAM_INVALID.when(!StringUtils.hasText(name));      // 条件成立 → 抛 code=4002
FORBIDDEN_EXIST.show("名称 " + name + " 已存在");     // 覆盖错误文案
throw new ServiceException(FORBIDDEN_DELETE_USED);    // 直接用枚举构造异常
```

常用错误码：

| 枚举 | code | 文案 |
| --- | --- | --- |
| `PARAM_MISSING` / `PARAM_INVALID` | 4001 / 4002 | 缺少必要参数 / 参数校验失败 |
| `UNAUTHORIZED` / `FORBIDDEN` | 401 / 403 | 身份失效 / 无权操作 |
| `DATA_NOT_FOUND` | 404 | 没有查到相关数据 |
| `REQUEST_METHOD_UNSUPPORTED` / `REQUEST_CONTENT_TYPE_UNSUPPORTED` | 405 / 415 | 请求方法 / 数据类型不支持 |
| `SERVICE_ERROR` / `API_SERVICE_UNSUPPORTED` | 500 / 501 | 服务异常 / 接口未实现 |
| `DATABASE_ERROR` / `REDIS_ERROR` / `EMAIL_ERROR` | 5021 / 5022 / 5023 | 数据库 / Redis / 邮件异常 |
| `FORBIDDEN_DELETE_USED` / `FORBIDDEN_UPLOAD_MAX_SIZE` | 40301 / 40302 | 数据使用中 / 文件过大 |
| `FORBIDDEN_DISABLED` / `FORBIDDEN_EXIST` | 40303 / 40311 | 已禁用 / 数据已存在 |

> 如需自定义业务错误码，新建枚举实现 `cn.hamm.airpower.core.exception.IException` 即可，用法与 `Errors` 完全一致。

### 5.2 CURD 四件套

#### 5.2.1 四件套最小代码

```java
// 1) 实体：自带 id / isDisabled / createTime / updateTime，以及 copy()、copyOnlyId()
@Entity
@Table(name = "demo")
@Description("演示实体")
public class DemoEntity extends CurdEntity<DemoEntity> {
    @Description("用户名")
    @Column(unique = true)
    private String username;
    // getter / setter（@Accessors(chain = true) 可选）
}

// 2) 仓储：@NoRepositoryBean，业务接口继承后即拥有 JPA 能力
public interface DemoRepository extends ICurdRepository<DemoEntity> {
}

// 3) 服务：实体泛型必须是 extends 的第一段
public class DemoService extends CurdService<DemoEntity, DemoRepository> {
}

// 4) 控制器：@Api 提供类级路径，@Extends 显式声明开放的接口
@Api("/demo")
@Extends({
        Curd.Add, Curd.Delete, Curd.Disable, Curd.Enable,
        Curd.GetDetail, Curd.GetList, Curd.GetPage, Curd.Update,
        Curd.Export, Curd.QueryExport
})
public class DemoController extends CurdController<DemoEntity, DemoService, DemoRepository> {
}
```

`CurdEntity` 自带字段：

| 字段 | 说明 |
| --- | --- |
| `Long id` | 自增主键，`WhenUpdate` / `WhenIdRequired` 分组必填 |
| `Boolean isDisabled` | `@ReadOnly`，禁用标志，默认 0 |
| `Long createTime` / `Long updateTime` | `@ReadOnly`，毫秒时间戳，由框架自动维护 |

`CurdEntity.copy()` 是**浅拷贝**，`copyOnlyId()` 只复制 ID；两者都要求子类保留无参构造。

#### 5.2.2 `@Extends` 的破坏性规则（务必先读）

`@Extends` 是当前版本最重要的约定：

- **只能写 `value` 一个属性**，且必须**写全**：没有「排除」语义，也不存在「继承父类再减几项」。
- 多层继承时**距离最近的那层说了算**：子类写了就完全替换父类声明，不做合并。
- **整条继承链都没标注时一个接口都不开放**，也不会生成权限记录。
- 未声明的接口在**运行期**调用会抛 `API_SERVICE_UNSUPPORTED`（501），编译期不会拦截。

`Curd` 枚举的 10 个可选值：

| 枚举 | key | 方法名 | 含义 |
| --- | --- | --- | --- |
| `Curd.Add` | 1 | `add` | 添加 |
| `Curd.Delete` | 2 | `delete` | 删除 |
| `Curd.Disable` | 3 | `disable` | 禁用 |
| `Curd.Enable` | 4 | `enable` | 启用 |
| `Curd.GetDetail` | 5 | `getDetail` | 查询详情 |
| `Curd.GetList` | 6 | `getList` | 列表查询 |
| `Curd.GetPage` | 7 | `getPage` | 分页查询 |
| `Curd.Update` | 8 | `update` | 修改 |
| `Curd.Export` | 9 | `export` | 创建导出任务 |
| `Curd.QueryExport` | 10 | `queryExport` | 查询异步导出结果 |

#### 5.2.3 控制器端点

继承 `CurdController` 后自动获得以下 `POST` 端点（路径 = `@Api.value` + 下表），全部返回 `Json`：

| 端点 | 入参 | 说明 |
| --- | --- | --- |
| `POST /add` | `@Validated(WhenAdd.class) E` | 新增，只返回含 ID 的实体 |
| `POST /update` | `@Validated(WhenUpdate.class) E` | 修改，只返回含 ID 的实体 |
| `POST /delete` | `@Validated(WhenIdRequired.class) E` | 删除 |
| `POST /disable` / `POST /enable` | `@Validated(WhenIdRequired.class) E` | 禁用 / 启用 |
| `POST /getDetail` | `@Validated(WhenIdRequired.class) E` | 详情 |
| `POST /getList` | `QueryListRequest<E>` | 不分页列表 |
| `POST /getPage` | `QueryPageRequest<E>` | 分页列表 |
| `POST /export` | `QueryListRequest<E>` | 创建异步导出任务（强制丢弃客户端排序） |
| `POST /queryExport` | `QueryExport` | 查询导出结果 |

校验分组定义在 `ICurdAction`：`WhenAdd`、`WhenUpdate`、`WhenIdRequired`。实体字段按需声明 `@NotNull(groups = WhenAdd.class)` 等即可。

#### 5.2.4 服务层常用方法

`CurdService` 的方法几乎全是 `final`，扩展请重写 `beforeXxx` / `afterXxx` 钩子：

| 方法 | 说明 |
| --- | --- |
| `long add(E source)` / `E addAndGet(E source)` | 新增，前者返回主键，后者回查完整实体；**会强制清空传入的 ID** |
| `void update(E source)` / `void update(E source, boolean withNull)` | 修改；`withNull=true` 时所有 null 字段都写库，会绕过 `@NullEnable` |
| `void updateWithLock(long id, Consumer<E> consumer)` | 悲观锁读 → 改 → 写，加锁读必须是事务第一个 DB 操作 |
| `E get(long id)` / `E getMaybeNull(long id)` | 详情；`getMaybeNull` 吞掉所有异常（不只是未找到） |
| `E getForUpdate(long id)` / `E getWithEnable(long id)` | 加锁读 / 校验未禁用的读 |
| `List<E> query(E filter[, Sort sort])` | **模糊**匹配查询（配合 `@Search`） |
| `List<E> filter(E filter[, Sort sort])` | **强匹配**查询 |
| `PageData<E> queryPage(Page page[, E filter[, Sort sort]])` | 模糊分页 |
| `PageData<E> filterPage(E filter[, Page page[, Sort sort]])` | 强匹配分页 |
| `void delete(long id)` / `enable(long id)` / `disable(long id)` | 删除 / 启用 / 禁用 |
| `String createExportTask(QueryPageRequest<E> q)` | 创建异步 CSV 导出任务，立即返回文件编码 `fileCode` |
| `(Lombok) getExportHelper()` / `getRedisHelper()` | 继承 `ApiService` 得到的工具入口 |

钩子清单（默认原样返回或空实现）：`beforeAdd` / `afterAdd` / `beforeUpdate` / `afterUpdate` / `afterSaved` / `beforeDelete` / `afterDelete` / `beforeDisable` / `afterDisable` / `beforeEnable` / `afterEnable` / `beforeGet` / `afterGet` / `beforeGetList` / `afterGetList` / `beforeGetPage` / `afterGetPage` / `beforeExportQuery` / `afterExportQuery` / `beforeSaveToDatabase` 等。

```java
public class DemoService extends CurdService<DemoEntity, DemoRepository> {
    @Override
    protected DemoEntity beforeAdd(DemoEntity source) {
        source.setUsername(source.getUsername().trim());
        return source;
    }
}
```

> `afterUpdate` 内不要再调用 `update(E)`（会循环调用），需要再保存请用 `updateToDatabase(E)`。

#### 5.2.5 字段级注解

| 注解 | 位置 | 作用 |
| --- | --- | --- |
| `@NullEnable(value=true)` | 字段 | 默认修改时 null 字段被忽略；标记后 null 也写库（仅 `withNull=false` 路径生效） |
| `@Search(fullLike=false)` | 字段/getter | 标记模糊搜索字段；false 为前缀匹配 `LIKE '值%'`，true 为全模糊 `LIKE '%值%'` |
| `@SearchEmpty(value=true)` | 字段/getter | 空字符串也参与查询（只查空串）；未标记时空串视为「不筛选」 |
| `@Api("/path")` | 控制器类 | 组合 `@RestController` + `@RequestMapping`，`value` 必填 |
| `@DisableRequestLog` / `@DisableResponseLog` | 方法 | 单独关闭某个接口的请求 / 响应日志 |

`CurdUtil.scanEntity("com.example")` 可扫描指定包下命名以 `Entity` 结尾的 `@Entity` 类，生成含字段、类型、描述、字典选项、唯一约束的元数据列表，适合做代码生成或元数据接口。

### 5.3 查询、分页与排序

请求/响应模型：

| 类 | 关键字段 | 说明 |
| --- | --- | --- |
| `QueryRequest<M>` | `M filter` | 查询基类，filter 为 null 表示不筛选 |
| `QueryListRequest<M>` | `Sort sort` | 不分页查询请求 |
| `QueryPageRequest<M>` | `Page page` | 分页查询请求，继承 `QueryListRequest` |
| `QueryPageResponse<M>` | `Sort sort` | 分页响应，**回带本次排序**，前端翻页应原样传回 |
| `PageData<M>` | `total` / `pageCount` / `list` / `Page page` | 通用分页数据 |
| `Page` | `pageNum=1` / `pageSize` | 页码从 1 开始；`pageSize` 为空时由框架补默认值 |
| `Sort` | `field` / `direction` | `Sort.ASC="asc"`、`Sort.DESC="desc"`；只有忽略大小写等于 `asc` 才升序，其余一律降序 |

```java
QueryPageRequest<DemoEntity> req = new QueryPageRequest<>();
req.getPage().setPageNum(1).setPageSize(20);
req.setSort(new Sort().setField("createTime").setDirection(Sort.DESC));
DemoEntity filter = new DemoEntity();
filter.setUsername("hamm");
req.setFilter(filter);
QueryPageResponse<DemoEntity> resp = demoService.getPage(req);
```

`QueryHelper` 负责把上述模型翻译成 Spring Data 的 `Pageable` 和 `Specification`：页码/每页条数会被校正到配置范围，排序字段为空时用默认字段（`id`），并收集 `@Search` 字段生成模糊条件。相关配置：

```yaml
airpower:
  api:
    default-page-size: 20    # pageSize 缺省值
    min-page-size: 5         # 小于该值抬升到 5
    max-page-size: 1000      # 大于该值压到 1000
    default-sort-field: id   # 排序字段缺省值
```

### 5.4 权限与访问校验

`CurdController` 类上已标注 `@Permission`（默认 `login=true, authorize=true`），`Access` 描述两个开关：

| `Access` 属性 | 默认值 | 说明 |
| --- | --- | --- |
| `login` | `true` | 是否要求登录 |
| `authorize` | `true` | 是否做 RBAC 授权；**`login=false` 时该项一定不生效** |

> **重要**：`RequestInterceptor` 虽然实现了 `HandlerInterceptor` 并标注 `@Component`，但本包**没有**把它注册进 Spring MVC 的拦截器链。要启用登录校验与 RBAC，业务应用必须自行注册：
>
> ```java
> @Configuration
> public class WebConfig implements WebMvcConfigurer {
>     private final RequestInterceptor requestInterceptor;
>     public WebConfig(RequestInterceptor requestInterceptor) {
>         this.requestInterceptor = requestInterceptor;
>     }
>     @Override
>     public void addInterceptors(InterceptorRegistry registry) {
>         registry.addInterceptor(requestInterceptor).addPathPatterns("/**");
>     }
> }
> ```
>
> 未注册时，`@Permission` 只影响权限扫描结果，不会在请求期拦截。

身份令牌从请求参数或 `ApiConfig.authorizeHeader`（默认 `Authorization`）请求头读取，用 `airpower.api.access-token-secret` 验签；校验失败抛 401 的 `ServiceException`。控制器基类提供：

```java
long userId = getCurrentUserId();                       // 当前登录用户 ID
var token = getCurrentUserVerifiedToken();              // 已验签的令牌对象
Object role = token.getPayload("role");
```

`ApiController.CURRENT_USER_ID` 是存放当前用户 ID 的 request 属性名，可在自己的拦截器里写入以跳过令牌解析。方法上的 `@Permission` 会**整体覆盖**类上的声明（不是逐属性合并），覆写时两个属性都要写全：

```java
@Permission(login = true, authorize = false)   // 只要求登录，不校验 RBAC
@PostMapping("/custom")
public Json custom() { return Json.data(null); }
```

`PermissionUtil`（静态工具类）常用方法：

| 方法 | 说明 |
| --- | --- |
| `getWhatNeedAccess(Class, Method)` | 取得该方法最终需要的 `Access`（方法注解整体覆盖类注解） |
| `getPermissionIdentity(Class, Method)` | 生成权限标识：`基础标识:方法名` |
| `scanPermission(Class<?>\|String packageName, Class<P>)` | 扫描 `*Controller.class` 生成权限树，只收 `@Extends` 声明过且需要登录+授权的方法；空分组不入表 |
| `encodePassword(String password, String salt)` | `sha1(sha1(password+salt) + sha1(salt+password))`，密码/盐都不可为空 |

> 权限标识由类的全限定名派生：改名或移动类会让已入库的标识失效，需要重新同步权限。配置 `airpower.api.base-package-name` 用于从标识里裁掉根包名，`permission-with-package=true`（默认）让标识带包名以避免多模块同名控制器冲突。授权有效期配置：

```yaml
airpower:
  api:
    base-package-name: cn.example.project
    permission-with-package: true
    access-token-secret: your-secret-at-least-32-chars
  curd:
    access:
      authorize-expire-second: 86400   # 默认一天
```

### 5.5 请求、日志与链路追踪

`ApiConfig` 的开关：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `airpower.api.request-log` | `true` | 记录请求日志 |
| `airpower.api.response-log` | `true` | 记录响应日志 |
| `airpower.api.request-log-headers` | `Authorization, Referer, User-Agent` | 记录哪些请求头 |
| `airpower.api.trace-in-header` | `false` | true 时 traceId 写响应头而非 JSON 体；仅在请求头可信时开启 |
| `airpower.api.trust-proxy-header` | `""` | 信任哪个代理头取真实 IP；留空表示只取 TCP 对端，**默认不信任任何代理头** |
| `airpower.api.max-request-cache-limit` | `262144` | 请求体缓存上限（字节） |
| `airpower.api.request-log-blacklist` | `{}` | 请求日志 URL 黑名单，每条按正则 `find()` 匹配，命中即不采集 |

请求日志采集与写入分离：`RequestLogCollector`（Filter）只负责缓存请求/响应包体并拼装 `RequestLogData`，**不持久化**；
业务侧实现 `IRequestLogWriter.write(RequestLogData)` 并注册为 Bean 后，由采集器异步调用写入逻辑（未注册时直接放行）。
`RequestLogInterceptor` 在 MVC 阶段读取控制器方法的 `@Description` 作为接口名称，鉴权失败的请求也能记录。

`RequestUtil`（静态工具类）常用方法：

| 方法 | 说明 |
| --- | --- |
| `getIpAddress(HttpServletRequest)` | 取真实 IP：配置代理头时按头名取值，否则回退 `getRemoteAddr()`，都取不到返回空串 |
| `setTrustProxyHeader(String)` | 由 `ApiConfig.apply()` 在启动时调用，业务侧一般不用 |
| `isUploadRequest(ServletRequest)` | 判断是否文件上传请求（`RequestCacheFilter` 用它跳过包装） |
| `mapToQueryString(Map)` / `buildQueryUrl(String, Map)` | 拼查询串 / 拼带参数的 URL |

IP 链**从右往左**取（最右侧由离服务端最近的代理追加），并对字面量做严格校验；若配置了代理头，代理必须强制覆盖客户端传入的同名头，否则 IP 白名单/限流可被绕过。

`ExceptionInterceptor` 是 `@ControllerAdvice`，把异常统一转成 `Json`（HTTP 状态码一律 200，错误码放在包体里）。`RequestCacheFilter` 是 `Filter` Bean，会被 Servlet 容器自动注册，对非上传的 POST 请求做 `ContentCachingRequestWrapper` 包装以便重复读请求体；它内部吞掉所有异常只记日志，不会交给 `ExceptionInterceptor`。日志开关可单接口覆盖：

```java
@DisableRequestLog
@DisableResponseLog
@PostMapping("/sensitive")
public Json sensitive() { return Json.data(null); }
```

### 5.6 异步导出

继承 `CurdController` 并声明 `Curd.Export` / `Curd.QueryExport` 后即获得两个端点：`POST /export` 立即返回文件编码 `fileCode`，`POST /queryExport` 用该编码查询文件地址。服务端使用 core 的 `TaskUtil` 共享线程池异步写盘，任务自动继承提交线程的 TraceID。

导出目录配置（`exportPath` 默认空串，不配置会在导出时抛 500）：

```yaml
airpower:
  curd:
    export:
      export-path: /data/airpower/export
```

实际文件落在 `{导出根目录}/{yyyyMMdd}/{HHmmss}_{随机串}.csv`。`ExportHelper` 常用方法：

| 方法 | 说明 |
| --- | --- |
| `createExportTask(Supplier<String> supplier)` | 创建异步任务，返回 `fileCode`；后台 supplier 返回文件相对路径 |
| `getExportFileUrl(String fileCode)` | 按编码取地址；任务未写完时抛 404「文件暂未准备完毕」，客户端应重试 |
| `saveExportFileStream(InputStream in[, String extension])` | 流式保存并返回相对路径，默认后缀 `csv` |
| `getExportFilePath(String extension)` | 生成 `ExportFile`（含绝对目录、文件名、相对路径） |
| `saveCsvListToFile(ExportFile, List<String>)` | 追加写 CSV 行，首次写入才补 UTF-8 BOM |

> 导出文件内含 UTF-8 BOM，Excel/WPS 打开中文不乱码；以 `= + - @` 开头的单元格会加 `'` 前缀防公式注入。任务结果地址写入 Redis，因此导出依赖 `airpower-redis`。

### 5.7 事务

`TransactionHelper` 用 `REPEATABLE_READ` 隔离级别 + `rollbackFor=Exception.class` 包裹一段逻辑：

```java
// 无返回值：参数是本类嵌套的 TransactionHelper.Function，不是 java.util.function.Function
transactionHelper.run(() -> {
    demoService.add(a);
    demoService.add(b);
});

// 有返回值
DemoEntity entity = transactionHelper.run(() -> demoService.addAndGet(source));
```

`CurdService` 的所有写操作本身已经过事务封装。注意：加锁读（`getForUpdate` / `updateWithLock`）必须是事务里的**第一个数据库操作**，否则在 `REPEATABLE_READ` 下读视图已固定，并发场景会误判。

### 5.8 Cookie

`CookieHelper` 构造带统一安全属性的 Cookie，默认 `HttpOnly=true`、`Secure=true`、有效期 1 天、路径 `/`：

```java
@Autowired private CookieHelper cookieHelper;

response.addCookie(cookieHelper.getCookie("theme", "dark"));
response.addCookie(cookieHelper.getAuthorizeCookie(token)); // 名称取配置
```

```yaml
airpower:
  cookie:
    cookie-path: /
    auth-cookie-name: authorization-key
    cookie-http-only: true
    cookie-security: true
    cookie-max-age: 86400
```

### 5.9 Redis 缓存与分布式锁

引入 `airpower-redis` 需要应用提供 `RedisConnectionFactory`（`spring-boot-starter-data-redis` 会创建）。`RedisHelper` 使用**独占的** `RedisTemplate`，key/value 统一 UTF-8 字符串序列化，不修改容器里共享的 `redisTemplate`。

配置：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `airpower.redis.prefix` | `airpower:` | key 前缀，所有操作自动拼接 |
| `airpower.redis.cache-expire-second` | `60` | 默认缓存秒数 |
| `airpower.redis.lock-timeout` | `60000` | 锁租约毫秒数 |
| `airpower.redis.lock-wait-timeout` | `3000` | 获取锁最长等待毫秒数，≤0 只尝试一次 |
| `airpower.redis.lock-watchdog` | `true` | `runWithLock` 自动续期开关 |
| `airpower.redis.lock-watchdog-interval` | `0` | 续期周期毫秒，≤0 或大于租约一半时按租约 /3 |

普通缓存（失败抛 `ServiceException(5022)`，不会静默返回假值）：

```java
redisHelper.set("code", "123456", 300);      // 秒；<=0 表示永不过期
String code = (String) redisHelper.get("code");
boolean ok = redisHelper.setIfAbsent("lock:sign", 1, 60); // 原子写入，true 表示本次真正写入
long n = redisHelper.increment("counter");   // 自增 1
redisHelper.setExpireSecond("code", 60);
redisHelper.hasKey("code");
redisHelper.delete("code");
redisHelper.clearAll("code:*");             // SCAN 分批清理，只清本前缀下的数据
redisHelper.publish("channel", "hello");
```

实体缓存（key 用**全限定类名** + ID，避免同名类串号；JPA 代理会回溯到真实类型）：

```java
redisHelper.saveEntity(user);                // 过期时间取 cache-expire-second
redisHelper.saveEntity(user, 3600);
User cached = redisHelper.getEntity(User.class, 1L);
redisHelper.deleteEntity(user);
```

分布式锁基于 `SET NX PX` + Lua 原子释放/续期，带指数退避和随机抖动：

```java
// 推荐：自动续期 + 自动释放
redisHelper.runWithLock("order:1", () -> {
    // 临界区
});

// 手动控制
RedisHelper.Lock lock = redisHelper.lock("order:1", 30000, 3000); // lease, wait（毫秒）
try {
    redisHelper.renewLock(lock); // 长时间任务可续期
    // 临界区
} finally {
    redisHelper.releaseLock(lock);
}
```

> 另外，`RedisConfigurer` 启用了 Spring Cache，`@Cacheable` 的默认 TTL 为 10 分钟，value 用 `GenericJackson2JsonRedisSerializer` 序列化。

### 5.10 邮件

依赖 `spring-boot-starter-mail` 并提供 `JavaMailSender` Bean，发件人取 `spring.mail.username`：

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 465
    username: admin@example.com
    password: your-password
    properties:
      mail:
        smtp:
          ssl:
            enable: true
```

```java
@Autowired private EmailHelper emailHelper;

emailHelper.sendEmail("to@example.com", "标题", "<b>HTML 内容</b>");
emailHelper.sendCode("to@example.com", "验证码", "123456", "某某科技");
```

`sendCode` 使用内置 HTML 模板（含"五分钟内有效"文案）；两个方法都声明 `throws MessagingException`，未配置 `JavaMailSender` 会抛 `EMAIL_ERROR(5023)`。

### 5.11 短信

`SmsHelper` 按平台 key 路由，`airpower.sms.default-platform` **必须显式配置**（默认空串会导致 `getPlatform()` 抛异常）。内置平台：`ALIYUN_SMS`、`TENCENT_CLOUD_SMS`。

```yaml
airpower:
  sms:
    default-platform: ALIYUN_SMS
    aliyun:
      access-key-id: "..."
      access-key-secret: "..."
      endpoint: dysmsapi.aliyuncs.com
    tencent:
      secret-id: "..."
      secret-key: "..."
      tencent-sms-app-id: "..."
      region: ap-guangzhou
      endpoint: sms.tencentcloudapi.com
```

```java
@Autowired private SmsHelper smsHelper;

smsHelper.sendSmsCode("13800138000", "123456", "SMS_模板编号", "签名名称");
// 或切换平台：smsHelper.getPlatform("TENCENT_CLOUD_SMS")
```

`sendSmsCode` 构造的模板变量固定只有 `code` 一个键。腾讯云平台会自动给手机号补 `+86` 前缀，模板参数按 Map 迭代顺序填入，顺序需与模板变量一致。

### 5.12 文件存储

三个平台默认同时注册，切换只改配置；平台 key：`LOCAL`、`ALIYUN_OSS`、`TENCENT_CLOUD_COS`。

```yaml
airpower:
  file:
    upload-directory: upload           # 相对目录，会自动补尾部分隔符
    upload-max-size: 10485760          # 默认 10 MB
    default-platform: ALIYUN_OSS
    aliyun:
      access-key-id: "..."
      access-key-secret: "..."
      end-point: oss-cn-hangzhou.aliyuncs.com   # 只填域名，不带 http:// 或 Bucket 名
      bucket-name: my-bucket
    local:
      local-absolute-directory: /home/static/
    tencent:
      secret-id: "..."
      secret-key: "..."
      bucket-name: "..."
      region: ap-shanghai
```

```java
@Autowired private FileHelper fileHelper;

AbstractFilePlatformFactory platform = fileHelper.getPlatform(); // 默认平台
// 等价于 fileHelper.getPlatform("ALIYUN_OSS")
String path = platform.upload(multipartFile, "avatar"); // 返回相对路径
String url = platform.getUrl(path, 3600);               // 预签名 URL，秒；LOCAL 直接原样返回
platform.delete(path);
```

上传方法重载丰富：`upload(InputStream, relativeDirectory, fileName[, fileSizeLimit])`、`upload(MultipartFile, category[, fileSizeLimit])`、`upload(File, category[, fileSizeLimit])`；另有 `getFileName` / `getFileHash`（MD5）/ `getUploadDirectory(category[, isToday])` / `validateUploadFileExtension`。

注意：文件名按「文件 MD5 + 扩展名」生成，同内容文件重复上传会覆盖；传了 `fileSizeLimit` 回调会跳过默认大小校验。三个内置平台都**未实现 `download`**（调用会走基类默认实现抛异常），`delete` 在 LOCAL / OSS / COS 均可用。本地删除有目录穿越与逐级符号链接防护，且不允删除存储根目录。

### 5.13 MQTT

```yaml
airpower:
  mqtt:
    host: 127.0.0.1
    port: "1883"
    user: ""
    pass: ""
```

```java
@Autowired private MqttHelper mqttHelper;

mqttHelper.publish("topic/test", "hello");        // QoS 0，连接用完即关
MqttClient client = mqttHelper.createClient("client-id"); // 自己管理生命周期
```

`createClient()` 不传 ID 时随机生成；连接参数固定为 `cleanSession=false`、连接超时 30 秒、心跳 10 秒。`publish` 与 `createClient` 都声明 `throws MqttException`。

### 5.14 开放接口 Open API

开放接口提供一套「验签 → IP 白名单 → 时间戳 → nonce 防重放 → 业务 → 响应签名/加密」的完整链路。接入需三步：

**① 应用实体**：同时继承 `CurdEntity`（提供 `getIsDisabled()`）并实现 `IOpenApp`：

```java
public class OpenApp extends CurdEntity<OpenApp> implements IOpenApp {
    private String appKey;

    @Override public String getAppKey() { return appKey; }
    @Override public Boolean getIsEncrypted() { return true; }   // 是否加解密
    @Override public String getPublicKey() { return "-----BEGIN PUBLIC KEY-----..."; }
    @Override public String getIpWhiteList() { return "10.1.1.6 10.1.1.2"; } // 空格分隔，空=不限
}
```

**② 应用服务**：实现 `IOpenAppService` 并注册为 Spring Bean：

```java
@Service
public class OpenAppService implements IOpenAppService<OpenApp> {
    @Override public OpenApp getByAppKey(String appKey) { return repository.findByAppKey(appKey); }
}
```

**③ 接口方法**：加 `@OpenApi`，且**参数必须恰好一个 `OpenRequest`**，返回值必须是 `Json`（否则不触发响应封装）：

```java
@OpenApi
@PostMapping("/open/order")
public Json order(OpenRequest request) {
    OrderModel model = request.parse(OrderModel.class); // 自动 JSON 反序列化 + Bean Validation
    return Json.data(model);
}
```

请求信封结构与校验规则：

```json
{
  "appKey": "...",
  "payload": "签名/加密后的字符串",
  "signature": "SHA256withRSA 签名"
}
```

payload 解开后是 `OpenPayload`：`timestamp`（毫秒）、`nonce`（8~64 位）、`content`（业务 JSON）。要点：

- 验签对象是**原始 payload 字符串**（解密前），用**应用公钥**验签；加密时用**平台私钥**解密。
- 时间戳容差 ±5 分钟；nonce 用 Redis `SET NX` 保存 300 秒防重放（key 含 appKey 与 nonce 的 SHA-256）。
- 响应用**平台私钥**签名；开启加密时用**应用公钥**加密，最终仍包成 `OpenModel`（`appKey` / `payload` / `signature`）。
- 平台私钥必须配置在 `airpower.open.private-key`（PKCS#8、2048 位），应用公钥需 X509 格式且同为 2048 位。

```yaml
airpower:
  open:
    private-key: "-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----"
    open-base-code: 100000   # 开放接口错误码基数，默认 100000
```

> 开放接口的所有错误码 = 基础码 + `openBaseCode`（如 `SIGNATURE_INVALID` 实际为 100102）。注意 `SIGNATURE_REQUIRED` 与 `REPEAT_REQUEST` 同为 103。开放接口强依赖 Redis。

## 六、完整接入示例

把前面的片段串起来，一个最小可运行模块只需四个类 + 一份配置：

```java
// Entity
@Entity @Table(name = "demo") @Description("演示")
public class DemoEntity extends CurdEntity<DemoEntity> {
    @Description("用户名") @Column(unique = true)
    private String username;
}

// Repository
public interface DemoRepository extends ICurdRepository<DemoEntity> { }

// Service
public class DemoService extends CurdService<DemoEntity, DemoRepository> { }

// Controller
@Api("/demo")
@Extends({Curd.Add, Curd.Delete, Curd.GetDetail, Curd.GetList, Curd.GetPage, Curd.Update})
public class DemoController extends CurdController<DemoEntity, DemoService, DemoRepository> { }
```

应用主类正常写 `@SpringBootApplication` 即可，所有 `Auto` 配置由 Spring Boot 自动加载；业务包（如 `cn.example.project`）会被应用默认扫描到。

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: xxx
  jpa:
    hibernate:
      ddl-auto: update     # 开发期可用 create-drop，生产环境禁用

airpower:
  api:
    access-token-secret: 0123456789abcdef0123456789abcdef
    default-page-size: 20
    trust-proxy-header: ""
  curd:
    access:
      authorize-expire-second: 86400
```

数据库字符集建议 `utf8mb4_0900_ai_ci`。

## 七、构建与测试

环境要求：JDK 17 + Maven 3.9+。

```bash
mvn clean test               # 运行全部单元测试
mvn clean package            # 打包，同时产出 sources 与 javadoc jar
mvn clean install -DskipTests  # 安装到本地仓库
```

父 POM 默认启用了 GPG 签名与 `central-publishing-maven-plugin`（`autoPublish=true`），**本地执行 `install` / `deploy` 请加 `-Dgpg.skip=true`**，否则 `verify` 阶段会因没有签名密钥而失败。

> 每个模块 jar 内都打包了同名的 `logback-spring.xml`，可能与宿主应用的日志配置冲突；如不需要请在依赖中排除，或由应用自己的 `logback-spring.xml` 覆盖。

## 八、注意事项

1. **`@Extends` 是破坏性变更**：升级后所有下游控制器必须显式写全，否则接口全部不可用（详见 5.2.2）。
2. **泛型写在直接父类第一段**：`CurdService` / `CurdController` / `ApiService` 靠反射解析实体类型，中间插父类会解析失败。
3. **两套同名钩子**：`CurdController` 与 `CurdService` 各有 `beforeXxx` / `afterXxx`，一次请求会各执行一次。
4. **原地修改**：`excludeReadOnly()`、`saveToDatabase`、`desensitize()` 等直接改写对象；需要原始值请先 `copy()`。
5. **异常类型不统一**：`sendEmail` 抛受检 `MessagingException`、`MqttHelper` 抛受检 `MqttException`，其余多为运行时 `ServiceException`；缓存操作失败抛 `5022` 而非返回假值。
6. **令牌密钥**：`airpower.api.access-token-secret` 无默认值，使用登录/权限能力前必须配置，且长度**至少 32 位**（core 强制校验）；RSA 密钥必须 2048 位且格式正确。
7. **短信默认平台为空**：未配置 `airpower.sms.default-platform` 时调用 `getPlatform()` 会抛异常。
8. **文件命名规则**：上传文件按 MD5 命名，同内容会覆盖；上传目录必须是有效路径，为空会抛 4002。
9. **Redis key 前缀**：`RedisHelper` 所有 key 自动加 `airpower:` 前缀，`clearAll` 也只清理该前缀下的数据。
10. **开放接口**：强依赖 Redis；nonce 长度硬约束 8~64；错误码叠加 `openBaseCode`；`SIGNATURE_REQUIRED` 与 `REPEAT_REQUEST` 错误码重复。
11. **配置只在启动时同步**：`ApiConfig.apply()` / `OpenConfig.apply()` 在 `@PostConstruct` 执行，运行期改配置不会生效。
12. **分页边界**：`pageSize` 会被校正到 5~1000，`pageNum` 从 1 开始；`Sort.direction` 只有 `asc` 才升序，其余一律降序。

## 九、问题反馈与建议

如果有疑问或问题，欢迎加入开发者交流 QQ 群（555156313），更推荐发起 [GitHub issue](https://github.com/AirPowerTeam/AirPower4J/issues/new) / [Gitee issue](https://gitee.com/air-power/AirPower4J/issues/new)。

如果你对全栈感兴趣，也可以看看 `@airpower/web`（[GitHub](https://github.com/AirPowerTeam/AirPower-Web) / [Gitee](https://gitee.com/air-power/AirPower-Web)），基于 Vue3 / TypeScript / ElementPlus / Vite，与本项目搭配使用。

---

<p align="center">
ATTENTION: Contributor list is just for fun!!!
</p>
