# DefaultTool

> 一个免费、无广告、离线优先的跨平台全能工具箱，对标暮光工具箱。
> **Android** 端界面基于 [MIUIX Compose UI](https://compose-miuix-ui.github.io/miuix/zh_CN/components/) 全组件构建，遵循 Xiaomi HyperOS 设计规范；**iOS** 端使用 SwiftUI 复刻同一套离线工具能力。

**Android 端已完整接入 MIUIX 组件库全部组件：基础组件、扩展组件（偏好与菜单）、Overlay / Window 浮层、Glass 液态玻璃组件，以及模糊、Squircle、Symbol 图标与 Monet 主题模块。**

## 发布产物

当前版本：**v1.0.1**（versionCode 2）

| 平台 | 文件 | 说明 |
| --- | --- | --- |
| Android | `DefaultTool-v1.0.1.apk` | 已签名（v2），Android 13+，包名 `com.defaultuesr.defaulttool` |
| iOS | `DefaultTool-v1.0.1.ipa` | 未签名（GitHub Actions 无证书构建），需通过 AltStore / Sideloadly / TrollStore / 自签工具安装，iOS 16.0+ |

下载地址：[Releases](https://github.com/Defaultuesr/DefaultTool/releases/latest)

## 多语言（v1.0.1 新增）

应用内置 5 种语言并支持应用内切换（无需重启）：

- 简体中文 · 繁體中文（OpenCC 转换） · English · 日本語 · 한국어
- 覆盖 747 条 UI 文案（含占位符模板），默认跟随系统语言，可在「设置 → 语言」切换
- 全部翻译以 JSON 形式离线内置（`app/src/main/assets/i18n/` 与 `ios/DefaultTool/i18n/`），不联网、不上传
- 译文源表见 `i18n/translations.tsv`，可由 `tools/gen_i18n.py` 一键重新生成双端资源

## 功能一览

| 分类 | 功能 |
| --- | --- |
| 效率工具 | 科学计算器（支持括号、三角函数、幂、ln/log）、Base64 / URL 编解码、MD5 / SHA-1 / SHA-256 / SHA-512、AES-CBC 加解密、JSON 格式化与压缩、时间戳与日期互转、随机密码与 UUID、单位换算（长度/质量/数据/面积/时间）、「我活了多久」生命计时、**进制转换（2/8/10/16 互转，v1.0.1 新增）**、**BMI 计算器（v1.0.1 新增）** |
| 图像与颜色 | 本地图片压缩（质量与尺寸可调）、N×N 九宫格切图、主色提取与调色板、二维码生成与保存、纯色图片生成、HEX / RGB / HSL 取色转换 |
| 设备管理 | 硬件与系统信息（型号、系统、内存、存储、屏幕、电池、运行时间）、系统设置快捷入口（Android 为 10 个设置页，iOS 为设置页跳转）、Android 端应用管理（版本、大小、跳转系统详情页） |
| 网络诊断 | 当前网络与 Wi-Fi 信息、本机 / 公网 IP、连接延迟测试、DNS 解析、TCP 端口探测 |
| 文件工具 | 内部存储目录浏览、面包屑导航、文件属性与 MD5 / SHA-256 校验、大文件流式读取 |
| 本地数据 | 便签、收藏管理、最近使用、外观与主题色偏好（全部仅存本地） |
| 组件展厅 | Android 端独立的「MIUIX 组件展厅」页面，逐项展示并可交互体验所有组件 |

## 平台差异

| 能力 | Android | iOS |
| --- | --- | --- |
| UI 框架 | MIUIX Compose（全组件） | SwiftUI（系统原生风格，复刻相同功能与配色体系） |
| 文件访问 | 内部存储浏览（MANAGE_EXTERNAL_STORAGE） | 应用沙盒 Documents（已开启文件共享，可在「文件」App 中访问） |
| 系统设置入口 | 10 个 Android Settings Intent | `UIApplication.openSettingsURLString` / `App-Prefs` 入口 |
| 剪贴板 | 剪贴板历史记录 | 手动复制（iOS 限制后台读取剪贴板） |
| 应用管理 | 已安装应用列表 | iOS 不允许枚举第三方应用，仅提供本应用信息 |

## MIUIX 组件覆盖清单（Android）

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

### Android

要求 JDK 21+、Android SDK Platform 37.2、Build-Tools 37.0.0。

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleRelease
```

输出：`app/build/outputs/apk/release/app-release.apk`

仓库内附带用于本地构建的发布签名密钥（`defaulttool-release.jks`），仅供开源演示，请勿用于正式分发。

### iOS

要求 macOS + Xcode 15+（含 iOS SDK）与 [XcodeGen](https://github.com/yonaskolb/XcodeGen)。

```bash
brew install xcodegen
cd ios
xcodegen generate
xcodebuild -project DefaultTool.xcodeproj -scheme DefaultTool -configuration Release \
  -sdk iphoneos -destination 'generic/platform=iOS' -derivedDataPath build \
  CODE_SIGNING_ALLOWED=NO build

mkdir -p Payload && cp -R build/Build/Products/Release-iphoneos/DefaultTool.app Payload/
zip -qry DefaultTool-v1.0.0.ipa Payload
```

也可以直接使用 GitHub Actions 自动构建：`.github/workflows/build-ios.yml`（xcodegen + xcodebuild，产出未签名 IPA 并自动附加到对应 Release）。

## 开源协议

Apache-2.0
