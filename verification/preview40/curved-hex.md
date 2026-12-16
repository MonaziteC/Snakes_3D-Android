# 曲面六边形远景镜头回归
基线 9aedc1d，Android SDK35 本地 build.sh（现有预览签名）。Preview 40 (62) 保留方格曲面逻辑不变；相机使用已验证的同面六边形前向切线来准入已存在的镜头时钟插值。实际运动、碰撞、地图、远景裁剪、帧率设定均不改变。第 20 关正常 Continue 的桌面 GLES 120 Hz 已签名包提取 DEX 对照。走格及得分记录一致。右转后测试段仍有少量幅度较小的交界抖动，未测真机。
x20
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 3364 matched 3360 all (3360, 0.158, 2.401, 7.935, 36) within tick (2160, 0.086, 0.7, 7.935, 5) boundary (1200, 0.565, 3.499, 7.157, 31)
max_keys [(924, 1791), (924, 1855), (924, 1919), (929, 1791)]
CAND 3480 matched 3360 all (3360, 0.162, 0.74, 2.431, 0) within tick (2160, 0.135, 0.489, 0.999, 0) boundary (1200, 0.236, 1.137, 2.431, 0)
max_keys [(889, 1791), (889, 1855), (889, 1919), (889, 2047)]
t20
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 18674 matched 18616 all (18616, 0.316, 3.297, 6.248, 1663) within tick (12097, 0.256, 3.137, 6.069, 1002) boundary (6519, 0.474, 3.477, 6.248, 661)
max_keys [(1023, 49), (1023, 51), (1023, 47), (1023, 53)]
CAND 18633 matched 18616 all (18616, 0.081, 1.066, 3.7, 52) within tick (12097, 0.062, 0.315, 1.404, 0) boundary (6519, 0.143, 1.88, 3.7, 52)
max_keys [(979, 929), (979, 865), (979, 931), (979, 801)]
r20
Sample count, d² median/p95/max px, strong y reversals (same fixed-tile + visible triple)
BASE 8603 matched 8590 all (8590, 0.046, 0.443, 5.802, 19) within tick (5576, 0.027, 0.313, 1.177, 8) boundary (3014, 0.092, 0.644, 5.802, 11)
max_keys [(990, 1663), (990, 1599), (989, 1663), (990, 1535)]
CAND 8605 matched 8590 all (8590, 0.056, 0.347, 1.38, 34) within tick (5576, 0.047, 0.23, 0.765, 1) boundary (3014, 0.082, 0.504, 1.38, 33)
max_keys [(990, 1663), (1097, 1599), (990, 1599), (1063, 1663)]
3f039141816a746662684b00afcc9a1da44369d5204d433668edba97ae600c60  Snakes-0.13-recovery-preview40.apk
c4053717d7a2f200d0003f9999676d1cd13e93d0085a9e18ca28b30967df5f77  dex/classes.dex
