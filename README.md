# Snakes 3D · Android 0.12.0

0.12 removes per-vertex wrapping from periodic terrain meshes, bounds nonperiodic cell traversal, preserves tile-edge continuity, corrects orthographic depth and moves the undistorted 240x320 original projection above the tall-screen controls. Adds CPU seam/projection tests and an Android API 35 emulator screenshot gate for level 3, all four manual camera modes, opening and curved level 17. The screenshot checks are coarse visibility tests, not pixel equality against S60; body pose, timing, flip and framebuffer integration remain adaptations. Private releases attach the screenshots and signed APK only after tests pass. Debug APK includes a deterministic emulator frame-selection extra.

# Snakes 3D · Android 0.11.0 runtime integration preview

0.11 integrates the recovered original camera chain, DAT-selected camera modes, 133-update opening, Q12 terrain columns and homogeneous GL projection into actual gameplay. The Android body producer, mapping of ticks to Game.HZ, GL depth/fog, wireframe-to-color blend and deformation timing are still adaptations; exact original pixels/trajectory are not claimed. Menu/select previews retain the previous camera. Build: `bash test.sh && bash build.sh`; APK: `build/Snakes-0.11.apk`. GitHub Actions builds main automatically.

## Previous research checkpoints

# Snakes 3D · 摄像机与投影反编译 0.10 research checkpoint（Android runtime 0.5.0）

以 S60v3 SIS 为实现依据，N-Gage 实机视频仅供视觉校准。保留原始地图、资源和已恢复的定点数学；修订地图网格、六边形墙体、能量块光照、路径光带、BIX 模型插值、视角/翻面、特效与底部 HUD。精确动态地形变换及 S60 原始渲染器仍未完整恢复。详细证据、校准参数及限制见 `verification/PORT-0.5.md`；此前版本的审计记录保留。

## 构建与验证

JDK 21、Android SDK Platform 35、Build Tools 35.0.0。当前环境无 Android SDK，本版仅提供源码，没有生成 APK 或真机截图。

```bash
python3 tools/curve_path_audit.py
sha256sum -c verification/original.sha256
bash test.sh
bash build.sh
python3 tools/audit.py
adb install -r build/Snakes-0.5.apk
```

GitHub Actions 手动触发 Android 工作流可在具备 SDK 的环境构建。不同签名 APK 无法覆盖原调试安装。原始资源仅供个人研究，不建议公开分发。

## 开场反编译检查点
新增 `OriginalIntro` 与 SIS Q12 查表、原版状态轨迹及测试。尚未接入 Android 渲染器；完整基础镜头及线框/彩色合成待恢复。详见 `verification/PORT-0.6-intro.md`。运行 `python3 tools/intro_audit.py` 复核。

## 0.7 摄像机矩阵与帧缓冲反编译检查点
新增 `OriginalView`、`OriginalFrameBuffer`，恢复原始 Q12 矩阵组合与 RGB444 颜色查找表。`python3 tools/view_audit.py`（需 NumPy）可执行原始 ARM 的两个计算内核，复核全部颜色表项和矩阵乘法。详情见 `verification/PORT-0.7-view.md`。完整开场摄像机状态及原版地图绘制仍未恢复，因此未接入运行时；Android runtime 仍为 0.5。

## 0.8 摄像机模式与投影
新增 `OriginalCamera`，恢复独立 DAT 摄像机字段、四种模式的前半段控制、原始分辨率缩放及定点角度追踪。运行 `python3 tools/camera_audit.py` 与 `bash test.sh` 核验。精确蛇身位置/角度输入和地形矩阵仍待恢复，未接入运行时。详情 `verification/PORT-0.8-camera.md`。

## 0.9 摄像机与动态地形完整常规计算链
新增 `OriginalCameraTarget`、`OriginalTerrainMatrices`；直接回放原版 ARM 验证蛇身插值、地形局部坐标、曲面列矩阵、四种常规摄像机模式、初始矩阵及切换，修正旧版三角表插值。运行 `python3 tools/camera_target_audit.py`、`python3 tools/terrain_matrix_audit.py`、`python3 tools/camera_chain_audit.py`、`python3 tools/camera_lifecycle_audit.py`。证据和剩余特殊分支见 `verification/PORT-0.9-camera-chain.md`。研究模块未接入 Android runtime 0.5；未编译 APK。

## 0.10 全部摄像机二级分支、屏幕投影与开场连续调用
新增 `OriginalCameraSpecial`、`OriginalProjection`、`OriginalIntroCamera`，将九种二级分支接入统一 `completeView` 入口。恢复原版目标扫描、蛇尾选择、定点开方/角度反查、三种顶点投影及裁剪标志、普通开场摄像机调用顺序。新增 1338 组原版 ARM 调用/扫描测试；修复 ARM 解释器 RSBS 标志并复验旧测试。详细限制与复现命令见 `verification/PORT-0.10-camera-projection.md`。当前仍未接入 Android Scene、未编译 APK；研究模块输入为原版结构体测试数据，非原游戏全流程。
