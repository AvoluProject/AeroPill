package dev.duofold
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import dev.duofold.bridge.BridgeClient

class MainActivity:Activity(){
 private lateinit var prefs:android.content.SharedPreferences;private lateinit var client:BridgeClient;private lateinit var preview:Preview
 private lateinit var state:TextView;private var sx=.72f;private var sy=.86f;private var ox=.28f;private var oy=.04f
 private val prefix get()=if(resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE)"l_" else "p_"
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);prefs=getSharedPreferences("shift",0);client=BridgeClient.get(this);load()
  window.statusBarColor=0xFF0B1020.toInt();window.navigationBarColor=0xFF0B1020.toInt()
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(22),dp(20),dp(24));setBackgroundColor(0xFF0B1020.toInt())}
  val scroll=ScrollView(this);scroll.addView(root)
  root.addView(label("AEROSHIFT",12,0xFF9AB9F5.toInt(),true));root.addView(label("Move the whole screen.",29,0xFFFFFFFF.toInt(),true))
  root.addView(label("Shrink the complete display, move it away from the dead area, and keep touch mapped to the original apps.",14,0xFF9AA8C2.toInt(),false))
  preview=Preview(this);preview.layoutParams=LinearLayout.LayoutParams(-1,dp(260)).apply{topMargin=dp(18);bottomMargin=dp(12)};root.addView(preview);updatePreview()
  root.addView(label("PROFILE: ${if(prefix=="l_")"LANDSCAPE" else "PORTRAIT"}",11,0xFF9AB9F5.toInt(),true))
  addSlider(root,"Width scale",sx){sx=it;ox=ox.coerceAtMost(1-sx);changed()}
  addSlider(root,"Height scale",sy){sy=it;oy=oy.coerceAtMost(1-sy);changed()}
  addSlider(root,"Horizontal position",if(1-sx>0)ox/(1-sx) else 0f){ox=(1-sx)*it;changed()}
  addSlider(root,"Vertical position",if(1-sy>0)oy/(1-sy) else 0f){oy=(1-sy)*it;changed()}
  root.addView(button("Connect / authorize Shizuku"){client.request();refresh()})
  root.addView(button("Enable AeroShift accessibility"){openAccessibility()})
  root.addView(button("Live preview · 10 seconds"){save();FoldService.current()?.startSession(true)?:openAccessibility()})
  root.addView(button("Apply display transform"){save();FoldService.current()?.startSession(false)?:openAccessibility()})
  root.addView(button("Stop and restore original display"){FoldService.current()?.stopSession("Stopped by user");refresh()})
  root.addView(button("Reset this orientation profile"){sx=.72f;sy=.86f;ox=.28f;oy=.04f;changed();save()})
  state=label("Checking service…",12,0xFF9AA8C2.toInt(),false);root.addView(state)
  root.addView(label("Requires Android 14+ and Shizuku (root or wireless debugging). Protected/secure content may be blank. This version does not support Android 10 / Galaxy A6.",12,0xFF7786A1.toInt(),false))
  setContentView(scroll)
 }
 override fun onResume(){super.onResume();client.connect();refresh()}
 private fun load(){sx=prefs.getFloat(prefix+"sx",.72f);sy=prefs.getFloat(prefix+"sy",.86f);ox=prefs.getFloat(prefix+"ox",1-sx);oy=prefs.getFloat(prefix+"oy",.04f);clamp()}
 private fun clamp(){sx=sx.coerceIn(.25f,1f);sy=sy.coerceIn(.25f,1f);ox=ox.coerceIn(0f,1-sx);oy=oy.coerceIn(0f,1-sy)}
 private fun save(){prefs.edit().putFloat(prefix+"sx",sx).putFloat(prefix+"sy",sy).putFloat(prefix+"ox",ox).putFloat(prefix+"oy",oy).apply();FoldService.current()?.updateTransform(sx,sy,ox,oy)}
 private fun changed(){clamp();updatePreview();save()}
 private fun updatePreview(){if(::preview.isInitialized)preview.setTransform(sx,sy,ox,oy)}
 private fun addSlider(root:LinearLayout,name:String,initial:Float,change:(Float)->Unit){
  val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
  row.addView(label(name,14,0xFFEAF1FF.toInt(),false),LinearLayout.LayoutParams(0,-2,1f))
  val value=label("${(initial*100).toInt()}%",13,0xFF9AB9F5.toInt(),true);row.addView(value);root.addView(row)
  val bar=SeekBar(this).apply{max=100;progress=(initial*100).toInt();setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
   override fun onProgressChanged(s:SeekBar?,p:Int,from:Boolean){if(from){change(p/100f);value.text="${p}%"}}
   override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){}
  })};root.addView(bar)
 }
 private fun button(name:String,action:()->Unit)=Button(this).apply{text=name;isAllCaps=false;setTextColor(0xFFEAF1FF.toInt());setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF20365B.toInt()));layoutParams=LinearLayout.LayoutParams(-1,dp(50)).apply{topMargin=dp(6)};setOnClickListener{action()}}
 private fun label(s:String,size:Int,color:Int,bold:Boolean)=TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(color);if(bold)typeface=Typeface.DEFAULT_BOLD}
 private fun openAccessibility(){try{startActivity(Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS").putExtra("android.intent.extra.COMPONENT_NAME",ComponentName(this,FoldService::class.java)))}catch(e:Exception){startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}}
 private fun refresh(){if(::state.isInitialized)state.text="Shizuku: ${client.message()}\nDisplay: ${FoldService.current()?.status()?: "accessibility service not enabled"}"}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 private class Preview(c:android.content.Context):View(c){
  private val p=Paint(3);private var sx=.72f;private var sy=.86f;private var ox=.28f;private var oy=.04f
  fun setTransform(x:Float,y:Float,l:Float,t:Float){sx=x;sy=y;ox=l;oy=t;invalidate()}
  override fun onDraw(c:Canvas){val w=width.toFloat();val h=height.toFloat();p.color=0xFF17233A.toInt();c.drawRoundRect(0f,0f,w,h,dp(18).toFloat(),dp(18).toFloat(),p)
   val pad=dp(16).toFloat();val iw=w-2*pad;val ih=h-2*pad;p.color=0xFF020713.toInt();c.drawRoundRect(pad,pad,pad+iw,pad+ih,dp(10).toFloat(),dp(10).toFloat(),p)
   c.save();c.clipRect(pad,pad,pad+iw,pad+ih);c.translate(pad+ox*iw,pad+oy*ih);c.scale(sx,sy)
   p.color=0xFF1B2A45.toInt();c.drawRect(0f,0f,iw,ih,p);p.color=0xFFEAF1FF.toInt();p.textSize=dp(12).toFloat();c.drawText("10:08   ●  ▰",dp(10).toFloat(),dp(18).toFloat(),p)
   p.textSize=dp(20).toFloat();c.drawText("Home",dp(12).toFloat(),dp(52).toFloat(),p)
   val cols=intArrayOf(0xFF527CC2.toInt(),0xFF55A88A.toInt(),0xFFB47BDB.toInt(),0xFFE0A34D.toInt())
   for(i in 0..3){p.color=cols[i];val x=dp(12).toFloat()+(i%2)*dp(65);val y=dp(70).toFloat()+(i/2)*dp(65);c.drawRoundRect(x,y,x+dp(48),y+dp(48),dp(10).toFloat(),dp(10).toFloat(),p)}
   c.restore();p.color=0xFF9AB9F5.toInt();p.style=Paint.Style.STROKE;p.strokeWidth=dp(1).toFloat();c.drawRoundRect(pad,pad,pad+iw,pad+ih,dp(10).toFloat(),dp(10).toFloat(),p);p.style=Paint.Style.FILL
  }
  private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 }
}
