package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;
import java.lang.reflect.*;import com.mg4.install.*;import org.json.*;
public class StartupResponsivenessTest extends Instrumentation {
 Activity activity;volatile boolean running;long maxGap,last;int ticks;Throwable error;
 Handler main=new Handler(Looper.getMainLooper());
 Runnable pulse=new Runnable(){public void run(){long now=SystemClock.uptimeMillis();if(last>0)maxGap=Math.max(maxGap,now-last);last=now;ticks++;if(running)main.postDelayed(this,16);}};
 Object field(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(activity);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 java.util.concurrent.CountDownLatch gate;
 public void callActivityOnCreate(Activity a,Bundle b){super.callActivityOnCreate(a,b);if(a instanceof MainActivity)try{Field f=MainActivity.class.getDeclaredField("worker");f.setAccessible(true);((java.util.concurrent.ExecutorService)f.get(a)).submit(()->{try{gate.await(30,java.util.concurrent.TimeUnit.SECONDS);}catch(InterruptedException ignored){}});}catch(Exception e){error=e;}}
 public void onStart(){Bundle result=new Bundle();Context c=getTargetContext();String[] prefs={"feed","compatibility_live","compatibility_summary"};String[] previous=new String[3];for(int i=0;i<3;i++)previous[i]=c.getSharedPreferences(prefs[i],0).getString("data","[]");try{
  c.getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();c.getSharedPreferences("MainActivity",0).edit().putInt("firmwareOverride",165).commit();
  StringBuilder body=new StringBuilder("# Compatibility\nThis app is compatible with SWI165.\n");for(int i=0;i<1000;i++)body.append("Documentation paragraph describing configuration and usage for the application.\n");
  JSONArray cache=new JSONArray(),feed=new JSONArray(),summaries=new JSONArray();
  for(int i=0;i<20;i++){String slug="test/project"+i;Compatibility.Entry entry=new Compatibility.Entry(slug,"readme","release","v1","This app is compatible with SWI165.","",System.currentTimeMillis(),"");Compatibility.verdict(entry,165);JSONObject summary=LiveCompatibility.summary(entry);if(LiveCompatibility.summaryEntry(summary,133)!=null)throw new AssertionError("Wrong firmware reused");if(summary.has("body"))throw new AssertionError("Summary contains full README");summaries.put(summary);cache.put(LiveCompatibility.encode(new Compatibility.Entry(slug,"readme","release","v1",body.toString(),"",entry.checked,"")));feed.put(new JSONObject().put("slug",slug).put("description","Cached application"));}
  c.getSharedPreferences("compatibility_live",0).edit().putString("data",cache.toString()).commit();c.getSharedPreferences("feed",0).edit().putString("data",feed.toString()).commit();
  StringBuilder timings=new StringBuilder();
  for(int phase=0;phase<2;phase++){
   c.getSharedPreferences("compatibility_summary",0).edit().putString("data",phase==0?"[]":summaries.toString()).commit();gate=new java.util.concurrent.CountDownLatch(1);running=true;last=0;maxGap=0;ticks=0;main.post(pulse);long started=SystemClock.uptimeMillis();
   activity=startActivitySync(new Intent().setClassName(c.getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   boolean shown=false;for(int i=0;i<100;i++){Thread.sleep(20);final boolean[] ready={false};runOnMainSync(()->{try{ready[0]=!(Boolean)field("initializing")&&((LinearLayout)field("rows")).getChildCount()>0&&((View)field("loadingPanel")).getVisibility()==View.GONE;}catch(Throwable e){error=e;}});if(ready[0]){shown=true;break;}}
   long elapsed=SystemClock.uptimeMillis()-started;if(error!=null)throw new Exception(error);if(!shown||elapsed>2000)throw new AssertionError("Cached cards waited on blocked README processing: "+elapsed);
   if(phase==1&&Compatibility.project("test/project0",165,null)!=Compatibility.CONFIRMED)throw new AssertionError("Saved SWI165 verdict lost");
   runOnMainSync(()->{try{((EditText)field("search")).setText("project0");}catch(Throwable e){error=e;}});Thread.sleep(150);if(maxGap>750)throw new AssertionError("UI heartbeat gap "+maxGap);
   timings.append(phase==0?"legacy cache=":"; saved verdicts=").append(elapsed).append("ms (gap ").append(maxGap).append("ms)");
   running=false;main.removeCallbacks(pulse);runOnMainSync(()->activity.finish());gate.countDown();Thread.sleep(150);
  }
  result.putString("stream","PASS: immediate cards with background processing held: "+timings+", full cache="+cache.toString().length()+" bytes, UID="+android.os.Process.myUid()+"\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}finally{running=false;main.removeCallbacks(pulse);if(activity!=null)runOnMainSync(()->activity.finish());if(gate!=null)gate.countDown();for(int i=0;i<3;i++)c.getSharedPreferences(prefs[i],0).edit().putString("data",previous[i]).commit();}}
}
