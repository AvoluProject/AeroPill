package dev.duofold.motion;
public final class FoldModel {
 private FoldModel(){}
 public static final class State {
  public final float scaleX,scaleY,offsetX,offsetY;
  private State(float sx,float sy,float ox,float oy){scaleX=sx;scaleY=sy;offsetX=ox;offsetY=oy;}
 }
 public static State atTransform(float sx,float sy,float ox,float oy){
  sx=clampRange(sx,.25f,1f); sy=clampRange(sy,.25f,1f);
  ox=clampRange(ox,0f,1f-sx); oy=clampRange(oy,0f,1f-sy);
  return new State(sx,sy,ox,oy);
 }
 public static float[] sourceAt(float x,float y,State s){return new float[]{(x-s.offsetX)/s.scaleX,(y-s.offsetY)/s.scaleY};}
 public static boolean contains(float x,float y,State s){return x>=s.offsetX&&x<=s.offsetX+s.scaleX&&y>=s.offsetY&&y<=s.offsetY+s.scaleY;}
 public static float clamp(float v){return Math.max(0f,Math.min(1f,v));}
 private static float clampRange(float v,float min,float max){return Float.isFinite(v)?Math.max(min,Math.min(max,v)):min;}
}
