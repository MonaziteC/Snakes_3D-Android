# Snakes 3D · Android 0.3.0 源码研究版

**不是完整复刻，也不是已经编译的 APK。** 本版继续基于用户提供的 S60v3 SIS 及 0.2 源码研究。旧版说明及历史测试见 `verification/README-0.2.md`、`verification/PORT.md`；不能将旧版模拟器截图和 APK 签名报告当作 0.3 的结果。

## 0.3 改动

- `tools/pickup_mesh.py` 从原 ARM CPickup 构造例程恢复 14 个 Q12 顶点与 24 个三角面，普通能量道具使用这一几何体。缩放、配色、旋转与类型映射仍属待校准项。
- 地图派生文件保留原 DAT mode 字段及反面资源标志（后者是候选判定，非原版标志）。正反面独立绘制、不同高度及朝向；蛇身跨面不再被截断，镜头转为绕地图翻转。过渡曲线仍为移植近似。
- 通道沿 DAT 路径节点绘制连续带状几何，而不是重复铺设单独色块。截面与端点效果未完成原版逆向确认。
- 游戏中三个视角共享底部 HUD，分数、倍率、时间、能量、暂停、控制和启动提示均不放在屏幕顶部。取消自制雷达。
- 未恢复原版曲面地图变换；禁止以任意曲率假冒原版。碰撞及通关测试不证明渲染忠实度。

## 构建

JDK 21、Android SDK Platform 35、Build Tools 35.0.0。源码含 Gradle 配置及 GitHub Actions 工作流，但此环境无 Android SDK，未产生或测试 0.3 APK。原始资源仅供个人研究使用，不建议公开分发。

```bash
python3 tools/pickup_mesh.py
python3 tools/boards.py
bash test.sh
bash build.sh
python3 tools/audit.py
adb install -r build/Snakes-0.3.apk
```

重新生成地图与能量块前需安装 Pillow。0.3 派生地图格式追加两字节，必须与新 Game.java 一起使用。签名不同的本地构建无法覆盖原调试 APK；卸载会清除存档。
