package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;
import java.lang.reflect.*;import com.mg4.install.*;import org.json.*;
public class StartupResponsivenessTest extends Instrumentation {
 Activity activity;volatile boolean running;long maxGap,last;int ticks;Throwable error;
 Handler main=new Handler(Looper.getMainLooper());
 Runnable pulse=new Runnable(){public void run(){long now=SystemClock.uptimeMillis();if(last>0)maxGap=Math.max(maxGap,now-last);last=now;ticks++;if(running)main.postDelayed(this,16);}};
 Object field(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(activity);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
  Context c=getTargetContext();c.getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  c.getSharedPreferences("MainActivity",0).edit().putInt("firmwareOverride",165).commit();
  StringBuilder body=new StringBuilder("# Supported firmware\n\n| Firmware | Status |\n|---|---|\n| SWI165 | Supported |\n\n");
  for(int i=0;i<1000;i++)body.append("Documentation paragraph ").append(i).append(" describing configuration and usage for the application.\n");
  JSONArray cache=new JSONArray(),feed=new JSONArray();
  for(int i=0;i<20;i++){String slug="test/project"+i;cache.put(LiveCompatibility.encode(new Compatibility.Entry(slug,"readme","release","v1",body.toString(),"",System.currentTimeMillis(),"")));feed.put(new JSONObject().put("slug",slug).put("description","Cached application"));}
  c.getSharedPreferences("compatibility_live",0).edit().putString("data",cache.toString()).commit();
  c.getSharedPreferences("feed",0).edit().putString("data",feed.toString()).commit();
  running=true;main.post(pulse);Thread.sleep(50);long started=SystemClock.uptimeMillis();
  activity=startActivitySync(new Intent().setClassName(c.getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  long launch=SystemClock.uptimeMillis()-started;
  // A genuine main-thread interaction while the cached READMEs are being parsed.
  runOnMainSync(()->{try{Method m=MainActivity.class.getDeclaredMethod("about");m.setAccessible(true);m.invoke(activity);}catch(Throwable e){error=e;}});
  Thread.sleep(200);sendKeyDownUpSync(KeyEvent.KEYCODE_BACK);
  for(int i=0;i<100;i++){Thread.sleep(500);if(error!=null)throw new Exception(error);final boolean[] done={false};runOnMainSync(()->{try{done[0]=!(Boolean)field("initializing")&&!(Boolean)field("loading")&&!(Boolean)field("metricsLoading")&&((LinearLayout)field("rows")).getChildCount()>0;}catch(Throwable e){error=e;}});if(done[0])break;}
  running=false;main.removeCallbacks(pulse);
  if(error!=null)throw new Exception(error);
  if(launch>2000||maxGap>750||ticks<20)throw new AssertionError("UI latency: launch="+launch+" gap="+maxGap+" ticks="+ticks);
  result.putString("stream","PASS: cached startup launch="+launch+"ms, worst UI heartbeat gap="+maxGap+"ms, ticks="+ticks+", cache="+cache.toString().length()+" bytes, UID="+android.os.Process.myUid()+"\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}finally{running=false;main.removeCallbacks(pulse);if(activity!=null)runOnMainSync(()->activity.finish());}}
}
