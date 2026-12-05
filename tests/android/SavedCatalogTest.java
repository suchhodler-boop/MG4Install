package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;import java.util.concurrent.*;import com.mg4.install.*;
public class SavedCatalogTest extends Instrumentation {
 Activity activity;Throwable error;CountDownLatch hold=new CountDownLatch(1);int checks;
 Object field(Object a,String n)throws Exception{Field f=a.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(a);}
 void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 boolean text(View v,String s){if(v instanceof TextView&&((TextView)v).getText().toString().equals(s))return true;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)if(text(((ViewGroup)v).getChildAt(i),s))return true;return false;}
 public void callActivityOnCreate(Activity a,Bundle b){if(a instanceof MainActivity)try{((ExecutorService)field(a,"metricsWorker")).submit(()->{try{hold.await(60,TimeUnit.SECONDS);}catch(InterruptedException ignored){}});}catch(Exception e){error=e;}super.callActivityOnCreate(a,b);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();SharedPreferences feed=getTargetContext().getSharedPreferences("feed",0);String saved=feed.getString("data","[]");try{
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  feed.edit().putString("data","[{\"slug\":\"test/SavedCatalogMarker\",\"description\":\"Cached before refresh\"},{\"slug\":\"SUCHHODLER-BOOP/mg4install\",\"description\":\"Must be omitted\"}]").commit();
  activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  boolean ready=false;for(int i=0;i<200;i++){Thread.sleep(100);final boolean[] found={false};runOnMainSync(()->{try{found[0]=(Boolean)field(activity,"metricsLoading");}catch(Exception e){error=e;}});if(found[0]){ready=true;break;}}
  check(ready,"Refresh reached deliberately delayed compatibility check");if(error!=null)throw new Exception(error);
  runOnMainSync(()->{try{
   View rows=(View)field(activity,"rows");check(text(rows,"SavedCatalogMarker"),"Saved card exists before live refresh completes");
   List<FeedParser.Repo> repos=(List<FeedParser.Repo>)field(activity,"repos");check(repos.stream().noneMatch(r->r.slug.equalsIgnoreCase("suchhodler-boop/MG4Install")),"Self omitted from saved catalog");
   View browse=(View)field(activity,"browseSaved");check(browse.getVisibility()==View.VISIBLE,"Browse only offered with prepared cards");browse.performClick();
   check(((View)field(activity,"loadingPanel")).getVisibility()==View.GONE,"Browse reveals grid");check(text(rows,"SavedCatalogMarker"),"Cached card stays visible after browse");
   check(((TextView)field(activity,"sync")).getText().toString().equals("Browsing saved apps · refreshing in background"),"Background refresh does not replace browse status");
   ((EditText)field(activity,"search")).setText("SavedCatalogMarker");check(text(rows,"SavedCatalogMarker"),"Cached catalog can be searched during blocked refresh");
  }catch(Throwable e){error=e;}});
  if(error!=null)throw new Exception(error);
  result.putString("stream","PASS: "+checks+" saved-catalog checks while live refresh is blocked, UID "+android.os.Process.myUid());finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}finally{if(activity!=null)runOnMainSync(()->activity.finish());hold.countDown();feed.edit().putString("data",saved).commit();}}
}
