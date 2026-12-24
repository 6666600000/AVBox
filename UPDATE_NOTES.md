# OneBox 分支版更新日志（feat/md3ex）

> 本版为 MD3 Expressive 全规范批 5（页面）+ 批 6（播放器收尾），从批 1–4 本地攒版继续，详情页零改，feat/miuix/main 不受影响。本日志只写本版内容。

## 本版内容

### 批 5 页面
- 全页边距统一 16、4 网格：首页/分区/直播/记录/收藏/追更/历史/搜索/设置子页/配置/TMDB/Trakt/日志逐页套新原语。
- 空/骨架/错误三态：新增海报网格/横滑行/行列表骨架（surfaceContainerHigh 呼吸块、海报圆角交替 28/14）；首页/分区/直播/记录/追更加载改骨架；分区搜索解析失败给错误态+重试；配置直播空态与点播一致；EPG 空态改 LoadStateBox；搜索空闲卡内空态改 supporting 文本不再嵌大 cookie。
- FilterChip 32 统一：首页分类与「全部」、搜索列表「全部」改 Md3Chip 胶囊 32；存量分段轨道灰传参全清（记录/配置/搜索设置/播放器参数）。
- 搜索 SearchBar 56：删除 cookie 提交钮与自组底盒，直接 SearchBar 原语（surfaceContainerHigh、全胶囊），提交走键盘，取消改标准 TextButton 48 触控。
- 设置图标灰面多形态：删除逐行彩色容器/字形，统一 surfaceContainerHigh 灰面 + 圆/方圆角 8/cookie 三形态；主题预览插图改混合色（浅白灰+#0066FF、深 #0C0C0C/#1C1C1E+#4D94FF）。
- 直播：频道行选中 secondaryContainer + 播放图标、台号/EPG 标签浅容器、字阶 titleLarge/bodyMedium/labelMedium、触控 48。
- 记录/收藏/追更/历史：编辑选中 2dp primary 边框、标题 titleMedium/SmallEmphasized、历史 cookie 播放徽章 48 触控 + secondaryContainer。
- 搜索结果行高 104、海报 72、站点标签 labelSmall 灰面；抽屉/rail 字阶统一。
- TMDB 双测试钮一 filled 一 tonal；Trakt 设备码等宽+字距、loading contained；配置在用单选改 Radio（管理多选保留 Checkbox）；日志导出/复制 tonal、清除改 errorContainer + 确认对话框。

### 批 6 播放器
- 恒深纯黑不穿透：播放器固定深面板 #1C1C1E/瓦片 #2C2C2E，纯黑档不影响面板（详情保持原行为）。
- fontScale 无障碍：播放器字号随系统字号档缩放，行高按角色比例同步。
- Seek：触控高 48、track 4 圆角端点、已播波浪振幅 3/波长 24/线宽 4 且播放相位动画、竖 pill thumb 4×24（拖动 32）固定中线、stop indicator 小圆点、拖动 value indicator 时间 pill。
- 面板钮 chip/segmented 化：高 40、圆角 8、labelLarge 14、选中 secondaryContainer + 勾；单选行改 Radio + 整行浅容器；标签列 72、输入框 filled 56 bodyLarge、loading contained。
- 面板宽体系：Compact 360 / Medium 440 / Wide 560 贯穿宿主（CENTER/RIGHT），不再被 420 静默钳制；选集 Compact、弹幕搜索 Wide、其余 Medium。
- Top/Bottom 触控 48、图标 24、时间等宽数字、解析线路选中浅容器；跳过胶囊 secondaryContainer + 48 触控 + 关闭 48 语义；中央 cookie 96 + 播放/暂停语义。
- OSD/Hint：圆角 16、padding 16、行距 8、bodySmall 字阶；loading contained。
- Splash 混合色：浅白/#0066FF、深 #0C0C0C/#4D94FF（含系统 splash XML 色），时长 1800ms Expressive easing，点击跳过带语义；更新弹窗百分比 labelMedium 等宽数字。

## 测试点

1. 首页/分区/直播/记录/追更冷启动骨架形态与数据到达后布局跳动；分区搜索解析失败重试。
2. 搜索栏 56 高、无提交钮、键盘提交、取消钮；分类 chip 32 与分段无轨道灰。
3. 设置图标灰面三形态、主题预览混合色；TMDB 双钮层级；Trakt 设备码；配置 Radio 单选/多选；日志清除确认与 error container。
4. 纯黑档下播放器面板是否仍 #1C1C1E（不纯黑）、详情是否保持纯黑。
5. 系统字号放大后播放器顶/底栏、OSD、跳过胶囊是否截断/重叠。
6. Seek 拖动：竖 thumb、value indicator 位置钳制、波浪相位、stop 圆点、点按/滚轮 seek。
7. 各面板宽度档位（选集/弹幕/弹幕搜索/参数/画面）、面板钮选中勾、单选 Radio、横屏右侧面板。
8. Splash 浅/深首帧与系统 splash 衔接、点击跳过；浅/深/纯黑三档全页边距与空/错误态。
