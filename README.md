# 学生成绩管理系统（StudentScoreManagement）

一个基于 Android（Java + SQLite）的学生成绩管理 App，支持学生与课程信息维护、成绩录入/修改/删除、按学生和课程汇总平均分、分数区间查询与排序、录入合法性校验，以及及格线与主题设置。

## 功能特性

- **学生管理**：列表搜索（姓名 / 学号 / 专业）、新增、编辑、详情、删除；详情页展示平均分、成绩数、及格率与成绩明细。
- **课程管理**：列表搜索（课程名 / 教师）、新增、编辑、详情、删除；详情页展示平均分、最高分、最低分、及格率与选课成绩。
- **成绩管理**：按学生 / 课程 / 学期筛选，最低分—最高分区间查询，支持「分数从高到低」「分数从低到高」「学号升序」「学期从新到旧」4 种排序，并实时汇总筛选结果条数与平均分。
- **两级列表**：学生列表以「学生分组 + 成绩子项」形式展示，点击箭头展开/收起，点击学生进入详情，点击成绩进入成绩详情。
- **删除确认**：删除学生、课程、成绩前弹出 `AlertDialog` 二次确认，并提示级联删除影响范围。
- **设置**：可调整及格线（默认 60 分，影响及格判定、及格率与配色）与主题配色（蓝色 / 绿色 / 橙色），通过 `SharedPreferences` 持久化。

## 页面构成（共 11 个 Activity）

| 类型 | 页面 | 对应 Activity |
| --- | --- | --- |
| 主界面 | 首页（全校平均分、学生/课程/成绩统计、功能入口） | `MainActivity` |
| 列表 | 学生列表（两级列表） | `StudentListActivity` |
| 列表 | 课程列表 | `CourseListActivity` |
| 列表 | 成绩列表（筛选 / 区间查询 / 排序） | `GradeListActivity` |
| 新增 / 编辑 | 学生新增与编辑 | `StudentEditActivity` |
| 新增 / 编辑 | 课程新增与编辑 | `CourseEditActivity` |
| 新增 / 编辑 | 成绩录入与编辑 | `GradeEditActivity` |
| 详情 | 学生详情 | `StudentDetailActivity` |
| 详情 | 课程详情 | `CourseDetailActivity` |
| 详情 | 成绩详情 | `GradeDetailActivity` |
| 设置 | 及格线与主题设置 | `SettingsActivity` |

> 新增与编辑共用同一页面，通过 Intent Extra 传入 `id = -1` 区分新增与编辑。

## 数据库设计

使用 `SQLiteOpenHelper`（[DatabaseHelper.java](app/src/main/java/com/example/studentscoremanagement/data/DatabaseHelper.java)），数据库名 `student_score.db`，开启外键约束。

### student（学生表）

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| student_no | TEXT | NOT NULL UNIQUE（学号） |
| name | TEXT | NOT NULL（姓名） |
| major | TEXT | NOT NULL（专业） |

### course（课程表）

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| name | TEXT | NOT NULL UNIQUE（课程名） |
| credit | REAL | NOT NULL CHECK(credit > 0)（学分） |
| teacher | TEXT | NOT NULL（教师） |

### grade（成绩表）

| 字段 | 类型 | 约束 |
| --- | --- | --- |
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| student_id | INTEGER | NOT NULL，外键 → `student(id)`，ON DELETE CASCADE |
| course_id | INTEGER | NOT NULL，外键 → `course(id)`，ON DELETE CASCADE |
| score | REAL | NOT NULL CHECK(score >= 0 AND score <= 100)（分数） |
| semester | TEXT | NOT NULL（学期，格式 `2025-2026-2`） |

- 唯一约束：`UNIQUE(student_id, course_id, semester)`，防止同一学生同一课程同一学期重复录入。
- 索引：`idx_grade_student(student_id)`、`idx_grade_course(course_id)`。
- 首次启动自动写入演示数据：6 名学生、5 门课程、29 条成绩（含 2 条不及格记录，覆盖两个学期）。

### 聚合查询

数据访问集中在 [ScoreDao.java](app/src/main/java/com/example/studentscoremanagement/data/ScoreDao.java)：

- 学生平均分 / 成绩数：`LEFT JOIN grade ... GROUP BY` + `COUNT`、`AVG`
- 课程平均分 / 最高分 / 最低分 / 及格率：`COUNT`、`AVG`、`MAX`、`MIN`、`SUM(CASE WHEN ...)`
- 全校平均分：`COALESCE(AVG(score), 0)`
- 学生统计（平均分、成绩数、及格数）：按设置的及格线动态计算
- 筛选结果汇总：`COUNT(*)` 与 `AVG(score)`

## 技术点实现

| 技术点 | 实现位置 |
| --- | --- |
| SQLite 数据库（3 表 + 主外键、级联删除） | `data/DatabaseHelper.java` |
| 聚合查询 AVG / MAX / MIN / COUNT | `data/ScoreDao.java` |
| RecyclerView 两级列表 | `adapter/StudentExpandableAdapter.java`、`StudentListActivity.java` |
| RecyclerView 单级列表 | `adapter/CourseAdapter.java`、`GradeAdapter.java`、`SimpleGradeAdapter.java` |
| Intent 跳转传参 | 各详情页/编辑页 `EXTRA_STUDENT_ID`、`EXTRA_COURSE_ID`、`EXTRA_GRADE_ID` |
| Intent 结果回传 | 编辑/详情页 `setResult(RESULT_OK, ...)`，列表页 `ActivityResultLauncher` 接收并提示、刷新 |
| AlertDialog 删除确认 | `StudentDetailActivity`、`CourseDetailActivity`、`GradeDetailActivity` |
| SharedPreferences 设置 | `util/SettingsPrefs.java`、`SettingsActivity.java` |
| 输入合法性校验与重复校验 | `util/Validators.java`、各 `*EditActivity.java` |
| 主题切换与沉浸式适配 | `BaseActivity.java`、`res/values/themes.xml` |

## 项目结构

```
StudentScoreManagement
├── app/src/main/java/com/example/studentscoremanagement
│   ├── BaseActivity.java                 # 统一主题应用与状态栏/导航栏适配
│   ├── MainActivity.java                 # 主界面
│   ├── SettingsActivity.java             # 设置页
│   ├── StudentListActivity.java          # 学生两级列表
│   ├── StudentEditActivity.java          # 学生新增/编辑
│   ├── StudentDetailActivity.java        # 学生详情
│   ├── CourseListActivity.java           # 课程列表
│   ├── CourseEditActivity.java           # 课程新增/编辑
│   ├── CourseDetailActivity.java         # 课程详情
│   ├── GradeListActivity.java            # 成绩列表（筛选/排序/区间）
│   ├── GradeEditActivity.java            # 成绩录入/编辑
│   ├── GradeDetailActivity.java          # 成绩详情
│   ├── adapter/                          # RecyclerView 适配器
│   ├── data/                             # DatabaseHelper、ScoreDao
│   ├── model/                            # Student、Course、GradeRecord、统计模型
│   └── util/                             # Validators、SettingsPrefs、UiUtils
├── app/src/main/res
│   ├── layout/                           # 各页面与列表项布局
│   ├── drawable/                         # 图标、背景、徽章等
│   └── values/                           # 颜色、主题、字符串
└── app/src/test/java/.../ValidatorsTest.java  # 表单校验单元测试
```

## 环境与构建

- 语言：Java 11
- minSdk 24 / targetSdk 37 / compileSdk 37
- AGP 9.4.0、Gradle 9.6.0
- 依赖：AndroidX AppCompat、Material 1.10.0、RecyclerView 1.3.2、ConstraintLayout、Activity KTX

```bash
# 构建 Debug APK
./gradlew :app:assembleDebug

# 运行单元测试
./gradlew :app:testDebugUnitTest
```

生成 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 说明

- 成绩列表支持以下排序：`score_desc`（分数从高到低）、`score_asc`（分数从低到高）、`student_asc`（学号升序）、`semester_desc`（学期从新到旧）。
- 学期格式校验：`YYYY-YYYY-1` 或 `YYYY-YYYY-2`，例如 `2025-2026-2`。
- 及格线可在设置页调整，各页面在 `onResume` 时重新读取设置并刷新显示。
