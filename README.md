# 学生成绩管理系统（GradeManager）

《移动应用开发技术》课程设计作品。一个可安装、可运行的 Android 小型应用，覆盖学生、课程、成绩的完整增删改查闭环，并实现平均分聚合、分数区间查询、广播自动刷新、后台统计服务与设置持久化。

## 开发者

- 姓名：王玺博
- 学号：202434071949
- 班级：240719
- 学院：河南财经政法大学 计算机与信息工程学院

## 开发环境

| 项 | 版本 |
|---|---|
| JDK | 17 |
| Gradle | 8.7（Gradle Wrapper） |
| Android Gradle Plugin | 8.5.2 |
| compileSdk / targetSdk | 34 |
| minSdk | 24（Android 7.0） |
| 语言 | Java |
| 测试设备 | Android 模拟器 / 真机，API 24 及以上 |

## 编译与运行步骤

1. 用 Android Studio（建议 Hedgehog 及以上）打开本工程根目录。
2. 首次打开时 Android Studio 会通过 Gradle Wrapper 自动下载 Gradle 8.7，并提示安装缺失的 SDK（API 34 / Build Tools），按提示确认。
3. 连接真机（开启 USB 调试）或启动模拟器（API 24+）。
4. 点击工具栏 ▶ Run，或命令行执行：
   ```
   ./gradlew assembleDebug
   ```
   产物位于 `app/build/outputs/apk/debug/app-debug.apk`。
5. 首次启动会看到 3 名初始学生、3 门课程、6 条成绩的演示数据。

## 功能模块

| 模块 | 主要页面 | 说明 |
|---|---|---|
| 主界面 | `MainActivity` | 功能导航入口，展示数据概览 |
| 学生管理 | `StudentListActivity` / `StudentEditActivity` / `StudentDetailActivity` | 列表、搜索、新增、编辑、删除；详情页查看该生成绩与平均分 |
| 课程管理 | `CourseListActivity` / `CourseEditActivity` | 课程增删改查 |
| 成绩管理 | `GradeListActivity` / `GradeEditActivity` | 成绩增删改查、分数区间筛选与排序、分数合法性校验 |
| 成绩统计 | `StatsActivity` | 按学生/课程聚合平均分（AVG）；一键启动后台统计服务 |
| 设置 | `SettingsActivity` | 及格线、深色模式，SharedPreferences 持久化 |
| 关于 | `AboutActivity` | 版权说明（含姓名与学号） |

## 目录结构

```
app/src/main/java/com/example/gradebook/
├── model/          Student / Course / Grade 实体
├── db/             DBHelper（建库建表）、StudentDao / CourseDao / GradeDao
├── adapter/        StudentAdapter / CourseAdapter / GradeAdapter（RecyclerView）
├── receiver/       DataChangeReceiver（广播接收者）
├── service/        StatService（后台统计 Service）
├── util/           Actions（广播 Action 与设置项常量）
├── BaseActivity.java        统一应用深色模式
└── *Activity.java           各功能页面
```

## 数据库设计

- `student(id, sno UNIQUE, name, major)`
- `course(id, cname, credit, teacher)`
- `grade(id, student_id→student.id, course_id→course.id, score, semester)`

`grade` 通过外键关联学生与课程，删除学生/课程时级联删除其成绩。聚合查询见 `GradeDao.avgByStudent()` / `avgByCourse()`。

## 技术点对应

- 界面布局：Constraint/Coordinator/Linear（第2章）
- 界面控件：RecyclerView、CardView、Spinner、AlertDialog、FloatingActionButton（第3章）
- Activity 与 Intent：多页面跳转、Serializable 传参、`startActivityForResult` 结果回传（第4章）
- 数据存储：SQLiteOpenHelper + DAO CRUD、SharedPreferences（第5章）
- 广播机制：`DATA_CHANGED` 广播，列表页动态注册自动刷新（第7章）
- 服务：Started Service `StatService` 完成后台统计（第8章）

## 关于编译环境的说明（重要）

本工程采用指导书推荐的**标准稳定配置**：JDK 17 + AGP 8.5.2 + Gradle 8.7 + compileSdk 34。这与课程实验指导书的"实验环境"章节一致，教师机标准环境可一键编译。

若你本机安装的是较新版本的 Android Studio（例如自带 Gradle 9.x、AGP 9.x、compileSdk 37），首次打开本工程时 Android Studio 会尝试通过 Gradle Wrapper 下载 Gradle 8.7 并提示安装 SDK 34。请：
1. 在联网环境下首次打开，等待 Wrapper 与 SDK 下载完成；
2. 或在 Android Studio 的 SDK Manager 中安装 API 34 与 Build Tools 34；
3. 若需在本机新工具链上直接编译，可将 `app/build.gradle` 的 `compileSdk/targetSdk` 改为 37、顶层 `build.gradle` 的 AGP 版本改为本机缓存版本（如 9.3.0）、`gradle-wrapper.properties` 的 distributionUrl 改为对应 Gradle 版本——这属于环境适配，不影响业务逻辑代码。

## 说明

本工程为独立完成，源码中不含第三方成品工程。所有功能代码、数据库设计、文档均为本人整合实现。
