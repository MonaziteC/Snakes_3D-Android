#!/usr/bin/env python3
"""Repair selected JADX type/variable artifacts against accepted 13c7806 DEX.
The original JADX output is an oracle aid, not original Git source.
"""
from pathlib import Path
import argparse, difflib
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('root',type=Path);p.add_argument('--apply',action='store_true')
a=p.parse_args()
root=a.root
pkg=Path('io/monazite/snakes')
def patch(file, replacements):
 p=root/pkg/file
 old=p.read_text(); s=old
 for x,y in replacements:
  assert s.count(x)==1, (file,x)
  s=s.replace(x,y,1)
 if a.apply:p.write_text(s)
 else:print(''.join(difflib.unified_diff(old.splitlines(True),s.splitlines(True),'a/'+str(pkg/file),'b/'+str(pkg/file))),end='')
patch('BoardGeometry.java',[
 ('(((1073741824 / ((i2 * 25739) >> 12)) * (i << 13)) >> 18)',
  '(((long)(1073741824 / ((i2 * 25739) >> 12)) * (i << 13)) >> 18)'),
 ('this.step = r3 * ((-i5) / i2) * 0.0015339808f;',
  'this.step = (i3 == 1 ? 1 : -1) * ((-i5) / i2) * 0.0015339808f;')])
patch('OriginalClockPlacement.java',[
 ('return ((int) Math.floor(f / 22.0f)) >= 1 ? r0 * SOURCE_SIZE : Math.max(1, (int) Math.floor(f));',
  'int scale = (int) Math.floor(f / 22.0f);\n        return scale >= 1 ? scale * SOURCE_SIZE : Math.max(1, (int) Math.floor(f));')])
patch('OriginalSnakeRingStations.java',[
 ('return (Math.max(0.0f, Math.min(1.0f, f)) - (((int) (4.0f * r2)) * RECORD_PHASE)) + VISIBLE_INTERVAL;',
  'float phase = Math.max(0.0f, Math.min(1.0f, f));\n        return (phase - (((int) (4.0f * phase)) * RECORD_PHASE)) + VISIBLE_INTERVAL;')])
patch('OriginalTerrainMatrices.java',[
 ('(((1073741824 / OriginalCameraTarget.mul(r9, 25739)) * (state.width << 13)) >> 18)',
  '(((long)(1073741824 / OriginalCameraTarget.mul(z ? -512 : iMax, 25739)) * (state.width << 13)) >> 18)'),
 ('((state.bend * 2097152) >> 18)', '((state.bend * 2097152L) >> 18)')])
patch('OriginalDeathFlow.java',[
 ('this.finished = this.fade > 0 ? IDLE : true;', 'this.finished = this.fade <= 0;')])
patch('RuntimeCamera.java',[
 ('return r0.pose().x() / 4096.0f;', 'return game.nativeOpeningBody().pose().x() / 4096.0f;'),
 ('return r0.pose().z() / 4096.0f;', 'return game.nativeOpeningBody().pose().z() / 4096.0f;'),
 ('int[] iArrCompose = (this.curvedView != null || this.renderYawActive) ? OriginalView.compose(this.curvedView != null ? this.curvedView : this.renderYawActive ? OriginalView.view108(this.chain.camera.view, this.renderYaw) : OriginalView.view108(this.chain.camera.view), this.chain.matrixC8) : this.chain.final48;',
  'int[] v = this.curvedView != null ? this.curvedView : this.renderYawActive ? OriginalView.view108(this.chain.camera.view, this.renderYaw) : OriginalView.view108(this.chain.camera.view);\n        int[] iArrCompose = (this.curvedView != null || this.renderYawActive) ? OriginalView.compose(v, this.chain.matrixC8) : this.chain.final48;'),
 ('(r3[r16] / f5) / 96.0f;', '(v[i + 8] / f5) / 96.0f;'),
 ('* r3[(i5 * 4) + i]) / 8192.0f;', '* v[(i5 * 4) + i]) / 8192.0f;')])
patch('SisMenu.java',[
 ('public void activate(int[] iArr, int i) throws IllegalStateException, IOException {',
  'public void activate(int[] iArr, int i) {'),
 ('for (final int i2 = 0; i2 < this.list.length; i2++) {\n            this.commands[i2]',
  'for (int i2 = 0; i2 < this.list.length; i2++) {\n            final int index = i2;\n            this.commands[i2]'),
 ('public void run() throws IllegalStateException, IOException {\n                    SisMenu.this.activate(iArr, i2);',
  'public void run() {\n                    SisMenu.this.activate(iArr, index);')])
file=root/pkg/'SisVectorLogo.java'
s=file.read_text()
start=s.index('    /* JADX WARN')
end=s.rindex('\n}')
patch('SisVectorLogo.java',[(s[start:end],'''    static android.graphics.Picture read(String name) {
        switch (name) {
            case "mainlogo": return SisVectorMenuFrames.frame(0);
            case "mastlogo": return SisVectorMenuFrames.frame(1);
            case "splashn": return SisVectorMenuFrames.frame(2);
            default: throw new IllegalArgumentException(name);
        }
    }''')])
patch('TouchProbe.java',[
 ('this.hud.getLocationOnScreen(new int[2]);', 'int[] r3 = new int[2];\n        this.hud.getLocationOnScreen(r3);')])
