# BookStoreWeb / 图书商城系统

**Author / 作者:** Dian ZHANG

## 中文简介

BookStoreWeb 是一个基于 Jakarta EE 的图书商城 Web 项目，支持用户注册、登录、充值、购书、借书、还书、修改密码、个人中心查看，以及借阅/购买记录管理等功能。项目使用 Servlet 处理业务逻辑，并结合 MySQL 数据库完成数据持久化。

### 主要功能
- 用户注册、登录、退出
- 图书浏览与查询
- 购书与借书
- 还书与已还记录管理
- 充值与余额管理
- 修改密码
- 个人中心与借阅/购买记录查看
- 数据库备份功能
- 日历事件页面

### 技术栈
- Jakarta EE 8
- Servlet / HttpSession
- MySQL
- GlassFish Server
- HikariCP
- MySQL Connector/J
- AES 加密

### 运行环境
- JDK 8 或更高版本
- NetBeans 或其他支持 Jakarta EE 的 IDE
- GlassFish Server
- MySQL 数据库
- 相关依赖：Jakarta EE 8 APIs、mysql-connector-j-9.0.0.jar、HikariCP-4.0.3.jar

### 部署说明
1. 在 IDE 中导入项目，并添加上述依赖库。
2. 在 NetBeans 的 Services 中配置 GlassFish Server，并连接 MySQL 服务。
3. 修改 `src/java/DatabaseConnection.java` 中的数据库 URL、用户名和密码。
4. 如有需要，可修改 `src/java/UserDAO.java` 和 `src/java/ChangePasswordServlet.java` 中的 AES 密钥。
5. 如需使用数据库备份功能，修改 `src/java/MySQLBackupUtil.java` 中的备份路径与连接参数。
6. 右键项目，执行 Clean and Build，然后 Deploy。
7. 如果部署在本机，可通过 `http://localhost:8080/BookStoreWeb` 访问；如果修改了服务器 IP，请将地址替换为对应 IP。

### 项目结构
- `src/java/`：Servlet、DAO、实体类与工具类
- `web/`：前端页面与静态资源
- `build.xml`：Ant 构建脚本

---

## English Overview

BookStoreWeb is a Jakarta EE-based bookstore web application. It supports user registration, login, recharge, book purchase, borrowing, return management, password changes, personal profile access, and record tracking for purchased/borrowed/returned books. The application uses Servlets for business logic and MySQL for persistence.

### Key Features
- User registration, login, and logout
- Book browsing and search
- Book purchase and borrowing
- Book return and returned-book record management
- Balance recharge and account balance management
- Password change
- Profile page with borrowing/purchase history
- Database backup utility
- Event calendar page

### Tech Stack
- Jakarta EE 8
- Servlet / HttpSession
- MySQL
- GlassFish Server
- HikariCP
- MySQL Connector/J
- AES encryption

### Requirements
- JDK 8 or later
- NetBeans or another Jakarta EE-compatible IDE
- GlassFish Server
- MySQL database
- Required libraries: Jakarta EE 8 APIs, mysql-connector-j-9.0.0.jar, HikariCP-4.0.3.jar

### Deployment Guide
1. Import the project into your IDE and add the required libraries.
2. Configure GlassFish Server in NetBeans Services and connect to the MySQL service.
3. Update the database URL, username, and password in `src/java/DatabaseConnection.java`.
4. If needed, change the AES key in `src/java/UserDAO.java` and `src/java/ChangePasswordServlet.java`.
5. For backup functionality, update the backup path and connection parameters in `src/java/MySQLBackupUtil.java`.
6. Right-click the project, choose Clean and Build, then Deploy.
7. If deployed locally, open `http://localhost:8080/BookStoreWeb`. If the server IP changes, replace `localhost` with the correct IP address.

### Project Structure
- `src/java/`: Servlets, DAOs, entities, and utilities
- `web/`: Front-end pages and static assets
- `build.xml`: Ant build script
