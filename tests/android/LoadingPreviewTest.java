package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import java.lang.reflect.*;import java.util.*;import java.util.concurrent.*;import com.mg4.install.*;
public class LoadingPreviewTest extends Instrumentation {
 Activity activity;Throwable error;
 Object field(String n)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);return f.get(activity);}
 Object invoke(String n,Class<?>[] types,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(activity,args);}
 void screenshot(String name)throws Exception{Thread.sleep(400);android.graphics.Bitmap b=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),name))){b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}b.recycle();}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();CountDownLatch hold=new CountDownLatch(1);try{
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  getTargetContext().getSharedPreferences("MainActivity",0).edit().putInt("firmwareOverride",165).commit();
  getTargetContext().getSharedPreferences("com.mg4.install.MainActivity",0).edit().putInt("firmwareOverride",165).commit();
  activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  boolean complete=false;for(int i=0;i<100;i++){Thread.sleep(1000);final boolean[] ready={false};runOnMainSync(()->{try{ready[0]=!(Boolean)field("initializing")&&!(Boolean)field("loading")&&!(Boolean)field("metricsLoading");}catch(Throwable e){error=e;}});if(ready[0]){complete=true;break;}}
  if(!complete||error!=null)throw new AssertionError("Refresh did not finish");
  runOnMainSync(()->{try{if(((View)field("loadingPanel")).getVisibility()!=View.GONE)throw new AssertionError("Loader did not hide after refresh");
   List<FeedParser.Repo> repos=(List<FeedParser.Repo>)field("repos");if(repos.stream().filter(r->r.slug.equalsIgnoreCase("Skittle6938/MG4Link")).count()!=1)throw new AssertionError("MG4Link missing or duplicated");
   if(repos.stream().anyMatch(r->r.slug.equalsIgnoreCase("suchhodler-boop/MG4Install")))throw new AssertionError("MG4 Install appears in live catalog");
   invoke("showLoading",new Class[]{String.class,String.class},"Checking firmware compatibility","12 of "+repos.size()+" projects checked");
  }catch(Throwable e){error=e;}});
  if(error!=null)throw new Exception(error);screenshot("loading-preview.png");
  runOnMainSync(()->{try{((View)field("browseSaved")).performClick();if(((View)field("loadingPanel")).getVisibility()!=View.GONE)throw new AssertionError("Browse did not dismiss overlay");}catch(Throwable e){error=e;}});
  ExecutorService reader=(ExecutorService)field("readerWorker");reader.submit(()->{try{hold.await(20,TimeUnit.SECONDS);}catch(InterruptedException ignored){}});
  runOnMainSync(()->{try{invoke("readProject",new Class[]{FeedParser.Repo.class,boolean.class,boolean.class},new FeedParser.Repo("Skittle6938/MG4Link",""),false,false);}catch(Throwable e){error=e;}});
  if(error!=null)throw new Exception(error);screenshot("reader-loading-preview.png");
  runOnMainSync(()->{try{((Dialog)field("projectReader")).dismiss();}catch(Throwable e){error=e;}});
  if(error!=null)throw new Exception(error);
  result.putString("stream","PASS: loading lifecycle, browse action, MG4Link deduplication and staged previews captured.");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}finally{hold.countDown();}
 }
}
