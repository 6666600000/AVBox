# MD3 Expressive 纯规范版落地对照清单

合同：`onebox-md3ex-design-360.html`（28 界面，标准机 360×800dp）。
规则：每批只勾本批屏；勾一项必须能在代码指出实现；做不到/有出入当批登记「偏差」，
不许先近似后说；后批不改前批形态，确需改先登记偏差汇报。
状态：☐ 未做 / ◐ 部分 / ☑ 已落（附代码位置）。
偏差裁决：43 项已于 2026-12-26 逐条裁决完毕——12 组施工（15 条，
提交号见偏差表与批次记录），其余 28 项接受现状登记、零改动。

## Token 真源（第一批锁定，后续只引用不写死）

- 色：种子 #0F6FD8 默认，配色风格默认保真 Fidelity + 色彩规范
  默认 SPEC_2021（用户 2026-12-26 裁决；风格菜单按规范过滤：
  2021 原九种、2025 只显 TonalSpot/Vibrant/Expressive/Neutral
  四种、2026 只显 CMF（第十种，双种子），没有的选项不显示；
  切规范当前风格不可用自动切该规范默认风格并持久化
  （2021→保真、2025→色调点、2026→CMF）；次种子色行仅 CMF
  显示（默认设计稿 tertiary 青 #0B7E9C）；仅自定义配色时
  生效）生成完整角色
  （primary/secondary/tertiary/error + fixed + 五档 surface-container 带色调）；
  动态取色 Android 12+（dynamicLight/DarkColorScheme），以下回退种子；
  对比度 标准 0.0 / 中 0.5 / 高 1.0。稿面值（浅）：primary #0F6FD8、
  primaryContainer #D3E8FF、secondaryContainer #DCE3EF、tertiary #0B7E9C、
  tertiaryContainer #BEECFB、surface #F4F7FB、container 五档
  #FFFFFF/#EEF3F9/#E7EEF7/#DCE6F2/#D0DCEB、onSurface #0B1220、
  onSurfaceVariant #4C5A70、outline #74829A、outlineVariant #C4CEDC、
  error #C0261F、errorContainer #FFDAD4、inverseSurface #18233A。
  深：primary #3AA0FF、primaryContainer #123E6B、secondaryContainer #2C384C、
  tertiary #4FD8FF、tertiaryContainer #0B3F4E、surface #0B1220、
  container 五档 #060A12/#0E1729/#121D31/#19263D/#20304A、
  onSurface #E4EAF5、onSurfaceVariant #9CAAC0、outline #7F8EA6、
  error #FFB3AB、errorContainer #8C1D18。fixed 两档同值（primaryFixed #D3E8FF 等）。
  注：生成值以算法为准。默认保真 + SPEC_2021 实测（6.1.0 jar 直跑）：
  浅 primary #0057AE、primaryContainer #0F6FD8（保真容器即种子色）、
  secondaryContainer #B8CFFE、tertiary #934000（互补橙）、
  surface #F9F9FF、container 五档
  #FFFFFF/#F2F3FC/#ECEDF7/#E6E8F1/#E0E2EB、error #BA1A1A；
  深 primary #AAC7FF、primaryContainer #0F6FD8、surface #10131A。
  与稿面值仍有差（稿 primary 即种子色、表面带蓝调、tertiary 青），
  按用户裁决以官方算法 + 可切换风格/规范为准，不定制生成。
  风格×规范支持表（6.1.0 jar 直跑读 DynamicScheme.specVersion
  实证）：Fidelity/Content/Monochrome/Rainbow/FruitSalad 请求
  2025/2026 均被 normalize 回 SPEC_2021；TonalSpot/Vibrant/
  Expressive/Neutral 请求 2025 真生效、请求 2026 被 normalize
  到 SPEC_2025（色调点浅 primary 2021 #415F91 / 2025 #475F8A）；
  SPEC_2026 仅 Variant.CMF 真生效（SchemeCmf 双种子
  List<Hct>，非 2026 构造抛异常，jar 实证）；用户裁决加
  CMF 第十种风格，2026 保留且真生成。CMF 实测（种子
  #0F6FD8 + 次种子 #0B7E9C）：浅 primary #005DBA、
  primaryContainer #0F6FD8、tertiaryContainer #0B7E9C
  （次种子原样）、surface #F9F9FF；深 primary #609EFF、
  primaryContainer #0F6FD8、surface #080E19。
  自动切换表：切 2021 当前 CMF→保真；切 2025 当前不在
  四种内→色调点；切 2026 当前非 CMF→CMF。存量迁移：
  旧存 2026+非 CMF 降回实际生效规范（四种风格→2025、
  其余→2021）保留原风格，颜色与迁移前一致。
- 形状：extraSmall 4 / small 8 / medium 12 / large 16 / largeIncreased 20 /
  extraLarge 28 / extraLargeIncreased 32 / extraExtraLarge 48 / full。
- 字阶：material3 Typography 默认 15 档 + 15 档 emphasized，不自创档位；
  字体不打包、用系统字体（用户 2026-12-26 定案），非小米设备
  中间字重就近匹配、中文强调靠系统字体加粗（偏差 D-字体已降级）。
- 间距：4/8/12/16/24/32 阶梯（Md3Spacing），页面边距 16、卡间距 12、组间距 24。
- 动效：MotionScheme.expressive() 单真源，spatial/effects 分工，不手抄弹簧数值。
- 图标：未选中描边（FILL=0）、选中实心（FILL=1）；导航指示器 secondaryContainer。
- 触控目标 ≥48dp；按钮高 XS32/S40/M56；导航栏 80；搜索栏 56；FAB large 96/圆角 28，
  记录页 FAB 60 圆角方（large 形态按压变圆）。

## 逐屏对照

### 批 1 地基（屏 22 外观 + 全局 token）
- ☑ 22 外观：深浅色连接按钮组（浅/深/跟随系统，带图标）；
  动态色开关行（wallpaper 图标 + 摘要）；种子色色板行（选中勾，动态色开时禁用）；
  配色风格/色彩规范选择行（标题 +「仅自定义配色时生效」+ 当前值 + 上下箭头，
  官方 DropdownMenu 带勾选择，动态色开时禁用；默认保真 + SPEC_2021，风格按规范过滤）；
  对比度连接按钮组（标准/中/高，动态色开时禁用变灰 +
  「仅自定义配色时生效」副标题，第 1 条）；实时预览卡（导航指示器 secondaryContainer、
  选中图标实心演示）。
  代码：ui/page/ThemeSettingsPage.kt（官方 ButtonGroup+ToggleButton 连接组、
  ListItem+Switch、8 色种子圆点、预览卡读 MaterialTheme 角色）；
  ThemeSettingsActions.setContrast（ui/settings/ThemeSettingsUi.kt）。
- ☑ 全局：MaterialExpressiveTheme + MotionScheme.expressive；旧混合配色真源删除；
  纯黑档删除（非官方形态）；窗口底色随 surface。
  代码：ui/theme/Md3PureTheme.kt（所选 Scheme* + SpecVersion 种子生成全角色 +
  动态取色优先 + Shapes 4/8/12/16/20/28/32/48 + Typography 默认）；
  ui/theme/PlatformColorScheme(.android).kt（Android 12+ 动态色 expect/actual）；
  Md3HybridTheme.kt/MiuixBridge.kt 已删，垫片 Colors 由纯规范方案派生
  （ui/theme/SeedColors.kt）；纯黑字段/方案/KV 键/文案全删（旧 KV 值成孤儿键）；
  对比度三档 ThemeConfig.contrast + KV THEME_CONTRAST
  （data/settings/ThemeSettingsStore.kt）；默认种子 #0F6FD8、默认 source=SYSTEM
  （存量 KV 不迁移）；窗口底色 windowSurfaceArgb + PlatformThemeBars 随 surface；
  间距真源 ui/md3/Md3Spacing.kt（4/8/12/16/24/32 + pageMargin16/cardGap12/groupGap24，
  本批只建真源不批量改页面）。

### 批 2 导航+首页+分类+搜索（屏 05/06/07/08/14/15/16/23）
- ◐ 05 首页浅：SearchBar 56 全宽（search 24、占位 bodyLarge、
  surfaceContainerHigh、尾部 swap_horiz 换配置 + 存量站点钮，
  偏差 D-首页尾钮/D-SearchBar实现）；Hero extraLarge 28 +
  强调标题 + 元信息（cookie 播放钮 + 整卡进详情，第 5 条
  定案）；继续观看横滑行（真实记录，只在推荐段）；分类
  官方连接按钮组首段「推荐」+ 站点分类，选中变宽实心、
  首页内切换不跳页（第 4 条）；推荐段推荐/站点分区横滑行
  + 分区头「全部」text，分类段页内筛选行 + 海报墙分页
  续载（第 6/7 条；热榜无数据源不做）；官方 NavigationBar 80（首页/直播/
  记录/设置，指示器 secondaryContainer 组件默认，旧悬浮
  胶囊 + 外挂搜索圆钮已删无开关；未选中描边/选中实心
  已配对，D-图标族已关闭，见偏差表）。代码：app/ui/page/MainScreen.kt（NavigationBar）、
  app/ui/page/HomePage.kt（HomeHeader/HomeCategoryChips/
  PartitionSection）、app/ui/components/HeroSpotlight.kt、
  ui/navbar/NavMetrics.kt（BAR_HEIGHT_DP=80）、
  ui/components/VodCard.kt（large 16 + token）。
- ◐ 06 首页电影深：分类段页内二级筛选 FilterChip 行（每组一行横滑、
  选中 secondaryContainer+check、点选即时重载，第 7 条）；
  分区页 tune 抽屉同字段保留 + 海报墙（页边距/卡距
  token）。
  代码：app/ui/PartitionListActivity.kt、
  ui/components/FilterSheet.kt、ui/components/Md3Chip.kt
  （官方 FilterChip/AssistChip 全默认色）。
- ◐ 07 配置与站点：标题行 + add；配置分组列表单选
  （dns 图标容器 42 三色轮换、名称、摘要「N 个站点 ·
  相对同步时间」/未同步回落 URL/直播行恒 URL，第 9 条；
  当前 check_circle primary、其余 chevron）；「当前配置的站点」chip
  区无现存页面数据（站点在首页抽屉/搜索范围承接，
  偏差 D-配置站点区）；点播/直播分段与管理多选为存量
  功能保留。代码：ui/page/ConfigManagePage.kt
  （SubscribeCard）。
- ☐ 08 分区深：不等宽拼贴分区页无现存功能入口（分类
  入口在屏 05 连接按钮组、列表在屏 06），不增删功能
  入口自创页面（D-分区页缺位已裁决接受登记，不做）。
- ◐ 14 搜索联想深：搜索栏激活态（back、关键词、close
  清除 + tune）；联想官方 ListItem 行（search 前导、
  高亮标题、north_west 尾箭头；类型·年份摘要无数据
  偏差 D-联想摘要）；热搜 chip 群；历史 chip 群 + 清空
  （长按删词存量）；选项 chip 行存量保留（偏差
  D-搜索选项行）。代码：app/ui/SearchScreen.kt、
  ui/SearchIdleScreens.kt、ui/SearchChips.kt、
  ui/components/SearchField.kt + ui/md3/Md3TabsSearch.kt
  （56/surfaceContainerHigh/24/bodyLarge）。
- ☑ 15 搜索结果浅：结果顶栏（back、关键词、tune）；
  并行进度（官方 LoadingIndicator + LinearWavyProgress-
  Indicator 波浪线 + 已搜 x/y 站点计数）；结果先到先出
  列表。代码：ui/SearchResultsSection.kt、
  ui/SearchScreens.kt（LayoutSwitchAction tune）。
- ◐ 16 无结果深：search_off 异形容器、标题、说明；
  filled 主操作 + text 次操作（「切换配置再搜/只搜
  片名」映射存量关闭精准/搜索范围/开启精准，偏差
  D-无结果动作）。代码：ui/SearchResultsSection.kt、
  ui/components/LoadStateBox.kt（异形徽标存量真源）。
- ◐ 23 配置小弹窗：锚定 swap_horiz（dns 前导、名称、
  当前 secondaryContainer 底 + 尾勾、配置管理项）；
  分组面形态与稿单面+分隔线出入（偏差 D-配置弹窗分组）。
  代码：app/ui/page/HomePage.kt（configMenu）、
  ui/md3host/Md3MenuPopup.kt（Md3MenuItem trailingCheck）。

### 批 3 详情+选集+线路（屏 17/19/25/28）
- ◐ 17 详情浅：海报头 0.42 屏高 + back 圆钮（favorite/more
  移悬浮工具栏，偏差 D-详情顶栏动作）；标题 displaySmall
  强调（TMDB 艺术字存量保留，偏差 D-详情标题艺术字）、
  元信息行；官方 SplitButton（播放第 N 集/继续播放 +
  下拉箭头换源，海报种子色容器）；当前源摘要行；选集
  组头（范围 + chevron）+ 连接按钮组选集（官方
  ToggleButton，当前集胶囊 + play 图标；有 TMDB
  单集剧照时 160×90 剧照横滑卡、无剧照整组回退连接组，
  第 19 条）；演职员官方
  MaterialShapes 异形裁切头像横滑；简介段。详情跟随
  浅/深主题，恒深包装/样式二/玻璃胶囊删净无开关。
  代码：ui/DetailHero.kt、ui/DetailMd3Pure.kt
  （实验 API 隔离）、ui/DetailContent.kt、
  ui/DetailEpisodes.kt、ui/DetailTmdbSections.kt。
- ◐ 19 详情选源深：同 17 骨架深色（主题角色）；次操作
  不做 tonal 三等分、源列表不内嵌页内，取屏 28 悬浮
  工具栏 + 屏 25 选源抽屉（偏差 D-详情次操作形态）；
  源分组列表（dns 容器三色轮换、名称、集数/备注摘要、
  当前 check_circle、其余 chevron；清晰度·响应无数据，
  偏差 D-测速缺位）。代码：ui/DetailMd3Pure.kt
  （DetailSourceSheet/DetailSourceRow）。
- ◐ 25 选源底抽屉：官方 ModalBottomSheet（拖拽柄默认、
  顶圆角 extraLargeIncreased、标题、线路+站源两组列表）；
  测速时间摘要/重新测速无数据无功能不自创（偏差
  D-测速缺位）。代码：ui/DetailMd3Pure.kt。
- ◐ 28 浮动工具栏深：官方 HorizontalFloatingToolbar
  胶囊悬浮内容之上（favorite/bookmark/投屏/TMDB 匹配；
  download/share 无功能以存量入口承接，偏差
  D-浮动工具栏动作）。代码：ui/DetailMd3Pure.kt
  （DetailFloatingToolbar）、ui/DetailContent.kt。

### 批 4 直播/EPG+记录/收藏/追更（屏 09/10/11/12/13/24）
- ◐ 09 直播浅：标题 + 频道/组计数 + swap_horiz 换源钮（锚定弹窗
  列直播配置、点选页内切换重载频道，第 22 条；频道
  搜索不做）；预览卡 extraLarge
  28（真实播放面，直播中徽标 error 角色 + ●、频道名、
  当前/下一节目、正在播波浪进度；EPG/设置角钮存量
  入口保留，偏差 D-直播预览角钮）；频道组官方连接
  按钮组（全部 + 各组带计数，溢出菜单）；频道分组
  列表（官方 SegmentedListItem，live_tv 图标容器 42
  三色轮换，正在播整行 primaryContainer + 波浪进度 +
  play_circle，其余 chevron）。代码：
  app/ui/LiveScreens.kt（LiveReadyContent/GroupChipsRow/
  ChannelWallSection/PreviewInfoOverlay）、
  ui/RecordsLiveMd3Pure.kt（实验 API 隔离：
  SegmentedGroupRow/ConnectedSegmentGroup）。
- ◐ 10 EPG 深：节目单底抽屉承接（整页 back/
  notifications/查看明天无数据无功能，偏差 D-EPG形态）；
  频道·日期头；节目分组列表（时间+标题、当前行
  primaryContainer + 波浪进度 + 还剩分钟、已播降透明、
  回看行尾 pill、未来 chevron 无预约入口）。
  代码：app/ui/LiveScreens.kt（EpgSheet）。
- ◐ 11 记录浅：我的视频标题（顶栏只留标题，编辑/清空走 FAB
  菜单，第 25 条）；分段连接按钮组
  （记录/收藏/追更图标 + 计数）；按日期分组（今天/
  昨天/更早）的记录分组列表（海报缩略 46×62、标题、
  集数/进度摘要、波浪进度贴行底、异形续播钮）；
  FAB 菜单见 24。纯日期分组列表，无推荐填充
  （第 26 条）；单条/多选删除带 Snackbar 撤销
  （第 35 条）。代码：ui/page/RecordsPage.kt、
  ui/page/HistoryPage.kt。
- ◐ 12 追更深：更新提醒 primaryContainer 大卡
  （今天有更新时，强调数字、今日更新剧名、去看筛
  今天；notifications_active 缺字形用 Campaign，
  偏差 D-追更提醒图标）；星期条存量筛选保留（偏差
  D-追更星期条）；正在追分组列表（排期/Trakt 下一集
  摘要、波浪进度、已看状态点+菜单）；Trakt 排期
  数据存在时小字附注。代码：ui/page/FollowingPage.kt、
  ui/page/FollowRow.kt。
- ◐ 13 收藏浅：分段同 11；FilterChip 筛选行
  （全部/可用/源不可用，想看/在看/看过无状态字段，
  偏差 D-收藏筛选维度）；三列海报墙（宽屏列数设置
  保留）。代码：ui/page/CollectPage.kt、
  ui/page/RecordsCards.kt。
- ◐ 24 FAB 菜单深：官方 FloatingActionButtonMenu +
  ToggleFloatingActionButton（展开变圆、add 旋转
  45°、菜单项大而高对比）；菜单项映射存量动作
  （去首页看看/编辑/清空当前段），添加追更/导入
  配置/扫码添加无对应功能不自创（偏差 D-FAB菜单项）；
  FAB 尺寸/圆角走官方默认 morph（稿 60 圆角方，
  偏差 D-FAB尺寸）。代码：ui/RecordsLiveMd3Pure.kt
  （RecordsFabMenu）、ui/page/RecordsPage.kt。

### 批 5 设置+弹窗/抽屉/菜单+状态（屏 02/03/04/20/21/26）
- ◐ 20 设置主页浅：primaryContainer 状态卡 extraLarge 28
  （dns Cookie 徽标 56 primary 实底、配置管理标题、
  当前配置名·同步时间摘要（未同步回落订阅源计数，
  第 32 条）、chevron）；播放与内容/其他分组列表
  段落圆角（首 28/中 4/尾 28、段间 2、surfaceContainer-
  Low 面），图标容器 42 三色 container 轮换；旧 2×2
  磁贴退役，入口全保留；顶栏 search 无设置搜索功能
  （D-设置搜索接受登记）。代码：
  ui/page/SettingsPage.kt、ui/SettingsOverlayMd3Pure.kt
  （SettingsStatusCard）、ui/components/SettingsGroup.kt
  （段落分段面 + ric 三色轮换，彩虹硬编码调色板含
  0066FF 两处删除）。
- ◐ 21 设置子页深：播放/偏好/弹幕/Trakt/TMDB/配置各页
  分组列表段落圆角；官方 Switch（带勾 thumb、全默认
  色，关态压暗自创档删除）/Slider（粗轨竖拇指官方
  本体，未走轨道 secondaryContainer 对设计稿）；
  短选项连接按钮组（默认启动页/收藏列数/详情播放
  方式，官方 ButtonGroup 复用批 4 真源）；菜单行
  （长列表 Md3DropdownPreference）；三页私有滑杆副本
  回切 SettingsSliderRow 统一封装；播放设置「默认倍速」
  行（档位 PlaybackSpeed 单源、开播填按片初值，
  第 33 条）。外观页屏 22 结构未动，
  仅核对（连接组/动态色 Switch 带勾/DropdownMenu）。
  代码：ui/page/{Play,Preference,Danmu,Trakt,ConfigTmdb}-
  SettingsPage.kt、ui/SettingsOverlayMd3Pure.kt
  （SettingsConnectedGroupRow）。
- ◐ 02 加载浅：ContainedLoadingIndicator 88 形变 +
  标题/说明；骨架屏同形（行骨架 largeIncreased 20
  圆角 + surfaceContainerLow，海报骨架 large 16）。
  代码：ui/components/LoadStateBox.kt（LoadingColumn）、
  ui/components/Skeleton.kt。
- ☑ 03 空态深：Arch 拱形容器 96 primaryContainer +
  实心图标 46；标题 titleLargeEmphasized、说明
  bodyMedium；filled 主操作 + text 次操作槽。
  代码：ui/components/LoadStateBox.kt、
  ui/md3/Md3StateBadges.kt（ArchStateBadge 隔离）。
- ◐ 04 错误浅：errorContainer Cookie 异形徽标 96 +
  cloud_off（图标库字形已核缓存 jar）；标题/说明；
  恢复路径分组列表（段落圆角、ric 三色轮换、chevron，
  重试行恒末尾，备用配置等存量动作经
  errorRecoveryActions 接入）；无调用点现备备用配置
  动作（偏差 D-错误恢复路径）。代码同 03
  （CookieStateBadge/RecoveryGroup）。
- ◐ 26 对话框+Snackbar：对话框 surfaceContainerHigh
  面、extraLargeIncreased 32 圆角、无描边、Cookie 52
  tertiaryContainer 图标徽标（破坏性默认 delete）、
  标题 titleLargeEmphasized、说明 bodyMedium、取消
  text + 破坏性 filled error（普通确认 text primary，
  警告确认 tertiary 角色色，amber 硬编码删除）；
  底抽屉 surfaceContainerLow、顶圆角 32、拖拽柄
  官方、标题强调、无描边；菜单官方 Expressive 分组面
  （DropdownMenuPopup+Group+SelectableItem，配置弹窗
  配置组/管理组两组面，D-配置弹窗分组关闭）；Snackbar
  inverseSurface 反色面 + 圆角 medium 12 + 动作
  inversePrimary（自绘深灰胶囊硬编码删除），
  成功 check_circle/错误图标语义 + 撤销动作槽
  （记录/收藏删除可撤销、整段清空不撤销，第 35 条）。代码：
  ui/components/Dialogs.kt、
  ui/md3host/{Md3Dialog,Md3BottomSheet,OfficialMenu,Snackbar}.kt、
  ui/platform/AppSnackbar.kt、app HomePage 配置弹窗。
- ☑ LoadingIndicator/MaterialShapes 实验 API 隔离：
  LoadingIndicator 在 ui/md3/Md3Controls.kt，异形
  徽标在 ui/md3/Md3StateBadges.kt，状态卡 Cookie 在
  ui/SettingsOverlayMd3Pure.kt，各文件内 OptIn。
- ☑ 繁体 HK：values-b+zh+Hant+HK 补 theme_* 全键
  （41 键取繁体值），本分支新增文案 HK 已齐
  （查全：分支新增 24 键除 theme 外 HK 原有），
  D-繁体HK 关闭。HK 存量其余 621 键仍回退繁体，
  非本分支新增，不在本批范围。

### 批 6 播放器+展开窗口+图标审计+首帧（屏 01/18/27）
- ◐ 01 启动/首帧：surface 底（跟随浅/深）、primary
  CookieBadge 异形徽标 104 + play_arrow、OneBox 字标
  displayMedium ExtraBold、副题「你的片源，你的影院」、
  tertiaryContainer 芯片（订阅源/直播/追更）、官方
  LinearWavyProgressIndicator 240 + 恢复进度文案；短停
  1.2s + 淡出不强 hold，点按跳过、移除动画直达；旧恒深
  navy 2.4s 长动画/光环/渐变字删净。系统 splash
  （Android 12+）只桌面图标 + window_background 浅/深
  surface 背景。代码：app ui/SplashOverlay.kt、
  res/values-v31/styles.xml。
- ◐ 18 横屏播放器：视频面全屏恒深字口径（稿 tag
  「视频面」：chrome 白字压视频、面板恒深方案，
  ConstantDarkTheme 播放器侧保留并登记，不跟随浅色）；
  顶栏 back + 标题/分辨率·清晰度摘要左对齐（源名·
  已跳过片头无状态字段，偏差 D-播放器顶栏摘要；cast/
  PiP/more 映射存量动作行跳过设置/投屏/字幕/弹幕/
  音轨/视频轨，D-播放器顶栏动作接受登记；底栏横屏删
  弹幕/字幕文字钮、隐藏全屏钮，第 39 条）；中央
  replay10 + 异形大钮 84（inverseSurface 面 + primary
  图标）+ forward10 间距 44；底栏时间 + 波浪进度
  （已播波浪/轨道间隙/停止点/竖 pill thumb 存量官方
  形态）；工具行文字按钮（上集/下集图标 + 右组选集/
  线路/参数/倍速，横屏无全屏钮，竖屏倍速只显数值+
  内距收窄保 360dp 不溢出，竖屏小窗线路钮在 seek 行；
  第 40 条播放器内换源已施工，上集为存量入口保留）；
  倍速菜单/选集/参数/选源等面板走官方宿主
  （Md3Dialog/底抽屉/右侧容器 + SheetButton 选中
  secondaryContainer+勾/SheetSelectRow 单选行/
  SheetSliderRow 官方滑杆封装）；播放引擎/弹幕/跳过
  逻辑未动，播放器图标集用户自选线性集例外保留。
  代码：ui/player/{PlayerOverlay,PlayerTopBar,
  PlayerBottomBar,PlayerSheets}.kt。
- ◐ 27 展开窗口：官方 WideNavigationRail +
  WideNavigationRailItem 全默认替自组宽轨（自组
  Md3NavigationRail 删净；窗宽分级 Compact 底栏 /
  Medium+ 竖轨、>=1200 默认展开，内容预留取 rail
  实测宽）；header menu 展开钮 + FAB（稿面 add 无
  功能，FAB 承接搜索，偏差 D-展开轨FAB，旧右下
  tonal 搜索钮删）；目的地选中实心/未选中描边；
  首页 SearchBar 限宽 520；宽窗（>=600）分区行官方
  HorizontalMultiBrowseCarousel 多浏览（继续观看/
  热榜无数据源同 D-首页分区，轮播不挂加载更多尾项
  偏差 D-轮播加载更多）；紧凑窗形态不变。代码：
  ui/navbar/NavRailOverlay.kt、app MainScreen.kt、
  app HomePage.kt + HomeCarousel.kt（实验 API 隔离）。
- ☑ 图标配对审计：同 jar Icons.Rounded.* 即 Rounded
  FILL=0（核 2.2.0 AAR 实证，outlined 家族包为
  Outlined 风格非必需），导航四目的地（home/live_tv/
  video_library/settings）未选中描边/选中实心全配对
  （底栏 + 竖轨）；其余选中态走官方组件内建（FilterChip
  勾、Switch thumb 勾、菜单选中勾、连接组选中容器）或
  secondaryContainer+勾（SheetButton），无缺字形项；
  notifications_active 库内有字形，追更提醒图标换回
  （Campaign 替位删）。D-图标族/D-追更提醒图标关闭。
- ☑ 全站同类组件统一审计：chip 单真源 Md3Chip
  （官方 Filter/Assist 全默认，MiuixChip 死包装删）；
  按钮官方 Button/TextButton/SplitButton/ToggleButton
  连接组单真源；列表行官方 ListItem/SegmentedListItem
  分组；弹窗单宿主 Md3Dialog/AVBoxAlertDialog、底抽屉
  Md3BottomSheet、菜单官方分组面单真源 OfficialMenu；
  三态单组件
  LoadStateBox；图标容器 ric 三色轮换单真源
  （SettingsGroup）；硬编码旧色全仓 grep 清零
  （TonalMaterials 浅 #F5F5F5/深 #1C1C1E、SuccessGreen
  死色、#111111 清除），豁免登记：海报占位调色板
  VodPoster、种子色预设 ThemeSettingsPage、字幕/弹幕
  用户色、视频面恒白字/scrim、引擎掩码常量。

## 偏差登记

| 编号 | 屏/元素 | 稿子 | 代码 | 原因 | 裁决 |
|---|---|---|---|---|---|
| D-字体 | 全局字阶 | Roboto Flex 变量字重强调 | 系统字体不打包；非小米设备中间字重就近匹配，中文强调靠系统字体加粗 | 中文无变量字重字体包 | 已定案：用户 2026-12-26 确认不打包、用系统字体，偏差降级为非小米设备中间字重就近匹配 |
| D-图标族 | 未选中图标 | Rounded FILL=0 | 批 6 核 2.2.0 AAR 实证：同 jar Icons.Rounded.* 即 FILL=0、Icons.Rounded.Filled.* 为 FILL=1（批 2 结论有误，纠错）；导航四目的地描边/实心全配对，无缺字形 | — | 已关闭：批 6 配对落地 |
| D-动态对比度 | 屏 22 对比度 + 动态色 | 对比度三档全生效 | 动态取色开时对比度连接组禁用变灰 +「仅自定义配色时生效」副标题（种子色下 0.0/0.5/1.0 生效） | 官方 dynamicLight/DarkColorScheme 无对比度参数，不自创近似 | 已裁决施工：第 1 条（e96ec05） |
| D-生成值 | 全局色角色 | 稿面值（浅 primary #0F6FD8、surface #F4F7FB 等） | 默认保真 + SPEC_2021 官方生成（浅 primary #0057AE、primaryContainer #0F6FD8、surface #F9F9FF；深 primary #AAC7FF、surface #10131A，jar 实测）；风格/规范外观页可切，风格按规范过滤 | 稿面值非官方算法生成；保真仅 SPEC_2021 真生效（jar 实证，原默认标 2026 名不副实） | 已裁决：用户 2026-12-26 改默认保真 + SPEC_2021、保留两行、风格按规范过滤不显示、加 CMF 第十种使 2026 真生成 |
| D-风格字段 | 全局 | — | ThemeConfig.style 主题本体与海报取色同消费，屏 22 风格按规范过滤（2021 九种/2025 四种），默认保真；specVersion 存储默认 SPEC_2021，切 2025 不支持风格自动切 TonalSpot | — | 已裁决：同 D-生成值 |
| D-繁体HK | 屏 22 文案 | 四语齐 | values-b+zh+Hant+HK 已补 theme_* 全键（批 5，41 键取繁体值）；分支新增文案 HK 查全齐；存量其余 621 键仍回退繁体 | HK 语言包存量未覆盖 | 已关闭：批 5 补齐 theme_* 与分支新增，存量缺键非本分支范围 |

| D-SearchBar实现 | 屏 05/14 搜索栏 | 官方 SearchBar 组件 | 形态数值全官方（56/全胶囊/surfaceContainerHigh/图标 24/bodyLarge）的 token 自组面 | 官方 SearchBarState 全屏展开与搜索页单副本主体/取消语义冲突，接入需重构搜索页结构 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-首页尾钮 | 屏 05 搜索栏尾部 | swap_horiz + 头像 | swap_horiz + 存量站点钮（无面 IconButton） | 头像无现存功能，站点切换是存量入口不删 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-分类选中态 | 屏 05 一级分类 | 连接按钮组选中胶囊变宽 | 首段「推荐」+ 站点分类官方连接组（ConnectedSegmentGroup 单真源），选中段变宽实心、点分类首页内切换不跳页（「全部」仍进分区页） | — | 已裁决施工：第 4 条（410162c）；2026-12-26 实机 8 段等宽截断「…」，改横向滚动段宽按内容（最小64/选中88，直播分组同口径）；2026-12-26 实机录屏切回首页分类组掉落（选中段 y 638→752→804→833 过冲→828，600 宽抽帧），根因 lastContinueWatching 重建从空开始首帧零高后撑满 + cats animateItem placement 弹簧双重动画，修：初值取 flow 当前值、cats placementSpec=null（跟随继续观看行展开/收起）、连接组选中横滚首帧 scrollTo 不重放 |
| D-wavy静态轨 | 屏 05/11/09 波浪进度 | 官方 LinearWavyProgressIndicator 相位动画 | 目标页停稳时原生相位动画；非目标页/滚动中自绘静态波形（同 stroke/amplitude/wavelength token + track gap + stop dot，LocalWavyAnimationEnabled 宿主开关，独立页默认动画不变） | 官方组件无暂停相位开关，相邻两页多条 wavy 逐帧重绘与切页位移抢帧（2026-12-26 录屏深查） | 流畅度批 3 本地施工，待实机看静态/动画切换无形态跳变 |
| D-Hero操作 | 屏 05 Hero | 继续播放 filled + 详情 tonal 双钮 | cookie 播放钮 + 整卡进详情不变，续播语义由推荐段继续观看行承接 | 双钮同动作自创语义 | 已裁决：第 5 条随首页重构组定案（410162c） |
| D-Hero高度 | 屏 05 Hero | 矮横幅 154（compare 稿 cookie 版；360 稿 196 含已裁双钮）+ 左上更新 pill + 32 大标题 + 副标题 + cookie 56 白底 | 此前沿用旧分支 0.49 屏高（钳制 240–480，实机约 436）+ 小标题，分类组被挤出首屏，偏差清单漏登记 | 旧形态遗留，2026-12-26 实机截图发现 | 已关闭：固定 154 + pill/大标题/副标题/cookie 56 按稿（本提交） |
| D-首页分区 | 屏 05 继续观看/本周热榜 | 继续观看横滑卡（波浪进度）+ 热榜分区头换一批 + 海报墙 | 「推荐」段：Hero → 继续观看横滑行（真实记录，16:9 卡+剩余时长角标+第X集·看到mm:ss+wavy，只在推荐段显示、无记录整行隐藏）→ 分类连接组 → 推荐/站点分区行；分类段：筛选行 + 该分类海报墙分页续载；热榜不做（用户裁决） | 热榜无数据源，用户定不做 | 已裁决施工：第 4/5/6 条（410162c，Hero cookie 播放钮+整卡进详情不变） |
| D-二级筛选位置 | 屏 06 二级筛选 | 页内 FilterChip 行 + tune | 分类段页内 FilterChip 行（每组一行横滑，选中 secondaryContainer+check，点选即时重载第一页）；分区页 tune 抽屉保留同字段 | — | 已裁决施工：第 7 条（410162c） |
| D-分区页缺位 | 屏 08 分区 | 不等宽拼贴分类页 | 无对应页面，分类走屏 05 连接组 + 屏 06 列表 | 现存功能无分区入口页，不增删功能入口 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-配置摘要 | 屏 07 配置行摘要 | 站点数·同步时间 | 点播行有同步记录显「N 个站点 · 相对同步时间」（ConfigSyncStore 落盘、ConfigSyncText 共用文案），从未同步回落 URL；直播行无站点数口径恒显 URL | — | 已裁决施工：第 9 条（6d4cc20） |
| D-配置站点区 | 屏 07 当前配置的站点 | 站点 FilterChip 多选区 + 管理入口 | 无此区，站点在首页抽屉（单选）/搜索范围（多选）承接 | 配置页状态无站点列表数据 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-联想摘要 | 屏 14 联想行 | 类型图标 + 标题 + 类型·年份摘要 | search 图标 + 高亮标题 + north_west | 联想数据只有词串，无类型/年份字段 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-搜索选项行 | 屏 14/15 | 无选项行 | 范围/精准/布局选项 chip 行置顶保留 | 存量功能入口，删之即删功能 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-无结果动作 | 屏 16 | filled「切换配置再搜」+ text「只搜片名（精确匹配）」 | filled/text 映射关闭精准/搜索范围/开启精准 | 搜索页无配置切换功能，站点范围为最近存量功能 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-配置弹窗分组 | 屏 23 | 官方分组面 | 官方 Expressive 分组菜单（配置组 + 配置管理组两组面），自研菜单宿主删净、无保留例外（无抽屉内叠菜单调用点；播放器倍速恒深靠 PlayerDarkTheme 包裹官方 Popup） | — | 已关闭：迁官方分组菜单（2026-12-27 用户选定） |

| D-详情次操作形态 | 屏 19 次操作/源列表 | tonal 三等分（收藏/缓存/分享）+ 页内播放源列表 | 屏 28 悬浮工具栏 + 屏 25 选源抽屉承接，页内不堆次操作行/源列表 | 同稿 17/19/25/28 四屏形态互斥，取 28+25 组合 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-测速缺位 | 屏 19/25 测速 | 测速入口、清晰度·响应摘要、测速时间、重新测速按钮 | 无测速入口/按钮，摘要走集数/备注/年份存量字段 | 无测速数据与功能，不自创假入口/假数据 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-浮动工具栏动作 | 屏 28 工具栏 | favorite/bookmark/download/share/more | favorite/bookmark/投屏/TMDB 手动匹配 | 详情无缓存/分享功能，投屏/TMDB 匹配为存量入口不删 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-详情顶栏动作 | 屏 17 顶栏 | back + favorite + more 圆钮 | 顶栏只 back，favorite 等次操作收悬浮工具栏 | 同稿 28 工具栏与 17 顶栏动作重复，取 28 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-选集连接组实现 | 屏 17 选集 | 官方 ButtonGroup 连接组 | LazyRow 逐项官方 ToggleButton + connected shapes + ConnectedSpaceBetween 间隔 | 集数可达上千，ButtonGroup 非 lazy 全量组合不可行 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-选集剧照 | 屏 17 选集 | 连接按钮组集名 | TMDB 模式且有单集剧照时恢复原沉浸版 160×90 剧照横滑卡（集号角标选中 primary 底、TMDB 集名色适配浅深、选中 2dp primary 框+右下白播放圆钮）；无剧照整组回退连接组数字钮（不填整剧封面、不用原名卡），组内缺图集只留 surfaceContainerHigh 占位；全部选集抽屉网格不变、跟随主题 | 用户裁决恢复剧照卡（偏离稿连接组） | 已裁决施工：第 19 条（c124298） |
| D-详情标题艺术字 | 屏 17 标题 | 标题强调字重文字 | 有 TMDB logo 时左对齐艺术字，无 logo 时 displaySmall 强调文字 | 艺术字为存量功能，删之即删功能 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-全屏选集恒深 | 选集抽屉/播放器 | 屏 18 视频面恒白字 | 选集抽屉跟随浅/深；播放器 chrome/面板恒深（ConstantDarkTheme 保留，视频面可读口径） | 稿 tag「视频面」非跟随主题 | 已裁决（2026-12-26）：接受现状登记，零改动 |

| D-直播顶栏动作 | 屏 09 顶栏 | swap_horiz + search | 标题 + 频道/组计数保留，计数后加 swap_horiz 换源钮（加载/空态同顶栏），锚定弹窗列直播配置（复用首页 AnchoredMenu：dns 前导、名称+URL 摘要、当前 secondaryContainer+尾勾、分隔线+配置管理行），点选复用设置组 6 切换链页内切换+重载频道（当前播放中断重连）；频道搜索不做（用户裁决） | — | 已裁决施工：第 22 条（be9a93b） |
| D-直播预览角钮 | 屏 09 预览卡 | 无角钮，信息叠层 | EPG/设置角钮保留右上 | 存量功能入口，删之即删功能 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-EPG形态 | 屏 10 节目单 | 整页 back + notifications + 查看明天 | 底抽屉承接，频道·日期头 + 分组列表；无明天数据/预约提醒功能 | EPG 数据只有当日列表，整页化需导航与数据改造 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-记录顶栏 | 屏 11/12/13 顶栏 | 我的视频 + more | 顶栏只留「我的视频」标题，编辑/清空走 FAB 菜单 | — | 已裁决施工：第 25 条（c4b0496） |
| D-记录推荐填充 | 屏 11 记录列表 | 纯日期分组列表 | 纯日期分组列表，1-2 条推荐填充整段删除、填充死代码清净 | — | 已裁决施工：第 26 条（e2fef20） |
| D-追更提醒图标 | 屏 12 提醒卡 | notifications_active | notifications_active（批 6 换回，Campaign 替位删） | 批 4 核查有误，库内有此字形 | 已关闭：批 6 纠错换回 |
| D-追更星期条 | 屏 12 | 无星期条 | 本周/周一至周日筛选条保留 | 存量筛选功能 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-收藏筛选维度 | 屏 13 FilterChip | 全部/想看/在看/看过 | 全部/可用/源不可用 | 收藏数据无观看状态字段 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-FAB菜单项 | 屏 24 菜单项 | 添加追更/导入配置/扫码添加 | 去首页看看/编辑/清空当前段 | 三项均无对应功能，不自创假入口 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-FAB尺寸 | 屏 11/24 FAB | 60 圆角方按压变圆 | 官方 ToggleFAB 默认尺寸/圆角 morph | 官方组件默认 token 优先，不手抄尺寸 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-设置搜索 | 屏 20 顶栏 | search 图标 | 无设置搜索入口，顶栏大标题 + 状态副标题存量形态 | 无设置搜索功能，不自创假入口 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-设置状态卡摘要 | 屏 20 状态卡 | 当前配置名 + 站点数·同步时间 | 状态卡摘要「当前配置名 · 相对同步时间」（长名限宽省略、同步时间后缀保完整），从未同步回落「订阅源 · N 个」 | — | 已裁决施工：第 32 条（6d4cc20） |
| D-默认倍速缺位 | 屏 21 默认倍速 | 0.75–2.0 连接按钮组 | 播放设置「默认倍速」行（副标题「新打开的影片以此倍速播放，播放中修改不回写」），档位 PlaybackSpeed 单源 0.75/1.0/1.25/1.5/1.75/2.0/3.0 与底栏倍速菜单/参数面板共用；开播填按片 sp 初值，手动改倍速只写该片、不回写全局默认 | — | 已裁决施工：第 33 条（45d2126） |
| D-错误恢复路径 | 屏 04 恢复列表 | 备用配置 + 重试两行 | 恢复分组列表组件就绪（errorRecoveryActions + 重试行），现调用点只有重试 | 错误态调用点无备用配置切换动作数据 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-Snackbar图标撤销 | 屏 26 Snackbar | check_circle + 已切换配置 + 撤销 | inverseSurface 反色面 + 圆角 12 + 成功 check_circle（inversePrimary）/错误 error（errorContainer 随反色面翻转，MD3 无 inverseError 角色）图标 + 撤销动作槽；记录/收藏单条与多选删除带撤销（删前原始行快照、点撤销写回、超时清附属数据），整段清空按稿不撤销；记录页 FAB 避让已注册（当前页+非编辑态） | 配置切换现码无成功 toast（首页/直播/配置管理切换均静默重载），不硬造消息+撤销；存量调用仅投屏成功/失败、缓存已清除、直播密码错误标语义，其余纯文字 | 已关闭：第 35 条施工（11dc6fc；配置切换撤销无现成消息，登记不做） |
| D-警告确认色 | 对话框警告确认 | — | tertiary 角色色 text | 旧 amber 硬编码 0xFFD97706 非 token，删除 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-设置磁贴退役 | 屏 20 设置主页 | 状态卡 + 分组列表 | 旧 A72 2×2 磁贴退役，15 入口全保留进状态卡 + 分组列表 | 纯规范稿形态 supersede 此前选定磁贴形态 | 已裁决（2026-12-26）：接受现状登记（第 37 项确认） |

| D-播放器顶栏摘要 | 屏 18 顶栏摘要 | 源名 · 清晰度 · 已跳过片头 90s | 分辨率 · 清晰度 | PlayerUiState 无源名字段，跳过状态在跳过胶囊承接 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-播放器顶栏动作 | 屏 18 顶栏动作 | cast/PiP/more | 顶栏六动作行保留承接（跳过设置/投屏/字幕/弹幕/音轨/视频轨）；底栏定版去重：横屏删弹幕/字幕文字钮（顶栏承接）、横屏隐藏全屏钮，右组选集/参数/倍速（后加线路钮见 D-播放器线路）；竖屏保留全屏钮，弹幕/字幕入口在底栏图标行 | PiP/more 无对应入口，存量动作不删 | 已裁决施工：第 39 条（3ff7a06） |
| D-播放器线路 | 屏 18 工具行 | 线路文字按钮 | 右组选集/线路/参数/倍速（横屏无全屏、竖屏倍速只显数值、竖屏小窗 seek 行保入口）；点开右侧深色面板（竖屏底抽屉）标题选择播放源+当前摘要，线路组（集数）+可用站源组（备注·年份·标题）复用详情 DetailSourceRow 单实现，无测速；选源原地重播续进度，集号严格对齐缺集报错不切换，解析/播放终局失败或取消回退旧源继续播，成功 Snackbar「已切换到「X」· 续播 mm:ss」；直播不共用此底栏无线路钮 | — | 已裁决施工：第 40 条（47c4215） |
| D-展开轨FAB | 屏 27 rail header | add FAB | 搜索 FAB（menu 展开钮 + FAB） | 主界面无添加功能，搜索为存量入口 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-轮播加载更多 | 屏 27 首页轮播 | 继续观看 Carousel + 热榜网格 | 站点/推荐分区 Carousel（>=600dp），不挂尾项加载更多；宽窗继续观看卡随第 6 条落地 | 热榜无数据源不做（同 D-首页分区）；加载更多由「全部」分区页承接 | 已裁决（2026-12-26）：接受现状登记，零改动 |
| D-硬编码豁免 | 全站审计 | token 真源唯一 | 豁免：VodPoster 占位调色板、种子色预设、字幕/弹幕用户色、视频面恒白字/scrim、引擎掩码 | 内容色/用户色/视频面口径非主题角色 | 已裁决（2026-12-26）：接受现状登记，零改动 |

## 28 屏全量对照审计（批 6）

| 屏 | 状态 | 偏差 |
|---|---|---|
| 01 启动 | ◐ | —（副题/芯片按稿，系统图标为桌面图标） |
| 02 加载 | ◐ | — |
| 03 空态 | ☑ | — |
| 04 错误 | ◐ | D-错误恢复路径 |
| 05 首页浅 | ◐ | D-SearchBar实现/D-首页尾钮接受登记（第 4/5/6 条已施工） |
| 06 首页电影深 | ◐ | —（第 7 条页内筛选行已施工） |
| 07 配置与站点 | ◐ | D-配置站点区接受登记（第 9 条摘要已施工） |
| 08 分区深 | ☐ | D-分区页缺位接受登记（不做） |
| 09 直播浅 | ◐ | D-直播预览角钮接受登记（第 22 条顶栏换源已施工，频道搜索不做） |
| 10 EPG 深 | ◐ | D-EPG形态 |
| 11 记录浅 | ◐ | D-FAB尺寸接受登记（第 25/26 条已施工） |
| 12 追更深 | ◐ | D-追更星期条（提醒图标已换回） |
| 13 收藏浅 | ◐ | D-收藏筛选维度 |
| 14 搜索联想深 | ◐ | D-联想摘要/D-搜索选项行 |
| 15 搜索结果浅 | ☑ | D-搜索选项行 |
| 16 无结果深 | ◐ | D-无结果动作 |
| 17 详情浅 | ◐ | D-详情顶栏动作/D-选集连接组实现/D-详情标题艺术字接受登记（第 19 条剧照卡已施工） |
| 18 横屏播放器 | ◐ | D-播放器顶栏摘要/D-全屏选集恒深接受登记（第 39 条底栏定版/第 40 条线路已施工） |
| 19 详情选源深 | ◐ | D-详情次操作形态/D-测速缺位 |
| 20 设置主页浅 | ◐ | D-设置搜索接受登记（第 32 条状态卡摘要已施工） |
| 21 设置子页深 | ◐ | —（第 33 条默认倍速已施工） |
| 22 外观 | ☑ | D-字体定案（第 1 条对比度禁用已施工） |
| 23 配置小弹窗 | ◐ | —（单面化后） |
| 24 FAB 菜单深 | ◐ | D-FAB菜单项/D-FAB尺寸 |
| 25 选源底抽屉 | ◐ | D-测速缺位 |
| 26 对话框+Snackbar | ◐ | D-警告确认色接受登记（第 35 条 Snackbar 图标+撤销已施工） |
| 27 展开窗口 | ◐ | D-展开轨FAB/D-轮播加载更多（宽窗继续观看卡加宽/海报墙多列同口径） |
| 28 浮动工具栏深 | ◐ | D-浮动工具栏动作 |

汇总：☑ 3 / ◐ 24 / ☐ 1（08 分区页缺位，接受登记不做）。
偏差 43 项 2026-12-26 全部裁决完毕：12 组施工（15 条：
1/4/5/6/7/9/19/22/25/26/32/33/35/39/40），其余 28 项
接受现状登记、零改动；◐ 余项均为接受登记项，非待施工。

## 批次记录

- 批 1：已施工（地基 + 屏 22）。引入 material-color-utilities 6.1.0；
  Md3PureTheme 纯规范真源（动态色/种子生成/对比度三档）；
  删 Md3HybridTheme/MiuixBridge/纯黑档/ThemeController HSL 派生；
  默认种子 #0F6FD8、默认动态色；Md3Spacing 真源；外观页按屏 22 落地；
  窗口底色随 surface。偏差 D-动态对比度/D-生成值/D-风格字段/D-繁体HK 已登记。
- 批 1 修正（2026-12-26 用户拍板）：外观页加配色风格/色彩规范两行设置
  （九种风格/三档规范，官方 DropdownMenu，动态色开时禁用），默认保真 +
  SPEC_2026（后经 jar 实证保真仅 2021 真生效，2026-12-26 裁决
  改默认保真 + SPEC_2021、风格按规范过滤、加 CMF 使 2026
  真生成）；
  主题本体改消费所选风格/规范，海报取色同风格/规范；
  specVersion 新增 KV 存储（theme_spec_version，脏值回落 2021），
  风格沿用 theme_palette_style 存量不迁移。D-生成值/D-风格字段关闭。
- 批 2：已施工（导航骨架 + 首页 + 分类 + 搜索，屏
  05/06/07/14/15/16/23 落地、08 缺位登记）。官方
  NavigationBar 替悬浮胶囊 + 外挂搜索圆钮（旧形态删
  净：FloatingNavBar、自组 Md3NavigationBar、悬浮度量；
  搜索入口回首页 SearchBar）；SearchBar 56 官方形态；
  一级分类官方连接按钮组；Md3Chip 回官方
  FilterChip/AssistChip 全默认；联想 ListItem 行 +
  热搜/历史 chip 群；并行进度 LoadingIndicator + 波浪
  线 + 计数；无结果 search_off + filled/text 双动作；
  配置行 dns 容器 + check_circle/chevron；配置弹窗
  dns + 尾勾；批 2 屏旧硬编码色清零（存量 0066FF 仅
  SettingsGroup，属批 5）。偏差 D-字体降级定案，
  D-图标族/D-SearchBar实现等 13 项登记待裁决。
  编译/单测待补跑（本地 Gradle 执行审批超时未通过，
  四门禁已过）；未实机验证，不冒充对齐。
- 批 3：已施工（详情+选集+线路，屏 17/19/25/28）。
  官方 SplitButton 播放+换源、HorizontalFloatingToolbar
  次操作、ModalBottomSheet 选源（线路+站源分组列表）、
  ToggleButton 连接组选集、MaterialShapes 演职员异形
  头像，实验 API 隔离 ui/DetailMd3Pure.kt；详情跟随
  浅/深主题，海报取色按批 1 风格/规范只喂画布 surface
  与 SplitButton 容器色；恒深包装详情侧删净，样式二
  整删（DetailStyle2.kt + 详情样式设置字段/KV/设置行/
  文案四语，旧 KV 值成孤儿键），TMDB 手动匹配抽屉
  token 化保留；详情屏硬编码旧色清零（海报面恒白字/
  scrim 为设计稿压图口径）。偏差 D-详情次操作形态/
  D-测速缺位/D-浮动工具栏动作/D-详情顶栏动作/
  D-选集连接组实现/D-选集剧照/D-详情标题艺术字/
  D-全屏选集恒深登记待裁决。四门禁 PASS；编译/单测
  本地 Gradle daemon loopback 连接失败未验证（不冒充
  已验证），未实机验证。
- 批 4：已施工（直播/EPG+记录/收藏/追更，屏
  09/10/11/12/13/24）。官方 SegmentedListItem 分组
  列表（频道/EPG/记录/追更）、ButtonGroup 连接组
  （频道组 + 记录三段带图标计数）、
  FloatingActionButtonMenu FAB 菜单、波浪进度
  （预览卡/正在播频道/当前节目/记录/追更），实验
  API 隔离 ui/RecordsLiveMd3Pure.kt；记录改日期
  分组列表（hero 大卡删净）、收藏三列海报墙、追更
  提醒大卡 + 正在追列表；直播/EPG/记录/收藏/追更
  数据逻辑未动；本批屏旧硬编码色/旧注释清零
  （LiveScreens 玻璃注释两处已清）；新增文案四语
  齐。偏差 D-直播顶栏动作/D-直播预览角钮/D-EPG形态/
  D-记录顶栏/D-记录推荐填充/D-追更提醒图标/
  D-追更星期条/D-收藏筛选维度/D-FAB菜单项/D-FAB尺寸
  登记待裁决。四门禁 PASS；编译本地 Gradle daemon
  loopback 连接失败未验证（批 3 同样未覆盖，不冒充
  已验证），单测手动 JUnitCore 直播相关 29 例过，
  未实机验证。
- 批 5：已施工（设置家族 + 弹窗/底抽屉/菜单 +
  加载/空/错误三态，屏 02/03/04/20/21/26）。
  设置主页状态卡 + 分组段落列表（磁贴退役入口全
  保留）、子页官方 Switch/Slider/连接组/菜单行、
  三页滑杆副本回切统一封装、SettingsGroup 段落
  分段面 + ric 三色轮换（0066FF 两处清零）；
  对话框图标徽标 + 破坏性 filled error、底抽屉
  顶圆角 32、菜单单面化（配置弹窗分隔线，grouped
  删净）、Snackbar 反色面圆角 12；三态统一组件
  （contained 88/Arch 空态/Cookie 错误 + 恢复
  分组列表）；HK theme_* 补齐。偏差 D-配置弹窗
  分组/D-繁体HK 关闭，D-设置搜索/D-设置状态卡
  摘要/D-默认倍速缺位/D-错误恢复路径/
  D-Snackbar图标撤销/D-警告确认色登记待裁决。
  门禁八项 PASS（ui_layer/null_assert/udf/settings/
  playstate/i18n/pkg_cycles/scc_full）；编译本地
  Gradle daemon loopback 连接失败未验证（批 3/4
  同样未覆盖，不冒充已验证），单测手动 JUnitCore
  SheetHostState+AppSnackbar 14 例过（旧编译类，
  状态机未动），未实机验证。
- 批 6：已施工（播放器控制层 + 展开窗口 + 图标配对
  定案 + 首帧启动屏 + 全站组件统一审计 + 28 屏全量
  对照审计，屏 01/18/27）。播放器中央 replay/forward +
  异形大钮、底栏文字工具行、顶栏左对齐，恒深口径
  登记；官方 WideNavigationRail 替自组宽轨（删净）、
  首页宽窗多浏览 Carousel + SearchBar 限宽 520；图标
  描边/实心配对实证同 jar FILL=0，notifications_active
  换回；启动屏 surface + 异形徽标短停，系统 splash
  图标+背景；硬编码旧色清零（豁免登记）、死包装/死色
  删除。偏差 D-图标族/D-追更提醒图标关闭，新增
  D-播放器顶栏摘要/D-播放器顶栏动作/D-播放器线路/
  D-展开轨FAB/D-轮播加载更多/D-硬编码豁免待裁决。
  门禁八项 PASS；编译本地 Gradle daemon loopback
  连接失败未验证（批 3-6 同样未覆盖，不冒充已验证），
  单测手动 JUnitCore NavMetrics 5 例过，未实机验证。
  UPDATE_NOTES 已重写为纯规范六批本版。

- 偏差施工（2026-12-26，第 1 条，e96ec05）：外观页对比度
  动态取色开时连接组禁用变灰 +「仅自定义配色时生效」
  副标题，种子色下三档照常生效。D-动态对比度关闭。
  未实机验证。
- 偏差施工（2026-12-26，第 25 条，c4b0496）：记录页删
  顶栏编辑/more 两钮只留「我的视频」标题，编辑/清空
  走 FAB 菜单。D-记录顶栏关闭。未实机验证。
- 偏差施工（2026-12-26，第 26 条，e2fef20）：记录段删
  1-2 条时收藏/追更推荐填充，整段纯日期分组列表，
  填充死代码清净。D-记录推荐填充关闭。未实机验证。
- 偏差施工（2026-12-26，第 9+32 条，6d4cc20）：新增
  ConfigSyncStore 落盘同步记录（站点数/同步时间）；
  配置页点播行摘要「N 个站点 · 相对同步时间」、未同步
  回落 URL、直播行恒 URL；设置状态卡摘要「当前配置名
  · 同步时间」（长名省略保同步时间完整），未同步回落
  订阅源计数；相对文案 ConfigSyncText 共用真源。
  D-配置摘要/D-设置状态卡摘要关闭。未实机验证。
- 偏差施工（2026-12-26，第 33 条，45d2126）：播放设置
  新增「默认倍速」行，档位 PlaybackSpeed 单源
  （0.75/1.0/1.25/1.5/1.75/2.0/3.0，底栏倍速菜单/
  参数面板共用）；开播时该片无按片 sp 才填默认初值，
  播放中手动改倍速只写该片、不回写全局默认。
  D-默认倍速缺位关闭。未实机验证。
- 偏差施工（2026-12-26，第 39 条，3ff7a06）：播放器
  底栏定版去重——横屏删弹幕/字幕文字钮（顶栏六动作
  承接）、横屏隐藏全屏钮，右组选集/参数/倍速；竖屏
  保留全屏钮，弹幕/字幕入口在底栏图标行。
  D-播放器顶栏动作关闭。未实机验证。

- 偏差施工第三批（2026-12-26，第 4/5/6/7 条首页重构）：
  结构 搜索栏（尾钮序不变）→ Hero（不变）→ 继续观看
  横滑行 → 分类连接组（首段「推荐」，选中变宽实心、
  首页内切换不跳页）→ 分类内容（推荐段=推荐/站点
  分区行；分类段=页内 FilterChip 筛选行 + 海报墙分页
  续载，预取+尾项同分区页口径）。继续观看真实记录
  （observeAllVodRecords 同记录页源 + PlaybackProgress
  明细 percent/duration 推导看到位置/剩余时长，精度到
  百分比；已看完 percent>=100 滤除，无痕整行隐藏，
  只在推荐段显示、切分类 spatial spring 收起连接组
  上移，点卡进详情续播跨订阅同记录页口径）；热榜不做。
  宽窗同口径（继续观看卡 320、海报墙 WindowSize 多列、
  分区轮播与轨搜索 FAB 不回归第 41/42 条）。记录打开
  详情收拢 openRecordDetail 单真源（记录页三段 + 首页
  共用）。偏差 D-分类选中态/D-首页分区/D-二级筛选位置
  关闭。未实机验证。

- 偏差施工（2026-12-26，第 19 条，c124298）：恢复选集
  剧照卡——TMDB 模式且有单集剧照时 160×90 横滑卡
  （集号角标、选中 2dp primary 框 + 右下白播放圆钮），
  无剧照整组回退连接组数字钮，组内缺图集只留占位面。
  D-选集剧照关闭。未实机验证。
- 偏差施工（2026-12-26，第 22 条，be9a93b）：直播顶栏
  加 swap_horiz 换源钮，锚定弹窗列直播配置（当前
  secondaryContainer + 尾勾、分隔线 + 配置管理行），
  点选页内切换 + 重载频道；频道搜索不做。
  D-直播顶栏动作关闭。未实机验证。

- 偏差施工第五批（2026-12-26，第 35 条 Snackbar 图标+撤销）：
  消息通道加语义（SnackbarKind Plain/Success/Error，
  未标语义纯文字不回归）+ showUndoable（Short 4s、
  撤销/超时回调只走其一）；记录/收藏单条与多选删除
  即删+原始行快照、撤销写回（cid/updateTime 原样、
  窗口内重加不双份）、超时才清观看进度/音轨字幕记忆；
  整段清空不撤销；配置切换无成功 toast 不硬造；记录页
  FAB 避让含 FAB 高（Pager 预载邻页/编辑态不注册）。
  未实机验证。

- 偏差施工第六批（2026-12-26，第 40 条播放器内换源）：
  底栏右组选集/线路/参数/倍速（横屏无全屏；竖屏文字钮
  内距 6、倍速只显数值、上下集/全屏盒 44，360dp 估算
  约 321dp 不溢出；竖屏小窗无工具行，线路钮落 seek
  行尾）；选源面板横屏右侧深色抽屉/竖屏底抽屉恒深，
  标题选择播放源+当前源·线路·集摘要，两组列表与详情
  抽屉共用 DetailSourceListContent/DetailSourceRow，
  无测速，面板开着背景继续播。切换会话保留旧源快照至
  新源位置真正推进（PlaybackStarted）才清：集号严格
  对齐（EpisodeMatcher.strictSameEpisodeIndex，缺集
  报错不切换、线路缺集不打断播放，站源缺集回退旧源），
  站源复用详情换源链（停播/pending inherit 续进度/
  详情加载后原地重播），线路走 manualLineSwitch 进度
  迁移；解析/播放终局失败（终局 tip 钩子+线路耗尽不
  走自动换站）或 tip 层取消均回退旧源重播+提示，成功
  Snackbar 成功语义「已切换到「X」· 续播 mm:ss」；
  90s 看门狗静默清会话防成功信号缺失时挡选集。直播
  独立控制层不共用点播底栏，无线路钮。未实机验证。
- 文档同步（2026-12-26，收尾批）：偏差表 43 项状态全核——
  施工 15 条标提交号（e96ec05/410162c/6d4cc20/c124298/
  be9a93b/c4b0496/e2fef20/45d2126/11dc6fc/3ff7a06/
  47c4215），其余 28 项标接受现状登记，补 D-设置磁贴
  退役行（第 37 项）；逐屏对照与 28 屏审计表同步施工后
  状态；批次记录补全 12 组。UPDATE_NOTES 重写为六批 +
  12 组裁决施工本版。纯文档，未推、未出包、未实机验证。
- 播放器修复批 A+3（2026-12-26，实机截图自查 13 项 +
  用户选 A 运输簇同行合并 + 3 电量时间底栏倍速旁）：
  中央簇删除（手势层 videoGestureLayer 不动），底栏左组
  上集/−10/cookie56/＋10/下集，cookie inverseSurface 底
  + inversePrimary 深蓝图标 + 8dp 落影（原 primary 浅蓝
  对比度 1.33:1）；电量图标+时间 72% 白挂倍速旁去
  百分比，顶栏电量行删；摘要标题下左对齐 alpha 0.85、
  标题 Bold、关闭钮中心对标题行；默认集音轨/视频轨换
  库字形 audiotrack/movie（Md3Icons 新增 Audiotrack，
  jar getAudiotrack 已核；自选线性集不变）；网速 pill
  绝对定位浮底栏右上不占行；±10/侧边/顶栏图标黑影
  副本保护；seek 未播 alpha 0.25/缓冲 0.55、thumb
  16（拖动 24）；底栏光学边距（电量行尾距与左首图标
  墨距对齐）；侧边钮触控 48。竖屏 360dp 拆两行
  （运输簇+全屏 / 文字组+电量时间，cookie 48），弹幕/
  字幕图标行保留。直播独立控制层不共用点播底栏/顶栏，
  不受影响（调用点已核）。13 黑柱登记不修。未实机验证。
- benchmark 对照变体（2026-12-26，用户选定「先只出 release
  对照包量化」）：app 新增 benchmark buildType（initWith release、
  R8 minify+shrinkResources、debuggable=false、oneboxDebug 签名、
  matchingFallbacks release、桌面名 OneBox Dev R）；与 dev debug
  包同包名/同签名/同 versionCode+versionName（构建同传
  -PoneboxDev=true 与 -PoneboxBuild/-PavboxVersion=1.4.<run>-dev），
  覆盖安装同数据 A/B，唯一变量构建形态。proguard 沿用 release
  同套规则（osc/catvod 整包 keep 为动态 spider jar 字节码访问
  所需，不另加 keep）；shrinkResources 已核无按名查自有资源。
  量化测法：gfxinfo reset → 首页匀速上下滑约 30s → gfxinfo
  记 Janky % 与 P95，dev/bench 同手势各一轮对比。
  workflow 需网页编辑加 assembleBenchmark 步并把 bench APK
  作为同一 Release 第二资产（debug 资产在前，AppUpdater 取
  首个 .apk 不受影响）；改动块见施工回报，未擅自改远端。
- 流畅度代码批（2026-12-26，用户「代码批也本地做完」）：
  ① VodPoster TMDB 查询 remember（输入键）+ TmdbPoster
  decodedHits/decodedAlias 解码缓存（raw 失效、负缓存不入、
  notifyConfigChanged 清空）；② 继续观看 wavy 门控加首页
  LazyColumn isScrollInProgress（与 pager 门控取与）；
  ③ 全屏背景四层→每页 Box 一层（Scaffold 透明、外层 Box
  与 HomePage Column 撤填充，窗体背景 surface 兜底）；
  ④ 海报墙/站点双列 chunked remember、墙行 animateItem
  placementSpec=null 只留 fade；⑤ Hero onBackdropSeed/
  onPosterPic 空回调链核对已随残留清理第 1 批删除，
  onImage→seedOf→HomeBackdrop.put 活链保留。Baseline
  Profile 不在本批（需真机生成）。待实机：首页竖滚帧感、
  wavy 静态↔动画无跳变、浅深色背景无透底、TMDB 海报
  命中不回归、切分类/分页墙行不弹簧。
- Overscroll 统一（2026-12-27，用户选官方拉伸）：删自研
  md3host/Overscroll.kt 回弹（Miuix rc06 对位）与
  PullToRefresh 协调标记 LocalPullToRefreshActive；首页/
  详情/设置(settingsPageScroll)/配置管理四处
  overscrollEffect=null 全撤，恢复 Compose 默认官方拉伸；
  其余可滚动容器本就是默认（记录/分区页拉伸+下拉刷新
  共存为先例），不加代码；WebView overScrollMode 引擎
  设置保留。待实机：首页顶下拉刷新与底拉伸、详情/设置/
  记录到边手感一致、hero 不变形、顶栏不被盖。
- 动画缺失批（2026-12-27，用户「动画缺失批本地补上」，
  审计清单全补，官方 MotionScheme 六档：spatial 管位移/
  缩放、effects 管 alpha/颜色，入 default 出 fast）：
  跳过胶囊 slide+fade、直播 overlay/切台/选中行色过渡、
  搜索/分区 animateItem 只 fade（placement=null 不与 fling
  抢帧）、轨道分段选中+ripple、Hero 指示点 offset 插值+
  标题/pill 滑动过渡、等宽连接组 flex1.35、按压形变
  （自组 scale.97/官方 Button shapes morph）、分类/骨架/
  四态/搜索/LoadStateBox Crossfade、搜索取消清除钮展开
  收缩、选集/chip animateContentSize、剧照选中过渡、
  下拉刷新+直播 contained 形变 loader、参数 tab shared-
  axis、seek pill/tip/网速进出、Switch thumb Crossfade、
  下拉箭头旋转。错档修：fadeIn/out 档位反置、菜单双重
  fade、右侧面板/Snackbar 去 delay 硬截、底抽屉行程按
  面板高、无 spec 滚动钉 token、顶栏 snap 官方 spec、
  Splash MotionScheme+不逐帧重组、图片 crossfade 160ms
  统一（滚动海报不淡入）。减法：seek 波浪控件隐藏停
  相位、直播双 wavy 至多一条跑相位。不做登记：二级页
  container transform（Activity 架构成本）、海报缩略图
  淡入、骨架 shimmer、直播视频面交叉淡化、频道列表
  animateItem。动画门禁基线：新增瞬现瞬消面/自组组件
  选中瞬切/手抄 tween·spring 数值/delay 硬截退场即回潮，
  须登记偏差。待实机逐项看手感。
- 残留全清（2026-12-27，用户「全清」，三批 8 commit）：
  死文件/模糊层/取色死链/零引用资源/HOME_LAYOUT 键、
  md3glass 桩与玻璃死链/胶囊拖拽/导航轨死半/Md3Motion
  死 token/rating 死接口/命名债/86 孤儿字符串四语言、
  sardine 依赖/DB 备份恢复/错误恢复多行分支/空桩 99
  文件 git rm（desktop 209 未动）全清；logvar
  esbuild-wasm 为运行时依赖未删。rtmp 依赖误删后恢复
  （75b5307，media3 反射加载 RtmpDataSource）。
  推远端 snapshot 删不掉已删文件，需能删文件的推送方式。
- 设置震动关（2026-12-27）：设置/配置管理滚动到顶/
  到底 scrollEndHaptic 两处调用撤，定义随 Overscroll.kt
  删除；开关/菜单/滑杆震动不动。
- LogVar 升 1.23.0（2026-12-27）：钉上游 commit
  81c7bb17，VERSION 1.23.0-1，patch-ass.js 上游已删
  撤调用，marker 记 commit 防旧缓存；打包全流程本地
  实跑起服务验证，Gradle prepareLogVar CI 首跑验证。
- 菜单锚点+迁官方（2026-12-27）：主题配色风格/色彩
  规范下拉锚点改包右侧值+箭头靠右展开；全站菜单迁
  官方 Expressive 分组菜单（DropdownMenuPopup+Group+
  SelectableItem），自研 AnchoredMenu/Md3MenuPopup
  菜单宿主/菜单栈/popup 栈删净，无保留例外（无抽屉内
  叠菜单调用点，播放器倍速恒深靠主题包裹）。
