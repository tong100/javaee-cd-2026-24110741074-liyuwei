# AI 辅助开发日志（AI_LOG）

> 项目：实验室设备借用管理系统（Java EE 课程设计）
> AI 工具：WorkBuddy（AI 编程助手）
> 记录范围：2026-10-29 ~ 2026-12-28

## 一、使用原则

- AI 负责：代码重构、问题定位、样式与文档生成、Git 操作指导。
- 人工负责：需求确认、环境搭建（IDEA / Tomcat / MySQL）、数据库脚本执行、功能验证、最终决策。
- 所有 AI 产出的代码均经过 **Maven 编译验证 + 浏览器功能验证 + 人工审阅** 后才保留。
- 涉及账号密码、个人身份等敏感信息的内容不由 AI 生成，由本人在本地配置。

## 二、开发会话记录

| 序号 | 日期 | 事项 | AI 完成的工作 | 本人完成的工作 | 验证结果 |
| --- | --- | --- | --- | --- | --- |
| 1 | 2026-10-29 | 项目整体重构 | 消除硬编码 `/endlab` 路径（改用 `contextPath`）；数据库密码外置到 `db.properties` 并提供 example 模板；`web.xml` 升级 Servlet 4.0；新增 `LoginFilter` 登录与角色拦截；抽取公共 `style.css` 与 `top.jspf`；JSP 改用 JSTL/EL；删除死代码 `ReturnServlet`、`repairSubmit.jsp` | 在 IDEA 中 Reload Maven 项目，确认结构 | `mvn clean compile` BUILD SUCCESS |
| 2 | 2026-10-29 | MySQL 建表 | 讲解 `source` 命令执行 `lab_equipment.sql`、`SHOW TABLES` 验证方法，说明路径正斜杠、分号等常见坑 | 在 MySQL 命令行实际操作，补插测试账号 | 5 张表建成，admin/stu01 可查 |
| 3 | 2026-10-29 | 登录失败排查 | 分层定位：直接用 JDBC、用项目自身 `DBUtil`+`UserDao` 跑探针，证明数据库/驱动/代码均正常；翻 Tomcat 日志对齐时间线；改造 DAO 抛出真实异常、Servlet 显示真实报错、显式加载驱动 | 重启 IDEA 与 Smart Tomcat，按步骤重试 | 定位为时序问题与运行环境异常被吞 |
| 4 | 2026-10-29 | 登录后页面 500 | 从 `localhost.2026-10-29.log` 找到 `Failed to parse the expression [${eq.eid}]`，判定 `eq` 是 EL 保留关键字；循环变量改名 `item` | 重启 Tomcat 验证 | 登录成功进入设备管理页 |
| 5 | 2026-10-29 | 界面样式未生效 / UI 改进 | 定位到内页缺少 `<head>` 与 CSS `<link>`；`top.jspf` 补全文档骨架、新增 `bottom.jspf`；按学习通风格重写全站 CSS | 提供参考截图，确认视觉风格 | 重启后蓝白风格界面正常显示 |
| 6 | 2026-11-03 | 交付准备 | 补全演示数据（借用单覆盖 4 种状态、报修单、日志）；重写 README；修正配置模板中文转义；新增 `.gitattributes`；分支改名 `main`；模拟 clone 验证 | 确认作业要求（Java EE 技术栈、只交仓库链接） | 临时库实测脚本执行成功，clone 后关键文件齐全、密码文件未泄露 |
| 7 | 2026-11-03 | 推送 GitHub | 指导 IDEA 内置 GitHub 插件登录、配置便携版 `git.exe` 路径、Share Project on GitHub | 在 IDEA 中完成授权与分享 | 仓库创建成功，Public 可见 |
| 8 | 2026-12-28 | 新增设备表单错位 | 定位为 5 字段 inline flex 宽度溢出；改网格布局 `.form-grid`，按钮独立一行；清理 `login.jsp` 误敲的 `.3` | 提供错位截图 | 参数名与 `EquipmentServlet` 核对一致 |
| 9 | 2026-12-28 | 同步远程仓库 | 处理 `push rejected`（远程多出网页上传的提交），用 rebase 合并后推送；验证 raw 文件内容 | 改名仓库、提供新地址 | GitHub 上代码为最新版本 |
| 10 | 2026-12-28 | 补齐交付文档 | 生成本日志、需求文档、架构与数据库文档 | 提出文档需求 | 随本次提交推送 |

## 三、典型问题排查记录（体现「先定位根因，再一次性修复」）

1. **EL 表达式解析失败**
   报错 `Encountered "eq"` → 根因是 `c:forEach` 循环变量名 `eq` 与 EL 相等运算符关键字冲突。修复：改名 `item`，并审计全站 `var` 名无其他保留字冲突。

2. **页面完全无样式**
   并非 CSS 写错，而是 `top.jspf` 从导航栏开始输出，页面没有 `<head>`，`<link>` 从未进入响应。修复：把 DOCTYPE / head / CSS 引用 / body 骨架移入公共片段。

3. **登录一直提示"账号或密码错误"**
   DAO 吞掉异常只打印堆栈，页面统一显示误导性文案；同时 Tomcat 日志显示失败请求都发生在数据插入之前。修复：异常上抛、页面显示真实原因，显式 `Class.forName` 加载驱动，并核对时间线。

4. **推送被拒绝 `fetch first`**
   远程存在网页上传产生的提交。修复：`git pull --rebase origin main` 后再推送，未丢失任何已有文件。

## 四、AI 使用边界说明

- 未让 AI 生成：数据库真实密码、GitHub 账号凭据、实验报告正文、个人信息。
- `db.properties` 为本地私有文件，已被 `.gitignore` 忽略，仓库中只有不含真实密码的 `db.properties.example` 模板。
- AI 提供的是实现方案与代码，最终功能是否达标由本人通过 Smart Tomcat 实际运行验证。
