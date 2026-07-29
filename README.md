# Health Professional Management System

> A zero-dependency medical management system with Web UI — manage doctors, patient appointments, and generate reports. Built for small clinics and community health centers.

**Developer**: Yuning Wang (王昱宁)

---

## Preview

![Login](simple-run/screenshot-login.jpg)
*Login page — Secure authentication with demo account hint, gradient background and animated card entrance.*

![Dashboard](simple-run/screenshot-dashboard.jpg)
*Dashboard — Overview of total doctors, total appointments, today's count, pending appointments, recent appointments list, and doctor distribution by specialty.*

![Doctors](simple-run/screenshot-doctors.jpg)
*Doctor Management — Tabular view of all doctors with ID, name, department, specialty, type, and extra attributes. Supports one-click deletion.*

![Appointments](simple-run/screenshot-appointments.jpg)
*Appointment Management — Full appointment list with patient info, assigned doctor, time, status, and notes. Supports complete, cancel, and delete operations.*

![Add Doctor](simple-run/screenshot-add-doctor.jpg)
*Add Doctor Modal — Form to create a new doctor with name, department, specialty, and type-specific fields (family doctor toggle for GP, board certification for Cardiologist).*

![Add Appointment](simple-run/screenshot-add-appointment.jpg)
*Add Appointment Modal — Form to schedule a new appointment with patient name, phone, doctor selection, and appointment time.*

![Reports](simple-run/screenshot-reports.jpg)
*Reports — Three statistical tables: doctor statistics by appointment count, appointment status distribution, and workload ranking of doctors.*

![System](simple-run/screenshot-system.jpg)
*System Page — Data backup with one-click snapshot, CSV export for doctors/appointments, system health status, and backup history with restore capability.*

---

## Core Features

| Feature | Description |
|---------|-------------|
| **Doctor Management** | Add, delete, and view doctors. Supports two types: General Practitioner (GP) and Cardiologist. Each type has its own specialized attributes. |
| **Appointment Management** | Create, complete, cancel, and delete patient appointments. Full status tracking with a 4-state workflow. |
| **Dashboard** | At-a-glance statistics: total doctors, total appointments, today's count, and pending appointments. |
| **Reports & Analytics** | Doctor statistics by department, appointment status distribution, and workload ranking. |
| **Data Backup & Export** | Create data snapshots, restore from backups, and export doctors/appointments as CSV files. |
| **Authentication** | Simple login system with session-based token authentication. |

---

## Quick Start

### Requirements

- **Java 17+** (OpenJDK 25 recommended)
- Windows (`.bat` scripts provided)

### Run

```bash
cd simple-run
web-run.bat
```

Then open **http://localhost:8080** in your browser.

**Default login**: `admin` / `admin123`

> The project compiles on-the-fly — no Maven, no external dependencies, no IDE required. Just a JDK and a double-click.

---

## Usage

### Login

Open the browser, enter the default credentials, and you'll land on the Dashboard.

### Managing Doctors

1. Click **Doctors** in the sidebar
2. Click **+ Add Doctor** to open the creation form
3. Fill in name, department, specialty, and type-specific fields
4. Click **Save**

To delete a doctor, click the **Delete** button in the table row.

### Managing Appointments

1. Click **Appointments** in the sidebar
2. Click **+ Add Appointment**, fill in patient info, select a doctor and time
3. Click **Save**

For each appointment, you can:
- **Complete** — mark the visit as done
- **Cancel** — soft-cancel (record preserved)
- **Delete** — hard-delete the record

### Reports

The Reports page shows three tables:
- **Doctor Statistics** — each doctor's appointment count
- **Appointment Statistics** — count by status
- **Workload Ranking** — doctors ranked by total workload

### System

- **Backup Now** — create a data snapshot
- **Export Doctors / Appointments** — download as CSV
- **System Status** — view service health, doctor count, and appointment count
- **Backup History** — browse and restore from previous backups

---

## Architecture

```
┌──────────────────────────────────────────────┐
│                  Web UI                       │
│   index.html  +  app.js  +  style.css        │
│   (Vanilla JS SPA, zero dependencies)         │
├──────────────────────────────────────────────┤
│                Web Server                     │
│   JDK HttpServer (com.sun.net.httpserver)     │
│   REST API routing + static file serving      │
│   Session-based authentication                │
├──────────────────────────────────────────────┤
│               Service Layer                   │
│   DoctorService  │  AppointmentService        │
│   ReportService  │  SystemService             │
│   Business logic + validation                 │
├──────────────────────────────────────────────┤
│             Repository Layer                  │
│   DoctorRepository  │  AppointmentRepository  │
│   In-memory ArrayList storage                 │
├──────────────────────────────────────────────┤
│               Model Layer                     │
│   HealthProfessional (abstract)               │
│     ├── GeneralPractitioner                   │
│     └── Cardiologist                          │
│   Appointment (state machine)                 │
└──────────────────────────────────────────────┘
```

### Design Decisions

| Decision | Rationale |
|----------|-----------|
| **Zero external dependencies** | The entire project uses only JDK built-in classes. No Maven/Gradle needed for the `simple-run` version. |
| **JDK HttpServer** | Lightweight, built-in HTTP server. No need for Tomcat, Jetty, or Javalin. |
| **In-memory storage** | Simple and fast for demo purposes. Data resides in `ArrayList` instances. |
| **Abstract base class for doctors** | `HealthProfessional` defines the common interface. `GeneralPractitioner` and `Cardiologist` extend it with type-specific fields. |
| **Vanilla JS frontend** | No React, Vue, or npm. A single-page application with plain JavaScript, fetch API, and CSS custom properties. |

---

## Core Modules

### 1. WebServer — Zero-Dependency HTTP Server

The `WebServer` class uses `com.sun.net.httpserver.HttpServer` to serve both static files and REST APIs from a single process. It handles:

- **Static file serving**: HTML, CSS, JS from the `web/` directory
- **REST API routing**: Method + path pattern matching
- **Session auth**: UUID token-based, stored in `ConcurrentHashMap`
- **CORS support**: Preflight `OPTIONS` handling
- **Security headers**: `X-Content-Type-Options`, `X-Frame-Options`, `X-XSS-Protection`

```java
// Core routing logic — method + path prefix matching
if (match(method, "GET", path, "/api/doctors/")) {
    response = JsonUtil.success(doctorService.findDoctorById(extractId(path)));
} else if (path.equals("/api/doctors") && method.equals("POST")) {
    response = handleCreateDoctor(body);
} else if (path.equals("/api/appointments") && method.equals("GET")) {
    response = JsonUtil.success(appointmentService.listAllAppointments());
}
```

### 2. Appointment State Machine

Appointments flow through a strict 4-state lifecycle:

```
 SCHEDULED ──→ COMPLETED
    │
    ├──→ CANCELLED
    │
    └──→ NO_SHOW
```

- Only `SCHEDULED` appointments can transition to other states
- `COMPLETED`, `CANCELLED`, and `NO_SHOW` are terminal states
- The service layer enforces state transition rules

### 3. ReportService — Optimized Aggregation

The `ReportService` uses Java Streams `groupingBy` to pre-aggregate data, reducing O(n×m) operations to O(n):

```java
// Pre-aggregate appointments by doctor for workload ranking
Map<Integer, Long> countByDoctor = appointments.stream()
    .filter(a -> a.getSelectedDoctor() != null)
    .collect(Collectors.groupingBy(
        a -> a.getSelectedDoctor().getId(), Collectors.counting()));
```

---

## Challenges & Solutions

### Problem 1: JSON Serialization with Null Values

**Issue**: When an API error occurred, `JsonUtil.fail()` used `Map.of()` which throws `NullPointerException` when any value is `null`. This caused the server to crash instead of returning a proper error response.

**Attempts**:
1. Wrapping null values with `Optional` — too verbose
2. Using `HashMap` — worked but didn't preserve insertion order

**Solution**: Replaced `Map.of()` with `LinkedHashMap` + manual `put()` calls. This supports `null` values while preserving key order for consistent JSON output.

```java
public static String fail(String message) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("success", false);
    map.put("message", message != null ? message : "Unknown error");
    map.put("data", null);
    return toJson(map);
}
```

### Problem 2: Doctor ID Collision

**Issue**: New doctor IDs were generated using `System.currentTimeMillis() % 1000`, which could produce duplicates when doctors were added rapidly.

**Solution**: Implemented `generateNextId()` that scans existing doctors and returns `max(id) + 1`, guaranteeing uniqueness.

```java
public int generateNextId() {
    return repository.findAll().stream()
        .mapToInt(HealthProfessional::getId)
        .max()
        .orElse(100) + 1;
}
```

---

## Project Structure

```
HealthProfessional-main/
├── README.md
├── simple-run/                          # Runnable version (zero dependencies)
│   ├── web-run.bat                      # Start Web server
│   ├── run.bat                          # Start CLI mode
│   ├── web/                             # Frontend assets
│   │   ├── index.html                   # SPA entry point
│   │   ├── app.js                       # Frontend logic (vanilla JS)
│   │   └── style.css                    # UI styles
│   ├── com/health/app/                  # Java source (compiled on-the-fly)
│   │   ├── HealthApp.java               # CLI entry point
│   │   ├── DemoApp.java                 # Demo with sample data
│   │   ├── cli/MenuSystem.java          # Interactive CLI menu
│   │   ├── model/
│   │   │   ├── HealthProfessional.java  # Abstract doctor base class
│   │   │   ├── GeneralPractitioner.java # GP with family doctor flag
│   │   │   ├── Cardiologist.java        # Specialist with certification
│   │   │   └── Appointment.java         # Appointment with state machine
│   │   ├── repository/
│   │   │   ├── DoctorRepository.java    # In-memory doctor storage
│   │   │   └── AppointmentRepository.java
│   │   ├── service/
│   │   │   ├── DoctorService.java       # Doctor business logic
│   │   │   ├── AppointmentService.java  # Appointment workflows
│   │   │   ├── ReportService.java       # Aggregation & analytics
│   │   │   └── SystemService.java       # Backup/export operations
│   │   ├── exception/
│   │   │   ├── ValidationException.java
│   │   │   └── DataAccessException.java
│   │   ├── util/Validator.java          # Input validation
│   │   └── web/
│   │       ├── WebServer.java           # HTTP server + REST API
│   │       └── JsonUtil.java            # JSON serialization
│   └── data/                            # Runtime data storage
│       ├── doctors.json
│       └── appointments.json
└── src/                                 # Maven project (full version)
    ├── pom.xml
    ├── main/java/com/health/app/        # Extended source with more features
    └── test/java/com/health/app/        # Unit tests
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Java 17+ |
| **Web Server** | JDK `com.sun.net.httpserver.HttpServer` |
| **Frontend** | Vanilla HTML5 + CSS3 + JavaScript (ES6) |
| **Data Format** | JSON (custom `JsonUtil` using reflection) |
| **Build** | `javac` on-the-fly (no Maven required for simple-run) |
| **Auth** | UUID token-based sessions (`ConcurrentHashMap`) |

---

## Project Background

Developed independently out of interest in building practical healthcare management tools with minimal dependencies.

---

---

# 医疗专业人员管理系统

> 一个零依赖的医疗管理系统，配备 Web 界面 — 管理医生、患者预约并生成报表。面向小型诊所和社区医疗中心。

**制作人**: 王昱宁 (Yuning Wang)

---

## 效果预览

![登录页](simple-run/screenshot-login.jpg)
*登录页面 — 安全认证登录，含演示账号提示，渐变背景与动画卡片入场效果。*

![仪表盘](simple-run/screenshot-dashboard.jpg)
*仪表盘 — 概览医生总数、预约总数、今日预约、待处理预约，以及最近预约列表和医生专科分布。*

![医生管理](simple-run/screenshot-doctors.jpg)
*医生管理 — 表格展示所有医生，包含 ID、姓名、科室、专科、类型及额外属性，支持一键删除。*

![预约管理](simple-run/screenshot-appointments.jpg)
*预约管理 — 完整预约列表，包含患者信息、分配医生、时间、状态和备注，支持完成、取消和删除操作。*

![新增医生](simple-run/screenshot-add-doctor.jpg)
*新增医生弹窗 — 创建新医生的表单，包含姓名、科室、专科及类型专属字段（全科医生可选家庭医生，心脏科医生填写认证编号）。*

![新增预约](simple-run/screenshot-add-appointment.jpg)
*新增预约弹窗 — 预约表单，填写患者姓名、电话、选择医生和预约时间。*

![报表](simple-run/screenshot-reports.jpg)
*报表页面 — 三张统计表：医生预约数量统计、预约状态分布、医生工作量排名。*

![系统](simple-run/screenshot-system.jpg)
*系统页面 — 一键数据备份、CSV 导出医生/预约数据、系统健康状态、备份历史与恢复功能。*

---

## 核心功能

| 功能 | 说明 |
|------|------|
| **医生管理** | 添加、删除、查看医生。支持两种类型：全科医生 (GP) 和心脏科医生 (Cardiologist)，每种类型有专属属性。 |
| **预约管理** | 创建、完成、取消、删除患者预约。完整的状态跟踪，支持 4 种状态流转。 |
| **仪表盘** | 概览统计：医生总数、预约总数、今日预约数、待处理预约数。 |
| **报表与分析** | 按科室统计医生分布、预约状态分布、医生工作量排名。 |
| **数据备份与导出** | 创建数据快照、从备份恢复、导出医生/预约数据为 CSV 文件。 |
| **身份认证** | 基于会话 Token 的简易登录系统。 |

---

## 快速开始

### 环境要求

- **Java 17+**（推荐 OpenJDK 25）
- Windows 系统（提供 `.bat` 启动脚本）

### 运行

```bash
cd simple-run
web-run.bat
```

然后在浏览器中打开 **http://localhost:8080**。

**默认登录账号**: `admin` / `admin123`

> 项目即时编译运行 — 无需 Maven、无需外部依赖、无需 IDE。只需要一个 JDK，双击即可运行。

---

## 使用说明

### 登录

打开浏览器，输入默认账号密码，即可进入仪表盘页面。

### 管理医生

1. 点击侧边栏 **Doctors**
2. 点击 **+ Add Doctor** 打开创建表单
3. 填写姓名、科室、专科和类型专属字段
4. 点击 **Save**

点击表格行中的 **Delete** 按钮可删除医生。

### 管理预约

1. 点击侧边栏 **Appointments**
2. 点击 **+ Add Appointment**，填写患者信息，选择医生和时间
3. 点击 **Save**

对每条预约可执行：
- **Complete** — 标记就诊完成
- **Cancel** — 软取消（保留记录）
- **Delete** — 硬删除记录

### 报表

Reports 页面展示三张统计表：
- **Doctor Statistics** — 每位医生的预约数量
- **Appointment Statistics** — 各状态预约数量
- **Workload Ranking** — 按工作量排序的医生排名

### 系统

- **Backup Now** — 创建数据快照
- **Export Doctors / Appointments** — 导出为 CSV 文件
- **System Status** — 查看服务状态、医生数量和预约数量
- **Backup History** — 浏览并恢复历史备份

---

## 技术架构

```
┌──────────────────────────────────────────────┐
│                  Web UI                       │
│   index.html  +  app.js  +  style.css        │
│   (原生 JS 单页应用，零依赖)                    │
├──────────────────────────────────────────────┤
│                Web Server                     │
│   JDK HttpServer (com.sun.net.httpserver)     │
│   REST API 路由 + 静态文件服务                  │
│   基于会话的身份认证                             │
├──────────────────────────────────────────────┤
│               Service 层                      │
│   DoctorService  │  AppointmentService        │
│   ReportService  │  SystemService             │
│   业务逻辑 + 数据校验                            │
├──────────────────────────────────────────────┤
│             Repository 层                     │
│   DoctorRepository  │  AppointmentRepository  │
│   内存 ArrayList 存储                          │
├──────────────────────────────────────────────┤
│               Model 层                        │
│   HealthProfessional (抽象基类)                 │
│     ├── GeneralPractitioner (全科医生)          │
│     └── Cardiologist (心脏科医生)               │
│   Appointment (状态机)                         │
└──────────────────────────────────────────────┘
```

### 设计取舍

| 决策 | 理由 |
|------|------|
| **零外部依赖** | 整个项目仅使用 JDK 内置类。`simple-run` 版本无需 Maven/Gradle。 |
| **JDK HttpServer** | 轻量级内置 HTTP 服务器，无需 Tomcat、Jetty 或 Javalin。 |
| **内存存储** | 演示用途下简单高效。数据存储在 `ArrayList` 实例中。 |
| **抽象医生基类** | `HealthProfessional` 定义通用接口，`GeneralPractitioner` 和 `Cardiologist` 通过继承扩展类型专属字段。 |
| **原生 JS 前端** | 无需 React、Vue 或 npm。纯 JavaScript SPA，使用 fetch API 和 CSS 自定义属性。 |

---

## 核心模块

### 1. WebServer — 零依赖 HTTP 服务器

`WebServer` 类使用 `com.sun.net.httpserver.HttpServer` 在单一进程中同时提供静态文件服务和 REST API。它处理：

- **静态文件服务**: 从 `web/` 目录提供 HTML、CSS、JS 文件
- **REST API 路由**: 方法 + 路径模式匹配
- **会话认证**: 基于 UUID Token，存储在 `ConcurrentHashMap` 中
- **CORS 支持**: 预检 `OPTIONS` 请求处理
- **安全响应头**: `X-Content-Type-Options`、`X-Frame-Options`、`X-XSS-Protection`

```java
// 核心路由逻辑 — 方法 + 路径前缀匹配
if (match(method, "GET", path, "/api/doctors/")) {
    response = JsonUtil.success(doctorService.findDoctorById(extractId(path)));
} else if (path.equals("/api/doctors") && method.equals("POST")) {
    response = handleCreateDoctor(body);
} else if (path.equals("/api/appointments") && method.equals("GET")) {
    response = JsonUtil.success(appointmentService.listAllAppointments());
}
```

### 2. 预约状态机

预约遵循严格的 4 状态生命周期：

```
 SCHEDULED ──→ COMPLETED
    │
    ├──→ CANCELLED
    │
    └──→ NO_SHOW
```

- 只有 `SCHEDULED` 状态的预约可以转换到其他状态
- `COMPLETED`、`CANCELLED` 和 `NO_SHOW` 为终态
- Service 层强制执行状态转换规则

### 3. ReportService — 优化的数据聚合

`ReportService` 使用 Java Streams 的 `groupingBy` 预聚合数据，将 O(n×m) 操作优化为 O(n)：

```java
// 按医生预聚合预约数据，用于工作量排名
Map<Integer, Long> countByDoctor = appointments.stream()
    .filter(a -> a.getSelectedDoctor() != null)
    .collect(Collectors.groupingBy(
        a -> a.getSelectedDoctor().getId(), Collectors.counting()));
```

---

## 难点攻克

### 问题 1: JSON 序列化中的 Null 值处理

**问题**: 当 API 发生错误时，`JsonUtil.fail()` 使用 `Map.of()` 构建响应，但 `Map.of()` 不允许 `null` 值，导致服务器崩溃而非返回正常错误响应。

**尝试**:
1. 用 `Optional` 包装 null 值 — 代码过于冗长
2. 用 `HashMap` — 可行但不保留插入顺序

**最终方案**: 用 `LinkedHashMap` + 手动 `put()` 替代 `Map.of()`。既支持 `null` 值，又保持键的顺序以保证 JSON 输出一致。

```java
public static String fail(String message) {
    Map<String, Object> map = new LinkedHashMap<>();
    map.put("success", false);
    map.put("message", message != null ? message : "Unknown error");
    map.put("data", null);
    return toJson(map);
}
```

### 问题 2: 医生 ID 冲突

**问题**: 新医生 ID 使用 `System.currentTimeMillis() % 1000` 生成，快速连续添加时可能产生重复 ID。

**最终方案**: 实现 `generateNextId()` 方法，扫描现有医生并返回 `max(id) + 1`，保证唯一性。

```java
public int generateNextId() {
    return repository.findAll().stream()
        .mapToInt(HealthProfessional::getId)
        .max()
        .orElse(100) + 1;
}
```

---

## 项目结构

```
HealthProfessional-main/
├── README.md
├── simple-run/                          # 可运行版本（零依赖）
│   ├── web-run.bat                      # 启动 Web 服务器
│   ├── run.bat                          # 启动命令行模式
│   ├── web/                             # 前端资源
│   │   ├── index.html                   # SPA 入口页面
│   │   ├── app.js                       # 前端逻辑（原生 JS）
│   │   └── style.css                    # UI 样式
│   ├── com/health/app/                  # Java 源码（即时编译）
│   │   ├── HealthApp.java               # CLI 入口
│   │   ├── DemoApp.java                 # 演示程序（含示例数据）
│   │   ├── cli/MenuSystem.java          # 交互式 CLI 菜单
│   │   ├── model/
│   │   │   ├── HealthProfessional.java  # 医生抽象基类
│   │   │   ├── GeneralPractitioner.java # 全科医生（含家庭医生标识）
│   │   │   ├── Cardiologist.java        # 心脏科医生（含认证编号）
│   │   │   └── Appointment.java         # 预约实体（含状态机）
│   │   ├── repository/
│   │   │   ├── DoctorRepository.java    # 医生内存存储
│   │   │   └── AppointmentRepository.java
│   │   ├── service/
│   │   │   ├── DoctorService.java       # 医生业务逻辑
│   │   │   ├── AppointmentService.java  # 预约工作流
│   │   │   ├── ReportService.java       # 数据聚合与分析
│   │   │   └── SystemService.java       # 备份/导出操作
│   │   ├── exception/
│   │   │   ├── ValidationException.java
│   │   │   └── DataAccessException.java
│   │   ├── util/Validator.java          # 输入校验
│   │   └── web/
│   │       ├── WebServer.java           # HTTP 服务器 + REST API
│   │       └── JsonUtil.java            # JSON 序列化
│   └── data/                            # 运行时数据存储
│       ├── doctors.json
│       └── appointments.json
└── src/                                 # Maven 项目（完整版）
    ├── pom.xml
    ├── main/java/com/health/app/        # 扩展源码（更多功能）
    └── test/java/com/health/app/        # 单元测试
```

---

## 技术栈

| 层级 | 技术 |
|------|------|
| **语言** | Java 17+ |
| **Web 服务器** | JDK `com.sun.net.httpserver.HttpServer` |
| **前端** | 原生 HTML5 + CSS3 + JavaScript (ES6) |
| **数据格式** | JSON（基于反射的自定义 `JsonUtil`） |
| **构建** | `javac` 即时编译（simple-run 无需 Maven） |
| **认证** | 基于 UUID Token 的会话管理 (`ConcurrentHashMap`) |

---

## 项目背景

出于对实用医疗管理工具开发的研究兴趣而独立开发。