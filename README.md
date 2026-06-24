# 简易留言板系统

基于 **Thymeleaf 3.0 + Bootstrap 5 + Servlet + JavaBean** 的 MVC 模式留言板 Web 应用，内嵌 Tomcat 10，一键启动。

## 技术栈

| 层级 | 技术 |
|------|------|
| 模板引擎 | Thymeleaf 3.1 |
| 前端 | Bootstrap 5.3 + Bootstrap Icons 1.11 |
| 控制器 | Jakarta Servlet 6.0（内嵌 Tomcat 10.1） |
| 模型 | JavaBean（User / Liuyan） |
| 数据库 | MySQL 8.0 + JDBC |
| 构建 | Maven + Shade Plugin（Fat JAR） |
| JDK | 17+ |

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0（root / 123456，或修改 `DB.java` 中的连接信息）
- Maven 3.6+（仅构建需要）

### 1. 初始化数据库

```sql
create database liuyan;
use liuyan;

Create table userTable (
    id int(11) primary key auto_increment,
    Username varchar(20),
    Password varchar(20)
);

Create table lyTable (
    id int(11) primary key auto_increment,
    userId int(11) references userTable(id),
    date datetime,
    title varchar(20),
    content varchar(500)
);
```

> 或直接执行项目根目录下的 `init.sql`

### 2. 构建

```bash
cd liuyan
mvn package -DskipTests
```

### 3. 启动

```bash
java -jar target/liuyan.jar
```

> Windows 下也可双击 `start.bat`

### 4. 访问

浏览器打开 `http://localhost:8080/`

---

## 项目结构

```
liuyan/
├── pom.xml                          # Maven 配置（Thymeleaf + MySQL + Shade）
├── start.bat                        # Windows 一键启动脚本
├── init.sql                         # 数据库初始化 SQL
├── README.md
└── src/main/
    ├── java/
    │   ├── App.java                 # 启动入口，程序化注册全部组件
    │   ├── config/
    │   │   ├── ThymeleafConfig.java         # 模板引擎配置
    │   │   ├── ThymeleafInitializer.java    # 自动初始化监听器
    │   │   └── FormUtils.java              # UTF-8 表单数据解析工具
    │   ├── db/
    │   │   └── DB.java                     # 数据库操作（CRUD）
    │   ├── model/
    │   │   ├── User.java                   # 用户实体
    │   │   └── Liuyan.java                 # 留言实体
    │   └── servlet/
    │       ├── ViewServlet.java            # 纯页面渲染
    │       ├── MainServlet.java            # 登录 + 留言列表 + 我的留言
    │       ├── AddServlet.java             # 添加留言
    │       └── RegisterServlet.java        # 用户注册
    └── webapp/
        ├── index.html              # / → /login 自动跳转
        └── WEB-INF/
            ├── web.xml             # Servlet 配置（metadata-complete=false）
            └── templates/
                ├── login.html      # 登录页
                ├── register.html   # 注册页
                ├── main.html       # 所有留言页
                ├── mymessages.html # 我的留言页
                ├── liuyan.html     # 写留言页
                └── success.html    # 操作成功页
```

---

## 功能模块

### 用户认证

| 功能 | URL | 描述 |
|------|-----|------|
| 用户注册 | `GET /register` → `POST /registerServlet` | 填写用户名密码注册，自动跳转登录 |
| 用户登录 | `GET /login` → `POST /mainServlet` | 验证身份，写入 Session |

### 留言板

| 功能 | URL | 描述 |
|------|-----|------|
| 所有留言 | `GET /main` | 展示全部留言卡片（标题、内容、时间、作者） |
| 我的留言 | `GET /mymessages` | 仅展示当前用户的留言 + 统计卡片 |
| 写留言 | `GET /liuyan` → `POST /addServlet` | 提交标题和内容，自动记录时间和用户 |
| 操作结果 | `GET /success` | 成功提示，一键返回主界面 |

### 页面导航

```
登录 ─→ /main（所有留言）
           ├── Nav Pills 切换 ─→ /mymessages（我的留言）
           ├── [写留言] ─→ /liuyan ─→ 提交 ─→ /success ─→ /main
           └── 留言卡片列表（标题/内容/时间/作者）
```

---

## 数据库表结构

### userTable（用户表）

| 字段 | 类型 | 约束 |
|------|------|------|
| id | int(11) | PRIMARY KEY, AUTO_INCREMENT |
| Username | varchar(20) | - |
| Password | varchar(20) | - |

### lyTable（留言表）

| 字段 | 类型 | 约束 |
|------|------|------|
| id | int(11) | PRIMARY KEY, AUTO_INCREMENT |
| userId | int(11) | FOREIGN KEY → userTable.id |
| date | datetime | - |
| title | varchar(20) | - |
| content | varchar(500) | - |

---

## URL 路由表

| 方法 | URL | 处理器 | 功能 |
|------|-----|--------|------|
| GET | `/` | index.html | 自动跳转 `/login` |
| GET | `/login` | ViewServlet | 登录页面 |
| GET | `/register` | ViewServlet | 注册页面 |
| GET | `/main` | MainServlet | 全部留言列表 |
| GET | `/mymessages` | MainServlet | 我的留言列表 |
| GET | `/liuyan` | ViewServlet | 写留言表单 |
| GET | `/success` | ViewServlet | 操作成功页 |
| POST | `/mainServlet` | MainServlet | 登录验证 |
| POST | `/registerServlet` | RegisterServlet | 用户注册 |
| POST | `/addServlet` | AddServlet | 提交留言 |

---

## 常见问题

### 端口被占用

修改 `App.java` 中的 `PORT` 常量，重新 `mvn package`。

### 数据库连接失败

检查 `DB.java` 中的连接信息：

```java
url = "jdbc:mysql://localhost:3306/liuyan?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai";
user = "root";
password = "123456";
```

### 中文乱码

确保：
1. MySQL 表字符集为 `utf8mb4`
2. JDBC URL 包含 `characterEncoding=UTF-8`
3. 表单页面 `<meta charset="UTF-8">`（已内置）

### 修改上下文路径

- `App.java`：修改 `CONTEXT_PATH`（当前为空 = 根路径）
- 所有模板中的 `@{/path}` 会自动适配
