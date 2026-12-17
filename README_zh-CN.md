<p align="center">
  <img src="design/work-hd-0.12.3/mainlogo.svg" width="334" alt="Snakes">
</p>

<h1 align="center">Snakes 3D for Android</h1>

<p align="center">
  <a href="README.md">English</a> · <a href="README_zh-CN.md">简体中文</a>
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-30855b?logo=android&logoColor=white">
  <img alt="Java" src="https://img.shields.io/badge/Java-8-b95927">
  <img alt="OpenGL ES 2.0" src="https://img.shields.io/badge/OpenGL_ES-2.0-366995">
  <img alt="Preview" src="https://img.shields.io/badge/Status-Preview-8057ab">
</p>

**在 Android 上重温诺基亚经典的 3D 贪食蛇。**

这是诺基亚 Symbian 游戏《Snakes》的非官方原生 Android 移植版，无需模拟器。项目保留了原版的关卡设计、音乐和音效，并为手机、折叠屏和平板提供高清画面、矢量界面和触控操作。

<p align="center">
  <a href="docs/screenshots/menu.webp"><img src="docs/screenshots/menu.webp" width="24%" alt="主菜单"></a>
  <a href="docs/screenshots/level-select.webp"><img src="docs/screenshots/level-select.webp" width="24%" alt="选关 · 第 36 关「终极挑战」"></a>
  <a href="docs/screenshots/level-opening.webp"><img src="docs/screenshots/level-opening.webp" width="24%" alt="开场 · 第 22 关「环形」"></a>
  <a href="docs/screenshots/gameplay.webp"><img src="docs/screenshots/gameplay.webp" width="24%" alt="实机游玩 · 三倍得分"></a>
</p>

### 平板横屏

<p align="center">
  <a href="docs/screenshots/tablet-menu.webp"><img src="docs/screenshots/tablet-menu.webp" width="48%" alt="主菜单"></a>
  <a href="docs/screenshots/tablet-level-select.webp"><img src="docs/screenshots/tablet-level-select.webp" width="48%" alt="选关 · 第 36 关「终极挑战」"></a>
</p>
<p align="center">
  <a href="docs/screenshots/tablet-level-opening.webp"><img src="docs/screenshots/tablet-level-opening.webp" width="48%" alt="开场 · 第 31 关「迂回前进」"></a>
  <a href="docs/screenshots/tablet-gameplay.webp"><img src="docs/screenshots/tablet-gameplay.webp" width="48%" alt="实机游玩 · 双倍得分"></a>
</p>

## 游戏玩法

蛇会一直向前移动。你要在倒计时结束前收集能量，避开墙壁和猎人。沿着能量通道连续吞下能量块，可以获得更高的分数。追求高分时，你得在绕路拿奖励和赶在时间耗尽前过关之间做出选择。

游戏收录原版 37 个关卡。你可以跟随剧情推进，也可以从选关菜单重玩喜欢的地图。进入波浪、环形和蜂巢地形后，眼前的边缘可能正是一条通往背面的路。切换摄像机视角，看看下一次转弯会把你带到哪里。

> [!TIP]
> **开启所有关卡**　进入选关页面，长按顶部的 **「选择级别」** 标题约 **0.6 秒**，即可临时解锁所有关卡（含奖励关）并查看地图预览。剧情进度不受影响。

## 下载安装

在 [Releases](https://github.com/MonaziteC/Snakes_3D-Android/releases) 查看可用的 APK 和版本说明。需要 Android 8.0（API 26）或更高版本、OpenGL ES 2.0 和触摸屏。

### 设备兼容性

- **普通手机和折叠屏外屏**：保留紧凑的竖屏布局，地图绘制距离随游戏窗口比例调整。
- **折叠屏内屏和平板**：画面适应更宽的窗口，游戏信息避开系统栏和屏幕开孔，虚拟按键分布在两侧；符合条件的大屏设备可随系统设置旋转。

## 操作方式

可以使用屏幕虚拟按键，也可以直接在游戏画面上操作。

| 手势或按钮 | 动作 |
| --- | --- |
| 向左或向右滑动 | 左转或右转 |
| 点按左侧或右侧转向区 | 左转或右转 |
| 向上或向下滑动 | 加速或减速 |
| 双击屏幕最左侧或最右侧 | 向对应方向大角度转向 |
| 双击屏幕中央 | 使用道具 |
| 摄像机按钮 | 切换视角 |
| 暂停按钮 | 暂停游戏 |

## 开发状态

主要游戏内容和设备布局已基本完成，接下来的重点是性能优化与原版还原。

| 模块 | 进度 |
| --- | --- |
| 关卡、剧情、选关与奖励关 | 基本完成 |
| 能量通道、计分、猎人及道具 | 基本完成 |
| 三维地形、摄像机与蛇身运动 | 基本完成 |
| 菜单、高清 HUD、过场动画及音效 | 基本完成 |
| 触屏手势与虚拟按键 | 基本完成 |
| 设备兼容与大屏适配 | 基本完成 |
| 复杂地形帧率与高刷新率体验 | 持续优化 |

部分动画时序和运动细节仍可能与原版有差异。欢迎提供原版对照录像。

## 从源码构建

建议在 Linux 或 WSL 下使用 JDK 21、Android SDK Platform 35、Build-Tools 35.0.0、Bash、zip 和 unzip。请根据本机 SDK 安装位置调整 `ANDROID_HOME`。

```bash
git clone https://github.com/MonaziteC/Snakes_3D-Android.git
cd Snakes_3D-Android
export ANDROID_HOME="$HOME/Android/Sdk"
bash build.sh
```

本地调试签名的 APK 位于 `build/`。源码、游戏数据和 Android 资源分别位于 [src](src/)、[assets](assets/) 和 [res](res/)。测试与回归检查见 [tests](tests/) 和 [verification](verification/)。参与开发前请阅读[开发流程](docs/development-workflow.md)。

## 问题反馈

请在 [Issues](https://github.com/MonaziteC/Snakes_3D-Android/issues) 中注明游戏版本、设备型号、Android 版本、关卡、摄像机视角和复现步骤。遇到卡顿时，请说明发生在直行、转弯还是翻面时，并尽量附上录屏。

## 项目分工

**ChatGPT 6.3 Astra** 承担了《Snakes》Android 移植的大部分开发工作。

**[MonaziteC](https://github.com/MonaziteC)** 负责项目协调和游戏测试。

## 版权声明

本项目是独立、非商业的爱好者项目，与 Nokia 及原版游戏权利人无隶属或授权背书关系。原版名称、商标、美术、音乐、音效、地图及其他游戏资源归各自权利人所有。项目代码的许可不涵盖这些第三方资产。
