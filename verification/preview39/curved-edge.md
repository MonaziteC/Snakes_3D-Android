# 弯曲方向直行时的远景抖动
* 基线 cfbc09e，Preview 39 (61)。Android SDK 35，本地 build.sh，现有预览签名。
* 镜头角度跟随镜头自身的时钟插值；世界位置仍按原世界时钟。远景渐变沿弯曲轴跟随同一个画面位置。两者仅用于连续同面直行，不改变地图、游戏逻辑或绘制距离。
* 独立渐变补丁 468/468 帧几何相同，平直方向亮度一致；弯曲轴亮度最大单帧跳变 0.586→0.127。以下是最终签名包在正常剧情 L26 X+/X-/Z 三段、120Hz 桌面 GLES 固定远处地砖投影对照。d² 是相邻帧位移变化；罕见极值和负 X 跨周期反向仍有残余，未测真机。L20 630 帧顶点及线条哈希一致。
Route xp
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 730 matched 728 all (728, 2.208, 5.599, 12.851, 164) within tick (484, 1.865, 4.158, 5.15, 90) boundary (244, 3.122, 7.714, 12.851, 74)
max_keys [(6666, 2429), (6665, 2429), (6666, 2681), (6665, 2681)]
CAND 739 matched 728 all (728, 0.243, 2.941, 15.589, 0) within tick (484, 0.13, 0.998, 2.004, 0) boundary (244, 0.7, 6.572, 15.589, 0)
max_keys [(6666, 2429), (6666, 2681), (6666, 2685), (6666, 2937)]
Route xm
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 3830 matched 3507 all (3507, 1.144, 15.605, 51.988, 320) within tick (2335, 0.4, 4.994, 17.554, 183) boundary (1172, 4.381, 22.873, 51.988, 137)
max_keys [(7363, 2637), (7363, 3141), (7363, 3393), (7363, 2893)]
CAND 3639 matched 3507 all (3507, 0.306, 5.371, 17.491, 12) within tick (2335, 0.163, 1.904, 8.865, 0) boundary (1172, 1.262, 8.825, 17.491, 12)
max_keys [(7363, 2637), (7363, 3141), (7358, 3929), (7358, 2909)]
Route z
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 2461 matched 2461 all (2461, 0.084, 3.7, 7.776, 109) within tick (1644, 0.017, 1.292, 4.424, 3) boundary (817, 0.904, 5.329, 7.776, 106)
max_keys [(6396, 3649), (6396, 2173), (6396, 2673), (6396, 2425)]
CAND 2461 matched 2461 all (2461, 0.084, 3.7, 7.776, 109) within tick (1644, 0.017, 1.292, 4.424, 3) boundary (817, 0.904, 5.329, 7.776, 106)
max_keys [(6396, 3649), (6396, 2173), (6396, 2673), (6396, 2425)]
a03094cf8d688bcd78a8e2e9e4c0ceefa9d5e2c6dbe04185a951b158c2ea0dea  Snakes-0.13-recovery-preview39.apk
9f959f5ff70efd24e6a2f26dbcbdc9b39d1e3f97810a069aba1bb17d447f9d83  dex/classes.dex
