# DefaultTool

> 一个免费、无广告、离线优先的安卓全能工具箱，对标暮光工具箱，界面基于 [MIUIX Compose UI](https://compose-miuix-ui.github.io/miuix/zh_CN/components/) 构建，遵循 Xiaomi HyperOS 设计规范。

**已完整接入 MIUIX 组件库全部组件：基础组件、扩展组件（偏好与菜单）、Overlay / Window 浮层、Glass 液态玻璃组件，以及模糊、Squircle、Symbol 图标与 Monet 主题模块。**

## 功能一览

| 分类 | 功能 |
| --- | --- |
| 效率工具 | 科学计算器（支持括号、三角函数、幂、ln/log）、Base64 / URL 编解码、MD5 / SHA-1 / SHA-256 / SHA-512、AES-CBC 加解密、JSON 格式化与压缩、时间戳与日期互转、随机密码与 UUID、单位换算（长度/质量/数据/面积/时间）、「我活了多久」生命计时 |
| 图像与颜色 | 本地图片压缩（质量与尺寸可调）、3×3 九宫格切图、MD3 主色提取、二维码生成与保存、纯色图片生成、HEX / RGB / HSL 取色转换、ColorPicker + ColorPalette |
| 设备管理 | 硬件与系统信息（芯片、内存、存储、屏幕、刷新率、电池、传感器、运行时间）、已安装应用管理（搜索、版本、大小、跳转系统详情页）、10 个系统设置快捷入口 |
| 网络诊断 | 当前网络与 Wi-Fi 信息、本机 / 公网 IP、Ping 延迟、DNS 解析、TCP 端口连通性、常用端口速查 |
| 文件工具 | 内部存储目录浏览、面包屑导航、文件属性与 MD5 / SHA-256 校验、大文件只读扫描 |
| 本地数据 | 便签、剪贴板历史、收藏管理、主题与液态玻璃偏好（全部仅存本地） |
| 组件展厅 | 独立的「MIUIX 组件展厅」页面，逐项展示并可交互体验所有组件 |

## MIUIX 组件覆盖清单

### 基础组件（`miuix-ui`）
Scaffold、Surface、TopAppBar、SmallTopAppBar、NavigationBar、NavigationBarItem、NavigationRail、NavigationRailItem、TabRow、TabRowWithContour、BreadcrumbBar、Card、BasicComponent、Button、TextButton、IconButton、Text、SmallTitle、TextField、Switch、Checkbox、RadioButton、Slider、VerticalSlider、NumberPicker、LinearProgressIndicator、CircularProgressIndicator、InfiniteProgressIndicator、SnackbarHost / SnackbarHostState、TooltipBox、RichTooltipBox、Badge、BadgedBox、Icon、FloatingActionButton、FloatingToolbar、FloatingNavigationBar、HorizontalDivider、VerticalDivider、HorizontalScrollBar、VerticalScrollBar、PullToRefresh、SearchBar、ColorPalette、ColorPicker、OverlayListPopup、OverlayCascadingListPopup、OverlayBottomSheet、OverlayDialog、WindowListPopup、WindowCascadingListPopup、WindowBottomSheet、WindowDialog

### 扩展组件（`miuix-preference` / `miuix-menu`）
ArrowPreference、SwitchPreference、CheckboxPreference、RadioButtonPreference、SliderPreference、RangeSliderPreference、TextFieldPreference、OverlayDropdownPreference、OverlaySpinnerPreference、WindowDropdownPreference、WindowSpinnerPreference、OverlayDropdownMenu、OverlayIconDropdownMenu、OverlayIconCascadingDropdownMenu、WindowDropdownMenu、WindowIconDropdownMenu、WindowIconCascadingDropdownMenu

### Glass 组件（`miuix-glass`）
GlassCard、GlassTopAppBar、GlassNavigationBar、GlassNavigationRail、GlassActionBar、GlassIconButton、GlassFloatingActionButton、GlassFloatingToolbar、GlassTextField、GlassTabRow、GlassScrollableTabRow、GlassSegmentedTabRow、GlassSearchOverlay、GlassDialog、GlassDialogButton、GlassBottomSheet、GlassPopup、GlassPopupItem、GlassSecondaryPopup、GlassDropdownPopup、GlassDropdownPreference、GlassTransformPopup、GlassIconDropdownMenu、glassPanel

### 其他 MIUIX 模块
- `miuix-blur`：`layerBackdrop` / `rememberLayerBackdrop` / `Backdrop` 背景采样
- `miuix-squircle`：`squircleBackground` 连续圆角
- `miuix-icons-symbol`：`Symbol` / `MiuixIcons.Symbol.Ai`
- `miuix-material`：`GlassShape`
- 主题系统：`MiuixTheme` / `ThemeController` / `ColorSchemeMode`（含 Monet 动态取色与自定义种子色）

## 构建

要求 JDK 21+、Android SDK Platform 37.2、Build-Tools 37.0.0。

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleRelease
```

输出：`app/build/outputs/apk/release/app-release.apk`

仓库内附带用于本地构建的发布签名密钥（`defaulttool-release.jks`），仅供开源演示，请勿用于正式分发。

## 开源协议

Apache-2.0
