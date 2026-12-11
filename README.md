# 📖 记忆助手 MemoryHelper

基于 **艾宾浩斯遗忘曲线** 的知识点背诵 Android APP。科学安排复习节奏，把短期记忆固化为长期记忆。

## ✨ 功能

- **添加知识点**：标题、内容/答案、分类、记忆提示
- **艾宾浩斯复习引擎**：9 个遗忘临界节点自动排程
  `5分钟 → 30分钟 → 12小时 → 1天 → 2天 → 4天 → 7天 → 15天 → 30天`
- **三档评分复习**：主动回忆 → 显示答案 → `记住 / 模糊 / 忘了`
  - 记住：升一级，按当前节点间隔安排下次复习
  - 模糊：退一级，用较短间隔巩固
  - 忘了：曲线重置，5 分钟后重新学习
- **今日任务**：到期知识点队列，一键开始复习
- **统计面板**：总数 / 待复习 / 已掌握 / 累计复习次数 / 记忆保持率 / 未来 7 天复习压力图
- **数据管理**：JSON 导出 / 导入备份，完全离线，数据只存本机

9 次成功复习后标记 **已掌握**，转入每 30 天巩固一次的长期记忆。

## 🧠 为什么是这些间隔

遗忘曲线：新记忆在 20 分钟后遗忘 42%，1 天后遗忘 74%。在每个遗忘临界点复习一次，
间隔逐步拉长，记忆留存率可提升至 90% 以上。

## 🛠 技术栈

- Kotlin + AndroidX + Material Design 3
- 单 Activity + Fragment（今日 / 知识点 / 统计）+ 全屏复习页
- SharedPreferences + JSON 本地持久化（无云端依赖）
- minSdk 26 / targetSdk 34

## 🏗 构建

```bash
# 环境要求：JDK 17 + Android SDK (platform-34, build-tools 34.0.0)
./gradlew assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

> 首次构建可在仓库根目录放 `keystore.jks`（`keytool -genkeypair` 生成）用于发布签名；
> 缺失时自动退回 debug 签名，构建照常可用。`keystore.jks` 已在 `.gitignore` 中，不会入库。

## 📁 项目结构

```
app/src/main/java/com/haojp/memoryhelper/
├── MainActivity.kt          # 主界面：底部导航 + FAB 添加
├── ReviewActivity.kt        # 全屏复习：回忆 → 评分
├── model/
│   ├── StudyItem.kt         # 知识点 / 复习日志数据模型
│   └── Scheduler.kt         # 艾宾浩斯复习引擎（纯逻辑，可单测）
├── data/
│   └── Store.kt             # 本地持久化 + 导入导出
└── ui/
    ├── TodayFragment.kt     # 今日待复习
    ├── ListFragment.kt      # 知识点搜索/筛选
    ├── StatsFragment.kt     # 统计面板
    ├── ItemAdapter.kt       # 卡片列表
    └── EditItemDialog.kt    # 添加/编辑弹窗
```

## 📝 设计思路 / 开发笔记

完整设计思路、复习算法约定与构建探索记录见 [DEV_NOTES.md](DEV_NOTES.md)。

## 📄 License

MIT
