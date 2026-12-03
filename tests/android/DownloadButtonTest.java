package com.mg4.install.tests;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import com.mg4.install.*;

public class DownloadButtonTest extends Instrumentation {
 Activity activity;int checks;
 Field field(Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);f.setAccessible(true);return f;}
 void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 void state(boolean busy,boolean downloading)throws Exception{
  field(InstallService.class,"busy").set(null,busy);
  field(InstallService.class,"downloading").set(null,downloading);
  getTargetContext().sendBroadcast(new Intent(getTargetContext().getPackageName()+".STATUS").setPackage(getTargetContext().getPackageName()).putExtra("stateOnly",true));
  Thread.sleep(200);waitForIdleSync();
 }
 boolean shown()throws Exception{return ((View)field(MainActivity.class,"cancelDownload").get(activity)).getVisibility()==View.VISIBLE;}
 public void onCreate(Bundle args){super.onCreate(args);start();}
 public void onStart(){Bundle result=new Bundle();try{
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  getTargetContext().getSharedPreferences("state",0).edit().putString("status","Updated MG4 Install to 1.5.3").commit();
  activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  check(!shown(),"Idle after app update hides cancel");
  state(true,true);check(shown(),"Active download shows cancel");
  state(true,false);check(!shown(),"Validation or installation hides cancel while service busy");
  state(false,false);check(!shown(),"Completion hides cancel");
  state(true,true);
  runOnMainSync(()->{try{((View)field(MainActivity.class,"cancelDownload").get(activity)).performClick();}catch(Exception e){throw new RuntimeException(e);}});
  Thread.sleep(500);waitForIdleSync();check(!shown(),"Cancel request hides button immediately");
  state(false,false);
  // Exercise actual worker failure and finally cleanup without downloading or installing a package.
  getTargetContext().startService(new Intent(getTargetContext(),InstallService.class).putExtra("confirmedInstall",true).putExtra("name","Regression test").putExtra("url","http://invalid.test/test.apk"));
  for(int i=0;i<50;i++){Thread.sleep(100);if(!(Boolean)field(InstallService.class,"busy").get(null)&&getTargetContext().getSharedPreferences("state",0).getString("status","").startsWith("Installation failed"))break;}
  waitForIdleSync();
  check(!(Boolean)field(InstallService.class,"busy").get(null),"Failed worker clears busy");
  check(!(Boolean)field(InstallService.class,"downloading").get(null)&&!shown(),"Failed worker hides cancel");
  check(getTargetContext().getSharedPreferences("state",0).getString("status","").contains("Only secure HTTPS"),"Failure path executed");
  getTargetContext().stopService(new Intent(getTargetContext(),InstallService.class));
  result.putString("stream","PASS: "+checks+" download-button lifecycle checks.\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}
 finally{try{state(false,false);if(activity!=null)runOnMainSync(()->activity.finish());getTargetContext().stopService(new Intent(getTargetContext(),InstallService.class));}catch(Exception ignored){}}
 }
}
