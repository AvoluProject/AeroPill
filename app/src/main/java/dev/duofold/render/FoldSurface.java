package dev.duofold.render;
import android.hardware.HardwareBuffer;
import android.view.Display;
import android.view.SurfaceControl;
import dev.duofold.motion.FoldModel;
public interface FoldSurface {
 interface Listener {void onReady(int width,int height);void onFirstFrame();void onError(String message);}
 void setTransform(float scaleX,float scaleY,float offsetX,float offsetY);
 void queueBuffer(HardwareBuffer buffer);
 FoldModel.State inputState();
 void releaseResources();
 void onPause();
 int getWidth(); int getHeight(); Display getDisplay(); SurfaceControl getSurfaceControl(); void setAlpha(float alpha);
}
