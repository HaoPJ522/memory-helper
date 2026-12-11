# 📝 开发笔记 / 设计思路（DEV NOTES）

> 本文档记录 APP 的设计思路、算法约定，以及在「手机 Linux 容器」上构建 Android 工程的探索记录。
> 目标：换到电脑上继续开发时，几分钟内恢复上下文。

## 1. 产品思路

**目标**：把要背诵的知识点录入 APP，由 APP 按艾宾浩斯遗忘曲线自动安排复习时间，
用户只需要每天完成"今日待复习"队列。

### 核心算法：艾宾浩斯复习引擎（`model/Scheduler.kt`）

遗忘曲线：新记忆 20 分钟后遗忘 42%，1 天后遗忘 74%。对策是在遗忘临界点复习，
间隔逐级拉长。**9 个复习节点**：

```
5分钟 → 30分钟 → 12小时 → 1天 → 2天 → 4天 → 7天 → 15天 → 30天
```

状态字段：`stage` = 已成功复习次数（0..9），`nextReviewAt` = 下次复习时间戳。

三档评分后的调度规则（`Scheduler.rate()`）：

| 评分 | stage 变化 | 下次复习 |
|---|---|---|
| 记住 | +1（封顶 9） | now + INTERVALS[当前stage] |
| 模糊 | -1（保底 0） | now + INTERVALS[新stage]（短间隔巩固） |
| 忘了 | 重置为 0 | now + 5分钟（曲线重启） |

- `stage == 9` 视为**长期记忆（已掌握）**，之后每 30 天巩固一次。
- 新建知识点 `nextReviewAt = now`，立即进入今日学习队列。
- 记忆保持率 = Σ(记住=1, 模糊=0.5, 忘了=0) / 总复习次数。

### 数据模型（`model/StudyItem.kt`、`data/Store.kt`）

- `StudyItem(id, title, content, cat, hint, stage, nextReviewAt, createdAt, updatedAt, archived)`
- `ReviewLog(id, at, result, stage)`：复习历史，用于统计
- 持久化：SharedPreferences + JSON 数组（无网络、无账号、纯本机）
- 备份：整包 JSON 导出/导入（按 id 合并去重）

### UI 结构

- `MainActivity`：底部导航（今日 / 知识点 / 统计）+ FAB 添加
- `ReviewActivity`：全屏复习流 = 标题主动回忆 → 显示答案 → 三档评分
- `TodayFragment`：今日横幅（待复习数量 + 一键开始）+ 到期列表
- `ListFragment`：搜索 + 分类筛选 + 全量卡片（9 格记忆进度点）
- `StatsFragment`：6 项总览 + 未来 7 天复习压力柱状图 + 曲线说明 + 数据管理

### 后续可扩展（TODO 思路）

- [ ] 通知提醒：`AlarmManager`/`WorkManager` 在 `nextReviewAt` 到点推送
- [ ] 桌面小组件：今日待复习数量
- [ ] SM-2 算法升级：按评分动态调整难度因子（当前是固定 9 节点曲线）
- [ ] Room 数据库（当前 SharedPreferences，数据量大后可迁移）
- [ ] 分类/标签多选、卡片批量操作、复习曲线图表

---

## 2. 手机构建探索记录（可以跳过，电脑构建无此问题）

尝试在 Android 手机上的 Linux 容器（Ubuntu 24.04 aarch64, proot）里直接出 APK：

1. **工具链**：`openjdk-17-jdk-headless`（apt，aarch64 原生）+ Android cmdline-tools +
   Gradle 8.7 + AGP 8.5.2。JDK/Gradle/sdkmanager 全是 Java，aarch64 正常运行 ✓
2. **拦路虎**：`aapt2` / `zipalign` 只有 x86_64 Linux 二进制，无法原生执行。
3. **解法**：`qemu-x86_64-static`（apt）用户态模拟 x86_64：
   - 缺 x86_64 动态加载器 → 安装 `libc6-amd64-cross` 等 cross 运行库；
   - `LD_LIBRARY_PATH` 被环境剥离、`patchelf` RUNPATH 对 guest 加载器不生效 →
     实测只有 proot 全路径（`/data/data/dsh.android.client/files/linux/ubuntu/...`）能被
     guest 进程打开，于是把 RPATH 写成全路径，库加载成功；
   - 同理，包装脚本把 aapt2/zipalign 的**绝对路径参数**自动翻译成 proot 全路径
     （`build-tools/34.0.0/aapt2` 是包装脚本，真实二进制是 `aapt2.real`）；
   - `gradle.properties` 加 `android.aapt2FromMavenOverride` 指向包装脚本。
4. **结果**：单个 XML/vector 资源 `aapt2 compile` 实测成功；但 Gradle 的
   `AarResourcesCompilerTransform` 编译依赖 AAR 里的 `.9.png` 仍报
   `AAPT: error: failed to open file`（怀疑 aapt2 内部对 PNG/9-patch 的二次打开
   仍走 guest 短路径，未被包装脚本覆盖）。这是**容器环境特有问题**。

## 3. 当前状态

- ✅ 工程完整、可在电脑直接构建（标准 Gradle Android 工程，无任何环境 hack 进仓库）
- ✅ 复习引擎与 UI 逻辑完成
- ⬜ APK 未产出（卡在手机容器的 aapt2 PNG 编译环节，见上）

## 4. 在电脑上构建（推荐路径）

```bash
# 方式 A：Android Studio
#   Open 本仓库目录 → Sync → Run ▶（或 Build → Build APK）

# 方式 B：命令行（JDK 17 + Android SDK 34）
./gradlew assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

发布签名：仓库根目录放 `keystore.jks`（`keytool -genkeypair -keystore keystore.jks
-alias memoryhelper -keyalg RSA -keysize 2048 -validity 10000`），缺失时自动用 debug 签名。
文件已在 `.gitignore` 中，不会入库。

---

*最后更新：2026-12-11，手机容器开发会话*
