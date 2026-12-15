#!/usr/bin/env python3
"""Apply verified shared terrain falloff to the accepted-13c reference renderer.
Only the terrain generation lifetime and three terrain colour emission paths
are changed; no original camera, draw range, topology, HUD, actor or FX edits.
"""
from pathlib import Path
import argparse,difflib
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('scene',type=Path)
p.add_argument('--apply',action='store_true')
a=p.parse_args()
original=a.scene.read_text()
s=original
def rep(old,new):
 global s
 if s.count(old)!=1: raise SystemExit('Non-unique renderer anchor: '+old[:190])
 s=s.replace(old,new)
rep('    private float terrainFadeRow;','''    private float terrainFadeRow;
    private boolean terrainEdgeFade;
    private float terrainEdgeMinX, terrainEdgeMaxX, terrainEdgeMinZ, terrainEdgeMaxZ;
    private float terrainEdgeCellX, terrainEdgeCellZ, terrainEdgeInvRow;

    private void beginSharedTerrainFade(Game g, int radius, int hx, int hz, float row) {
        terrainEdgeFade = host.screen == Main.PLAY && !selectionPreview && !g.training && original != null;
        if (!terrainEdgeFade) return;
        int lo=-radius, hi=radius;
        if(original.terrain.mode==2) {
            lo=Math.max(lo,-(g.n/2)); hi=Math.min(hi,(g.n-1)/2);
        }
        boolean clipX=boundedBoard()||curve.curved()||g.edgeMode();
        boolean clipZ=boundedBoard()||g.edgeMode();
        float rimZ=g.dirs==6?BoardGeometry.halfWorld(BoardGeometry.HEX_RIM[5])/row:.5f;
        terrainEdgeMinX=(clipX?Math.max(lo,-hx):lo)-.5f;
        terrainEdgeMaxX=(clipX?Math.min(hi,g.n-1-hx):hi)+.5f;
        terrainEdgeMinZ=(clipZ?Math.max(lo,-hz):lo)-rimZ;
        terrainEdgeMaxZ=(clipZ?Math.min(hi,g.n-1-hz):hi)+rimZ;
        terrainEdgeInvRow=1f/row;
    }

    private void setSharedTerrainCell(float x,float z,int dx,int dz,float row) {
        if (terrainEdgeFade) {
            terrainEdgeCellX=x-dx;
            terrainEdgeCellZ=z-dz*row;
        }
    }

    private float terrainEdgeLight(float x,float z) {
        x-=terrainEdgeCellX;
        z=(z-terrainEdgeCellZ)*terrainEdgeInvRow;
        float room=Math.min(Math.min(x-terrainEdgeMinX,terrainEdgeMaxX-x),
                            Math.min(z-terrainEdgeMinZ,terrainEdgeMaxZ-z));
        float t=Math.max(0f,Math.min(1f,room/3f));
        return t*t*(3f-2f*t);
    }''')
rep('''        if (this.terrainFadeRadius > 0.0f) {
            f4 *= SisPresentationMath.fade(f, f3, this.terrainFadeRow, this.terrainFadeRadius);
        }''','''        if (this.terrainEdgeFade) {
            f4 *= terrainEdgeLight(f,f3);
        } else if (this.terrainFadeRadius > 0.0f) {
            f4 *= SisPresentationMath.fade(f, f3, this.terrainFadeRow, this.terrainFadeRadius);
        }''')
rep('float fFade = SisPresentationMath.fade(f, f3, this.terrainFadeRow, this.terrainFadeRadius) * 0.53333336f;',
    'float fFade = (terrainEdgeFade ? terrainEdgeLight(f,f3) : SisPresentationMath.fade(f, f3, this.terrainFadeRow, this.terrainFadeRadius)) * 0.53333336f;')
rep('float fFade = this.terrainFadeRadius > 0.0f ? SisPresentationMath.fade(fHalfWorld, fHalfWorld2, this.terrainFadeRow, this.terrainFadeRadius) : 1.0f;',
    '''float fFade = terrainEdgeFade ? terrainEdgeLight(fHalfWorld,fHalfWorld2)
                    : this.terrainFadeRadius > 0.0f ? SisPresentationMath.fade(fHalfWorld, fHalfWorld2, this.terrainFadeRow, this.terrainFadeRadius) : 1.0f;''')
rep('''            case 2854: {
                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;''','''            case 2854: {
                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;
                // Accepted renderer: radius r15, chart hx/r12 and hz/r11, row r10.
                ((io.monazite.snakes.Scene)o[13]).beginSharedTerrainFade(((io.monazite.snakes.Game)o[0]),
                    (int)n[15],(int)n[12],(int)n[11],Float.intBitsToFloat((int)n[10]));''')
rep('''            case 3488: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[33]))); o[2]=null;
                n[20]=(int)(n[4]);''','''            case 3488: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[33]))); o[2]=null;
                // Chart offsets still in r3/r4 before the tile type reuses r4.
                ((io.monazite.snakes.Scene)o[13]).setSharedTerrainCell(
                    Float.intBitsToFloat((int)n[7]),Float.intBitsToFloat((int)n[2]),
                    (int)n[3],(int)n[4],Float.intBitsToFloat((int)n[10]));
                n[20]=(int)(n[4]);''')
rep('''                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;
                pc2=4364; continue;''',
    '''                ((io.monazite.snakes.Scene)o[13]).terrainEdgeFade=false;
                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;
                pc2=4364; continue;''')
rep('''    private void render(Game g, SceneFramePerfProbe probe) {
        SceneDexRegs state''','''    private void render(Game g, SceneFramePerfProbe probe) {
        terrainEdgeFade=false;
        try {
            renderRecovered(g,probe);
        } finally {
            terrainEdgeFade=false;
        }
    }
    private void renderRecovered(Game g, SceneFramePerfProbe probe) {
        SceneDexRegs state''')
if a.apply:a.scene.write_text(s)
else:print(''.join(difflib.unified_diff(original.splitlines(True),s.splitlines(True),'a/sources/io/monazite/snakes/Scene.java','b/sources/io/monazite/snakes/Scene.java')),end='')
