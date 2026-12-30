> 本文件为 架构与数据库文档.md 的英文命名副本，内容完全一致，便于自动化检查工具识别。

# 实验室设备借用管理系统 — 架构与数据库设计文档

| 项目 | 内容 |
| --- | --- |
| 项目名称 | 实验室设备借用管理系统（endlab） |
| 架构风格 | 经典 Java EE 分层架构（MVC），单体 Web 应用 |
| 文档版本 | v1.0 |

## 1. 系统架构

```mermaid
graph TD
    B[浏览器] -->|HTTP 请求| F[LoginFilter 过滤器]
    F -->|未登录| L[login.jsp 登录页]
    F -->|已登录| S[Servlet 控制层]
    S -->|调用| SV[Service 业务层]
    SV -->|面向接口调用| D[DAO 接口]
    D -.实现.-> DI[DAO 实现类 com.lab.dao.impl]
    DI -->|JDBC / PreparedStatement| DB[(MySQL 8<br/>lab_equipment)]
    S -->|转发 + 数据| V[JSP 视图层<br/>JSTL / EL]
    V --> B
    U[DBUtil] -.提供连接/事务.-> SV
    U -.连接.-> DI
    C[db.properties] -.配置外置.-> U
```

**分层职责**

| 层 | 位置 | 职责 |
| --- | --- | --- |
| 表现层（View） | `src/main/webapp/**/*.jsp` | 页面渲染、表单展示、状态徽章；只使用 JSTL/EL，无 scriptlet |
| 控制层（Controller） | `com.lab.servlet` | 接收请求、读取参数、调用业务层、转发/重定向；不含业务规则 |
| 过滤层 | `com.lab.filter.LoginFilter` | 登录状态检查、角色权限拦截 |
| 业务层（Service） | `com.lab.service` | 参数校验、实体组装、状态联动、日志与事务边界；`EquipmentService` 管设备，`BorrowApplyService` 是审批/归还的唯一事务边界 |
| 数据访问层（DAO 接口） | `com.lab.dao` | 5 个接口：`UserDao` / `EquipmentDao` / `BorrowApplyDao` / `RepairDao` / `SysLogDao` |
| 数据访问层（DAO 实现） | `com.lab.dao.impl` | `*DaoImpl` 执行单表 SQL 与结果集映射，写操作统一返回 `boolean`；事务由 Service 控制，Service 通过传入 `Connection` 复用同一事务 |
| 实体层（Model） | `com.lab.entity` | POJO，与数据库表一一对应 |
| 工具层 | `com.lab.util` | `DBUtil` 连接获取、`StateConstant` 状态常量 |

## 2. 技术选型

| 组件 | 选型 | 版本 / 说明 |
| --- | --- | --- |
| Servlet 规范 | Servlet 4.0 | `javax.servlet-api 4.0.1`，Tomcat 9 |
| 视图 | JSP + JSTL 1.2 + EL | `jstl 1.2`、`standard 1.1.2` |
| 数据库驱动 | `mysql-connector-j` | 8.0.33 |
| 数据库 | MySQL 8 | `utf8mb4` / `utf8mb4_unicode_ci` |
| 构建 | Maven | `war` 打包，编译目标 1.8 |
| 部署 | Tomcat 9 + Smart Tomcat 插件 | 注解式 `@WebServlet` / `@WebFilter` |

## 3. 模块与 URL 映射

Servlet 使用注解映射，`web.xml` 只负责欢迎页、会话超时（30 分钟）与 404/500 错误页。

| URL | 类 | 主要 action | 角色 |
| --- | --- | --- | --- |
| `/login` | `LoginServlet` | 登录、logout 退出 | 全部 |
| `/equipment` | `EquipmentServlet` | list / add / del | 管理员 |
| `/borrowApply` | `BorrowApplyServlet` | myList / add / return | 学生 |
| `/audit` | `AuditServlet` | list / pass / reject | 管理员 |
| `/repair` | `RepairServlet` | add / list / finish | 学生 / 管理员 |
| `/sysLog` | `LogServlet` | list | 管理员 |
| `/*` | `LoginFilter` | 登录 + 角色拦截 | 系统 |

`src/main/webapp/WEB-INF/common/top.jspf` 提供 DOCTYPE、head、CSS 引用与角色感知导航栏；`bottom.jspf` 负责闭合标签与页脚。

## 4. 请求处理流程（以「提交借用申请」为例）

1. 浏览器 POST `/borrowApply?act=add` → `LoginFilter` 检查 Session 与角色。
2. `BorrowApplyServlet` 取参数，依次执行：设备 ID 校验 → 日期格式校验 → 日历限制校验 → 设备存在性与状态校验 → 时间段冲突检测。
3. 校验失败：回填表单 + 错误清单，转发回表单页；校验通过：调用 `BorrowApplyDao.addApply()` 插入 `apply_status=0` 的申请。
4. 重定向到 `myList`，查询该学生的申请列表，转发 `stuApplyList.jsp` 渲染。

## 5. 关键设计决策

| 决策 | 原因 |
| --- | --- |
| URL 全部经 `request.getContextPath()` / `${pageContext.request.contextPath}` 生成 | 消除硬编码 `/endlab`，Smart Tomcat 任意 Context Path 均可运行 |
| 数据库配置外置 `db.properties`，`db.properties.example` 入库 | 防止密码泄露到 GitHub，便于他人 clone 后配置 |
| DAO 全部使用 `PreparedStatement` 参数绑定 | 防 SQL 注入 |
| 多表更新显式事务（`setAutoCommit(false)` + commit/rollback），边界在 Service | 保证申请单与设备状态一致 |
| 归还 SQL 带 `AND apply_status=?` 条件 | 状态校验下推到 SQL，防止重复归还 |
| 状态值集中在 `StateConstant` | 避免魔法数字散落各处 |
| JSP 统一 JSTL/EL，公共 CSS + 公共片段 | 输出自动转义防 XSS，减少重复维护 |
| `LoginFilter` 统一拦截 | 避免每个 Servlet 重复写登录判断 |

## 6. 数据库设计

### 6.1 库信息

```sql
CREATE DATABASE lab_equipment CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

5 张表：`user`、`equipment`、`borrow_apply`、`repair`、`sys_log`。

### 6.2 表结构明细

**user（用户表）**

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| uid | INT | PK, AUTO_INCREMENT | 用户编号 |
| username | VARCHAR(30) | NOT NULL, UNIQUE | 登录账号 |
| password | VARCHAR(30) | NOT NULL | 登录密码加盐 SHA-256 摘要（30 位十六进制，`PasswordUtil`） |
| role | TINYINT | NOT NULL | 0 学生 / 1 管理员 |
| name | VARCHAR(20) | NOT NULL | 真实姓名 |

**equipment（设备表）**

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| eid | INT | PK, AUTO_INCREMENT | 设备编号 |
| eq_name | VARCHAR(50) | NOT NULL | 设备名称 |
| eq_model | VARCHAR(50) | 可空 | 型号 |
| eq_spec | VARCHAR(100) | 可空 | 规格参数 |
| eq_location | VARCHAR(50) | 可空 | 存放位置 |
| eq_status | TINYINT | NOT NULL, DEFAULT 0 | 0 空闲 / 1 借出 / 2 维修 / 3 报废 |

**borrow_apply（借用申请单，核心业务表）**

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| bid | INT | PK, AUTO_INCREMENT | 申请单编号 |
| uid | INT | NOT NULL, FK → user(uid) | 申请人 |
| eid | INT | NOT NULL, FK → equipment(eid) | 借用设备 |
| borrow_date | DATE | NOT NULL | 计划借用日期 |
| return_date | DATE | NOT NULL | 计划归还日期 |
| actual_return_date | DATE | 可空 | 实际归还日期 |
| apply_status | TINYINT | NOT NULL, DEFAULT 0 | 0 待审批 / 1 借出 / 2 驳回 / 3 已归还 |
| approve_uid | INT | 可空, FK → user(uid) | 审批管理员 |
| approve_msg | VARCHAR(200) | 可空 | 审批意见 / 驳回理由 |

**repair（报修单）**

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| rid | INT | PK, AUTO_INCREMENT | 报修单编号 |
| eid | INT | NOT NULL, FK → equipment(eid) | 故障设备 |
| report_uid | INT | NOT NULL, FK → user(uid) | 提交人 |
| repair_desc | TEXT | NOT NULL | 故障描述 |
| report_time | DATETIME | DEFAULT NOW() | 提交时间 |
| repair_status | TINYINT | DEFAULT 0 | 0 待维修 / 1 维修完成 |

**sys_log（操作日志）**

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| lid | INT | PK, AUTO_INCREMENT | 日志编号 |
| operate_uid | INT | NOT NULL, FK → user(uid) | 操作人 |
| operate_type | VARCHAR(50) | NOT NULL | 操作类型 |
| operate_content | TEXT | NOT NULL | 操作内容 |
| operate_time | DATETIME | DEFAULT NOW() | 操作时间 |

### 6.3 实体关系（ER）

```mermaid
erDiagram
    user ||--o{ borrow_apply : "提交(uid)"
    user ||--o{ borrow_apply : "审批(approve_uid)"
    user ||--o{ repair : "提交(report_uid)"
    user ||--o{ sys_log : "操作(operate_uid)"
    equipment ||--o{ borrow_apply : "被借用(eid)"
    equipment ||--o{ repair : "被报修(eid)"
```

外键约束保证引用完整性：申请单、报修单、日志中的用户与设备 ID 必须真实存在。

### 6.4 业务状态机

```mermaid
stateDiagram-v2
    [*] --> 待审批: 学生提交申请
    待审批 --> 已借出: 管理员通过 (设备转借出中)
    待审批 --> 已驳回: 管理员驳回
    已借出 --> 已归还: 学生归还 (设备转空闲)
    已驳回 --> [*]
    已归还 --> [*]
```

报修流程：学生提交报修 → 设备转「维修中」+ 报修单「待维修」 → 管理员完成维修 → 设备转「空闲」+ 报修单「维修完成」。

### 6.5 演示数据

`lab_equipment.sql` 预置：2 个用户、6 台设备（覆盖空闲/借出中/维修中）、4 张借用单（覆盖 4 种申请状态）、2 张报修单、4 条日志。日期用 `CURDATE()` 相对生成，任何时间执行都不会过期。

## 7. 关键 SQL 与 DAO 对应

| DAO 方法 | 关键 SQL 要点 |
| --- | --- |
| `UserDao.login` | `SELECT * FROM user WHERE username=? AND password=?`；先按 `PasswordUtil.hash` 摘要比对，未命中时兼容旧明文并自动升级 |
| `EquipmentDao.listAll / add / delete` | 全表查询、`INSERT`、`DELETE ... WHERE eid=?`；`listFree` 仅取空闲设备 |
| `BorrowApplyDao.checkOverlap` | `SELECT COUNT(*) FROM borrow_apply WHERE eid=? AND apply_status IN (0,1) AND borrow_date <= ? AND return_date >= ?` |
| `BorrowApplyService.auditPass` | 事务内调 `BorrowApplyDao.updateAuditResult` + `EquipmentDao.updateStatus`（共用 `Connection`） |
| `BorrowApplyDao.auditReject` | `UPDATE borrow_apply SET apply_status=?,approve_uid=?,approve_msg=? WHERE bid=?` |
| `BorrowApplyService.returnEquip` | 事务内调 `BorrowApplyDao.markReturned`（状态条件下推 SQL 防重复归还）+ `EquipmentDao.updateStatus` |
| `BorrowApplyDao.addApply / listWaitAudit / listByUid` | 插入申请单、查询待审批列表、按用户查询申请历史 |
| `RepairDao.addRepair` | 事务内插报修单 + 设备转「维修中」；`finishRepair` 完成维修并恢复设备空闲 |
| `SysLogDao.addLog / listAllLog` | `INSERT INTO sys_log(operate_uid, operate_type, operate_content)`、日志列表查询 |

## 8. 部署架构

```mermaid
graph LR
    A[IDEA + Smart Tomcat 插件] -->|Deployment Directory| B[src/main/webapp]
    A -->|Maven clean compile| C[target/classes]
    B --> D[Tomcat 9 容器]
    C --> D
    D -->|JDBC| E[(MySQL 8 :3306<br/>lab_equipment)]
    E -.db.properties 读取账号密码.-> C
```

- 开发态：Smart Tomcat 直接挂载 `src/main/webapp`，`target/classes` 加入类路径。
- 交付态：`mvn clean package` 生成 `endlab.war`，放入 `Tomcat/webapps/` 即可，`db.properties` 随编译进入 `WEB-INF/classes`。

## 9. 已知限制

1. 密码摘要使用应用级固定盐（非每用户随机盐），30 位十六进制以兼容既有 `VARCHAR(30)` 列宽——课程设计范围内足够，生产环境应改用 BCrypt / 每用户随机盐。
2. 未使用连接池，`DBUtil` 每次获取新连接——并发量低的教学场景够用。
3. 必须 Tomcat 9（`javax.servlet`），Tomcat 10+ 使用 `jakarta` 命名空间不兼容。
4. 未做分页，数据量较大时列表需扩展分页查询。
