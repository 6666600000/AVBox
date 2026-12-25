# OneBox 分支版更新日志（feat/md3ex）

> 本版：全站动画按 MD3 官方规范整改。本日志只写本版内容。

## 本版内容

### 全站动画官方规范整改
- 删自创 Activity shared-axis 转场：上一版借名近似的横向滑入淡入（280/240ms、6%/2% 位移、旧曲线、交叉淡化）全删，二级页恢复平台默认 forward/backward 转场（含 predictive back 手势进度），符合 M3 现行规范。
- 动效单真源：Md3Motion 不再手抄弹簧数值，直接委托锁定 material3 的 MotionScheme.expressive()，与主题同一实例；补 standard / emphasized-decelerate / emphasized-accelerate 三条官方 easing token。
- 主 pager 按 lateral 做：删 alpha/scale 淡化与常驻全屏 graphicsLayer（兼去一层全屏合成，滑动更轻）；点按切页改无过冲 slowEffects，常见转场不用弹跳弹簧。
- 菜单拆 spec：scale/位移走 spatial（入 default、退 fast）、alpha 走 effects，不再单个弹簧串全部属性；几何保留已确认的紧凑宽与弹出形态。
- 分段切换（记录/配置/搜索布局）滑移改真源 sharedAxis 两侧 30dp 定值，替旧 full/4 过量滑移；顶栏动作改 fadeThrough（出场只淡出、入场 scale 0.92）。
- 零散参数映射 token：overscroll、顶栏 snap、启动淡出（short4 200ms + standard easing）、骨架呼吸（extraLong3）全部回官方档位。
- 明说未做：container transform（海报→详情）未加；reduced motion 全站门控未做（仍只有启动页读系统动画缩放）。

## 测试点
1. 二级页进出为系统默认转场、返回手势跟手（含深色）。
2. 底栏四页横滑无淡化缩放、点按切页无过冲，滑动帧率与上一版对比。
3. 菜单弹出/退场、记录/配置/搜索分段 30dp 滑移、顶栏动作切换。
4. 回归：设置行居中、订阅源双列、搜索栏不截断、小弹窗紧凑宽、直播隔页回来重挂续播、与正式版共存/桌面名 OneBox Dev。
