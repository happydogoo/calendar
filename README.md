# 日历应用 (Calendar App)

一个功能完整的Android日历应用，使用Jetpack Compose开发。

## 功能特性

### 基本功能

1. **日历视图展示**
   - **月视图**：显示整月的日历，支持查看每天的日程安排
   - **周视图**：显示一周的日程，按小时显示时间轴
   - **日视图**：显示单日的详细日程列表和时间轴视图

2. **日程管理**
   - **添加日程**：创建新的日程事件，设置标题、描述、开始时间、结束时间
   - **编辑日程**：修改已有日程的所有信息
   - **查看日程**：点击日程查看详细信息
   - **删除日程**：删除不需要的日程

3. **日程提醒功能**
   - 支持设置提前提醒时间（5分钟、15分钟、30分钟、1小时、2小时前）
   - 使用Android AlarmManager实现精确提醒
   - 提醒时显示通知，点击通知可打开应用

## 技术栈

- **UI框架**：Jetpack Compose
- **数据库**：Room
- **架构模式**：MVVM (Model-View-ViewModel)
- **依赖注入**：手动依赖注入
- **提醒功能**：AlarmManager + BroadcastReceiver
- **日期选择**：Material Dialogs DateTime Picker

## 项目结构

```
app/src/main/java/com/example/calendar/
├── data/                    # 数据层
│   ├── Event.kt            # 日程实体类
│   ├── EventDao.kt         # 数据访问对象
│   ├── CalendarDatabase.kt # Room数据库
│   └── EventRepository.kt  # 数据仓库
├── viewmodel/              # 视图模型层
│   └── CalendarViewModel.kt
├── ui/                     # UI层
│   ├── components/         # UI组件
│   │   ├── MonthView.kt    # 月视图
│   │   ├── WeekView.kt     # 周视图
│   │   └── DayView.kt      # 日视图
│   ├── screens/            # 屏幕
│   │   ├── CalendarScreen.kt      # 主日历屏幕
│   │   └── EventEditScreen.kt     # 日程编辑屏幕
│   └── theme/              # 主题配置
├── service/                # 服务层
│   └── AlarmService.kt     # 提醒服务
├── receiver/               # 广播接收器
│   └── AlarmReceiver.kt    # 提醒接收器
├── util/                   # 工具类
│   └── DateUtils.kt        # 日期工具
└── MainActivity.kt         # 主Activity
```

## 使用说明

### 添加日程
1. 点击右下角的"+"按钮
2. 填写日程标题（必填）
3. 可选填写描述
4. 点击"开始时间"或"结束时间"选择日期和时间
5. 选择提醒时间
6. 选择日程颜色
7. 点击"保存"

### 查看日程
- 在月视图中，有日程的日期会显示彩色指示条
- 点击日期可以查看该日的日程
- 点击日程可以查看详细信息

### 编辑/删除日程
1. 点击日程打开详情对话框
2. 点击"编辑"进入编辑界面
3. 修改信息后点击"保存"
4. 或点击"删除"删除日程

### 切换视图
- 使用底部导航栏在月视图、周视图、日视图之间切换
- 使用顶部导航栏的箭头按钮切换月份/周/日
- 点击"今天"按钮快速跳转到当前日期

## 权限说明

应用需要以下权限：
- `POST_NOTIFICATIONS`：发送通知提醒
- `SCHEDULE_EXACT_ALARM`：设置精确提醒
- `USE_EXACT_ALARM`：使用精确提醒
- `WAKE_LOCK`：唤醒设备显示提醒

## 开发环境要求

- Android Studio Hedgehog 或更高版本
- JDK 11 或更高版本
- Android SDK 24 (Android 7.0) 或更高版本
- Gradle 8.0 或更高版本

## 构建和运行

1. 克隆或下载项目
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮

## 注意事项

- 提醒功能需要在Android 12+上授予精确提醒权限
- 首次运行需要授予通知权限
- 日程数据存储在本地Room数据库中

## 未来扩展功能建议

1. 日程重复功能（每天、每周、每月等）
2. 日程分类和标签
3. 日程搜索功能
4. 日程导出/导入（iCal格式）
5. 多日历支持
6. 日程分享功能
7. 深色模式优化

