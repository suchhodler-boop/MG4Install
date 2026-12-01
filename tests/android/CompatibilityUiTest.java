package com.mg4.install.tests;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import com.mg4.install.*;
public class CompatibilityUiTest extends Instrumentation {
 Activity activity; int expected,checks;
 Object field(String n)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);return f.get(activity);}
 void set(String n,Object v)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);f.set(activity,v);}
 Object invoke(String n,Class<?>[] types,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(activity,args);}
 void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 String text(View v){String s=v instanceof TextView?((TextView)v).getText().toString():"";if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s+="\n"+text(((ViewGroup)v).getChildAt(i));return s;}
 public void onCreate(Bundle b){super.onCreate(b);expected=Integer.parseInt(b.getString("expected","5"));start();}
 public void onStart(){Bundle result=new Bundle();try{
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  ((ExecutorService)field("worker")).submit(()->{}).get(60,TimeUnit.SECONDS);
  ((ExecutorService)field("metricsWorker")).submit(()->{}).get(60,TimeUnit.SECONDS);
  waitForIdleSync();final Throwable[] error={null};
  runOnMainSync(()->{try{
   set("firmware",165);set("query","");((TextView)field("firmwareButton")).setText("SWI165 · test");
   List<FeedParser.Repo> repos=(List<FeedParser.Repo>)field("repos");repos.clear();Map<String,Ranking.Stats> stats=(Map<String,Ranking.Stats>)field("stats");stats.clear();
   String[] slugs={"SliDeeN/MG4Control","malys/EVTasker","Skittle6938/MG4Dash","ernestomicco2026-cell/HVAC-Clima-MG4","suchhodler-boop/MG4Zorst","Tommasov/MG4_Swipe"};
   String[] tags={"v2.7.0","v2.25.0","v1.8.0","1.4.7","v0.1.97","1.5"};
   for(int i=0;i<slugs.length;i++){repos.add(new FeedParser.Repo(slugs[i],"Compatibility regression fixture using current GitHub release tags."));Ranking.Stats s=new Ranking.Stats();s.latestTag=tags[i];s.downloads=100;stats.put(slugs[i],s);}
   int confirmed=0;for(FeedParser.Repo r:repos)if((Integer)invoke("projectState",new Class[]{FeedParser.Repo.class},r)==0)confirmed++;
   check(confirmed==expected,"Expected "+expected+" documented projects, got "+confirmed);
   for(int mode=0;mode<3;mode++){set("sortMode",mode);invoke("render",new Class[]{});LinearLayout rows=(LinearLayout)field("rows");check(((TextView)rows.getChildAt(0)).getText().toString().contains(Compatibility.section(expected==0?1:0)),"First group in sort "+mode);}
   if(expected==5){
    for(FeedParser.Repo r:repos)stats.get(r.slug).latestTag="future-version";
    invoke("render",new Class[]{});check(text((View)field("rows")).contains(Compatibility.section(0)+"  /  5"),"Five remain after future update");
    check(Compatibility.asset(slugs[0],165,"future-version",-1)==Compatibility.UNVERIFIED,"Future APK remains unverified");
    set("firmware",69);invoke("render",new Class[]{});check(!text((View)field("rows")).contains(Compatibility.section(0)),"SWI165 evidence not applied to SWI69");set("firmware",165);
    for(int i=0;i<slugs.length;i++)stats.get(slugs[i]).latestTag=tags[i];
   }
   set("sortMode",0);invoke("render",new Class[]{});
  }catch(Throwable e){error[0]=e;}});
  waitForIdleSync();if(error[0]!=null)throw new Exception(error[0]);
  android.graphics.Bitmap bitmap=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"compatibility-"+expected+".png"))){bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}bitmap.recycle();
  result.putString("stream","PASS: "+checks+" compatibility UI checks; documented SWI165 projects: "+expected+".\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}}
}
