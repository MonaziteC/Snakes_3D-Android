
@ bit input
05de4  e92d00f0  push       {r4, r5, r6, r7}
05de8  e3a03000  mov        r3, #0
05dec  e5902000  ldr        r2, [r0]
05df0  e3520000  cmp        r2, #0
05df4  13a02000  movne      r2, #0
05df8  13510000  cmpne      r1, #0
05dfc  da000015  ble        #0x5e58
05e00  e3a07000  mov        r7, #0
05e04  e3a06001  mov        r6, #1
05e08  e590c004  ldr        ip, [r0, #4]
05e0c  e35c0008  cmp        ip, #8
05e10  1a000006  bne        #0x5e30
05e14  e590c008  ldr        ip, [r0, #8]
05e18  e28cc001  add        ip, ip, #1
05e1c  e580c008  str        ip, [r0, #8]
05e20  e590c00c  ldr        ip, [r0, #0xc]
05e24  e5807004  str        r7, [r0, #4]
05e28  e28cc001  add        ip, ip, #1
05e2c  e580c00c  str        ip, [r0, #0xc]
05e30  e590c00c  ldr        ip, [r0, #0xc]
05e34  e5dc4000  ldrb       r4, [ip]
05e38  e590c004  ldr        ip, [r0, #4]
05e3c  e1140c16  tst        r4, r6, lsl ip
05e40  11833216  orrne      r3, r3, r6, lsl r2
05e44  e2822001  add        r2, r2, #1
05e48  e28cc001  add        ip, ip, #1
05e4c  e1520001  cmp        r2, r1
05e50  e580c004  str        ip, [r0, #4]
05e54  baffffeb  blt        #0x5e08
05e58  e8bd00f0  pop        {r4, r5, r6, r7}
05e5c  e1a00003  mov        r0, r3
05e60  e12fff1e  bx         lr

@ level complete
26a90  e5d11024  ldrb       r1, [r1, #0x24]
26a94  e3510000  cmp        r1, #0
26a98  0a000016  beq        #0x26af8
26a9c  e5d7102c  ldrb       r1, [r7, #0x2c]
26aa0  e3510000  cmp        r1, #0
26aa4  1a000013  bne        #0x26af8
26aa8  eb006ed9  bl         #0x42614
26aac  e5970104  ldr        r0, [r7, #0x104]
26ab0  e0870100  add        r0, r7, r0, lsl #2
26ab4  e5900244  ldr        r0, [r0, #0x244]
26ab8  e5809ce8  str        sb, [r0, #0xce8]
26abc  e5c7502c  strb       r5, [r7, #0x2c]
26ac0  e5970104  ldr        r0, [r7, #0x104]
26ac4  e0870100  add        r0, r7, r0, lsl #2
26ac8  e5900244  ldr        r0, [r0, #0x244]
26acc  e5d00c6c  ldrb       r0, [r0, #0xc6c]
26ad0  e3500000  cmp        r0, #0
26ad4  0a000007  beq        #0x26af8
26ad8  e59710e4  ldr        r1, [r7, #0xe4]
26adc  e59101b4  ldr        r0, [r1, #0x1b4]
26ae0  e2800011  add        r0, r0, #0x11
26ae4  e58101b4  str        r0, [r1, #0x1b4]
26ae8  e59710e4  ldr        r1, [r7, #0xe4]
26aec  e1a00a00  lsl        r0, r0, #0x14
26af0  e1a00a20  lsr        r0, r0, #0x14
26af4  e58101b4  str        r0, [r1, #0x1b4]
26af8  e5970028  ldr        r0, [r7, #0x28]
26afc  e5d01025  ldrb       r1, [r0, #0x25]
26b00  e3510000  cmp        r1, #0
26b04  1a000017  bne        #0x26b68
26b08  e5901010  ldr        r1, [r0, #0x10]
26b0c  e590200c  ldr        r2, [r0, #0xc]
26b10  e0411002  sub        r1, r1, r2
26b14  e5902008  ldr        r2, [r0, #8]
26b18  e0421321  sub        r1, r2, r1, lsr #6
26b1c  e3510005  cmp        r1, #5
26b20  23a01000  movhs      r1, #0
26b24  33a01001  movlo      r1, #1
26b28  e3510000  cmp        r1, #0
26b2c  15c05025  strbne     r5, [r0, #0x25]
26b30  e3510000  cmp        r1, #0
26b34  0a00000b  beq        #0x26b68
26b38  e5970000  ldr        r0, [r7]
26b3c  e3a020ff  mov        r2, #0xff
26b40  e590300c  ldr        r3, [r0, #0xc]
26b44  e1a00007  mov        r0, r7
26b48  e3a01004  mov        r1, #4
26b4c  e12fff33  blx        r3
26b50  e59700e4  ldr        r0, [r7, #0xe4]
26b54  e5806298  str        r6, [r0, #0x298]
26b58  e59700e4  ldr        r0, [r7, #0xe4]
26b5c  e58042b0  str        r4, [r0, #0x2b0]
26b60  e58082ac  str        r8, [r0, #0x2ac]
26b64  e5c052b4  strb       r5, [r0, #0x2b4]
26b68  e5970028  ldr        r0, [r7, #0x28]
26b6c  e5d00024  ldrb       r0, [r0, #0x24]
26b70  e3500000  cmp        r0, #0
26b74  0a00000d  beq        #0x26bb0
26b78  e3a01004  mov        r1, #4
26b7c  e1a00007  mov        r0, r7
26b80  eb00aaef  bl         #0x51744
26b84  e3500000  cmp        r0, #0
26b88  13a01004  movne      r1, #4
26b8c  11a00007  movne      r0, r7
26b90  1b00aadf  blne       #0x51714
26b94  e59700e4  ldr        r0, [r7, #0xe4]
26b98  e3a01005  mov        r1, #5
26b9c  e5806298  str        r6, [r0, #0x298]
26ba0  e59700e4  ldr        r0, [r7, #0xe4]
26ba4  e58012ac  str        r1, [r0, #0x2ac]
26ba8  e58042b0  str        r4, [r0, #0x2b0]
26bac  e5c052b4  strb       r5, [r0, #0x2b4]
26bb0  e5970104  ldr        r0, [r7, #0x104]
26bb4  e5971100  ldr        r1, [r7, #0x100]
26bb8  e0870100  add        r0, r7, r0, lsl #2
26bbc  e5900244  ldr        r0, [r0, #0x244]
26bc0  e59112d8  ldr        r1, [r1, #0x2d8]
26bc4  e5900c38  ldr        r0, [r0, #0xc38]
26bc8  e1500001  cmp        r0, r1
26bcc  b8bd87f0  poplt      {r4, r5, r6, r7, r8, sb, sl, pc}
26bd0  e3a02001  mov        r2, #1
26bd4  e3a01013  mov        r1, #0x13
26bd8  e5970000  ldr        r0, [r7]
26bdc  e590300c  ldr        r3, [r0, #0xc]
26be0  e1a00007  mov        r0, r7
26be4  e12fff33  blx        r3
26be8  e5970104  ldr        r0, [r7, #0x104]
26bec  e3a01001  mov        r1, #1
26bf0  e0870100  add        r0, r7, r0, lsl #2
26bf4  e5900244  ldr        r0, [r0, #0x244]
26bf8  eb007e48  bl         #0x46520
26bfc  e59700ec  ldr        r0, [r7, #0xec]
26c00  e3500001  cmp        r0, #1
26c04  059700dc  ldreq      r0, [r7, #0xdc]
26c08  03a01000  moveq      r1, #0
26c0c  0b00bbd3  bleq       #0x55b60
26c10  e3a00006  mov        r0, #6
26c14  e58700ec  str        r0, [r7, #0xec]
26c18  e5874238  str        r4, [r7, #0x238]
26c1c  e587423c  str        r4, [r7, #0x23c]

@ bonus
29a50  e5900c3c  ldr        r0, [r0, #0xc3c]
29a54  e5850988  str        r0, [r5, #0x988]
29a58  e5940028  ldr        r0, [r4, #0x28]
29a5c  ebffdaf7  bl         #0x20640
29a60  e5941100  ldr        r1, [r4, #0x100]
29a64  e59112dc  ldr        r1, [r1, #0x2dc]
29a68  e0510000  subs       r0, r1, r0
29a6c  e585098c  str        r0, [r5, #0x98c]
29a70  4585798c  strmi      r7, [r5, #0x98c]
29a74  e595098c  ldr        r0, [r5, #0x98c]
29a78  e0800100  add        r0, r0, r0, lsl #2
29a7c  e1a00080  lsl        r0, r0, #1
29a80  e585098c  str        r0, [r5, #0x98c]
29a84  e5951998  ldr        r1, [r5, #0x998]
29a88  e0810000  add        r0, r1, r0
29a8c  e5850998  str        r0, [r5, #0x998]
29a90  e5940028  ldr        r0, [r4, #0x28]
29a94  ebffdae9  bl         #0x20640
29a98  e5951994  ldr        r1, [r5, #0x994]
29a9c  e0800001  add        r0, r0, r1
29aa0  e5850994  str        r0, [r5, #0x994]
29aa4  e59400ec  ldr        r0, [r4, #0xec]
29aa8  e3500006  cmp        r0, #6
29aac  1a000008  bne        #0x29ad4
29ab0  e594000c  ldr        r0, [r4, #0xc]
29ab4  e3a0101e  mov        r1, #0x1e
29ab8  e5900028  ldr        r0, [r0, #0x28]
29abc  e5c08030  strb       r8, [r0, #0x30]
29ac0  e594000c  ldr        r0, [r4, #0xc]
29ac4  e5900028  ldr        r0, [r0, #0x28]
29ac8  e5801038  str        r1, [r0, #0x38]
29acc  e5807034  str        r7, [r0, #0x34]
29ad0  e5c07032  strb       r7, [r0, #0x32]
29ad4  e5848238  str        r8, [r4, #0x238]
29ad8  ea000010  b          #0x29b20
29adc  e59400ec  ldr        r0, [r4, #0xec]
29ae0  e3500006  cmp        r0, #6
29ae4  e594000c  ldr        r0, [r4, #0xc]
29ae8  1a000004  bne        #0x29b00
29aec  e5900028  ldr        r0, [r0, #0x28]
29af0  e5d00030  ldrb       r0, [r0, #0x30]
29af4  e3500000  cmp        r0, #0
29af8  1a000008  bne        #0x29b20
29afc  ea000003  b          #0x29b10
29b00  e5900024  ldr        r0, [r0, #0x24]
29b04  e5d00030  ldrb       r0, [r0, #0x30]
29b08  e3500000  cmp        r0, #0
29b0c  1a000003  bne        #0x29b20

@ path end flags
320a0  e5941a48  ldr        r1, [r4, #0xa48]
320a4  e3510000  cmp        r1, #0
320a8  15942a10  ldrne      r2, [r4, #0xa10]
320ac  e0840101  add        r0, r4, r1, lsl #2
320b0  12422001  subne      r2, r2, #1
320b4  11510002  cmpne      r1, r2
320b8  e594100c  ldr        r1, [r4, #0xc]
320bc  e5900810  ldr        r0, [r0, #0x810]
320c0  e5911028  ldr        r1, [r1, #0x28]
320c4  e7912100  ldr        r2, [r1, r0, lsl #2]
320c8  1a000005  bne        #0x320e4
320cc  e3822601  orr        r2, r2, #0x100000
320d0  e7812100  str        r2, [r1, r0, lsl #2]
320d4  e594100c  ldr        r1, [r4, #0xc]
320d8  e5911030  ldr        r1, [r1, #0x30]
320dc  e781c100  str        ip, [r1, r0, lsl #2]
320e0  ea000004  b          #0x320f8
320e4  e3822602  orr        r2, r2, #0x200000
320e8  e7812100  str        r2, [r1, r0, lsl #2]
320ec  e594100c  ldr        r1, [r4, #0xc]
320f0  e5911030  ldr        r1, [r1, #0x30]
320f4  e781c100  str        ip, [r1, r0, lsl #2]
320f8  e5940a48  ldr        r0, [r4, #0xa48]
320fc  e0841100  add        r1, r4, r0, lsl #2
32100  e5915810  ldr        r5, [r1, #0x810]
32104  e594100c  ldr        r1, [r4, #0xc]
32108  e5911028  ldr        r1, [r1, #0x28]
3210c  e7911105  ldr        r1, [r1, r5, lsl #2]
32110  e3110801  tst        r1, #0x10000
32114  1a00000b  bne        #0x32148
32118  e0840200  add        r0, r4, r0, lsl #4
3211c  e2801010  add        r1, r0, #0x10
32120  e891014c  ldm        r1, {r2, r3, r6, r8}
32124  e28d0044  add        r0, sp, #0x44
32128  e3a01a19  mov        r1, #0x19000
3212c  e880014c  stm        r0, {r2, r3, r6, r8}
32130  e28d2044  add        r2, sp, #0x44
32134  e3a03000  mov        r3, #0
32138  e58d3000  str        r3, [sp]
3213c  e594000c  ldr        r0, [r4, #0xc]
32140  e3e03000  mvn        r3, #0
32144  ebffff32  bl         #0x31e14
32148  e5940a44  ldr        r0, [r4, #0xa44]
3214c  e3700001  cmn        r0, #1
32150  05845a24  streq      r5, [r4, #0xa24]
32154  05847a44  streq      r7, [r4, #0xa44]
32158  e5940a48  ldr        r0, [r4, #0xa48]
3215c  e5941a4c  ldr        r1, [r4, #0xa4c]
32160  e0801001  add        r1, r0, r1
32164  e5841a48  str        r1, [r4, #0xa48]
32168  e5940a10  ldr        r0, [r4, #0xa10]
3216c  e1510000  cmp        r1, r0
32170  ba000003  blt        #0x32184
32174  e2400002  sub        r0, r0, #2
32178  e5840a48  str        r0, [r4, #0xa48]
3217c  e3e00000  mvn        r0, #0
32180  e5840a4c  str        r0, [r4, #0xa4c]

@ pickup values
37e64  e1a02a01  lsl        r2, r1, #0x14
37e68  e1b02a22  lsrs       r2, r2, #0x14
37e6c  1a000017  bne        #0x37ed0
37e70  e1a01641  asr        r1, r1, #0xc
37e74  e2411011  sub        r1, r1, #0x11
37e78  e351000c  cmp        r1, #0xc
37e7c  979ff101  ldrls      pc, [pc, r1, lsl #2]
37e80  ea000012  b          #0x37ed0
37e84  0003fec8  andeq      pc, r3, r8, asr #29
37e88  0003feb8  strheq     pc, [r3], -r8
37e8c  0003fec8  andeq      pc, r3, r8, asr #29
37e90  0003feb8  strheq     pc, [r3], -r8
37e94  0003fec8  andeq      pc, r3, r8, asr #29
37e98  0003fec0  andeq      pc, r3, r0, asr #29
37e9c  0003fec0  andeq      pc, r3, r0, asr #29
37ea0  0003fec0  andeq      pc, r3, r0, asr #29
37ea4  0003fed0  .byte      0xd0, 0xfe, 0x03, 0x00
37ea8  0003fec8  andeq      pc, r3, r8, asr #29
37eac  0003fed0  .byte      0xd0, 0xfe, 0x03, 0x00
37eb0  0003fed0  .byte      0xd0, 0xfe, 0x03, 0x00
37eb4  0003fec8  andeq      pc, r3, r8, asr #29
37eb8  e3a060c8  mov        r6, #0xc8
37ebc  ea000004  b          #0x37ed4
37ec0  e3a06064  mov        r6, #0x64
37ec4  ea000002  b          #0x37ed4
37ec8  e3a06005  mov        r6, #5
37ecc  ea000000  b          #0x37ed4
37ed0  e3a06000  mov        r6, #0

@ refill
38de8  e0841184  add        r1, r4, r4, lsl #3
38dec  e0875101  add        r5, r7, r1, lsl #2
38df0  e0870104  add        r0, r7, r4, lsl #2
38df4  e590027c  ldr        r0, [r0, #0x27c]
38df8  e595103c  ldr        r1, [r5, #0x3c]
38dfc  e1500001  cmp        r0, r1
38e00  aa00000f  bge        #0x38e44
38e04  e5952048  ldr        r2, [r5, #0x48]
38e08  e3540000  cmp        r4, #0
38e0c  ba000004  blt        #0x38e24
38e10  e2840001  add        r0, r4, #1
38e14  e1a00a80  lsl        r0, r0, #0x15
38e18  e1a00aa0  lsr        r0, r0, #0x15
38e1c  e1881600  orr        r1, r8, r0, lsl #12
38e20  ea000000  b          #0x38e28
38e24  e3e01000  mvn        r1, #0
38e28  e3a03001  mov        r3, #1
38e2c  e1a00007  mov        r0, r7
38e30  ebfffef4  bl         #0x38a08
38e34  e2844001  add        r4, r4, #1
38e38  e3540008  cmp        r4, #8
38e3c  baffffe9  blt        #0x38de8
38e40  e8bd81f0  pop        {r4, r5, r6, r7, r8, pc}
38e44  e5951040  ldr        r1, [r5, #0x40]
38e48  e1500001  cmp        r0, r1
38e4c  aafffff8  bge        #0x38e34
38e50  e5960c1c  ldr        r0, [r6, #0xc1c]
38e54  e2800e33  add        r0, r0, #0x330
38e58  eb00d33b  bl         #0x6db4c
38e5c  e3a01064  mov        r1, #0x64
38e60  eb00d45b  bl         #0x6dfd4
38e64  e5950044  ldr        r0, [r5, #0x44]
38e68  e1500001  cmp        r0, r1
38e6c  bafffff0  blt        #0x38e34
38e70  e5952048  ldr        r2, [r5, #0x48]
38e74  e3540000  cmp        r4, #0
38e78  baffffe9  blt        #0x38e24
38e7c  eaffffe3  b          #0x38e10
38e80  e92d4070  push       {r4, r5, r6, lr}
38e84  e1a04000  mov        r4, r0
38e88  e59002f0  ldr        r0, [r0, #0x2f0]
38e8c  e1a05001  mov        r5, r1
38e90  e3500009  cmp        r0, #9
38e94  979ff100  ldrls      pc, [pc, r0, lsl #2]
38e98  e8bd8070  pop        {r4, r5, r6, pc}
38e9c  00040e98  muleq      r4, r8, lr
38ea0  00040ec4  andeq      r0, r4, r4, asr #29
38ea4  00040ec4  andeq      r0, r4, r4, asr #29
38ea8  00040e98  muleq      r4, r8, lr
38eac  00040f84  andeq      r0, r4, r4, lsl #31
38eb0  00040e98  muleq      r4, r8, lr
38eb4  00040e98  muleq      r4, r8, lr
38eb8  00040e98  muleq      r4, r8, lr
38ebc  00040ec4  andeq      r0, r4, r4, asr #29
38ec0  00040f1c  andeq      r0, r4, ip, lsl pc
38ec4  e5950000  ldr        r0, [r5]
38ec8  e594100c  ldr        r1, [r4, #0xc]
38ecc  e1b00000  movs       r0, r0
38ed0  42400001  submi      r0, r0, #1
38ed4  e1a00640  asr        r0, r0, #0xc
38ed8  42800001  addmi      r0, r0, #1
38edc  e0800001  add        r0, r0, r1
38ee0  eb00d43b  bl         #0x6dfd4
38ee4  e1a00601  lsl        r0, r1, #0xc
38ee8  e5850000  str        r0, [r5]
38eec  e5950008  ldr        r0, [r5, #8]
38ef0  e2856008  add        r6, r5, #8
38ef4  e1b00000  movs       r0, r0
38ef8  42400001  submi      r0, r0, #1
38efc  e1a00640  asr        r0, r0, #0xc
38f00  4a00001d  bmi        #0x38f7c
38f04  e5941014  ldr        r1, [r4, #0x14]
38f08  e0800001  add        r0, r0, r1
38f0c  eb00d430  bl         #0x6dfd4
38f10  e1a00601  lsl        r0, r1, #0xc
38f14  e5860000  str        r0, [r6]
38f18  e8bd8070  pop        {r4, r5, r6, pc}
38f1c  e59402e0  ldr        r0, [r4, #0x2e0]
38f20  e5941018  ldr        r1, [r4, #0x18]
38f24  e1500601  cmp        r0, r1, lsl #12
38f28  0a000009  beq        #0x38f54
38f2c  e5950000  ldr        r0, [r5]
38f30  e594100c  ldr        r1, [r4, #0xc]
38f34  e1b00000  movs       r0, r0
38f38  42400001  submi      r0, r0, #1
38f3c  e1a00640  asr        r0, r0, #0xc
38f40  42800001  addmi      r0, r0, #1
38f44  e0800001  add        r0, r0, r1
38f48  eb00d421  bl         #0x6dfd4
38f4c  e1a00601  lsl        r0, r1, #0xc
38f50  e5850000  str        r0, [r5]
38f54  e59402e8  ldr        r0, [r4, #0x2e8]
38f58  e594101c  ldr        r1, [r4, #0x1c]
38f5c  e1500601  cmp        r0, r1, lsl #12
38f60  08bd8070  popeq      {r4, r5, r6, pc}
38f64  e5950008  ldr        r0, [r5, #8]
38f68  e2856008  add        r6, r5, #8
38f6c  e1b00000  movs       r0, r0
38f70  42400001  submi      r0, r0, #1
38f74  e1a00640  asr        r0, r0, #0xc
38f78  5affffe1  bpl        #0x38f04
38f7c  e2800001  add        r0, r0, #1
38f80  eaffffdf  b          #0x38f04
38f84  e5d402fc  ldrb       r0, [r4, #0x2fc]
38f88  e3500000  cmp        r0, #0
38f8c  18bd8070  popne      {r4, r5, r6, pc}
38f90  e5950000  ldr        r0, [r5]
38f94  e594100c  ldr        r1, [r4, #0xc]
38f98  e1b00000  movs       r0, r0
38f9c  42400001  submi      r0, r0, #1
38fa0  e1a00640  asr        r0, r0, #0xc
38fa4  42800001  addmi      r0, r0, #1
38fa8  e0800001  add        r0, r0, r1
38fac  eb00d408  bl         #0x6dfd4

@ grid directions
391ec  e92d4ff0  push       {r4, r5, r6, r7, r8, sb, sl, fp, lr}
391f0  e24dd02c  sub        sp, sp, #0x2c
391f4  e1a06003  mov        r6, r3
391f8  e3a03000  mov        r3, #0
391fc  e1a04001  mov        r4, r1
39200  e1a0b000  mov        fp, r0
39204  e59d0050  ldr        r0, [sp, #0x50]
39208  e5843008  str        r3, [r4, #8]
3920c  e5813004  str        r3, [r1, #4]
39210  e5813000  str        r3, [r1]
39214  e5823008  str        r3, [r2, #8]
39218  e5823004  str        r3, [r2, #4]
3921c  e5823000  str        r3, [r2]
39220  e58d3028  str        r3, [sp, #0x28]
39224  e5961008  ldr        r1, [r6, #8]
39228  e1a05002  mov        r5, r2
3922c  e3510000  cmp        r1, #0
39230  b2611000  rsblt      r1, r1, #0
39234  e58d1028  str        r1, [sp, #0x28]
39238  e1b01001  movs       r1, r1
3923c  42411001  submi      r1, r1, #1
39240  e1a01641  asr        r1, r1, #0xc
39244  42811001  addmi      r1, r1, #1
39248  e0812fa1  add        r2, r1, r1, lsr #31
3924c  e3c22001  bic        r2, r2, #1
39250  e0417002  sub        r7, r1, r2
39254  e3a01000  mov        r1, #0
39258  e58d1024  str        r1, [sp, #0x24]
3925c  e5961004  ldr        r1, [r6, #4]
39260  e3a08000  mov        r8, #0
39264  e3510000  cmp        r1, #0
39268  1a000001  bne        #0x39274
3926c  e2577001  subs       r7, r7, #1
39270  13a07001  movne      r7, #1
39274  e59f97f8  ldr        sb, [pc, #0x7f8]
39278  e3500082  cmp        r0, #0x82
3927c  e3a0aa01  mov        sl, #0x1000
39280  0a000028  beq        #0x39328
39284  ca000010  bgt        #0x392cc
39288  e3500004  cmp        r0, #4
3928c  0a00000b  beq        #0x392c0
39290  ca000006  bgt        #0x392b0
39294  e3500001  cmp        r0, #1
39298  0a000042  beq        #0x393a8
3929c  e3500002  cmp        r0, #2
392a0  1a000042  bne        #0x393b0
392a4  e5859008  str        sb, [r5, #8]
392a8  e5849008  str        sb, [r4, #8]
392ac  ea00003f  b          #0x393b0
392b0  e3500008  cmp        r0, #8
392b4  0a00001b  beq        #0x39328
392b8  e3500081  cmp        r0, #0x81
392bc  1a00003b  bne        #0x393b0
392c0  e5859000  str        sb, [r5]
392c4  e5849000  str        sb, [r4]
392c8  ea000038  b          #0x393b0
392cc  e59f17a4  ldr        r1, [pc, #0x7a4]
392d0  e3500085  cmp        r0, #0x85
392d4  0a00001f  beq        #0x39358
392d8  ca00000d  bgt        #0x39314
392dc  e59f1798  ldr        r1, [pc, #0x798]
392e0  e3500083  cmp        r0, #0x83
392e4  0a000012  beq        #0x39334
392e8  e3500084  cmp        r0, #0x84
392ec  1a00002f  bne        #0x393b0
392f0  e1a00001  mov        r0, r1
392f4  eb00d320  bl         #0x6df7c
392f8  e5850008  str        r0, [r5, #8]
392fc  e3a00b02  mov        r0, #0x800
39300  e5850000  str        r0, [r5]
39304  e3570000  cmp        r7, #0
39308  e584a008  str        sl, [r4, #8]
3930c  0a000027  beq        #0x393b0
39310  ea000022  b          #0x393a0
39314  e3500086  cmp        r0, #0x86
39318  0a000018  beq        #0x39380
3931c  e3500a02  cmp        r0, #0x2000
39320  03a08001  moveq      r8, #1
39324  ea000021  b          #0x393b0
39328  e585a000  str        sl, [r5]
3932c  e584a000  str        sl, [r4]
39330  ea00001e  b          #0x393b0
39334  e1a00001  mov        r0, r1
39338  eb00d30f  bl         #0x6df7c
3933c  e5850008  str        r0, [r5, #8]
39340  e59f0738  ldr        r0, [pc, #0x738]
39344  e5850000  str        r0, [r5]
39348  e3570000  cmp        r7, #0
3934c  e584a008  str        sl, [r4, #8]
39350  1a000016  bne        #0x393b0
39354  ea000007  b          #0x39378
39358  e1a00001  mov        r0, r1
3935c  eb00d306  bl         #0x6df7c
39360  e5850008  str        r0, [r5, #8]
39364  e59f0714  ldr        r0, [pc, #0x714]
39368  e5850000  str        r0, [r5]
3936c  e3570000  cmp        r7, #0
39370  e5849008  str        sb, [r4, #8]
39374  1a00000d  bne        #0x393b0
39378  e5849000  str        sb, [r4]
3937c  ea00000b  b          #0x393b0
39380  e1a00001  mov        r0, r1
39384  eb00d2fc  bl         #0x6df7c
39388  e5850008  str        r0, [r5, #8]
3938c  e3a00b02  mov        r0, #0x800
39390  e5850000  str        r0, [r5]
39394  e3570000  cmp        r7, #0
39398  e5849008  str        sb, [r4, #8]
3939c  0a000003  beq        #0x393b0
393a0  e584a000  str        sl, [r4]
393a4  ea000001  b          #0x393b0
393a8  e585a008  str        sl, [r5, #8]
393ac  e584a008  str        sl, [r4, #8]
393b0  e5960004  ldr        r0, [r6, #4]
393b4  e3500000  cmp        r0, #0
393b8  1a000028  bne        #0x39460
393bc  e28d0004  add        r0, sp, #4
393c0  eb00d857  bl         #0x6f524
393c4  e3a0e000  mov        lr, #0
393c8  e58de000  str        lr, [sp]
393cc  e5951000  ldr        r1, [r5]
393d0  e28d7004  add        r7, sp, #4
393d4  e2611000  rsb        r1, r1, #0
393d8  e58d1000  str        r1, [sp]
393dc  e5801000  str        r1, [r0]
393e0  e58de000  str        lr, [sp]
393e4  e5951004  ldr        r1, [r5, #4]
393e8  e2611000  rsb        r1, r1, #0
393ec  e58d1000  str        r1, [sp]
393f0  e5801004  str        r1, [r0, #4]
393f4  e58de000  str        lr, [sp]
393f8  e5951008  ldr        r1, [r5, #8]
393fc  e2611000  rsb        r1, r1, #0
39400  e58d1000  str        r1, [sp]
39404  e5801008  str        r1, [r0, #8]
39408  e897100e  ldm        r7, {r1, r2, r3, ip}
3940c  e1a00007  mov        r0, r7
39410  e885100e  stm        r5, {r1, r2, r3, ip}
39414  eb00d842  bl         #0x6f524
39418  e3a02000  mov        r2, #0
3941c  e58d2000  str        r2, [sp]
39420  e5941000  ldr        r1, [r4]
39424  e2611000  rsb        r1, r1, #0
39428  e58d1000  str        r1, [sp]
3942c  e5801000  str        r1, [r0]
39430  e58d2000  str        r2, [sp]
39434  e5941004  ldr        r1, [r4, #4]
39438  e2611000  rsb        r1, r1, #0
3943c  e58d1000  str        r1, [sp]
39440  e5801004  str        r1, [r0, #4]
39444  e58d2000  str        r2, [sp]
39448  e5941008  ldr        r1, [r4, #8]
3944c  e2611000  rsb        r1, r1, #0
39450  e58d1000  str        r1, [sp]
39454  e5801008  str        r1, [r0, #8]
39458  e897000f  ldm        r7, {r0, r1, r2, r3}
3945c  e884000f  stm        r4, {r0, r1, r2, r3}

@ grid
3b110  e3a01001  mov        r1, #1
3b114  e1a00008  mov        r0, r8
3b118  ebff2b31  bl         #0x5de4
3b11c  e28d5b01  add        r5, sp, #0x400
3b120  e3500000  cmp        r0, #0
3b124  e2855f43  add        r5, r5, #0x10c
3b128  0a000003  beq        #0x3b13c
3b12c  e3a00003  mov        r0, #3
3b130  e5860b4c  str        r0, [r6, #0xb4c]
3b134  e586bb50  str        fp, [r6, #0xb50]
3b138  ea000002  b          #0x3b148
3b13c  e3a00002  mov        r0, #2
3b140  e5860b4c  str        r0, [r6, #0xb4c]
3b144  e586bb50  str        fp, [r6, #0xb50]
3b148  e59d1774  ldr        r1, [sp, #0x774]
3b14c  e1a00005  mov        r0, r5
3b150  e3a02c01  mov        r2, #0x100
3b154  eb00caa4  bl         #0x6dbec
3b158  e28d9b01  add        sb, sp, #0x400
3b15c  e28d7b01  add        r7, sp, #0x400
3b160  e2877fce  add        r7, r7, #0x338
3b164  e2899fd1  add        sb, sb, #0x344

@ board header
3b4d0  e3a01008  mov        r1, #8
3b4d4  e1a00008  mov        r0, r8
3b4d8  ebff2a41  bl         #0x5de4
3b4dc  e58d074c  str        r0, [sp, #0x74c]
3b4e0  e1a00008  mov        r0, r8
3b4e4  e3a01010  mov        r1, #0x10
3b4e8  ebff2a3d  bl         #0x5de4
3b4ec  e58402dc  str        r0, [r4, #0x2dc]
3b4f0  e1a00008  mov        r0, r8
3b4f4  e3a01008  mov        r1, #8
3b4f8  ebff2a39  bl         #0x5de4
3b4fc  e3a01008  mov        r1, #8
3b500  ea00000c  b          #0x3b538
3b504  fffffc00  .byte      0x00, 0xfc, 0xff, 0xff
3b508  00076064  andeq      r6, r7, r4, rrx
3b50c  00076074  andeq      r6, r7, r4, ror r0
3b510  000773c0  andeq      r7, r7, r0, asr #7
3b514  00039c54  andeq      sb, r3, r4, asr ip
3b518  00011b58  andeq      r1, r1, r8, asr fp
3b51c  0073002e  rsbseq     r0, r3, lr, lsr #32
3b520  00740070  rsbseq     r0, r4, r0, ror r0
3b524  00000000  andeq      r0, r0, r0
3b528  0075005f  rsbseq     r0, r5, pc, asr r0
3b52c  0073002e  rsbseq     r0, r3, lr, lsr #32
3b530  00740070  rsbseq     r0, r4, r0, ror r0
3b534  00000000  andeq      r0, r0, r0
3b538  e58402c4  str        r0, [r4, #0x2c4]
3b53c  e1a00008  mov        r0, r8
3b540  ebff2a27  bl         #0x5de4
3b544  e58402c8  str        r0, [r4, #0x2c8]
3b548  e1a00008  mov        r0, r8
3b54c  e3a01008  mov        r1, #8
3b550  ebff2a23  bl         #0x5de4
3b554  e58402cc  str        r0, [r4, #0x2cc]
3b558  e1a00008  mov        r0, r8
3b55c  e3a01008  mov        r1, #8
3b560  ebff2a1f  bl         #0x5de4
3b564  e58402d0  str        r0, [r4, #0x2d0]
3b568  e1a00008  mov        r0, r8
3b56c  e3a01010  mov        r1, #0x10
3b570  ebff2a1b  bl         #0x5de4
3b574  e58402d4  str        r0, [r4, #0x2d4]
3b578  e1a00008  mov        r0, r8
3b57c  e3a01010  mov        r1, #0x10
3b580  ebff2a17  bl         #0x5de4
3b584  e58402d8  str        r0, [r4, #0x2d8]
3b588  e3a07000  mov        r7, #0
3b58c  e3a01008  mov        r1, #8
3b590  e1a00008  mov        r0, r8
3b594  ebff2a12  bl         #0x5de4
3b598  e0871187  add        r1, r7, r7, lsl #3
3b59c  e0845101  add        r5, r4, r1, lsl #2
3b5a0  e585003c  str        r0, [r5, #0x3c]
3b5a4  e1a00008  mov        r0, r8
3b5a8  e3a01008  mov        r1, #8
3b5ac  ebff2a0c  bl         #0x5de4
3b5b0  e5850040  str        r0, [r5, #0x40]
3b5b4  e1a00008  mov        r0, r8
3b5b8  e3a01008  mov        r1, #8
3b5bc  ebff2a08  bl         #0x5de4
3b5c0  e5850044  str        r0, [r5, #0x44]
3b5c4  e1a00008  mov        r0, r8
3b5c8  e3a01008  mov        r1, #8
3b5cc  ebff2a04  bl         #0x5de4
3b5d0  e3500000  cmp        r0, #0
3b5d4  e5850048  str        r0, [r5, #0x48]
3b5d8  10800100  addne      r0, r0, r0, lsl #2
3b5dc  11a00100  lslne      r0, r0, #2
3b5e0  03e01000  mvneq      r1, #0
3b5e4  15850048  strne      r0, [r5, #0x48]
3b5e8  e2877001  add        r7, r7, #1
3b5ec  05851048  streq      r1, [r5, #0x48]
3b5f0  e3570008  cmp        r7, #8
3b5f4  baffffe4  blt        #0x3b58c
3b5f8  e3a07000  mov        r7, #0
3b5fc  e3a01008  mov        r1, #8
3b600  e1a00008  mov        r0, r8
3b604  ebff29f6  bl         #0x5de4
3b608  e0841107  add        r1, r4, r7, lsl #2
3b60c  e2811a11  add        r1, r1, #0x11000
3b610  e2877001  add        r7, r7, #1
3b614  e2845b47  add        r5, r4, #0x11c00
3b618  e3570004  cmp        r7, #4
3b61c  e2855028  add        r5, r5, #0x28
3b620  e5810bf4  str        r0, [r1, #0xbf4]
3b624  bafffff4  blt        #0x3b5fc
3b628  e3a01008  mov        r1, #8
3b62c  e1a07008  mov        r7, r8
3b630  e1a00008  mov        r0, r8
3b634  ebff29ea  bl         #0x5de4
3b638  e5860c24  str        r0, [r6, #0xc24]
3b63c  e1a00007  mov        r0, r7
3b640  e3a01008  mov        r1, #8
3b644  ebff29e6  bl         #0x5de4
3b648  e1a00600  lsl        r0, r0, #0xc
3b64c  e5850000  str        r0, [r5]
3b650  e3a00a0a  mov        r0, #0xa000
3b654  e58d0730  str        r0, [sp, #0x730]
3b658  e58db734  str        fp, [sp, #0x734]
3b65c  e5952000  ldr        r2, [r5]
3b660  e59f0fb4  ldr        r0, [pc, #0xfb4]
3b664  e28d8b01  add        r8, sp, #0x400
3b668  e0c10092  smull      r0, r1, r2, r0
3b66c  e1a00920  lsr        r0, r0, #0x12
3b670  e1800701  orr        r0, r0, r1, lsl #14
3b674  e2841a12  add        r1, r4, #0x12000
3b678  e58d1768  str        r1, [sp, #0x768]
3b67c  e58d0734  str        r0, [sp, #0x734]
3b680  e50103d4  str        r0, [r1, #-0x3d4]
3b684  e3a01a05  mov        r1, #0x5000
3b688  e59f0f90  ldr        r0, [pc, #0xf90]
3b68c  e58d1734  str        r1, [sp, #0x734]
3b690  e58db730  str        fp, [sp, #0x730]
3b694  e7902004  ldr        r2, [r0, r4]
3b698  e59f1f84  ldr        r1, [pc, #0xf84]
3b69c  e288806c  add        r8, r8, #0x6c
3b6a0  e0c10192  smull      r0, r1, r2, r1
3b6a4  e1a00920  lsr        r0, r0, #0x12
3b6a8  e1800701  orr        r0, r0, r1, lsl #14
3b6ac  e59d1768  ldr        r1, [sp, #0x768]
3b6b0  e58d0730  str        r0, [sp, #0x730]
3b6b4  e50103d0  str        r0, [r1, #-0x3d0]
3b6b8  e3a05000  mov        r5, #0
3b6bc  e1a0900b  mov        sb, fp
3b6c0  e3a01010  mov        r1, #0x10
3b6c4  e1a00007  mov        r0, r7
3b6c8  ebff29c5  bl         #0x5de4
3b6cc  e7880105  str        r0, [r8, r5, lsl #2]
3b6d0  e2855001  add        r5, r5, #1
3b6d4  e3550025  cmp        r5, #0x25
3b6d8  e1a01008  mov        r1, r8
3b6dc  bafffff7  blt        #0x3b6c0

@ script
3cb2c  e3500050  cmp        r0, #0x50
3cb30  13500070  cmpne      r0, #0x70
3cb34  1a000048  bne        #0x3cc5c
3cb38  e35b0000  cmp        fp, #0
3cb3c  1a000190  bne        #0x3d184
3cb40  e5960c10  ldr        r0, [r6, #0xc10]
3cb44  e3500000  cmp        r0, #0
3cb48  0a00018d  beq        #0x3d184
3cb4c  ea000002  b          #0x3cb5c
3cb50  e5d50000  ldrb       r0, [r5]
3cb54  e3500000  cmp        r0, #0
3cb58  0a000009  beq        #0x3cb84
3cb5c  e4d50001  ldrb       r0, [r5], #1
3cb60  e350003a  cmp        r0, #0x3a
3cb64  1afffff9  bne        #0x3cb50
3cb68  ea000000  b          #0x3cb70
3cb6c  e2855001  add        r5, r5, #1
3cb70  e5d50000  ldrb       r0, [r5]
3cb74  e3500000  cmp        r0, #0
3cb78  0a000001  beq        #0x3cb84
3cb7c  e3500020  cmp        r0, #0x20
3cb80  9afffff9  bls        #0x3cb6c
3cb84  e1a00005  mov        r0, r5
3cb88  eb00c6bb  bl         #0x6e67c
3cb8c  e5961c10  ldr        r1, [r6, #0xc10]
3cb90  e7917100  ldr        r7, [r1, r0, lsl #2]
3cb94  e5d50000  ldrb       r0, [r5]
3cb98  e3500000  cmp        r0, #0
3cb9c  0a000009  beq        #0x3cbc8
3cba0  e350002c  cmp        r0, #0x2c
3cba4  e2855001  add        r5, r5, #1
3cba8  1afffff9  bne        #0x3cb94
3cbac  ea000000  b          #0x3cbb4
3cbb0  e2855001  add        r5, r5, #1
3cbb4  e5d50000  ldrb       r0, [r5]
3cbb8  e3500000  cmp        r0, #0
3cbbc  0a000001  beq        #0x3cbc8
3cbc0  e3500020  cmp        r0, #0x20
3cbc4  9afffff9  bls        #0x3cbb0
3cbc8  e1a00005  mov        r0, r5
3cbcc  eb00c6aa  bl         #0x6e67c
3cbd0  e3500000  cmp        r0, #0
3cbd4  b3e09000  mvnlt      sb, #0
3cbd8  ba000004  blt        #0x3cbf0
3cbdc  e2800001  add        r0, r0, #1
3cbe0  e1a00a80  lsl        r0, r0, #0x15
3cbe4  e1a00aa0  lsr        r0, r0, #0x15
3cbe8  e3a01801  mov        r1, #0x10000
3cbec  e1819600  orr        sb, r1, r0, lsl #12
3cbf0  e59402c0  ldr        r0, [r4, #0x2c0]
3cbf4  e3a05000  mov        r5, #0
3cbf8  e3500000  cmp        r0, #0
3cbfc  da00000e  ble        #0x3cc3c
3cc00  e59402bc  ldr        r0, [r4, #0x2bc]
3cc04  e7900105  ldr        r0, [r0, r5, lsl #2]
3cc08  e3500000  cmp        r0, #0
3cc0c  0a000006  beq        #0x3cc2c
3cc10  e5901000  ldr        r1, [r0]
3cc14  e5911024  ldr        r1, [r1, #0x24]
3cc18  e12fff31  blx        r1
3cc1c  e1500007  cmp        r0, r7
3cc20  059402bc  ldreq      r0, [r4, #0x2bc]
3cc24  07900105  ldreq      r0, [r0, r5, lsl #2]
3cc28  0a000004  beq        #0x3cc40
3cc2c  e59402c0  ldr        r0, [r4, #0x2c0]
3cc30  e2855001  add        r5, r5, #1
3cc34  e1500005  cmp        r0, r5
3cc38  cafffff0  bgt        #0x3cc00
3cc3c  e3a00000  mov        r0, #0
3cc40  e3500000  cmp        r0, #0
3cc44  0a00014e  beq        #0x3d184
3cc48  e5901000  ldr        r1, [r0]
3cc4c  e5912018  ldr        r2, [r1, #0x18]
3cc50  e1a01009  mov        r1, sb
3cc54  e12fff32  blx        r2
3cc58  ea000149  b          #0x3d184
3cc5c  e3500053  cmp        r0, #0x53
3cc60  13500073  cmpne      r0, #0x73
3cc64  1a00003e  bne        #0x3cd64
3cc68  e35b0000  cmp        fp, #0
3cc6c  1a000144  bne        #0x3d184
3cc70  ea000002  b          #0x3cc80
3cc74  e5d50000  ldrb       r0, [r5]
3cc78  e3500000  cmp        r0, #0
3cc7c  0a000009  beq        #0x3cca8
3cc80  e4d50001  ldrb       r0, [r5], #1
3cc84  e350003a  cmp        r0, #0x3a
3cc88  1afffff9  bne        #0x3cc74
3cc8c  ea000000  b          #0x3cc94
3cc90  e2855001  add        r5, r5, #1
3cc94  e5d50000  ldrb       r0, [r5]
3cc98  e3500000  cmp        r0, #0
3cc9c  0a000001  beq        #0x3cca8
3cca0  e3500020  cmp        r0, #0x20
3cca4  9afffff9  bls        #0x3cc90
3cca8  e1a00005  mov        r0, r5
3ccac  eb00c672  bl         #0x6e67c
3ccb0  e5961c10  ldr        r1, [r6, #0xc10]
3ccb4  e7917100  ldr        r7, [r1, r0, lsl #2]
3ccb8  e5d50000  ldrb       r0, [r5]
3ccbc  e3500000  cmp        r0, #0
3ccc0  0a000009  beq        #0x3ccec
3ccc4  e350002c  cmp        r0, #0x2c
3ccc8  e2855001  add        r5, r5, #1
3cccc  1afffff9  bne        #0x3ccb8
3ccd0  ea000000  b          #0x3ccd8
3ccd4  e2855001  add        r5, r5, #1
3ccd8  e5d50000  ldrb       r0, [r5]
3ccdc  e3500000  cmp        r0, #0
3cce0  0a000001  beq        #0x3ccec
3cce4  e3500020  cmp        r0, #0x20
3cce8  9afffff9  bls        #0x3ccd4
3ccec  e1a00005  mov        r0, r5
3ccf0  eb00c661  bl         #0x6e67c
3ccf4  e1a09000  mov        sb, r0
3ccf8  e59402c0  ldr        r0, [r4, #0x2c0]
3ccfc  e3a05000  mov        r5, #0
3cd00  e3500000  cmp        r0, #0
3cd04  da00000e  ble        #0x3cd44
3cd08  e59402bc  ldr        r0, [r4, #0x2bc]
3cd0c  e7900105  ldr        r0, [r0, r5, lsl #2]
3cd10  e3500000  cmp        r0, #0
3cd14  0a000006  beq        #0x3cd34
3cd18  e5901000  ldr        r1, [r0]
3cd1c  e5911024  ldr        r1, [r1, #0x24]
3cd20  e12fff31  blx        r1
3cd24  e1500007  cmp        r0, r7
3cd28  059402bc  ldreq      r0, [r4, #0x2bc]
3cd2c  07900105  ldreq      r0, [r0, r5, lsl #2]
3cd30  0a000004  beq        #0x3cd48
3cd34  e59402c0  ldr        r0, [r4, #0x2c0]
3cd38  e2855001  add        r5, r5, #1
3cd3c  e1500005  cmp        r0, r5
3cd40  cafffff0  bgt        #0x3cd08
3cd44  e3a00000  mov        r0, #0
3cd48  e3500000  cmp        r0, #0
3cd4c  0a00010c  beq        #0x3d184
3cd50  e5901000  ldr        r1, [r0]
3cd54  e591201c  ldr        r2, [r1, #0x1c]
3cd58  e1a01009  mov        r1, sb
3cd5c  e12fff32  blx        r2
3cd60  ea000107  b          #0x3d184
3cd64  e3500040  cmp        r0, #0x40
3cd68  03a00001  moveq      r0, #1
3cd6c  058d022c  streq      r0, [sp, #0x22c]
3cd70  0a000103  beq        #0x3d184
3cd74  e35b0000  cmp        fp, #0
3cd78  1a000100  bne        #0x3d180
3cd7c  e5960c14  ldr        r0, [r6, #0xc14]
3cd80  e1500008  cmp        r0, r8
3cd84  da000110  ble        #0x3d1cc
3cd88  e1a00005  mov        r0, r5
3cd8c  eb00c63a  bl         #0x6e67c
3cd90  e5961c18  ldr        r1, [r6, #0xc18]
3cd94  e3a02008  mov        r2, #8
3cd98  e0822308  add        r2, r2, r8, lsl #6
3cd9c  e7810002  str        r0, [r1, r2]
3cda0  e5d50000  ldrb       r0, [r5]
3cda4  e3500000  cmp        r0, #0
3cda8  0a000009  beq        #0x3cdd4
3cdac  e350002c  cmp        r0, #0x2c
3cdb0  e2855001  add        r5, r5, #1
3cdb4  1afffff9  bne        #0x3cda0

@ initial drops
3d350  e3a0b801  mov        fp, #0x10000
3d354  e0850185  add        r0, r5, r5, lsl #3
3d358  e0848100  add        r8, r4, r0, lsl #2
3d35c  e598003c  ldr        r0, [r8, #0x3c]
3d360  e3a07000  mov        r7, #0
3d364  e3500000  cmp        r0, #0
3d368  da000014  ble        #0x3d3c0
3d36c  e2850001  add        r0, r5, #1
3d370  e1a00a80  lsl        r0, r0, #0x15
3d374  e1a00aa0  lsr        r0, r0, #0x15
3d378  e3550000  cmp        r5, #0
3d37c  e18b0600  orr        r0, fp, r0, lsl #12
3d380  b3e00000  mvnlt      r0, #0
3d384  e1a0a000  mov        sl, r0
3d388  e0849105  add        sb, r4, r5, lsl #2
3d38c  e599027c  ldr        r0, [sb, #0x27c]
3d390  e598103c  ldr        r1, [r8, #0x3c]
3d394  e1500001  cmp        r0, r1
3d398  aa000004  bge        #0x3d3b0
3d39c  e5982048  ldr        r2, [r8, #0x48]
3d3a0  e1a0100a  mov        r1, sl
3d3a4  e3a03001  mov        r3, #1
3d3a8  e1a00004  mov        r0, r4
3d3ac  ebffed95  bl         #0x38a08
3d3b0  e598003c  ldr        r0, [r8, #0x3c]
3d3b4  e2877001  add        r7, r7, #1
3d3b8  e1500007  cmp        r0, r7
3d3bc  cafffff2  bgt        #0x3d38c
3d3c0  e2855001  add        r5, r5, #1
3d3c4  e3550008  cmp        r5, #8
3d3c8  baffffe1  blt        #0x3d354
3d3cc  e5960c08  ldr        r0, [r6, #0xc08]
3d3d0  e3a05000  mov        r5, #0
3d3d4  e3500000  cmp        r0, #0
3d3d8  d28ddb01  addle      sp, sp, #0x400
3d3dc  d28ddfdf  addle      sp, sp, #0x37c
3d3e0  d8bd8ff0  pople      {r4, r5, r6, r7, r8, sb, sl, fp, pc}
3d3e4  e5960c04  ldr        r0, [r6, #0xc04]
3d3e8  e7900105  ldr        r0, [r0, r5, lsl #2]
3d3ec  e5901000  ldr        r1, [r0]
3d3f0  e5912010  ldr        r2, [r1, #0x10]
3d3f4  e1a01004  mov        r1, r4
3d3f8  e12fff32  blx        r2
3d3fc  e5960c08  ldr        r0, [r6, #0xc08]
3d400  e2855001  add        r5, r5, #1
3d404  e1500005  cmp        r0, r5
3d408  cafffff5  bgt        #0x3d3e4
3d40c  e28ddb01  add        sp, sp, #0x400
3d410  e28ddfdf  add        sp, sp, #0x37c
3d414  e8bd8ff0  pop        {r4, r5, r6, r7, r8, sb, sl, fp, pc}
3d418  e59f202c  ldr        r2, [pc, #0x2c]
3d41c  e3a01001  mov        r1, #1
3d420  e7821000  str        r1, [r2, r0]
3d424  e2800b46  add        r0, r0, #0x11800
3d428  e2800fd6  add        r0, r0, #0x358
3d42c  e3a01000  mov        r1, #0
3d430  e5801000  str        r1, [r0]
3d434  e12fff1e  bx         lr
3d438  00076064  andeq      r6, r7, r4, rrx
3d43c  00076074  andeq      r6, r7, r4, ror r0

@ score
3d934  e92d40f0  push       {r4, r5, r6, r7, lr}
3d938  e1a04000  mov        r4, r0
3d93c  e1a05001  mov        r5, r1
3d940  e5d000f0  ldrb       r0, [r0, #0xf0]
3d944  e1a06002  mov        r6, r2
3d948  e3500000  cmp        r0, #0
3d94c  13550000  cmpne      r5, #0
3d950  e1a07003  mov        r7, r3
3d954  08bd80f0  popeq      {r4, r5, r6, r7, pc}
3d958  e5d400d4  ldrb       r0, [r4, #0xd4]
3d95c  e3500000  cmp        r0, #0
3d960  11a00004  movne      r0, r4
3d964  1bffffa6  blne       #0x3d804
3d968  e59400e8  ldr        r0, [r4, #0xe8]
3d96c  e3570000  cmp        r7, #0
3d970  e0010095  mul        r1, r5, r0
3d974  e8840042  stm        r4, {r1, r6}
3d978  0a00001d  beq        #0x3d9f4
3d97c  e59420d0  ldr        r2, [r4, #0xd0]
3d980  e59430cc  ldr        r3, [r4, #0xcc]
3d984  e1530002  cmp        r3, r2
3d988  e0423003  sub        r3, r2, r3
3d98c  82833010  addhi      r3, r3, #0x10
3d990  e3530000  cmp        r3, #0
3d994  03a03010  moveq      r3, #0x10
3d998  058430c8  streq      r3, [r4, #0xc8]
3d99c  e59430dc  ldr        r3, [r4, #0xdc]
3d9a0  e0833005  add        r3, r3, r5
3d9a4  e58430dc  str        r3, [r4, #0xdc]
3d9a8  e59430e0  ldr        r3, [r4, #0xe0]
3d9ac  e0203095  mla        r0, r5, r0, r3
3d9b0  e58400e0  str        r0, [r4, #0xe0]
3d9b4  e0840102  add        r0, r4, r2, lsl #2
3d9b8  e5801008  str        r1, [r0, #8]
3d9bc  e59400d0  ldr        r0, [r4, #0xd0]
3d9c0  e3a01a02  mov        r1, #0x2000
3d9c4  e0840100  add        r0, r4, r0, lsl #2
3d9c8  e5801088  str        r1, [r0, #0x88]
3d9cc  e59400d0  ldr        r0, [r4, #0xd0]
3d9d0  e0840100  add        r0, r4, r0, lsl #2
3d9d4  e5806048  str        r6, [r0, #0x48]
3d9d8  e59400d0  ldr        r0, [r4, #0xd0]
3d9dc  e2800001  add        r0, r0, #1
3d9e0  e200000f  and        r0, r0, #0xf
3d9e4  e58400d0  str        r0, [r4, #0xd0]
3d9e8  e3a00020  mov        r0, #0x20
3d9ec  e58400d8  str        r0, [r4, #0xd8]
3d9f0  ea000005  b          #0x3da0c
3d9f4  e59410dc  ldr        r1, [r4, #0xdc]
3d9f8  e0811005  add        r1, r1, r5
3d9fc  e58410dc  str        r1, [r4, #0xdc]
3da00  e59410e0  ldr        r1, [r4, #0xe0]
3da04  e0201095  mla        r0, r5, r0, r1
3da08  e58400e0  str        r0, [r4, #0xe0]
3da0c  e59410dc  ldr        r1, [r4, #0xdc]
3da10  e3a00000  mov        r0, #0
3da14  e3510000  cmp        r1, #0
3da18  b58400dc  strlt      r0, [r4, #0xdc]
3da1c  e59410e0  ldr        r1, [r4, #0xe0]
3da20  e3510000  cmp        r1, #0
3da24  b58400e0  strlt      r0, [r4, #0xe0]
3da28  e3a00001  mov        r0, #1
3da2c  e5c400d4  strb       r0, [r4, #0xd4]
3da30  e8bd80f0  pop        {r4, r5, r6, r7, pc}

@ CSnakeBody constructor
3da34  e92d4ff0  push       {r4, r5, r6, r7, r8, sb, sl, fp, lr}
3da38  e24dd0c4  sub        sp, sp, #0xc4
3da3c  e3a05001  mov        r5, #1
3da40  e1a04000  mov        r4, r0
3da44  e3a0b000  mov        fp, #0
3da48  e5c05cfd  strb       r5, [r0, #0xcfd]
3da4c  e5c0bcd6  strb       fp, [r0, #0xcd6]
3da50  e580bb48  str        fp, [r0, #0xb48]
3da54  e5c0bc5c  strb       fp, [r0, #0xc5c]
3da58  e5c0bc6c  strb       fp, [r0, #0xc6c]
3da5c  e5c0bc6d  strb       fp, [r0, #0xc6d]
3da60  e580bc68  str        fp, [r0, #0xc68]
3da64  e59f0b7c  ldr        r0, [pc, #0xb7c]
3da68  eb00c04d  bl         #0x6dba4
3da6c  e2800008  add        r0, r0, #8
3da70  e3a01010  mov        r1, #0x10
3da74  e5001008  str        r1, [r0, #-8]
3da78  e2851f51  add        r1, r5, #0x144
3da7c  e59f3b68  ldr        r3, [pc, #0xb68]
3da80  e5001004  str        r1, [r0, #-4]
3da84  e58d3000  str        r3, [sp]
3da88  e59f3b60  ldr        r3, [pc, #0xb60]
3da8c  e3a02010  mov        r2, #0x10
3da90  eb00c16d  bl         #0x6e04c
3da94  e584016c  str        r0, [r4, #0x16c]
3da98  e3a00c1e  mov        r0, #0x1e00
3da9c  eb00c040  bl         #0x6dba4
3daa0  e59f6b4c  ldr        r6, [pc, #0xb4c]
3daa4  e5840170  str        r0, [r4, #0x170]
3daa8  e1a00006  mov        r0, r6
3daac  eb00c03c  bl         #0x6dba4
3dab0  e3a0a040  mov        sl, #0x40
3dab4  e3a08058  mov        r8, #0x58
3dab8  e2800008  add        r0, r0, #8
3dabc  e9000500  stmdb      r0, {r8, sl}
3dac0  e3a02058  mov        r2, #0x58
3dac4  e59f3b2c  ldr        r3, [pc, #0xb2c]
3dac8  e58d3000  str        r3, [sp]
3dacc  e59f3b28  ldr        r3, [pc, #0xb28]
3dad0  e3a01040  mov        r1, #0x40
3dad4  eb00c15c  bl         #0x6e04c
3dad8  e584017c  str        r0, [r4, #0x17c]
3dadc  e1a00006  mov        r0, r6
3dae0  eb00c02f  bl         #0x6dba4
3dae4  e1a07000  mov        r7, r0
3dae8  e59f0b10  ldr        r0, [pc, #0xb10]
3daec  e28d90a4  add        sb, sp, #0xa4
3daf0  eb00c121  bl         #0x6df7c
3daf4  e58d00c0  str        r0, [sp, #0xc0]
3daf8  e59f0b04  ldr        r0, [pc, #0xb04]
3dafc  eb00c11e  bl         #0x6df7c
3db00  e58d00bc  str        r0, [sp, #0xbc]
3db04  e59f0afc  ldr        r0, [pc, #0xafc]
3db08  e24a6d31  sub        r6, sl, #0xc40
3db0c  eb00c11a  bl         #0x6df7c
3db10  e58d00b8  str        r0, [sp, #0xb8]
3db14  e59f0af0  ldr        r0, [pc, #0xaf0]
3db18  eb00c117  bl         #0x6df7c
3db1c  e58d00b4  str        r0, [sp, #0xb4]
3db20  e8870500  stm        r7, {r8, sl}
3db24  e2870008  add        r0, r7, #8
3db28  e59f3ac8  ldr        r3, [pc, #0xac8]
3db2c  e58d3000  str        r3, [sp]
3db30  e59f3ac4  ldr        r3, [pc, #0xac4]
3db34  e3a02058  mov        r2, #0x58
3db38  e3a01040  mov        r1, #0x40
3db3c  eb00c142  bl         #0x6e04c
3db40  e5840658  str        r0, [r4, #0x658]
3db44  e584b174  str        fp, [r4, #0x174]
3db48  e584b178  str        fp, [r4, #0x178]
3db4c  e3a00000  mov        r0, #0
3db50  e5845008  str        r5, [r4, #8]
3db54  e584b180  str        fp, [r4, #0x180]
3db58  e58d0098  str        r0, [sp, #0x98]
3db5c  e240ab06  sub        sl, r0, #0x1800
3db60  e2400b03  sub        r0, r0, #0xc00
3db64  e58d00a0  str        r0, [sp, #0xa0]
3db68  e28d8098  add        r8, sp, #0x98
3db6c  e28d709c  add        r7, sp, #0x9c
3db70  e28d60a0  add        r6, sp, #0xa0
3db74  e1a01006  mov        r1, r6
3db78  e1a02007  mov        r2, r7
3db7c  e1a03008  mov        r3, r8
3db80  e28d00a4  add        r0, sp, #0xa4
3db84  e58da09c  str        sl, [sp, #0x9c]
3db88  eb00c65c  bl         #0x6f500
3db8c  e899100e  ldm        sb, {r1, r2, r3, ip}
3db90  e2840b01  add        r0, r4, #0x400
3db94  e2800f9a  add        r0, r0, #0x268
3db98  e880100e  stm        r0, {r1, r2, r3, ip}
3db9c  e3a00000  mov        r0, #0
3dba0  e1a01008  mov        r1, r8
3dba4  e58d00a0  str        r0, [sp, #0xa0]
3dba8  e2400b06  sub        r0, r0, #0x1800
3dbac  e58d009c  str        r0, [sp, #0x9c]
3dbb0  e3a00b03  mov        r0, #0xc00
3dbb4  e58d0098  str        r0, [sp, #0x98]
3dbb8  e28d00a4  add        r0, sp, #0xa4
3dbbc  e1a03006  mov        r3, r6
3dbc0  e1a02007  mov        r2, r7
3dbc4  eb00c64d  bl         #0x6f500
3dbc8  e899100e  ldm        sb, {r1, r2, r3, ip}
3dbcc  e2840b01  add        r0, r4, #0x400
3dbd0  e2800f9e  add        r0, r0, #0x278
3dbd4  e880100e  stm        r0, {r1, r2, r3, ip}
3dbd8  e3a00000  mov        r0, #0
3dbdc  e240ab02  sub        sl, r0, #0x800
3dbe0  e58d00a0  str        r0, [sp, #0xa0]
3dbe4  e3a00b06  mov        r0, #0x1800
3dbe8  e58d0098  str        r0, [sp, #0x98]
3dbec  e28d00a4  add        r0, sp, #0xa4
3dbf0  e1a01008  mov        r1, r8
3dbf4  e1a03006  mov        r3, r6
3dbf8  e1a02007  mov        r2, r7
3dbfc  e58da09c  str        sl, [sp, #0x9c]
3dc00  eb00c63e  bl         #0x6f500
3dc04  e899100e  ldm        sb, {r1, r2, r3, ip}
3dc08  e2840b01  add        r0, r4, #0x400
3dc0c  e2800fa2  add        r0, r0, #0x288
3dc10  e880100e  stm        r0, {r1, r2, r3, ip}
3dc14  e3a00000  mov        r0, #0
3dc18  e1a01008  mov        r1, r8
3dc1c  e58d00a0  str        r0, [sp, #0xa0]
3dc20  e3a00b02  mov        r0, #0x800
3dc24  e58d009c  str        r0, [sp, #0x9c]
3dc28  e3a00000  mov        r0, #0
3dc2c  e58d0098  str        r0, [sp, #0x98]
3dc30  e28d00a4  add        r0, sp, #0xa4
3dc34  e1a03006  mov        r3, r6
3dc38  e1a02007  mov        r2, r7
3dc3c  eb00c62f  bl         #0x6f500
3dc40  e899100e  ldm        sb, {r1, r2, r3, ip}
3dc44  e2840b01  add        r0, r4, #0x400
3dc48  e2800fa6  add        r0, r0, #0x298
3dc4c  e880100e  stm        r0, {r1, r2, r3, ip}
3dc50  e3a00000  mov        r0, #0
3dc54  e1a01008  mov        r1, r8
3dc58  e58d00a0  str        r0, [sp, #0xa0]
3dc5c  e2400b02  sub        r0, r0, #0x800
3dc60  e58d009c  str        r0, [sp, #0x9c]
3dc64  e2400a01  sub        r0, r0, #0x1000
3dc68  e58d0098  str        r0, [sp, #0x98]
3dc6c  e28d00a4  add        r0, sp, #0xa4
3dc70  e1a03006  mov        r3, r6
3dc74  e1a02007  mov        r2, r7
3dc78  eb00c620  bl         #0x6f500
3dc7c  e899100e  ldm        sb, {r1, r2, r3, ip}
3dc80  e2840b01  add        r0, r4, #0x400
3dc84  e2800faa  add        r0, r0, #0x2a8
3dc88  e880100e  stm        r0, {r1, r2, r3, ip}
3dc8c  e1a01008  mov        r1, r8
3dc90  e1a03006  mov        r3, r6
3dc94  e59d00b8  ldr        r0, [sp, #0xb8]
3dc98  e58d00a0  str        r0, [sp, #0xa0]
3dc9c  e59d00b4  ldr        r0, [sp, #0xb4]
3dca0  e58d0098  str        r0, [sp, #0x98]
3dca4  e28d00a4  add        r0, sp, #0xa4
3dca8  e1a02007  mov        r2, r7
3dcac  e58db09c  str        fp, [sp, #0x9c]
3dcb0  eb00c612  bl         #0x6f500
3dcb4  e899100e  ldm        sb, {r1, r2, r3, ip}
3dcb8  e2840b01  add        r0, r4, #0x400
3dcbc  e2800fae  add        r0, r0, #0x2b8
3dcc0  e880100e  stm        r0, {r1, r2, r3, ip}
3dcc4  e1a01008  mov        r1, r8
3dcc8  e1a03006  mov        r3, r6
3dccc  e59d00b4  ldr        r0, [sp, #0xb4]
3dcd0  e58d00a0  str        r0, [sp, #0xa0]
3dcd4  e58d0098  str        r0, [sp, #0x98]
3dcd8  e28d00a4  add        r0, sp, #0xa4
3dcdc  e1a02007  mov        r2, r7
3dce0  e58db09c  str        fp, [sp, #0x9c]
3dce4  eb00c605  bl         #0x6f500
3dce8  e899100e  ldm        sb, {r1, r2, r3, ip}
3dcec  e2840b01  add        r0, r4, #0x400
3dcf0  e2800fb2  add        r0, r0, #0x2c8
3dcf4  e880100e  stm        r0, {r1, r2, r3, ip}
3dcf8  e1a01008  mov        r1, r8
3dcfc  e1a03006  mov        r3, r6
3dd00  e59d00b4  ldr        r0, [sp, #0xb4]
3dd04  e58d00a0  str        r0, [sp, #0xa0]
3dd08  e59d00b8  ldr        r0, [sp, #0xb8]
3dd0c  e58d0098  str        r0, [sp, #0x98]
3dd10  e28d00a4  add        r0, sp, #0xa4
3dd14  e1a02007  mov        r2, r7
3dd18  e58db09c  str        fp, [sp, #0x9c]
3dd1c  eb00c5f7  bl         #0x6f500
3dd20  e899100e  ldm        sb, {r1, r2, r3, ip}
3dd24  e2840b01  add        r0, r4, #0x400
3dd28  e2800fb6  add        r0, r0, #0x2d8
3dd2c  e880100e  stm        r0, {r1, r2, r3, ip}
3dd30  e1a01008  mov        r1, r8
3dd34  e1a03006  mov        r3, r6
3dd38  e59d00b8  ldr        r0, [sp, #0xb8]
3dd3c  e58d00a0  str        r0, [sp, #0xa0]
3dd40  e58d0098  str        r0, [sp, #0x98]
3dd44  e28d00a4  add        r0, sp, #0xa4
3dd48  e1a02007  mov        r2, r7
3dd4c  e58db09c  str        fp, [sp, #0x9c]
3dd50  eb00c5ea  bl         #0x6f500
3dd54  e899100e  ldm        sb, {r1, r2, r3, ip}
3dd58  e2840b01  add        r0, r4, #0x400
3dd5c  e2800fba  add        r0, r0, #0x2e8
3dd60  e28da084  add        sl, sp, #0x84
3dd64  e880100e  stm        r0, {r1, r2, r3, ip}
3dd68  e59d00b8  ldr        r0, [sp, #0xb8]
3dd6c  e58d0084  str        r0, [sp, #0x84]
3dd70  e59f0898  ldr        r0, [pc, #0x898]
3dd74  eb00c080  bl         #0x6df7c
3dd78  e58d00a0  str        r0, [sp, #0xa0]
3dd7c  e3a00000  mov        r0, #0
3dd80  e58d009c  str        r0, [sp, #0x9c]
3dd84  e58d0098  str        r0, [sp, #0x98]
3dd88  e28d0088  add        r0, sp, #0x88
3dd8c  e1a03006  mov        r3, r6
3dd90  e1a02007  mov        r2, r7
3dd94  e1a01008  mov        r1, r8
3dd98  eb00c5d8  bl         #0x6f500
3dd9c  e1a01000  mov        r1, r0
3dda0  e28d00a4  add        r0, sp, #0xa4
3dda4  e1a0200a  mov        r2, sl
3dda8  eb00c680  bl         #0x6f7b0
3ddac  e899100e  ldm        sb, {r1, r2, r3, ip}
3ddb0  e2840b01  add        r0, r4, #0x400
3ddb4  e2800fbe  add        r0, r0, #0x2f8
3ddb8  e880100e  stm        r0, {r1, r2, r3, ip}
3ddbc  e1a0100a  mov        r1, sl
3ddc0  e28d309c  add        r3, sp, #0x9c
3ddc4  e59d00b8  ldr        r0, [sp, #0xb8]
3ddc8  e58d00a0  str        r0, [sp, #0xa0]
3ddcc  e59d00c0  ldr        r0, [sp, #0xc0]
3ddd0  e58d009c  str        r0, [sp, #0x9c]
3ddd4  e3a00000  mov        r0, #0
3ddd8  e2409a01  sub        sb, r0, #0x1000
3dddc  e58d0098  str        r0, [sp, #0x98]
3dde0  e28d00a4  add        r0, sp, #0xa4
3dde4  e28d2098  add        r2, sp, #0x98
3dde8  e58d9084  str        sb, [sp, #0x84]
3ddec  eb00c5c3  bl         #0x6f500
3ddf0  e1a01000  mov        r1, r0
3ddf4  e28d0088  add        r0, sp, #0x88
3ddf8  e1a02006  mov        r2, r6
3ddfc  eb00c66b  bl         #0x6f7b0
3de00  e28d1088  add        r1, sp, #0x88
3de04  e891500c  ldm        r1, {r2, r3, ip, lr}
3de08  e2840b01  add        r0, r4, #0x400
3de0c  e2800fc2  add        r0, r0, #0x308
3de10  e1a0100a  mov        r1, sl
3de14  e880500c  stm        r0, {r2, r3, ip, lr}
3de18  e1a02008  mov        r2, r8
3de1c  e28d309c  add        r3, sp, #0x9c
3de20  e59d00b8  ldr        r0, [sp, #0xb8]
3de24  e58d00a0  str        r0, [sp, #0xa0]
3de28  e59d00bc  ldr        r0, [sp, #0xbc]
3de2c  e58d009c  str        r0, [sp, #0x9c]
3de30  e3a00000  mov        r0, #0
3de34  e58d0098  str        r0, [sp, #0x98]
3de38  e2400a01  sub        r0, r0, #0x1000
3de3c  e58d0084  str        r0, [sp, #0x84]
3de40  e28d00a4  add        r0, sp, #0xa4
3de44  eb00c5ad  bl         #0x6f500
3de48  e1a01000  mov        r1, r0
3de4c  e28d0088  add        r0, sp, #0x88
3de50  e1a02006  mov        r2, r6
3de54  eb00c655  bl         #0x6f7b0
3de58  e28d1088  add        r1, sp, #0x88
3de5c  e891500c  ldm        r1, {r2, r3, ip, lr}
3de60  e2840b01  add        r0, r4, #0x400
3de64  e2800fc6  add        r0, r0, #0x318
3de68  e880500c  stm        r0, {r2, r3, ip, lr}
3de6c  e59d00b8  ldr        r0, [sp, #0xb8]
3de70  e58d00a0  str        r0, [sp, #0xa0]
3de74  e59f0798  ldr        r0, [pc, #0x798]
3de78  eb00c03f  bl         #0x6df7c
3de7c  e58d009c  str        r0, [sp, #0x9c]
3de80  e3a00000  mov        r0, #0
3de84  e58d0098  str        r0, [sp, #0x98]
3de88  e58d0084  str        r0, [sp, #0x84]
3de8c  e28d00a4  add        r0, sp, #0xa4
3de90  e1a03007  mov        r3, r7
3de94  e1a02008  mov        r2, r8
3de98  e1a0100a  mov        r1, sl
3de9c  eb00c597  bl         #0x6f500
3dea0  e1a01000  mov        r1, r0
3dea4  e28d0088  add        r0, sp, #0x88
3dea8  e1a02006  mov        r2, r6
3deac  eb00c63f  bl         #0x6f7b0
3deb0  e28d1088  add        r1, sp, #0x88
3deb4  e891500c  ldm        r1, {r2, r3, ip, lr}
3deb8  e2840b01  add        r0, r4, #0x400
3debc  e2800fca  add        r0, r0, #0x328
3dec0  e1a0100a  mov        r1, sl
3dec4  e880500c  stm        r0, {r2, r3, ip, lr}
3dec8  e1a02008  mov        r2, r8
3decc  e1a03007  mov        r3, r7
3ded0  e59d00b8  ldr        r0, [sp, #0xb8]
3ded4  e58d00a0  str        r0, [sp, #0xa0]
3ded8  e59d00bc  ldr        r0, [sp, #0xbc]
3dedc  e58d009c  str        r0, [sp, #0x9c]
3dee0  e3a00000  mov        r0, #0
3dee4  e58d0098  str        r0, [sp, #0x98]
3dee8  e3a00a01  mov        r0, #0x1000
3deec  e58d0084  str        r0, [sp, #0x84]
3def0  e28d00a4  add        r0, sp, #0xa4
3def4  eb00c581  bl         #0x6f500
3def8  e1a01000  mov        r1, r0
3defc  e28d0088  add        r0, sp, #0x88
3df00  e1a02006  mov        r2, r6
3df04  eb00c629  bl         #0x6f7b0
3df08  e28d9088  add        sb, sp, #0x88
3df0c  e899100e  ldm        sb, {r1, r2, r3, ip}
3df10  e2840b01  add        r0, r4, #0x400
3df14  e2800fce  add        r0, r0, #0x338
3df18  e880100e  stm        r0, {r1, r2, r3, ip}
3df1c  e1a0100a  mov        r1, sl
3df20  e1a03007  mov        r3, r7
3df24  e59d00b8  ldr        r0, [sp, #0xb8]
3df28  e58d00a0  str        r0, [sp, #0xa0]
3df2c  e59d00c0  ldr        r0, [sp, #0xc0]
3df30  e58d009c  str        r0, [sp, #0x9c]
3df34  e3a00000  mov        r0, #0
3df38  e58d0098  str        r0, [sp, #0x98]
3df3c  e3a00a01  mov        r0, #0x1000
3df40  e58d0084  str        r0, [sp, #0x84]
3df44  e28d00a4  add        r0, sp, #0xa4
3df48  e1a02008  mov        r2, r8
3df4c  eb00c56b  bl         #0x6f500
3df50  e1a01000  mov        r1, r0
3df54  e28d0088  add        r0, sp, #0x88
3df58  e1a02006  mov        r2, r6
3df5c  eb00c613  bl         #0x6f7b0
3df60  e899004e  ldm        sb, {r1, r2, r3, r6}
3df64  e2840b01  add        r0, r4, #0x400
3df68  e2800fd2  add        r0, r0, #0x348
3df6c  e880004e  stm        r0, {r1, r2, r3, r6}
3df70  e3a00000  mov        r0, #0
3df74  e1a0100a  mov        r1, sl
3df78  e58d009c  str        r0, [sp, #0x9c]
3df7c  e2406b06  sub        r6, r0, #0x1800
3df80  e2400b03  sub        r0, r0, #0xc00
3df84  e58d0084  str        r0, [sp, #0x84]
3df88  e28d0088  add        r0, sp, #0x88
3df8c  e1a03007  mov        r3, r7
3df90  e1a02008  mov        r2, r8
3df94  e58d6098  str        r6, [sp, #0x98]
3df98  eb00c558  bl         #0x6f500
3df9c  e899100e  ldm        sb, {r1, r2, r3, ip}
3dfa0  e2840b01  add        r0, r4, #0x400
3dfa4  e2800fd6  add        r0, r0, #0x358
3dfa8  e880100e  stm        r0, {r1, r2, r3, ip}
3dfac  e3a00000  mov        r0, #0
3dfb0  e1a0100a  mov        r1, sl
3dfb4  e58d009c  str        r0, [sp, #0x9c]
3dfb8  e2400b06  sub        r0, r0, #0x1800
3dfbc  e58d0098  str        r0, [sp, #0x98]
3dfc0  e3a00b03  mov        r0, #0xc00
3dfc4  e58d0084  str        r0, [sp, #0x84]
3dfc8  e28d0088  add        r0, sp, #0x88
3dfcc  e1a03007  mov        r3, r7
3dfd0  e1a02008  mov        r2, r8
3dfd4  eb00c549  bl         #0x6f500
3dfd8  e899100e  ldm        sb, {r1, r2, r3, ip}
3dfdc  e2840b01  add        r0, r4, #0x400
3dfe0  e2800fda  add        r0, r0, #0x368
3dfe4  e880100e  stm        r0, {r1, r2, r3, ip}
3dfe8  e3a00000  mov        r0, #0
3dfec  e2406b02  sub        r6, r0, #0x800
3dff0  e58d009c  str        r0, [sp, #0x9c]
3dff4  e3a00b06  mov        r0, #0x1800
3dff8  e58d0084  str        r0, [sp, #0x84]
3dffc  e28d0088  add        r0, sp, #0x88
3e000  e1a0100a  mov        r1, sl
3e004  e1a03007  mov        r3, r7
3e008  e1a02008  mov        r2, r8
3e00c  e58d6098  str        r6, [sp, #0x98]
3e010  eb00c53a  bl         #0x6f500
3e014  e899100e  ldm        sb, {r1, r2, r3, ip}
3e018  e2840b01  add        r0, r4, #0x400
3e01c  e2800fde  add        r0, r0, #0x378
3e020  e880100e  stm        r0, {r1, r2, r3, ip}
3e024  e3a00000  mov        r0, #0
3e028  e1a0100a  mov        r1, sl
3e02c  e58d009c  str        r0, [sp, #0x9c]
3e030  e3a00b02  mov        r0, #0x800
3e034  e58d0098  str        r0, [sp, #0x98]
3e038  e3a00000  mov        r0, #0
3e03c  e58d0084  str        r0, [sp, #0x84]
3e040  e28d0088  add        r0, sp, #0x88
3e044  e1a03007  mov        r3, r7
3e048  e1a02008  mov        r2, r8
3e04c  eb00c52b  bl         #0x6f500
3e050  e899100e  ldm        sb, {r1, r2, r3, ip}
3e054  e2840b01  add        r0, r4, #0x400
3e058  e2800fe2  add        r0, r0, #0x388
3e05c  e880100e  stm        r0, {r1, r2, r3, ip}
3e060  e3a00000  mov        r0, #0
3e064  e1a0100a  mov        r1, sl
3e068  e58d009c  str        r0, [sp, #0x9c]
3e06c  e2400b02  sub        r0, r0, #0x800
3e070  e58d0098  str        r0, [sp, #0x98]
3e074  e2400a01  sub        r0, r0, #0x1000
3e078  e58d0084  str        r0, [sp, #0x84]
3e07c  e28d0088  add        r0, sp, #0x88
3e080  e1a03007  mov        r3, r7
3e084  e1a02008  mov        r2, r8
3e088  eb00c51c  bl         #0x6f500
3e08c  e899100e  ldm        sb, {r1, r2, r3, ip}
3e090  e2840b01  add        r0, r4, #0x400
3e094  e2800fe6  add        r0, r0, #0x398
3e098  e880100e  stm        r0, {r1, r2, r3, ip}
3e09c  e3a00b0b  mov        r0, #0x2c00
3e0a0  e2406b13  sub        r6, r0, #0x4c00
3e0a4  e58d009c  str        r0, [sp, #0x9c]
3e0a8  e58d6098  str        r6, [sp, #0x98]
3e0ac  e28d0088  add        r0, sp, #0x88
3e0b0  e1a0100a  mov        r1, sl
3e0b4  e1a03007  mov        r3, r7
3e0b8  e1a02008  mov        r2, r8
3e0bc  e58d6084  str        r6, [sp, #0x84]
3e0c0  eb00c50e  bl         #0x6f500
3e0c4  e899100e  ldm        sb, {r1, r2, r3, ip}
3e0c8  e2840b01  add        r0, r4, #0x400
3e0cc  e2800fea  add        r0, r0, #0x3a8
3e0d0  e880100e  stm        r0, {r1, r2, r3, ip}
3e0d4  e3a00b0b  mov        r0, #0x2c00
3e0d8  e1a0100a  mov        r1, sl
3e0dc  e58d009c  str        r0, [sp, #0x9c]
3e0e0  e3a00a02  mov        r0, #0x2000
3e0e4  e58d0084  str        r0, [sp, #0x84]
3e0e8  e28d0088  add        r0, sp, #0x88
3e0ec  e1a03007  mov        r3, r7
3e0f0  e1a02008  mov        r2, r8
3e0f4  e58d6098  str        r6, [sp, #0x98]
3e0f8  eb00c500  bl         #0x6f500
3e0fc  e899004e  ldm        sb, {r1, r2, r3, r6}
3e100  e2840b01  add        r0, r4, #0x400
3e104  e2800fee  add        r0, r0, #0x3b8
3e108  e880004e  stm        r0, {r1, r2, r3, r6}
3e10c  e3a00b0b  mov        r0, #0x2c00
3e110  e1a0100a  mov        r1, sl
3e114  e58d009c  str        r0, [sp, #0x9c]
3e118  e2406b0f  sub        r6, r0, #0x3c00
3e11c  e3a00a03  mov        r0, #0x3000
3e120  e58d0084  str        r0, [sp, #0x84]
3e124  e28d0088  add        r0, sp, #0x88
3e128  e1a03007  mov        r3, r7
3e12c  e1a02008  mov        r2, r8
3e130  e58d6098  str        r6, [sp, #0x98]
3e134  eb00c4f1  bl         #0x6f500
3e138  e899100e  ldm        sb, {r1, r2, r3, ip}
3e13c  e2840b01  add        r0, r4, #0x400
3e140  e2800ff2  add        r0, r0, #0x3c8
3e144  e880100e  stm        r0, {r1, r2, r3, ip}
3e148  e3a00b0b  mov        r0, #0x2c00
3e14c  e1a0100a  mov        r1, sl
3e150  e58d009c  str        r0, [sp, #0x9c]
3e154  e3a00a01  mov        r0, #0x1000
3e158  e58d0098  str        r0, [sp, #0x98]
3e15c  e3a00000  mov        r0, #0
3e160  e58d0084  str        r0, [sp, #0x84]
3e164  e28d0088  add        r0, sp, #0x88
3e168  e1a03007  mov        r3, r7
3e16c  e1a02008  mov        r2, r8
3e170  eb00c4e2  bl         #0x6f500
3e174  e899100e  ldm        sb, {r1, r2, r3, ip}
3e178  e2840b01  add        r0, r4, #0x400
3e17c  e2800ff6  add        r0, r0, #0x3d8
3e180  e880100e  stm        r0, {r1, r2, r3, ip}
3e184  e3a00b0b  mov        r0, #0x2c00
3e188  e1a0100a  mov        r1, sl
3e18c  e58d009c  str        r0, [sp, #0x9c]
3e190  e2400b17  sub        r0, r0, #0x5c00
3e194  e58d0084  str        r0, [sp, #0x84]
3e198  e28d0088  add        r0, sp, #0x88
3e19c  e1a03007  mov        r3, r7
3e1a0  e1a02008  mov        r2, r8
3e1a4  e58d6098  str        r6, [sp, #0x98]
3e1a8  eb00c4d4  bl         #0x6f500
3e1ac  e899004e  ldm        sb, {r1, r2, r3, r6}
3e1b0  e2840b01  add        r0, r4, #0x400
3e1b4  e2800ffa  add        r0, r0, #0x3e8
3e1b8  e880004e  stm        r0, {r1, r2, r3, r6}
3e1bc  e3a00a07  mov        r0, #0x7000
3e1c0  e1a0100a  mov        r1, sl
3e1c4  e58d009c  str        r0, [sp, #0x9c]
3e1c8  e2406b1d  sub        r6, r0, #0x7400
3e1cc  e3a00000  mov        r0, #0
3e1d0  e58d0084  str        r0, [sp, #0x84]
3e1d4  e28d0088  add        r0, sp, #0x88
3e1d8  e1a03007  mov        r3, r7
3e1dc  e1a02008  mov        r2, r8
3e1e0  e58d6098  str        r6, [sp, #0x98]
3e1e4  eb00c4c5  bl         #0x6f500
3e1e8  e899100e  ldm        sb, {r1, r2, r3, ip}
3e1ec  e2840b01  add        r0, r4, #0x400
3e1f0  e2800ffe  add        r0, r0, #0x3f8
3e1f4  e880100e  stm        r0, {r1, r2, r3, ip}
3e1f8  e3a00a07  mov        r0, #0x7000
3e1fc  e1a0100a  mov        r1, sl
3e200  e58d009c  str        r0, [sp, #0x9c]
3e204  e3a00000  mov        r0, #0
3e208  e58d0084  str        r0, [sp, #0x84]
3e20c  e28d0088  add        r0, sp, #0x88
3e210  e1a03007  mov        r3, r7
3e214  e1a02008  mov        r2, r8
3e218  e58d6098  str        r6, [sp, #0x98]
3e21c  eb00c4b7  bl         #0x6f500
3e220  e899100e  ldm        sb, {r1, r2, r3, ip}
3e224  e2840b02  add        r0, r4, #0x800
3e228  e2800008  add        r0, r0, #8
3e22c  e880100e  stm        r0, {r1, r2, r3, ip}
3e230  e3a00a07  mov        r0, #0x7000
3e234  e1a0100a  mov        r1, sl
3e238  e58d009c  str        r0, [sp, #0x9c]
3e23c  e3a00000  mov        r0, #0
3e240  e58d0084  str        r0, [sp, #0x84]
3e244  e28d0088  add        r0, sp, #0x88
3e248  e1a03007  mov        r3, r7
3e24c  e1a02008  mov        r2, r8
3e250  e58d6098  str        r6, [sp, #0x98]
3e254  eb00c4a9  bl         #0x6f500
3e258  e899100e  ldm        sb, {r1, r2, r3, ip}
3e25c  e2840b02  add        r0, r4, #0x800
3e260  e2800018  add        r0, r0, #0x18
3e264  e880100e  stm        r0, {r1, r2, r3, ip}
3e268  e3a00a07  mov        r0, #0x7000
3e26c  e1a0100a  mov        r1, sl
3e270  e58d009c  str        r0, [sp, #0x9c]
3e274  e3a00000  mov        r0, #0
3e278  e58d0084  str        r0, [sp, #0x84]
3e27c  e28d0088  add        r0, sp, #0x88
3e280  e1a03007  mov        r3, r7
3e284  e1a02008  mov        r2, r8
3e288  e58d6098  str        r6, [sp, #0x98]
3e28c  eb00c49b  bl         #0x6f500
3e290  e899100e  ldm        sb, {r1, r2, r3, ip}
3e294  e2840b02  add        r0, r4, #0x800
3e298  e2800028  add        r0, r0, #0x28
3e29c  e880100e  stm        r0, {r1, r2, r3, ip}
3e2a0  e3a00a07  mov        r0, #0x7000
3e2a4  e1a0100a  mov        r1, sl
3e2a8  e58d009c  str        r0, [sp, #0x9c]
3e2ac  e2400b1d  sub        r0, r0, #0x7400
3e2b0  e58d0098  str        r0, [sp, #0x98]
3e2b4  e3a00000  mov        r0, #0
3e2b8  e58d0084  str        r0, [sp, #0x84]
3e2bc  e28d0088  add        r0, sp, #0x88
3e2c0  e1a03007  mov        r3, r7
3e2c4  e1a02008  mov        r2, r8
3e2c8  eb00c48c  bl         #0x6f500
3e2cc  e899100e  ldm        sb, {r1, r2, r3, ip}
3e2d0  e2840b02  add        r0, r4, #0x800
3e2d4  e2800038  add        r0, r0, #0x38
3e2d8  e880100e  stm        r0, {r1, r2, r3, ip}
3e2dc  e3a00b01  mov        r0, #0x400
3e2e0  e58d009c  str        r0, [sp, #0x9c]
3e2e4  e3a00b0e  mov        r0, #0x3800
3e2e8  e59d209c  ldr        r2, [sp, #0x9c]
3e2ec  e58d00a0  str        r0, [sp, #0xa0]
3e2f0  e0c10092  smull      r0, r1, r2, r0
3e2f4  e1a00620  lsr        r0, r0, #0xc
3e2f8  e1800a01  orr        r0, r0, r1, lsl #20
3e2fc  e58d0098  str        r0, [sp, #0x98]
3e300  e1a000c0  asr        r0, r0, #1
3e304  e58d0084  str        r0, [sp, #0x84]
3e308  e58d5080  str        r5, [sp, #0x80]
3e30c  e584015c  str        r0, [r4, #0x15c]
3e310  e59f1300  ldr        r1, [pc, #0x300]
3e314  e28d0008  add        r0, sp, #8
3e318  e3a02078  mov        r2, #0x78
3e31c  eb00bf32  bl         #0x6dfec
3e320  e2840b02  add        r0, r4, #0x800
3e324  e2800048  add        r0, r0, #0x48
3e328  e3a01000  mov        r1, #0
3e32c  e28d5008  add        r5, sp, #8
3e330  e3a02000  mov        r2, #0
3e334  e0813101  add        r3, r1, r1, lsl #2
3e338  e795c102  ldr        ip, [r5, r2, lsl #2]
3e33c  e2822001  add        r2, r2, #1
3e340  e083c00c  add        ip, r3, ip
3e344  e352001e  cmp        r2, #0x1e
3e348  e480c004  str        ip, [r0], #4
3e34c  bafffff9  blt        #0x3e338
3e350  e2811001  add        r1, r1, #1
3e354  e59f62c0  ldr        r6, [pc, #0x2c0]
3e358  e3510002  cmp        r1, #2
3e35c  bafffff3  blt        #0x3e330
3e360  e3a00000  mov        r0, #0
3e364  e58d009c  str        r0, [sp, #0x9c]
3e368  e2400b06  sub        r0, r0, #0x1800
3e36c  e58d0098  str        r0, [sp, #0x98]
3e370  e1a000c0  asr        r0, r0, #1
3e374  e58d0084  str        r0, [sp, #0x84]
3e378  e28d0088  add        r0, sp, #0x88
3e37c  e1a03007  mov        r3, r7
3e380  e1a02008  mov        r2, r8
3e384  e1a0100a  mov        r1, sl
3e388  eb00c45c  bl         #0x6f500
3e38c  e899100e  ldm        sb, {r1, r2, r3, ip}
3e390  e2840b02  add        r0, r4, #0x800
3e394  e2800f4e  add        r0, r0, #0x138
3e398  e880100e  stm        r0, {r1, r2, r3, ip}
3e39c  e3a00000  mov        r0, #0
3e3a0  e1a0100a  mov        r1, sl
3e3a4  e58d009c  str        r0, [sp, #0x9c]
3e3a8  e2400b06  sub        r0, r0, #0x1800
3e3ac  e58d0098  str        r0, [sp, #0x98]
3e3b0  e3a00b03  mov        r0, #0xc00
3e3b4  e58d0084  str        r0, [sp, #0x84]
3e3b8  e28d0088  add        r0, sp, #0x88
3e3bc  e1a03007  mov        r3, r7
3e3c0  e1a02008  mov        r2, r8
3e3c4  eb00c44d  bl         #0x6f500
3e3c8  e899100e  ldm        sb, {r1, r2, r3, ip}
3e3cc  e2840b02  add        r0, r4, #0x800
3e3d0  e2800f52  add        r0, r0, #0x148
3e3d4  e880100e  stm        r0, {r1, r2, r3, ip}
3e3d8  e3a00000  mov        r0, #0
3e3dc  e1a0100a  mov        r1, sl
3e3e0  e58d009c  str        r0, [sp, #0x9c]
3e3e4  e2400b02  sub        r0, r0, #0x800
3e3e8  e58d0098  str        r0, [sp, #0x98]
3e3ec  e3a00b06  mov        r0, #0x1800
3e3f0  e58d0084  str        r0, [sp, #0x84]
3e3f4  e28d0088  add        r0, sp, #0x88
3e3f8  e1a03007  mov        r3, r7
3e3fc  e1a02008  mov        r2, r8
3e400  eb00c43e  bl         #0x6f500
3e404  e899100e  ldm        sb, {r1, r2, r3, ip}
3e408  e2840b02  add        r0, r4, #0x800
3e40c  e2800f56  add        r0, r0, #0x158
3e410  e880100e  stm        r0, {r1, r2, r3, ip}
3e414  e3a00000  mov        r0, #0
3e418  e1a0100a  mov        r1, sl
3e41c  e58d009c  str        r0, [sp, #0x9c]
3e420  e3a00b02  mov        r0, #0x800
3e424  e58d0098  str        r0, [sp, #0x98]
3e428  e3a00000  mov        r0, #0
3e42c  e58d0084  str        r0, [sp, #0x84]
3e430  e28d0088  add        r0, sp, #0x88
3e434  e1a03007  mov        r3, r7
3e438  e1a02008  mov        r2, r8
3e43c  eb00c42f  bl         #0x6f500
3e440  e899100e  ldm        sb, {r1, r2, r3, ip}
3e444  e2840b02  add        r0, r4, #0x800
3e448  e2800f5a  add        r0, r0, #0x168
3e44c  e880100e  stm        r0, {r1, r2, r3, ip}
3e450  e3a00000  mov        r0, #0
3e454  e1a0100a  mov        r1, sl
3e458  e58d009c  str        r0, [sp, #0x9c]
3e45c  e2400b02  sub        r0, r0, #0x800
3e460  e58d0098  str        r0, [sp, #0x98]
3e464  e2400a01  sub        r0, r0, #0x1000
3e468  e58d0084  str        r0, [sp, #0x84]
3e46c  e28d0088  add        r0, sp, #0x88
3e470  e1a03007  mov        r3, r7
3e474  e1a02008  mov        r2, r8
3e478  eb00c420  bl         #0x6f500
3e47c  e899100e  ldm        sb, {r1, r2, r3, ip}
3e480  e2840b02  add        r0, r4, #0x800
3e484  e2800f5e  add        r0, r0, #0x178
3e488  e1e0bb26  mvn        fp, r6, lsr #22
3e48c  e880100e  stm        r0, {r1, r2, r3, ip}
3e490  e3a00000  mov        r0, #0
3e494  e1a0100a  mov        r1, sl
3e498  e58d0084  str        r0, [sp, #0x84]
3e49c  e28d0088  add        r0, sp, #0x88
3e4a0  e1a03007  mov        r3, r7
3e4a4  e1a02008  mov        r2, r8
3e4a8  e58db098  str        fp, [sp, #0x98]
3e4ac  e58d609c  str        r6, [sp, #0x9c]
3e4b0  eb00c412  bl         #0x6f500
3e4b4  e899100e  ldm        sb, {r1, r2, r3, ip}
3e4b8  e2840b02  add        r0, r4, #0x800
3e4bc  e2800f62  add        r0, r0, #0x188
3e4c0  e880100e  stm        r0, {r1, r2, r3, ip}
3e4c4  e3a00000  mov        r0, #0
3e4c8  e1a0100a  mov        r1, sl
3e4cc  e58d0084  str        r0, [sp, #0x84]
3e4d0  e28d0088  add        r0, sp, #0x88
3e4d4  e1a03007  mov        r3, r7
3e4d8  e1a02008  mov        r2, r8
3e4dc  e58db098  str        fp, [sp, #0x98]
3e4e0  e58d609c  str        r6, [sp, #0x9c]
3e4e4  eb00c405  bl         #0x6f500
3e4e8  e899100e  ldm        sb, {r1, r2, r3, ip}
3e4ec  e2840b02  add        r0, r4, #0x800
3e4f0  e2800f66  add        r0, r0, #0x198
3e4f4  e880100e  stm        r0, {r1, r2, r3, ip}
3e4f8  e3a00000  mov        r0, #0
3e4fc  e1a0100a  mov        r1, sl
3e500  e58d0084  str        r0, [sp, #0x84]
3e504  e28d0088  add        r0, sp, #0x88
3e508  e1a03007  mov        r3, r7
3e50c  e1a02008  mov        r2, r8
3e510  e58db098  str        fp, [sp, #0x98]
3e514  e58d609c  str        r6, [sp, #0x9c]
3e518  eb00c3f8  bl         #0x6f500
3e51c  e899100e  ldm        sb, {r1, r2, r3, ip}
3e520  e2840b02  add        r0, r4, #0x800
3e524  e2800f6a  add        r0, r0, #0x1a8
3e528  e880100e  stm        r0, {r1, r2, r3, ip}
3e52c  e1a00006  mov        r0, r6
3e530  e1a0100a  mov        r1, sl
3e534  e58d009c  str        r0, [sp, #0x9c]
3e538  e3a00000  mov        r0, #0
3e53c  e58d0084  str        r0, [sp, #0x84]
3e540  e28d0088  add        r0, sp, #0x88
3e544  e1a03007  mov        r3, r7
3e548  e1a02008  mov        r2, r8
3e54c  e58db098  str        fp, [sp, #0x98]
3e550  eb00c3ea  bl         #0x6f500
3e554  e899100e  ldm        sb, {r1, r2, r3, ip}
3e558  e2840b02  add        r0, r4, #0x800
3e55c  e2800f6e  add        r0, r0, #0x1b8
3e560  e3a06000  mov        r6, #0
3e564  e880100e  stm        r0, {r1, r2, r3, ip}
3e568  e2460a07  sub        r0, r6, #0x7000
3e56c  e1a0100a  mov        r1, sl
3e570  e58d009c  str        r0, [sp, #0x9c]
3e574  e3a00000  mov        r0, #0
3e578  e58d0084  str        r0, [sp, #0x84]
3e57c  e28d0088  add        r0, sp, #0x88
3e580  e1a03007  mov        r3, r7
3e584  e1a02008  mov        r2, r8
3e588  e58db098  str        fp, [sp, #0x98]
3e58c  eb00c3db  bl         #0x6f500
3e590  e899008e  ldm        sb, {r1, r2, r3, r7}
3e594  e2840b02  add        r0, r4, #0x800
3e598  e2800f72  add        r0, r0, #0x1c8
3e59c  e880008e  stm        r0, {r1, r2, r3, r7}
3e5a0  e2841b02  add        r1, r4, #0x800
3e5a4  e2811f76  add        r1, r1, #0x1d8
3e5a8  e3a00000  mov        r0, #0
3e5ac  e7952100  ldr        r2, [r5, r0, lsl #2]
3e5b0  e2800001  add        r0, r0, #1
3e5b4  e350001e  cmp        r0, #0x1e
3e5b8  e4812004  str        r2, [r1], #4
3e5bc  bafffffa  blt        #0x3e5ac
3e5c0  e2840b02  add        r0, r4, #0x800
3e5c4  e2800fd7  add        r0, r0, #0x35c
3e5c8  ebfffc5d  bl         #0x3d744
3e5cc  e2840ea5  add        r0, r4, #0xa50
3e5d0  ebfffc5b  bl         #0x3d744

@ head mesh
3f0b0  e2841b01  add        r1, r4, #0x400
3f0b4  e2811fd6  add        r1, r1, #0x358
3f0b8  e3a0200f  mov        r2, #0xf
3f0bc  e1a00005  mov        r0, r5
3f0c0  ebff3813  bl         #0xd114
3f0c4  e2841b02  add        r1, r4, #0x800
3f0c8  e2811048  add        r1, r1, #0x48
3f0cc  e3a03000  mov        r3, #0
3f0d0  e3a0203c  mov        r2, #0x3c
3f0d4  e88d000e  stm        sp, {r1, r2, r3}
3f0d8  e3a01031  mov        r1, #0x31
3f0dc  e1a00005  mov        r0, r5
3f0e0  e3a0300f  mov        r3, #0xf
3f0e4  e3a02000  mov        r2, #0
3f0e8  ebff266e  bl         #0x8aa8
3f0ec  e59fb52c  ldr        fp, [pc, #0x52c]
3f0f0  e1560008  cmp        r6, r8
3f0f4  e28d9e1a  add        sb, sp, #0x1a0
3f0f8  0a000005  beq        #0x3f114
3f0fc  e3a00b01  mov        r0, #0x400
3f100  e58d00c0  str        r0, [sp, #0xc0]
3f104  e1a00005  mov        r0, r5
3f108  e28d10c0  add        r1, sp, #0xc0
3f10c  ebff3ad9  bl         #0xdc78
3f110  ea000004  b          #0x3f128
3f114  e59f0508  ldr        r0, [pc, #0x508]
3f118  e58d00c0  str        r0, [sp, #0xc0]
3f11c  e1a00005  mov        r0, r5
3f120  e28d10c0  add        r1, sp, #0xc0
3f124  ebff3ad3  bl         #0xdc78
3f128  e59fe4f8  ldr        lr, [pc, #0x4f8]
3f12c  e28d0d09  add        r0, sp, #0x240
3f130  e8be100e  ldm        lr!, {r1, r2, r3, ip}
3f134  e8a0100e  stm        r0!, {r1, r2, r3, ip}
3f138  e89e100e  ldm        lr, {r1, r2, r3, ip}
3f13c  e880100e  stm        r0, {r1, r2, r3, ip}
3f140  e2400010  sub        r0, r0, #0x10
3f144  e3a03000  mov        r3, #0
3f148  e59d13c8  ldr        r1, [sp, #0x3c8]
3f14c  e58511dc  str        r1, [r5, #0x1dc]
3f150  e3a02008  mov        r2, #8
3f154  e585a1e4  str        sl, [r5, #0x1e4]
3f158  e88d000d  stm        sp, {r0, r2, r3}
3f15c  e1a00005  mov        r0, r5
3f160  e59f14b8  ldr        r1, [pc, #0x4b8]
3f164  e3a0300f  mov        r3, #0xf
3f168  e3a02000  mov        r2, #0
3f16c  ebff264d  bl         #0x8aa8
3f170  e1a00005  mov        r0, r5
3f174  ebff37f1  bl         #0xd140
3f178  e51f3b94  ldr        r3, [pc, #-0xb94]
3f17c  e58d3000  str        r3, [sp]
3f180  e51f3b98  ldr        r3, [pc, #-0xb98]
3f184  e3a02010  mov        r2, #0x10
3f188  e3a0100a  mov        r1, #0xa

@ ring mesh
3f680  e084020a  add        r0, r4, sl, lsl #4
3f684  e2802b01  add        r2, r0, #0x400
3f688  e08b020a  add        r0, fp, sl, lsl #4
3f68c  e2801050  add        r1, r0, #0x50
3f690  e28d0e16  add        r0, sp, #0x160
3f694  e2822f9a  add        r2, r2, #0x268
3f698  ebff1717  bl         #0x52fc
3f69c  e28aa001  add        sl, sl, #1
3f6a0  e35a0005  cmp        sl, #5
3f6a4  bafffff5  blt        #0x3f680
3f6a8  e28d0068  add        r0, sp, #0x68
3f6ac  eb00bf9c  bl         #0x6f524
3f6b0  e59d11f0  ldr        r1, [sp, #0x1f0]
3f6b4  e59d31a0  ldr        r3, [sp, #0x1a0]
3f6b8  e3a02000  mov        r2, #0
3f6bc  e0411003  sub        r1, r1, r3
3f6c0  e58d1064  str        r1, [sp, #0x64]
3f6c4  e5801000  str        r1, [r0]
3f6c8  e59d11f4  ldr        r1, [sp, #0x1f4]
3f6cc  e59d31a4  ldr        r3, [sp, #0x1a4]
3f6d0  e0411003  sub        r1, r1, r3
3f6d4  e58d1064  str        r1, [sp, #0x64]
3f6d8  e5801004  str        r1, [r0, #4]
3f6dc  e59d11f8  ldr        r1, [sp, #0x1f8]
3f6e0  e59d31a8  ldr        r3, [sp, #0x1a8]
3f6e4  e0411003  sub        r1, r1, r3
3f6e8  e58d1064  str        r1, [sp, #0x64]
3f6ec  e5801008  str        r1, [r0, #8]
3f6f0  e59d0068  ldr        r0, [sp, #0x68]
3f6f4  e58d20bc  str        r2, [sp, #0xbc]
3f6f8  e3500000  cmp        r0, #0
3f6fc  b2600000  rsblt      r0, r0, #0
3f700  e58d00bc  str        r0, [sp, #0xbc]
3f704  e3a00004  mov        r0, #4
3f708  e58d00c0  str        r0, [sp, #0xc0]
3f70c  e59d00bc  ldr        r0, [sp, #0xbc]
3f710  e3500901  cmp        r0, #0x4000
3f714  aa000007  bge        #0x3f738
3f718  e59d0070  ldr        r0, [sp, #0x70]
3f71c  e58d2078  str        r2, [sp, #0x78]
3f720  e3500000  cmp        r0, #0
3f724  b2600000  rsblt      r0, r0, #0
3f728  e58d0078  str        r0, [sp, #0x78]
3f72c  e3500901  cmp        r0, #0x4000
3f730  b3a00001  movlt      r0, #1
3f734  ba000000  blt        #0x3f73c
3f738  e3a00000  mov        r0, #0
3f73c  e3500000  cmp        r0, #0
3f740  0a000044  beq        #0x3f858
3f744  e1560008  cmp        r6, r8
3f748  0a000005  beq        #0x3f764
3f74c  e3a00c06  mov        r0, #0x600
3f750  e58d0064  str        r0, [sp, #0x64]
3f754  e1a00005  mov        r0, r5
3f758  e28d1064  add        r1, sp, #0x64
3f75c  ebff3945  bl         #0xdc78
3f760  ea000004  b          #0x3f778
3f764  e59f0f80  ldr        r0, [pc, #0xf80]
3f768  e58d0064  str        r0, [sp, #0x64]
3f76c  e1a00005  mov        r0, r5
3f770  e28d1064  add        r1, sp, #0x64
3f774  ebff393f  bl         #0xdc78
3f778  e3a0200a  mov        r2, #0xa
3f77c  e1a0100b  mov        r1, fp
3f780  e1a00005  mov        r0, r5
3f784  ebff3662  bl         #0xd114
3f788  e3a0a001  mov        sl, #1
3f78c  e58591dc  str        sb, [r5, #0x1dc]
3f790  e3a03000  mov        r3, #0
3f794  e3a0201e  mov        r2, #0x1e
3f798  e28d10e8  add        r1, sp, #0xe8
3f79c  e585a1e4  str        sl, [r5, #0x1e4]
3f7a0  e88d000e  stm        sp, {r1, r2, r3}
3f7a4  e3a01031  mov        r1, #0x31
3f7a8  e1a00005  mov        r0, r5
3f7ac  e3a0300a  mov        r3, #0xa
3f7b0  e3a02000  mov        r2, #0
3f7b4  ebff24bb  bl         #0x8aa8
3f7b8  e1560008  cmp        r6, r8
3f7bc  0a000005  beq        #0x3f7d8
3f7c0  e3a00b03  mov        r0, #0xc00
3f7c4  e58d0064  str        r0, [sp, #0x64]
3f7c8  e1a00005  mov        r0, r5
3f7cc  e28d1064  add        r1, sp, #0x64
3f7d0  ebff3928  bl         #0xdc78
3f7d4  ea000004  b          #0x3f7ec
3f7d8  e59f0f10  ldr        r0, [pc, #0xf10]
3f7dc  e58d0064  str        r0, [sp, #0x64]
3f7e0  e1a00005  mov        r0, r5
3f7e4  e28d1064  add        r1, sp, #0x64
3f7e8  ebff3922  bl         #0xdc78
3f7ec  e59d03c8  ldr        r0, [sp, #0x3c8]
3f7f0  e58501dc  str        r0, [r5, #0x1dc]
3f7f4  e585a1e4  str        sl, [r5, #0x1e4]
3f7f8  e59d00e4  ldr        r0, [sp, #0xe4]
3f7fc  e3500000  cmp        r0, #0
3f800  1a000012  bne        #0x3f850
3f804  e3a03000  mov        r3, #0
3f808  e3a02004  mov        r2, #4
3f80c  e28d1ff7  add        r1, sp, #0x3dc
3f810  e88d000e  stm        sp, {r1, r2, r3}
3f814  e1a00005  mov        r0, r5
3f818  e3a03005  mov        r3, #5
3f81c  e283af47  add        sl, r3, #0x11c
3f820  e1a0100a  mov        r1, sl
3f824  e3a02000  mov        r2, #0
3f828  ebff249e  bl         #0x8aa8
3f82c  e3a03000  mov        r3, #0
3f830  e3a02004  mov        r2, #4
3f834  e28d1ff3  add        r1, sp, #0x3cc
3f838  e88d000e  stm        sp, {r1, r2, r3}
3f83c  e1a0100a  mov        r1, sl
3f840  e1a00005  mov        r0, r5
3f844  e3a0300a  mov        r3, #0xa
3f848  e3a02000  mov        r2, #0
3f84c  ebff2495  bl         #0x8aa8
3f850  e1a00005  mov        r0, r5
3f854  ebff3639  bl         #0xd140
3f858  e3a00000  mov        r0, #0
3f85c  e08be200  add        lr, fp, r0, lsl #4
3f860  e28e1050  add        r1, lr, #0x50
3f864  e891140c  ldm        r1, {r2, r3, sl, ip}
3f868  e2800001  add        r0, r0, #1
3f86c  e3500005  cmp        r0, #5
3f870  e88e140c  stm        lr, {r2, r3, sl, ip}
3f874  bafffff8  blt        #0x3f85c
3f878  e5940180  ldr        r0, [r4, #0x180]
3f87c  e2877001  add        r7, r7, #1
3f880  e2400001  sub        r0, r0, #1
3f884  e1500007  cmp        r0, r7
3f888  cafffe76  bgt        #0x3f268
3f88c  e3a09000  mov        sb, #0
3f890  e28d7e1a  add        r7, sp, #0x1a0

@ tail mesh
3faa4  e2840b02  add        r0, r4, #0x800
3faa8  e2800f4e  add        r0, r0, #0x138
3faac  e585a1e4  str        sl, [r5, #0x1e4]
3fab0  e58d0450  str        r0, [sp, #0x450]
3fab4  e2840b02  add        r0, r4, #0x800
3fab8  e2800f76  add        r0, r0, #0x1d8
3fabc  e58d044c  str        r0, [sp, #0x44c]
3fac0  0a000006  beq        #0x3fae0
3fac4  e1a00009  mov        r0, sb
3fac8  eb00b92b  bl         #0x6df7c
3facc  e58d00c0  str        r0, [sp, #0xc0]
3fad0  e1a00005  mov        r0, r5
3fad4  e1a0100b  mov        r1, fp
3fad8  ebff3866  bl         #0xdc78
3fadc  ea000005  b          #0x3faf8
3fae0  e59f0c10  ldr        r0, [pc, #0xc10]
3fae4  eb00b924  bl         #0x6df7c
3fae8  e58d00c0  str        r0, [sp, #0xc0]
3faec  e1a00005  mov        r0, r5
3faf0  e28d10c0  add        r1, sp, #0xc0
3faf4  ebff385f  bl         #0xdc78
3faf8  e59d1450  ldr        r1, [sp, #0x450]
3fafc  e3a0200a  mov        r2, #0xa
3fb00  e1a00005  mov        r0, r5
3fb04  ebff3582  bl         #0xd114
3fb08  e59d144c  ldr        r1, [sp, #0x44c]
3fb0c  e3a03000  mov        r3, #0
3fb10  e3a0201e  mov        r2, #0x1e
3fb14  e88d000e  stm        sp, {r1, r2, r3}
3fb18  e3a01031  mov        r1, #0x31
3fb1c  e1a00005  mov        r0, r5
3fb20  e3a0300a  mov        r3, #0xa
3fb24  e3a02000  mov        r2, #0
3fb28  ebff23de  bl         #0x8aa8
3fb2c  e1560008  cmp        r6, r8
3fb30  e28db0c4  add        fp, sp, #0xc4
3fb34  0a000005  beq        #0x3fb50
3fb38  e3a00b01  mov        r0, #0x400
3fb3c  e58d00c0  str        r0, [sp, #0xc0]
3fb40  e1a00005  mov        r0, r5
3fb44  e28d10c0  add        r1, sp, #0xc0
3fb48  ebff384a  bl         #0xdc78
3fb4c  ea000004  b          #0x3fb64

@ speed
40d14  e92d4030  push       {r4, r5, lr}
40d18  e1a04000  mov        r4, r0
40d1c  e3a00001  mov        r0, #1
40d20  e24dd014  sub        sp, sp, #0x14
40d24  e58d0010  str        r0, [sp, #0x10]
40d28  e3a00000  mov        r0, #0
40d2c  e58d0004  str        r0, [sp, #4]
40d30  e5940120  ldr        r0, [r4, #0x120]
40d34  e51f5648  ldr        r5, [pc, #-0x648]
40d38  e2401a01  sub        r1, r0, #0x1000
40d3c  e3a00801  mov        r0, #0x10000
40d40  e58d0008  str        r0, [sp, #8]
40d44  e3a00901  mov        r0, #0x4000
40d48  e0c20091  smull      r0, r2, r1, r0
40d4c  e1a00920  lsr        r0, r0, #0x12
40d50  e1800702  orr        r0, r0, r2, lsl #14
40d54  e58d1004  str        r1, [sp, #4]
40d58  e58d0004  str        r0, [sp, #4]
40d5c  e58d000c  str        r0, [sp, #0xc]
40d60  eb00b491  bl         #0x6dfac
40d64  e1a01005  mov        r1, r5
40d68  eb00b491  bl         #0x6dfb4
40d6c  2a000002  bhs        #0x40d7c
40d70  e1a00005  mov        r0, r5
40d74  eb00b480  bl         #0x6df7c
40d78  e58d0004  str        r0, [sp, #4]
40d7c  e5940120  ldr        r0, [r4, #0x120]
40d80  e5941128  ldr        r1, [r4, #0x128]
40d84  e1500001  cmp        r0, r1
40d88  a59d2004  ldrge      r2, [sp, #4]
40d8c  e2841e12  add        r1, r4, #0x120
40d90  a0400002  subge      r0, r0, r2
40d94  aa000003  bge        #0x40da8
40d98  e3a00c02  mov        r0, #0x200
40d9c  e58d0000  str        r0, [sp]
40da0  e5910000  ldr        r0, [r1]
40da4  e2800c02  add        r0, r0, #0x200
40da8  e5810000  str        r0, [r1]
40dac  e28dd014  add        sp, sp, #0x14
40db0  e8bd8030  pop        {r4, r5, pc}
40db4  e5901c74  ldr        r1, [r0, #0xc74]
40db8  e5d11112  ldrb       r1, [r1, #0x112]
40dbc  e3510001  cmp        r1, #1
40dc0  15900cbc  ldrne      r0, [r0, #0xcbc]
40dc4  03a00064  moveq      r0, #0x64
40dc8  e12fff1e  bx         lr
40dcc  e1a01000  mov        r1, r0
40dd0  e2802e12  add        r2, r0, #0x120
40dd4  e3a00c02  mov        r0, #0x200
40dd8  e24dd008  sub        sp, sp, #8
40ddc  e58d0004  str        r0, [sp, #4]
40de0  e5920000  ldr        r0, [r2]
40de4  e2800c02  add        r0, r0, #0x200
40de8  e5820000  str        r0, [r2]
40dec  e3a02a03  mov        r2, #0x3000
40df0  e58d2000  str        r2, [sp]
40df4  e5910120  ldr        r0, [r1, #0x120]
40df8  e3500a03  cmp        r0, #0x3000
40dfc  d3a00000  movle      r0, #0
40e00  c3a00001  movgt      r0, #1
40e04  e3500000  cmp        r0, #0
40e08  15812120  strne      r2, [r1, #0x120]
40e0c  e28dd008  add        sp, sp, #8
40e10  e12fff1e  bx         lr

@ wall
42dd0  e3a02000  mov        r2, #0
42dd4  e3a0100b  mov        r1, #0xb
42dd8  e1a00004  mov        r0, r4
42ddc  ebfff772  bl         #0x40bac
42de0  e3a00000  mov        r0, #0
42de4  e0841100  add        r1, r4, r0, lsl #2
42de8  e5911c8c  ldr        r1, [r1, #0xc8c]
42dec  e3510a16  cmp        r1, #0x16000
42df0  0a000003  beq        #0x42e04
42df4  e2800001  add        r0, r0, #1
42df8  e3500004  cmp        r0, #4
42dfc  bafffff8  blt        #0x42de4
42e00  e3a06010  mov        r6, #0x10
42e04  e3180802  tst        r8, #0x20000
42e08  0a000017  beq        #0x42e6c
42e0c  e3180c01  tst        r8, #0x100
42e10  0a000015  beq        #0x42e6c
42e14  e5da0508  ldrb       r0, [sl, #0x508]
42e18  e3500000  cmp        r0, #0
42e1c  1a00000f  bne        #0x42e60
42e20  e3a02000  mov        r2, #0
42e24  e3a01009  mov        r1, #9
42e28  e1a00004  mov        r0, r4
42e2c  ebfff75e  bl         #0x40bac
42e30  e3a00000  mov        r0, #0
42e34  e0841100  add        r1, r4, r0, lsl #2
42e38  e5911c8c  ldr        r1, [r1, #0xc8c]
42e3c  e3510a16  cmp        r1, #0x16000
42e40  03a00001  moveq      r0, #1
42e44  0a000003  beq        #0x42e58
42e48  e2800001  add        r0, r0, #1
42e4c  e3500004  cmp        r0, #4
42e50  bafffff7  blt        #0x42e34
42e54  e3a00000  mov        r0, #0
42e58  e190000b  orrs       r0, r0, fp
42e5c  03a06002  moveq      r6, #2
42e60  e5940664  ldr        r0, [r4, #0x664]
42e64  e28d1064  add        r1, sp, #0x64
42e68  ebffde54  bl         #0x3a7c0
42e6c  e3560000  cmp        r6, #0
42e70  0a000045  beq        #0x42f8c
42e74  e3a01001  mov        r1, #1
42e78  e3a02a01  mov        r2, #0x1000
42e7c  e5c41cd7  strb       r1, [r4, #0xcd7]
42e80  e3a00000  mov        r0, #0
42e84  e5842cb0  str        r2, [r4, #0xcb0]
42e88  e5c40cb8  strb       r0, [r4, #0xcb8]
42e8c  e5c41ce4  strb       r1, [r4, #0xce4]
42e90  e5da1520  ldrb       r1, [sl, #0x520]
42e94  e3510000  cmp        r1, #0
42e98  0a000027  beq        #0x42f3c
42e9c  e5d41cec  ldrb       r1, [r4, #0xcec]
42ea0  e3510000  cmp        r1, #0
42ea4  15c40cec  strbne     r0, [r4, #0xcec]
42ea8  1a000023  bne        #0x42f3c
42eac  e5940180  ldr        r0, [r4, #0x180]
42eb0  e3500004  cmp        r0, #4
42eb4  da000002  ble        #0x42ec4
42eb8  e0401006  sub        r1, r0, r6
42ebc  e3510004  cmp        r1, #4
42ec0  d2406004  suble      r6, r0, #4
42ec4  e3560000  cmp        r6, #0
42ec8  e3a05000  mov        r5, #0
42ecc  ba000017  blt        #0x42f30
42ed0  e5941180  ldr        r1, [r4, #0x180]
42ed4  e5940004  ldr        r0, [r4, #4]
42ed8  e0411005  sub        r1, r1, r5
42edc  e0400001  sub        r0, r0, r1
42ee0  e2800001  add        r0, r0, #1
42ee4  e200003f  and        r0, r0, #0x3f
42ee8  e080c080  add        ip, r0, r0, lsl #1
42eec  e08c0180  add        r0, ip, r0, lsl #3
42ef0  ea000005  b          #0x42f0c
42ef4  fffffc00  .byte      0x00, 0xfc, 0xff, 0xff
42ef8  00000155  andeq      r0, r0, r5, asr r1
42efc  000006ab  andeq      r0, r0, fp, lsr #13
42f00  fffff955  .byte      0x55, 0xf9, 0xff, 0xff
42f04  0007f4cc  andeq      pc, r7, ip, asr #9
42f08  0000ffff  .byte      0xff, 0xff, 0x00, 0x00
42f0c  e594117c  ldr        r1, [r4, #0x17c]
42f10  e3a03000  mov        r3, #0
42f14  e0812180  add        r2, r1, r0, lsl #3
42f18  e5d41c5c  ldrb       r1, [r4, #0xc5c]
42f1c  e5940664  ldr        r0, [r4, #0x664]
42f20  ebffdc6f  bl         #0x3a0e4
42f24  e2855001  add        r5, r5, #1
42f28  e1550006  cmp        r5, r6
42f2c  daffffe7  ble        #0x42ed0
42f30  e5940180  ldr        r0, [r4, #0x180]
42f34  e0400006  sub        r0, r0, r6
42f38  e5840180  str        r0, [r4, #0x180]
42f3c  e5940180  ldr        r0, [r4, #0x180]
42f40  e3500004  cmp        r0, #4
42f44  aa00000e  bge        #0x42f84
42f48  e51a0380  ldr        r0, [sl, #-0x380]
42f4c  e5840c84  str        r0, [r4, #0xc84]
42f50  e3a00005  mov        r0, #5
42f54  e5840ce8  str        r0, [r4, #0xce8]
42f58  e3a00001  mov        r0, #1
42f5c  e3a06000  mov        r6, #0
42f60  e5c40c6c  strb       r0, [r4, #0xc6c]
42f64  e5c46ce4  strb       r6, [r4, #0xce4]
42f68  e5846cf0  str        r6, [r4, #0xcf0]
42f6c  e5c46cec  strb       r6, [r4, #0xcec]
42f70  e3a02a01  mov        r2, #0x1000
42f74  e5c46cf6  strb       r6, [r4, #0xcf6]
42f78  e5842120  str        r2, [r4, #0x120]
42f7c  e5c46cfc  strb       r6, [r4, #0xcfc]
42f80  ea000059  b          #0x430ec
42f84  e3a00b02  mov        r0, #0x800
42f88  e5840120  str        r0, [r4, #0x120]
42f8c  e5d40c5c  ldrb       r0, [r4, #0xc5c]

@ pickup effects
43380  0004b3b4  strheq     fp, [r4], -r4
43384  0004b3d0  ldrdeq     fp, ip, [r4], -r0
43388  0004b3ec  andeq      fp, r4, ip, ror #7
4338c  0004b410  andeq      fp, r4, r0, lsl r4
43390  0004b424  andeq      fp, r4, r4, lsr #8
43394  0004b438  andeq      fp, r4, r8, lsr r4
43398  0004b5c4  andeq      fp, r4, r4, asr #11
4339c  0004b510  andeq      fp, r4, r0, lsl r5
433a0  0004b6a4  andeq      fp, r4, r4, lsr #13
433a4  0004b3b4  strheq     fp, [r4], -r4
433a8  0004b6a4  andeq      fp, r4, r4, lsr #13
433ac  0004b6a4  andeq      fp, r4, r4, lsr #13
433b0  0004b3b4  strheq     fp, [r4], -r4
433b4  e3a00001  mov        r0, #1
433b8  e3a03004  mov        r3, #4
433bc  e5840cf0  str        r0, [r4, #0xcf0]
433c0  e5843ce8  str        r3, [r4, #0xce8]
433c4  e51a0380  ldr        r0, [sl, #-0x380]
433c8  e5840c84  str        r0, [r4, #0xc84]
433cc  ea0000b4  b          #0x436a4
433d0  e3a00006  mov        r0, #6
433d4  e5840ce8  str        r0, [r4, #0xce8]
433d8  e3a00001  mov        r0, #1
433dc  e5c40cec  strb       r0, [r4, #0xcec]
433e0  e51a0380  ldr        r0, [sl, #-0x380]
433e4  e5840c84  str        r0, [r4, #0xc84]
433e8  ea0000ad  b          #0x436a4
433ec  e3a00007  mov        r0, #7
433f0  e5840ce8  str        r0, [r4, #0xce8]
433f4  e5940cbc  ldr        r0, [r4, #0xcbc]
433f8  e280000a  add        r0, r0, #0xa
433fc  e5840cbc  str        r0, [r4, #0xcbc]
43400  e3500064  cmp        r0, #0x64
43404  c3a00064  movgt      r0, #0x64
43408  c5840cbc  strgt      r0, [r4, #0xcbc]
4340c  ea0000a4  b          #0x436a4
43410  e3a00008  mov        r0, #8
43414  e5840ce8  str        r0, [r4, #0xce8]
43418  e3a00064  mov        r0, #0x64
4341c  e5840cbc  str        r0, [r4, #0xcbc]
43420  ea00009f  b          #0x436a4
43424  e3a00001  mov        r0, #1
43428  e5840ce8  str        r0, [r4, #0xce8]
4342c  e5940ce0  ldr        r0, [r4, #0xce0]
43430  eb0019fe  bl         #0x49c30
43434  ea00009a  b          #0x436a4
43438  e0080007  and        r0, r8, r7
4343c  e5840c88  str        r0, [r4, #0xc88]
43440  e51f0544  ldr        r0, [pc, #-0x544]
43444  e3a06000  mov        r6, #0
43448  e5846ce8  str        r6, [r4, #0xce8]
4344c  e5900000  ldr        r0, [r0]
43450  eb00a7d5  bl         #0x6d3ac
43454  e5d00020  ldrb       r0, [r0, #0x20]
43458  e3500000  cmp        r0, #0
4345c  0a000090  beq        #0x436a4
43460  e5941c88  ldr        r1, [r4, #0xc88]
43464  e3710001  cmn        r1, #1
43468  0a000025  beq        #0x43504
4346c  e5d40c6c  ldrb       r0, [r4, #0xc6c]
43470  e3500000  cmp        r0, #0
43474  1a000022  bne        #0x43504
43478  e3a05000  mov        r5, #0
4347c  e0840105  add        r0, r4, r5, lsl #2
43480  e5900c8c  ldr        r0, [r0, #0xc8c]
43484  e3700001  cmn        r0, #1
43488  11500001  cmpne      r0, r1
4348c  12855001  addne      r5, r5, #1
43490  13550004  cmpne      r5, #4
43494  bafffff8  blt        #0x4347c
43498  e3510a16  cmp        r1, #0x16000
4349c  0a000008  beq        #0x434c4
434a0  e3510a17  cmp        r1, #0x17000
434a4  0a000011  beq        #0x434f0
434a8  e3510906  cmp        r1, #0x18000
434ac  1a000014  bne        #0x43504
434b0  e3a02000  mov        r2, #0
434b4  e3a0100e  mov        r1, #0xe
434b8  e1a00004  mov        r0, r4
434bc  ebfff5ba  bl         #0x40bac
434c0  ea000061  b          #0x4364c
434c4  e3a02001  mov        r2, #1
434c8  e3a01002  mov        r1, #2
434cc  e1a00004  mov        r0, r4
434d0  ebfff5b5  bl         #0x40bac
434d4  e3a00a16  mov        r0, #0x16000
434d8  e0841105  add        r1, r4, r5, lsl #2
434dc  e5846cb0  str        r6, [r4, #0xcb0]
434e0  e5810c8c  str        r0, [r1, #0xc8c]
434e4  e3a000a0  mov        r0, #0xa0
434e8  e5810c9c  str        r0, [r1, #0xc9c]
434ec  ea000004  b          #0x43504
434f0  e3a02000  mov        r2, #0
434f4  e3a01008  mov        r1, #8
434f8  e1a00004  mov        r0, r4
434fc  ebfff5aa  bl         #0x40bac
43500  ea000064  b          #0x43698
43504  e3e01000  mvn        r1, #0
43508  e5841c88  str        r1, [r4, #0xc88]
4350c  ea000064  b          #0x436a4
43510  e3a00003  mov        r0, #3
43514  e5840ce8  str        r0, [r4, #0xce8]
43518  e0080007  and        r0, r8, r7
4351c  e5840c88  str        r0, [r4, #0xc88]
43520  e51f0624  ldr        r0, [pc, #-0x624]
43524  e5900000  ldr        r0, [r0]
43528  eb00a79f  bl         #0x6d3ac
4352c  e5d00020  ldrb       r0, [r0, #0x20]
43530  e3500000  cmp        r0, #0
43534  0a00005a  beq        #0x436a4
43538  e5941c88  ldr        r1, [r4, #0xc88]
4353c  e3710001  cmn        r1, #1
43540  0affffef  beq        #0x43504
43544  e5d40c6c  ldrb       r0, [r4, #0xc6c]
43548  e3500000  cmp        r0, #0
4354c  1affffec  bne        #0x43504
43550  e3a05000  mov        r5, #0
43554  e0840105  add        r0, r4, r5, lsl #2
43558  e5900c8c  ldr        r0, [r0, #0xc8c]
4355c  e3700001  cmn        r0, #1
43560  11500001  cmpne      r0, r1
43564  12855001  addne      r5, r5, #1
43568  13550004  cmpne      r5, #4
4356c  bafffff8  blt        #0x43554
43570  e3510a16  cmp        r1, #0x16000
43574  0a000008  beq        #0x4359c
43578  e3510a17  cmp        r1, #0x17000
4357c  0a00000b  beq        #0x435b0
43580  e3510906  cmp        r1, #0x18000
43584  1affffde  bne        #0x43504
43588  e3a02000  mov        r2, #0
4358c  e3a0100e  mov        r1, #0xe
43590  e1a00004  mov        r0, r4
43594  ebfff584  bl         #0x40bac
43598  ea00002b  b          #0x4364c
4359c  e3a02001  mov        r2, #1
435a0  e3a01002  mov        r1, #2
435a4  e1a00004  mov        r0, r4
435a8  ebfff57f  bl         #0x40bac
435ac  ea00002d  b          #0x43668
435b0  e3a02000  mov        r2, #0
435b4  e3a01008  mov        r1, #8
435b8  e1a00004  mov        r0, r4
435bc  ebfff57a  bl         #0x40bac
435c0  ea000034  b          #0x43698
435c4  e3a00002  mov        r0, #2
435c8  e5840ce8  str        r0, [r4, #0xce8]
435cc  e0080007  and        r0, r8, r7
435d0  e5840c88  str        r0, [r4, #0xc88]
435d4  e51f06d8  ldr        r0, [pc, #-0x6d8]
435d8  e5900000  ldr        r0, [r0]
435dc  eb00a772  bl         #0x6d3ac
435e0  e5d00020  ldrb       r0, [r0, #0x20]
435e4  e3500000  cmp        r0, #0
435e8  0a00002d  beq        #0x436a4
435ec  e5941c88  ldr        r1, [r4, #0xc88]
435f0  e3710001  cmn        r1, #1
435f4  0affffc2  beq        #0x43504
435f8  e5d40c6c  ldrb       r0, [r4, #0xc6c]
435fc  e3500000  cmp        r0, #0
43600  1affffbf  bne        #0x43504
43604  e3a05000  mov        r5, #0
43608  e0840105  add        r0, r4, r5, lsl #2
4360c  e5900c8c  ldr        r0, [r0, #0xc8c]
43610  e3700001  cmn        r0, #1
43614  11500001  cmpne      r0, r1
43618  12855001  addne      r5, r5, #1
4361c  13550004  cmpne      r5, #4
43620  bafffff8  blt        #0x43608
43624  e3510a16  cmp        r1, #0x16000
43628  0a00000a  beq        #0x43658
4362c  e3510a17  cmp        r1, #0x17000
43630  0a000014  beq        #0x43688
43634  e3510906  cmp        r1, #0x18000
43638  1affffb1  bne        #0x43504
4363c  e3a02000  mov        r2, #0
43640  e3a0100e  mov        r1, #0xe
43644  e1a00004  mov        r0, r4
43648  ebfff557  bl         #0x40bac
4364c  e3a00001  mov        r0, #1
43650  e5c40cf6  strb       r0, [r4, #0xcf6]
43654  eaffffaa  b          #0x43504
43658  e3a02001  mov        r2, #1
4365c  e3a01002  mov        r1, #2

@ path scoring
43760  e3a00fb1  mov        r0, #0x2c4
43764  e0800105  add        r0, r0, r5, lsl #2
43768  e08c5000  add        r5, ip, r0
4376c  e3a03001  mov        r3, #1
43770  e0636803  rsb        r6, r3, r3, lsl #16
43774  e5951000  ldr        r1, [r5]
43778  e1a02006  mov        r2, r6
4377c  e2840ea5  add        r0, r4, #0xa50
43780  ebffe86b  bl         #0x3d934
43784  e5951000  ldr        r1, [r5]
43788  e59d00a4  ldr        r0, [sp, #0xa4]
4378c  e3a03000  mov        r3, #0
43790  e3a02000  mov        r2, #0
43794  ebffe866  bl         #0x3d934
43798  e5d40b45  ldrb       r0, [r4, #0xb45]
4379c  e3500000  cmp        r0, #0
437a0  03a00001  moveq      r0, #1
437a4  05840c44  streq      r0, [r4, #0xc44]
437a8  0a00009a  beq        #0x43a18
437ac  e3a02000  mov        r2, #0
437b0  e3a01005  mov        r1, #5
437b4  e1a00004  mov        r0, r4
437b8  ebfff4fb  bl         #0x40bac
437bc  e5940664  ldr        r0, [r4, #0x664]
437c0  e3a03001  mov        r3, #1
437c4  e59012d4  ldr        r1, [r0, #0x2d4]
437c8  e2805fb5  add        r5, r0, #0x2d4
437cc  e2840ea5  add        r0, r4, #0xa50
437d0  e1a02006  mov        r2, r6
437d4  ebffe856  bl         #0x3d934
437d8  e5951000  ldr        r1, [r5]
437dc  e59d00a4  ldr        r0, [sp, #0xa4]
437e0  e3a03000  mov        r3, #0
437e4  e3a02000  mov        r2, #0
437e8  ebffe851  bl         #0x3d934
437ec  e5940664  ldr        r0, [r4, #0x664]
437f0  e5941b4c  ldr        r1, [r4, #0xb4c]
437f4  e5942b50  ldr        r2, [r4, #0xb50]
437f8  ebffdce1  bl         #0x3ab84
437fc  e5940c44  ldr        r0, [r4, #0xc44]
43800  e2800001  add        r0, r0, #1
43804  e5840c44  str        r0, [r4, #0xc44]
43808  e5941c48  ldr        r1, [r4, #0xc48]
4380c  e1500001  cmp        r0, r1
43810  85840c48  strhi      r0, [r4, #0xc48]
43814  e3a00001  mov        r0, #1
43818  e5c40c5d  strb       r0, [r4, #0xc5d]
4381c  e3a00a01  mov        r0, #0x1000
43820  e5840c60  str        r0, [r4, #0xc60]
43824  e59d10a0  ldr        r1, [sp, #0xa0]
43828  e3a00000  mov        r0, #0
4382c  e5810000  str        r0, [r1]
43830  ea000078  b          #0x43a18
43834  e5941664  ldr        r1, [r4, #0x664]
43838  e3a02000  mov        r2, #0
4383c  e58d205c  str        r2, [sp, #0x5c]
43840  e5942014  ldr        r2, [r4, #0x14]
43844  e2840014  add        r0, r4, #0x14
43848  e3520000  cmp        r2, #0
4384c  a5903008  ldrge      r3, [r0, #8]
43850  a3530000  cmpge      r3, #0
43854  ba000004  blt        #0x4386c
43858  e591c00c  ldr        ip, [r1, #0xc]
4385c  e152060c  cmp        r2, ip, lsl #12
43860  b5911014  ldrlt      r1, [r1, #0x14]
43864  b1530601  cmplt      r3, r1, lsl #12
43868  ba000001  blt        #0x43874
4386c  e3a00000  mov        r0, #0
43870  ea000010  b          #0x438b8
43874  e5900004  ldr        r0, [r0, #4]
43878  e1b00000  movs       r0, r0
4387c  42400001  submi      r0, r0, #1
43880  e1a00640  asr        r0, r0, #0xc
43884  42800001  addmi      r0, r0, #1
43888  e3500000  cmp        r0, #0
4388c  b3a00000  movlt      r0, #0
43890  e1b02002  movs       r2, r2
43894  42422001  submi      r2, r2, #1
43898  e1a02642  asr        r2, r2, #0xc
4389c  42822001  addmi      r2, r2, #1
438a0  e1b03003  movs       r3, r3
438a4  42433001  submi      r3, r3, #1
438a8  e1a03643  asr        r3, r3, #0xc
438ac  42833001  addmi      r3, r3, #1
438b0  e0203091  mla        r0, r1, r0, r3
438b4  e020209c  mla        r0, ip, r0, r2
438b8  e5840b4c  str        r0, [r4, #0xb4c]
438bc  e3e00000  mvn        r0, #0
438c0  e5840b50  str        r0, [r4, #0xb50]
438c4  e2840ea5  add        r0, r4, #0xa50
438c8  ebffe79d  bl         #0x3d744
438cc  e5940c44  ldr        r0, [r4, #0xc44]
438d0  e5840b38  str        r0, [r4, #0xb38]
438d4  e5940664  ldr        r0, [r4, #0x664]
438d8  e3a01fb1  mov        r1, #0x2c4
438dc  e0811105  add        r1, r1, r5, lsl #2
438e0  e0805001  add        r5, r0, r1
438e4  e3a03001  mov        r3, #1
438e8  e5951000  ldr        r1, [r5]
438ec  e0632803  rsb        r2, r3, r3, lsl #16
438f0  e2840ea5  add        r0, r4, #0xa50
438f4  ebffe80e  bl         #0x3d934
438f8  e5951000  ldr        r1, [r5]
438fc  e59d00a4  ldr        r0, [sp, #0xa4]
43900  e3a03000  mov        r3, #0
43904  e3a02000  mov        r2, #0
43908  ebffe809  bl         #0x3d934
4390c  e3a00001  mov        r0, #1
43910  e5c40b45  strb       r0, [r4, #0xb45]
43914  e5c40b44  strb       r0, [r4, #0xb44]
43918  ea00003e  b          #0x43a18
4391c  e3180602  tst        r8, #0x200000
43920  0a00002b  beq        #0x439d4
43924  e3a02001  mov        r2, #1
43928  e3a01006  mov        r1, #6
4392c  e1a00004  mov        r0, r4
43930  ebfff49d  bl         #0x40bac
43934  e5940664  ldr        r0, [r4, #0x664]
43938  e3a01fb1  mov        r1, #0x2c4
4393c  e0811105  add        r1, r1, r5, lsl #2
43940  e0805001  add        r5, r0, r1
43944  e5d40b44  ldrb       r0, [r4, #0xb44]
43948  e3500000  cmp        r0, #0
4394c  0a00000a  beq        #0x4397c
43950  e5951000  ldr        r1, [r5]
43954  e59d00a4  ldr        r0, [sp, #0xa4]
43958  e3a03000  mov        r3, #0
4395c  e3a02000  mov        r2, #0
43960  ebffe7f3  bl         #0x3d934
43964  e3a03001  mov        r3, #1
43968  e5951000  ldr        r1, [r5]
4396c  e0632803  rsb        r2, r3, r3, lsl #16
43970  e2840ea5  add        r0, r4, #0xa50
43974  ebffe7ee  bl         #0x3d934
43978  ea000026  b          #0x43a18
4397c  e3e00000  mvn        r0, #0
43980  e5840b4c  str        r0, [r4, #0xb4c]
43984  e5840b50  str        r0, [r4, #0xb50]
43988  e2840ea5  add        r0, r4, #0xa50
4398c  ebffe76c  bl         #0x3d744
43990  e5940c44  ldr        r0, [r4, #0xc44]
43994  e5840b38  str        r0, [r4, #0xb38]
43998  e3a03001  mov        r3, #1
4399c  e5951000  ldr        r1, [r5]
439a0  e0632803  rsb        r2, r3, r3, lsl #16
439a4  e2840ea5  add        r0, r4, #0xa50
439a8  ebffe7e1  bl         #0x3d934
439ac  e5951000  ldr        r1, [r5]
439b0  e59d00a4  ldr        r0, [sp, #0xa4]
439b4  e3a03000  mov        r3, #0
439b8  e3a02000  mov        r2, #0
439bc  ebffe7dc  bl         #0x3d934
439c0  e3a00001  mov        r0, #1
439c4  e5c40b44  strb       r0, [r4, #0xb44]
439c8  e3a00000  mov        r0, #0
439cc  e5c40b45  strb       r0, [r4, #0xb45]
439d0  ea000010  b          #0x43a18
439d4  e5d40b44  ldrb       r0, [r4, #0xb44]
439d8  e3500000  cmp        r0, #0
439dc  0a00000d  beq        #0x43a18
439e0  e3a02001  mov        r2, #1
439e4  e3a01006  mov        r1, #6
439e8  e1a00004  mov        r0, r4
439ec  ebfff46e  bl         #0x40bac
439f0  e3a00001  mov        r0, #1
439f4  e5840c44  str        r0, [r4, #0xc44]

@ spawn
44130  e59f1668  ldr        r1, [pc, #0x668]
44134  e2845014  add        r5, r4, #0x14
44138  e0810200  add        r0, r1, r0, lsl #4
4413c  e0880000  add        r0, r8, r0
44140  e890004e  ldm        r0, {r1, r2, r3, r6}
44144  e2847034  add        r7, r4, #0x34
44148  e885004e  stm        r5, {r1, r2, r3, r6}
4414c  e59f2650  ldr        r2, [pc, #0x650]
44150  e5d41c5c  ldrb       r1, [r4, #0xc5c]
44154  e5940664  ldr        r0, [r4, #0x664]
44158  e0821101  add        r1, r2, r1, lsl #2
4415c  e7901001  ldr        r1, [r0, r1]
44160  e2800a11  add        r0, r0, #0x11000
44164  e5841008  str        r1, [r4, #8]
44168  e5900b4c  ldr        r0, [r0, #0xb4c]
4416c  e3110080  tst        r1, #0x80
44170  e3a02004  mov        r2, #4
44174  e284608c  add        r6, r4, #0x8c
44178  0a000002  beq        #0x44188
4417c  e3500003  cmp        r0, #3
44180  15842008  strne      r2, [r4, #8]
44184  ea000002  b          #0x44194
44188  e3500003  cmp        r0, #3
4418c  03a00081  moveq      r0, #0x81
44190  05840008  streq      r0, [r4, #8]
44194  e5940008  ldr        r0, [r4, #8]
44198  e584000c  str        r0, [r4, #0xc]
4419c  e5840010  str        r0, [r4, #0x10]
441a0  e594016c  ldr        r0, [r4, #0x16c]
441a4  e59f15fc  ldr        r1, [pc, #0x5fc]
441a8  eb00a629  bl         #0x6da54
441ac  e5940170  ldr        r0, [r4, #0x170]
441b0  e3a01c1e  mov        r1, #0x1e00
441b4  eb00a626  bl         #0x6da54
441b8  e594017c  ldr        r0, [r4, #0x17c]
441bc  e3a01c16  mov        r1, #0x1600
441c0  eb00a623  bl         #0x6da54
441c4  e5941008  ldr        r1, [r4, #8]
441c8  e1a00004  mov        r0, r4
441cc  ebfff73d  bl         #0x41ec8
441d0  e5c4b164  strb       fp, [r4, #0x164]
441d4  e584b168  str        fp, [r4, #0x168]
441d8  e897000f  ldm        r7, {r0, r1, r2, r3}
441dc  e886000f  stm        r6, {r0, r1, r2, r3}
441e0  e5849004  str        sb, [r4, #4]
441e4  e5d41c5c  ldrb       r1, [r4, #0xc5c]
441e8  e5940664  ldr        r0, [r4, #0x664]
441ec  ebffd8d7  bl         #0x3a550
441f0  e2842014  add        r2, r4, #0x14
441f4  e2841024  add        r1, r4, #0x24
441f8  e1a00008  mov        r0, r8
441fc  ebffc65f  bl         #0x35b80
44200  e895040e  ldm        r5, {r1, r2, r3, sl}
44204  e2840f53  add        r0, r4, #0x14c
44208  e880040e  stm        r0, {r1, r2, r3, sl}
4420c  e284006c  add        r0, r4, #0x6c
44210  e895040e  ldm        r5, {r1, r2, r3, sl}
44214  e880040e  stm        r0, {r1, r2, r3, sl}
44218  e284107c  add        r1, r4, #0x7c
4421c  e1a00008  mov        r0, r8
44220  e284206c  add        r2, r4, #0x6c
44224  ebffc655  bl         #0x35b80
44228  e897000f  ldm        r7, {r0, r1, r2, r3}
4422c  e886000f  stm        r6, {r0, r1, r2, r3}
44230  e28420d4  add        r2, r4, #0xd4
44234  e5943008  ldr        r3, [r4, #8]
44238  e58d3000  str        r3, [sp]
4423c  e5940664  ldr        r0, [r4, #0x664]
44240  e2843014  add        r3, r4, #0x14
44244  e28410c4  add        r1, r4, #0xc4
44248  ebffd3e7  bl         #0x391ec
4424c  e5942014  ldr        r2, [r4, #0x14]
44250  e59430c4  ldr        r3, [r4, #0xc4]
44254  e3a0a901  mov        sl, #0x4000
44258  e0822003  add        r2, r2, r3
4425c  e5842014  str        r2, [r4, #0x14]
44260  e59430c8  ldr        r3, [r4, #0xc8]

@ seeker collision
45298  e3a01001  mov        r1, #1
4529c  e1a00004  mov        r0, r4
452a0  ebfff4ea  bl         #0x42650
452a4  e5940180  ldr        r0, [r4, #0x180]
452a8  e3500004  cmp        r0, #4
452ac  ca00000e  bgt        #0x452ec
452b0  e3550000  cmp        r5, #0
452b4  0a000003  beq        #0x452c8
452b8  e5d42c5c  ldrb       r2, [r4, #0xc5c]
452bc  e3a01004  mov        r1, #4
452c0  e1a00005  mov        r0, r5
452c4  ebffff25  bl         #0x44f60
452c8  e1a00004  mov        r0, r4
452cc  ebfff4d0  bl         #0x42614
452d0  e28dd044  add        sp, sp, #0x44
452d4  e8bd8ff0  pop        {r4, r5, r6, r7, r8, sb, sl, fp, pc}
452d8  e5d42c5c  ldrb       r2, [r4, #0xc5c]
452dc  e5941180  ldr        r1, [r4, #0x180]
452e0  e1a00005  mov        r0, r5
452e4  ebffff1d  bl         #0x44f60
452e8  eafffff6  b          #0x452c8
452ec  e28d0028  add        r0, sp, #0x28
452f0  eb00a88b  bl         #0x6f524
452f4  e28d0018  add        r0, sp, #0x18
452f8  eb00a889  bl         #0x6f524
452fc  e28d0008  add        r0, sp, #8
45300  eb00a887  bl         #0x6f524
45304  e5940008  ldr        r0, [r4, #8]
45308  e3550000  cmp        r5, #0
4530c  e3a08000  mov        r8, #0
45310  e3a06000  mov        r6, #0
45314  e3a09000  mov        sb, #0
45318  e3a07000  mov        r7, #0
4531c  e284a014  add        sl, r4, #0x14
45320  e58d0004  str        r0, [sp, #4]
45324  0a000032  beq        #0x453f4
45328  e28d6028  add        r6, sp, #0x28
4532c  e59d1004  ldr        r1, [sp, #4]
45330  e3a03001  mov        r3, #1
45334  e3a02001  mov        r2, #1
45338  e1a00004  mov        r0, r4
4533c  ebffff33  bl         #0x45010
45340  e58d0004  str        r0, [sp, #4]
45344  e58d0000  str        r0, [sp]
45348  e5940664  ldr        r0, [r4, #0x664]
4534c  e2843014  add        r3, r4, #0x14
45350  e28d2008  add        r2, sp, #8
45354  e28d1018  add        r1, sp, #0x18
45358  ebffcfa3  bl         #0x391ec
4535c  e89a000f  ldm        sl, {r0, r1, r2, r3}
