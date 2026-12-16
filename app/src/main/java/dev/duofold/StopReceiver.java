package dev.duofold;
import android.content.BroadcastReceiver;import android.content.Context;import android.content.Intent;
public final class StopReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){FoldService s=FoldService.current();if(s!=null)s.stopSession("Stopped by user");}
}
