# OneBox 分支版更新日志（feat/miuix）

> 本版为 Miuix 全面接入实验分支，从 main 1.4.107 拉出，main 不受影响。

## 本版内容

- **修复打开闪退（探针堆栈定案）**：根因是 material-kolor 5.0.1 与 Miuix 0.9.5-rc06 强制的 material-color-utilities 6.1.0 运行时不兼容（DynamicScheme 包迁移，NoClassDefFoundError）。移除 material-kolor，色板生成改直用 utilities 6.1.0（与 Miuix 同版），PaletteStyle 改自有枚举（条目名不变，存量设置无需迁移）；Monet 与导航玻璃恢复，崩溃探针保留。

- **修复打开闪退**：Compose Multiplatform 1.13.0-beta02 升到 1.13.0 正式版（与 OneDown / Miuix 0.9.5-rc06 对齐），jetbrains material3 同步升正式版；Kotlin 2.4.21 升到 2.5.0（与 OneDown 对齐），KSP 2.3.13 升到 2.3.14（Kotlin 2.5 验证版，避开 2.3.13 缺陷版）；Chaquopy 17.2.0 保持不变（官方支持 AGP 9.5.x，当前 AGP 9.5.1 / minSdk 24 在支持范围内）。

- **全面接入 Miuix 0.9.5-rc06**（与 OneDown 同版本）：主题真源换 Miuix（种子 Monet / 系统动态 Monet / 深浅 / 纯黑语义保留），M3 色板只作兼容层由 Miuix 色板派生。
- **组件覆盖**：导航栏换 miuix-glass 官方形态（拖拽交互保留）；设置行换 Miuix preference（Switch/Arrow/Slider），分组卡、分段按钮、搜索框、菜单、对话框、抽屉表面全换 Miuix（抽屉拖拽/右侧滑入机制保留）。
- **首页/搜索/详情样式一**：分类 Tab 换 Miuix TabRow，chip/卡片/按钮/进度换 Miuix，详情播放胶囊换 Miuix primary Button（海报氛围色保留）。
- **播放界面**：弹窗恒深色（同种子 MonetDark），参数/画面/弹幕/跳过/选集开关滑杆换 Miuix；图标 8 档/纯文字、手势、seek 预览、功能逻辑未动。
- **详情样式二原样保留**，不经主题桥。

## 已知取舍

- 玻璃真实模糊未接通（宿主 backdrop 类型不兼容），导航/搜索为官方不透明回退，无真实模糊。
- 部分宿主仍为 M3（下拉菜单宿主、直播密码框等），表面已 Miuix 化。

## 测试点

1. 冷启动、首页/搜索/记录/直播各 tab 渲染与滚动。
2. 设置各页：开关、滑杆、分段、取色、主题深浅/纯黑切换。
3. 详情样式一播放/收藏/选集；样式二确认与 main 一致。
4. 播放：控件、倍速、字幕/弹幕/参数弹窗（恒深色）、seek 预览、图标套装切换。
5. 导航栏拖拽、玻璃开关观感；浅色主题下弹窗对比度。
