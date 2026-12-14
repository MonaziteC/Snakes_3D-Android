package io.monazite.snakes;

final class TouchControlsTest {
  public static void main(String[] args){
    TouchControls c=new TouchControls();
    int key=TouchControls.keyOwner(19);
    assert c.press(key,TouchControls.Action.BOOST);
    assert c.press(7,TouchControls.Action.LOOK_LEFT);
    assert c.speed()==TouchControls.Action.BOOST && c.look()==TouchControls.Action.LOOK_LEFT;
    assert !c.press(7,TouchControls.Action.LOOK_RIGHT);
    assert c.press(8,TouchControls.Action.LOOK_RIGHT);
    assert c.look()==TouchControls.Action.LOOK_RIGHT;
    assert c.release(8)&&c.look()==TouchControls.Action.LOOK_LEFT;
    c.releaseTouch();
    assert c.look()==null && c.speed()==TouchControls.Action.BOOST;
    assert c.press(2,TouchControls.Action.SLOW) && c.speed()==TouchControls.Action.BOOST;
    assert c.release(2)&&c.speed()==TouchControls.Action.BOOST;
    assert c.press(3,TouchControls.Action.HARD);
    assert c.turnStep(4)==1&&c.turnStep(6)==2;
    TouchControls.Action whileHeld=c.snapshotTurn(TouchControls.Action.LEFT,6,false);
    assert c.release(3)&&c.turnStep(6)==1;
    assert whileHeld==TouchControls.Action.HARD_LEFT;
    TouchControls.Action beforeHard=c.snapshotTurn(TouchControls.Action.RIGHT,6,false);
    assert c.press(3,TouchControls.Action.HARD);
    assert beforeHard==TouchControls.Action.RIGHT;
    assert c.snapshotTurn(TouchControls.Action.RIGHT,4,true)==TouchControls.Action.RIGHT;
    assert c.snapshotTurn(TouchControls.Action.RIGHT,6,true)==TouchControls.Action.HARD_RIGHT;
    assert TouchControls.nextCameraSelection(0)==2&&TouchControls.nextCameraSelection(6)==3;
    assert TouchControls.nextCameraSelection(7)==4&&TouchControls.nextCameraSelection(10)==1;
    c.clear(); assert c.speed()==null&&c.look()==null;
    for(int n:new int[]{4,6}){
      assert TouchControls.worldHeading(0,+1,0,n)==n-1;
      assert TouchControls.worldHeading(0,+1,1,n)==1;
      assert TouchControls.worldHeading(0,-1,0,n)==1;
      assert TouchControls.worldHeading(0,-1,1,n)==n-1;
    }
    assert TouchControls.gesture(50,55,360,800,692,4,false)==TouchControls.Action.LOOK_LEFT;
    assert TouchControls.gesture(310,55,360,800,692,4,false)==TouchControls.Action.LOOK_RIGHT;
    assert TouchControls.gesture(180,55,360,800,692,4,false)==TouchControls.Action.CAMERA;
    assert TouchControls.gesture(50,240,360,800,692,4,false)==TouchControls.Action.LEFT;
    assert TouchControls.gesture(310,240,360,800,692,4,false)==TouchControls.Action.RIGHT;
    assert TouchControls.gesture(180,240,360,800,692,6,false)==TouchControls.Action.HARD;
    assert TouchControls.gesture(180,240,360,800,692,4,true)==TouchControls.Action.START;
    assert TouchControls.gesture(36,580,360,800,692,4,false)==TouchControls.Action.SLOW;
    assert TouchControls.gesture(324,580,360,800,692,4,false)==TouchControls.Action.BOOST;
    assert TouchControls.gesture(180,580,360,800,692,4,false)==TouchControls.Action.ACTIVATE;
    // At this portrait size y=540 is outside the fitted raster (~514) but
    // still within the steering band, and the status HUD starts at y=692.
    assert TouchControls.gesture(45,540,360,800,692,4,false)==TouchControls.Action.LEFT;
    assert TouchControls.gesture(315,540,360,800,692,4,false)==TouchControls.Action.RIGHT;
    assert TouchControls.gesture(310,730,360,800,692,4,false)==null;
    float[] x={2,2,2,10},y={1,5,9,5};
    assert TouchControls.moveFocus(x,y,0,0,1)==1;
    assert TouchControls.moveFocus(x,y,1,0,-1)==0;
    assert TouchControls.moveFocus(x,y,1,1,0)==3;
    assert TouchControls.moveFocus(x,y,3,-1,0)==1;
    assert TouchControls.moveFocus(x,y,2,0,1)==2;
  }
}
