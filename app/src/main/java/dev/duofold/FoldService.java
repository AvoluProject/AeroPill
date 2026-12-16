package dev.duofold;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.*;import android.content.*;import android.content.res.Configuration;import android.graphics.PixelFormat;
import android.hardware.HardwareBuffer;import android.os.*;import android.view.*;import android.view.accessibility.AccessibilityEvent;import android.widget.Toast;
import dev.duofold.bridge.*;import dev.duofold.motion.FoldModel;import dev.duofold.render.*;
import java.util.concurrent.*;import java.util.concurrent.atomic.AtomicInteger;

public final class FoldService extends AccessibilityService {
 private static volatile FoldService instance; public static FoldService current(){return instance;}
 private final Handler main=new Handler(Looper.getMainLooper()); private final ExecutorService io=Executors.newSingleThreadExecutor(),touches=Executors.newSingleThreadExecutor();
 private final AtomicInteger queued=new AtomicInteger(); private BridgeClient client; private FoldSurface view; private WindowManager wm;
 private boolean active,ready,discard; private volatile int generation; private long lastFrame,started,trialEnd,frames;
 private String status="Ready";
 private final BroadcastReceiver screenOff=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){stopSession("Screen off; original display restored");}};
 @Override protected void onServiceConnected(){instance=this;wm=getSystemService(WindowManager.class);client=BridgeClient.get(this);client.connect();
  if(Build.VERSION.SDK_INT>=33)registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF),Context.RECEIVER_NOT_EXPORTED);else registerReceiver(screenOff,new IntentFilter(Intent.ACTION_SCREEN_OFF));}
 public boolean isActive(){return active;} public String status(){return status;} public long frames(){return frames;}
 public void updateTransform(float sx,float sy,float ox,float oy){if(view!=null)view.setTransform(sx,sy,ox,oy);}
 private float[] profile(){android.content.SharedPreferences p=getSharedPreferences("shift",0);String k=getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE?"l_":"p_";
  float sx=p.getFloat(k+"sx",.72f),sy=p.getFloat(k+"sy",.86f);return new float[]{sx,sy,p.getFloat(k+"ox",1-sx),p.getFloat(k+"oy",.04f)};}
 public void startSession(boolean trial){if(active){stopSession("Stopped");return;}
  if(Build.VERSION.SDK_INT<34){status="Android 14+ required for interactive touch mapping";Toast.makeText(this,status,Toast.LENGTH_LONG).show();return;}
  if(client==null||client.service()==null){status="Connect and authorize Shizuku first";Toast.makeText(this,status,Toast.LENGTH_LONG).show();return;}
  if(getSystemService(android.view.accessibility.AccessibilityManager.class).isTouchExplorationEnabled()){status="Turn off TalkBack touch exploration first";Toast.makeText(this,status,Toast.LENGTH_LONG).show();return;}
  active=true;ready=false;generation++;frames=0;started=SystemClock.uptimeMillis();trialEnd=trial?started+10000:0;status="Preparing display";
  try{addOverlay();showNotification();main.post(watchdog);}catch(Exception e){stopSession("Start failed: "+e.getMessage());}}
 private void addOverlay(){final int session=generation;FoldSurface.Listener l=new FoldSurface.Listener(){
  public void onReady(int w,int h){if(active&&session==generation)beginCapture(w,h);}
  public void onFirstFrame(){if(active&&session==generation&&!ready){ready=true;setIntercept(true);if(view!=null)view.setAlpha(1f);status="Active · touch mapping enabled";}}
  public void onError(String m){if(session==generation)stopSession(m);}
 };
  view=new FoldView(this,l);float[] t=profile();view.setTransform(t[0],t[1],t[2],t[3]);
  int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,flags,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.TOP|Gravity.START;lp.setTitle("AeroShift display transform");
  if(Build.VERSION.SDK_INT>=30){lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;lp.setFitInsetsTypes(0);}
  view.setAlpha(0f);wm.addView((View)view,lp);
 }
 private void beginCapture(int w,int h){if(!active||view==null)return;setIntercept(false);ready=false;started=SystemClock.uptimeMillis();lastFrame=0;
  SurfaceControl exclude=view.getSurfaceControl();if(exclude==null||!exclude.isValid()){stopSession("Cannot isolate display overlay");return;}
  Bundle opts=new Bundle();opts.putParcelable("exclude",exclude);opts.putInt("width",w);opts.putInt("height",h);opts.putInt("fps",60);opts.putInt("displayWidth",view.getWidth());opts.putInt("displayHeight",view.getHeight());final int session=generation;
  io.execute(()->{try{IFoldBridge b=client.service();if(b==null||session!=generation)return;b.start(opts,new ICaptureListener.Stub(){
   public void onFrame(long seq,long ts){main.post(()->{if(active&&session==generation){lastFrame=SystemClock.uptimeMillis();frames=seq;}});}
   public void onBuffer(HardwareBuffer buffer,long seq,long ts){if(active&&session==generation&&view!=null)view.queueBuffer(buffer);else buffer.close();}
   public void onError(String m){main.post(()->{if(session==generation)stopSession(m);});}
  });}catch(Exception e){main.post(()->{if(session==generation)stopSession("Capture failed: "+e.getMessage());});}});
 }
 private final Runnable watchdog=new Runnable(){public void run(){if(!active)return;long now=SystemClock.uptimeMillis();
  if(trialEnd>0&&now>=trialEnd){stopSession("Preview ended; display restored");return;}
  if((lastFrame>0&&now-lastFrame>1800)||(lastFrame==0&&now-started>6000)){stopSession("Capture timeout; display restored");return;}
  IFoldBridge b=client==null?null:client.service();if(b==null){stopSession("Shizuku disconnected; display restored");return;}
  io.execute(()->{try{b.heartbeat();}catch(Exception e){main.post(()->stopSession("Capture bridge lost"));}});main.postDelayed(this,500);
 }};
 @Override public void onMotionEvent(MotionEvent e){if(!active||!ready||view==null)return;if(e.getPointerCount()>=3){stopSession("Three-finger emergency stop");return;}
  if(e.getActionMasked()==MotionEvent.ACTION_DOWN)discard=false;int n=e.getPointerCount();MotionEvent.PointerProperties[] pp=new MotionEvent.PointerProperties[n];MotionEvent.PointerCoords[] pc=new MotionEvent.PointerCoords[n];
  FoldModel.State s=view.inputState();float w=Math.max(1,view.getWidth()),h=Math.max(1,view.getHeight());
  for(int i=0;i<n;i++){pp[i]=new MotionEvent.PointerProperties();e.getPointerProperties(i,pp[i]);pc[i]=new MotionEvent.PointerCoords();e.getPointerCoords(i,pc[i]);
   float x=pc[i].x/w,y=pc[i].y/h;if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&!FoldModel.contains(x,y,s)){discard=true;return;}
   float[] src=FoldModel.sourceAt(x,y,s);pc[i].x=FoldModel.clamp(src[0])*w;pc[i].y=FoldModel.clamp(src[1])*h;}
  MotionEvent mapped=MotionEvent.obtain(e.getDownTime(),e.getEventTime(),e.getAction(),n,pp,pc,e.getMetaState(),e.getButtonState(),e.getXPrecision(),e.getYPrecision(),e.getDeviceId(),e.getEdgeFlags(),InputDevice.SOURCE_TOUCHSCREEN,e.getFlags());
  if(discard){mapped.recycle();return;}if(queued.incrementAndGet()>16){queued.decrementAndGet();mapped.recycle();stopSession("Touch queue overflow; display restored");return;}
  int session=generation;touches.execute(()->{try{IFoldBridge b=client.service();if(session==generation&&(b==null||!b.inject(mapped)))main.post(()->{if(session==generation)stopSession("System rejected touch forwarding");});}
   catch(Exception ex){main.post(()->{if(session==generation)stopSession("Touch forwarding failed");});}finally{mapped.recycle();queued.decrementAndGet();}});
 }
 private void setIntercept(boolean enabled){AccessibilityServiceInfo i=getServiceInfo();if(i!=null){i.setMotionEventSources(enabled?InputDevice.SOURCE_TOUCHSCREEN:0);setServiceInfo(i);}}
 public void stopSession(String reason){setIntercept(false);active=false;ready=false;generation++;status=reason;main.removeCallbacks(watchdog);
  if(view!=null){FoldSurface old=view;view=null;old.releaseResources();old.onPause();try{wm.removeViewImmediate((View)old);}catch(Exception ignored){}}
  IFoldBridge b=client==null?null:client.service();if(b!=null)io.execute(()->{try{b.stop();}catch(Exception ignored){}});getSystemService(NotificationManager.class).cancel(81);}
 @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(active){setIntercept(false);ready=false;lastFrame=0;started=SystemClock.uptimeMillis();generation++;
  FoldSurface old=view;view=null;if(old!=null){old.releaseResources();old.onPause();try{wm.removeViewImmediate((View)old);}catch(Exception ignored){}}
  IFoldBridge b=client==null?null:client.service();if(b!=null)io.execute(()->{try{b.stop();}catch(Exception ignored){}});try{addOverlay();status="Orientation changed · profile reapplied";}catch(Exception e){stopSession("Rotation failed: "+e.getMessage());}}}
 private void showNotification(){NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("shift_live","AeroShift active",NotificationManager.IMPORTANCE_LOW));
  PendingIntent stop=PendingIntent.getBroadcast(this,1,new Intent(this,StopReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,"shift_live").setSmallIcon(R.drawable.ic_shift).setContentTitle("AeroShift active").setContentText("Three-finger stop or use notification action").setOngoing(true).setContentIntent(open).addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();nm.notify(81,n);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){stopSession("Accessibility interrupted");}
 @Override public boolean onUnbind(Intent i){stopSession("Accessibility disabled");return super.onUnbind(i);}
 @Override public void onDestroy(){stopSession("Service stopped");instance=null;try{unregisterReceiver(screenOff);}catch(Exception ignored){}io.shutdown();touches.shutdown();super.onDestroy();}
}
