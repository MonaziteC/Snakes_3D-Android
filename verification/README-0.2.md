# Snakes 3D · Android 0.2.0 测试版

基于本次提供的 S60v3 安装包制作的非官方单机移植。Java 负责游戏循环，OpenGL ES 2.0 绘制三维场景，Android Canvas 绘制菜单与触控层。最低 Android 8.0，竖屏，包名 `io.monazite.snakes`。游戏离线运行，手机无需 Symbian 运行环境。

## 怎么玩

选择「开始游戏」，读完教学点击「继续」。轻触出发，点左右半屏转向，按住底部加速或减速。六边形地图有双箭头急转键。道具在屏幕下部中央使用。可从任一端进入白色能量通道，连续通过可提高倍数。主关蓝条按基础分消耗，奖励关蓝条表示剩余时间。

点击两次「视角」进入视角 3。此时采用俯视投影，出发后缩小界面，计时移到左下，蛇身能量与加速条移到右下。左右半屏和底部的加减速热区仍有效。点「视角 3」可切回跟随视角。

「选择级别」可直接练习 36 个主关和 6 个奖励关。战役自动保存至关卡起点，右上角可暂停。测试 APK 使用与 0.1 相同的本地调试证书，可以覆盖安装。0.1 记录的总分不会按新规则重新折算。

## 这个版本改了什么

- 修复 DAT 地图头的位偏移，更新起始方向、时间、分数、速度、通道奖励和道具池。首关改为 60 秒和 240 分。
- 用原程序的蛇身构造函数生成头、躯干截面、尾的顶点及三角面。Android 端用这些数据连接弯曲的蛇身。保留触屏和三种视角。
- 分开记录基础分和倍率分。恢复通道分档、额外分、脚本分值覆盖、道具效果和随机补充。碰撞损伤会缩短蛇身，刹车与加速消耗不同。
- 新增原版 ARM 子程序测试、Java 边界测试及 60 张地图的出发方向对照。细节见 [移植记录](verification/PORT.md)。

## 项目内容与限制

- `archive/` 保存提供的 SIS 和 104 个解包文件，仅供核对。APK 不运行 Symbian 可执行文件。
- `assets/original/` 包含从五个 PAKC 提取的 300 个文件，包括 60 组 DAT 地图和 LSC 脚本、101 个 SPT、27 个 BIX、39 个 ADP 和 13 个文本文件。
- 原关卡表共 58 项，包括 36 个主关（含 6 个首领关）、6 个奖励关、15 段教学和结尾。另两张地图保留在资源中。包含 48 份语言资源，新增触屏提示采用中文或英文。
- `src/io/monazite/snakes/` 下的 Main.java 管理界面、输入、音频和存档，Game.java 管理移动、计分和碰撞，Scene.java 和 SnakeMesh.java 负责场景及蛇身几何。
- 引擎为分模块重写。敌人寻路、碰撞时序、掉落随机序列、镜头、翻面动画、光照、菜单和过场仍有差异。音乐根据原始采样与脚本预混。未完成无人机行为和蓝牙多人模式。保留所有源资产不代表每项内容都已在运行时还原。

## 构建与测试

命令行构建使用 JDK 21、Android SDK Platform 35、Build Tools 35.0.0 及 zip。在项目根目录运行，ANDROID_HOME 指向 SDK。

```bash
bash test.sh
bash build.sh
python3 tools/audit.py
sha256sum -c verification/original.sha256
adb install -r build/Snakes-0.2.apk
```

源码不含签名私钥。首次构建会生成自己的调试密钥。签名不同的本地构建无法覆盖提供的测试 APK，卸载会清除存档。另有 Android Studio 工程和手动 GitHub Actions 工作流，本轮验证的是命令行构建。

`verification/route-test.txt` 记录了地图解析、连通性和逐关输入测试。Drive 使用 APK 同一个 Game 类，固定随机种子，每关独立初始化，以 1/60 秒步长模拟输入。每种策略从该关起点重新开始。36 个主关和 6 个奖励关都至少有一种策略达到结算。第 28 关的成功策略避开限时道具和可破坏墙。此项未覆盖连续通关、全收集或真机性能。

`verification/apk-audit.txt` 记录签名与全部 541 个 APK 资产的逐字节比对。模拟器使用 Android 9 x86 软件渲染，未测音频输出。

## 资源工具与来源

工程包含已转换资产。unpack.py 用于核对 SIS，readpack.py 需要 verification/1.pak 至 5.pak 中间文件。dat.py、boards.py、spt.py、strings_s60.py、prepare.py 和 audio_s60.py 用于解析与转换，涉及 Python、Pillow、CairoSVG 和 NumPy。重新生成资产前请备份。

格式参考 [Snakes N-Gage Assets Extraction](https://github.com/twarp-project-dump/Snakes-Ngage-Assets-Extraction)、[Snakes Asset Editing Tool](https://github.com/twarp-project-dump/snakes-asset-editing-tool) 和 [EKA2L1 flate](https://github.com/EKA2L1/EKA2L1/blob/master/src/emu/common/src/flate.cpp)。游戏内容来自本次提供的安装包。原权利方保留相应权利。工程包含原作资料，供个人测试和私有开发。
