package com.mg4.install.tests;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import com.mg4.install.*;
import org.json.*;
/** Live network integration: no substitute README, release text or compatibility fixtures. */
public class LiveCompatibilityTest extends Instrumentation {
 Activity activity;int checks;long started;
 Object field(String n)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);return f.get(activity);}
 void set(String n,Object v)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);f.set(activity,v);}
 Object invoke(String n,Class<?>[] types,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(activity,args);}
 void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 String text(View v){String s=v instanceof TextView?((TextView)v).getText().toString():"";if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s+="\n"+text(((ViewGroup)v).getChildAt(i));return s;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 void screenshot(String name)throws Exception{Thread.sleep(350);android.graphics.Bitmap b=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream f=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),name))){b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,f);}b.recycle();}
 public void onStart(){Bundle result=new Bundle();try{
  getTargetContext().getSharedPreferences("compatibility_live",0).edit().clear().commit();Compatibility.clear();
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  getTargetContext().getSharedPreferences("MainActivity",0).edit().putInt("firmwareOverride",165).commit();
  started=System.currentTimeMillis();activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  boolean complete=false;
  for(int i=0;i<180;i++){Thread.sleep(1000);final boolean[] done={false};runOnMainSync(()->{try{done[0]=!(Boolean)field("initializing")&&!(Boolean)field("loading")&&!(Boolean)field("metricsLoading");}catch(Exception ignored){}});if(done[0]){complete=true;break;}}
  check(complete,"Live catalog refresh completed");
  long refreshMillis=System.currentTimeMillis()-started;check(refreshMillis<60000,"Fresh catalog refresh under 60 seconds: "+refreshMillis+"ms");
  JSONArray captured=new JSONArray();List<FeedParser.Repo> repos=(List<FeedParser.Repo>)field("repos");
  for(FeedParser.Repo repo:repos)captured.put(LiveCompatibility.encode(Compatibility.get(repo.slug)));
  try(java.io.FileOutputStream f=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"live-evidence.json"))){f.write(captured.toString(2).getBytes("UTF-8"));}
  String zorst="suchhodler-boop/MG4Zorst",control="SliDeeN/MG4Control";
  for(String slug:Arrays.asList(zorst,control,"Skittle6938/MG4Dash","malys/EVTasker","ernestomicco2026-cell/HVAC-Clima-MG4")){
   Compatibility.Entry e=Compatibility.get(slug);check(e.checked>=started&&e.error.isEmpty(),"Fetched README and releases live: "+slug+" "+e.error);check(!e.readmeText.isEmpty()&&!e.tag.isEmpty(),"Real README and stable release: "+slug);
  }
  check(Compatibility.project(zorst,165,null)==0,"Live MG4Zorst SWI165 support");check(Compatibility.project(zorst,69,null)==0,"Live MG4Zorst SWI69 support");check(Compatibility.project(zorst,133,null)==1,"MG4Zorst does not claim SWI133");
  // Upstream tables change; persistence checks use this refresh's actual supported set.
  List<String> supported=new ArrayList<>();for(FeedParser.Repo repo:repos)if(Compatibility.project(repo.slug,165,null)==0)supported.add(repo.slug);
  check(!supported.isEmpty(),"Fresh supported set captured");
  check(Compatibility.project("malys/EVTasker",165,null)==0,"REQUIRED: live EVTasker SWI165 support");
  check(Compatibility.project("ernestomicco2026-cell/HVAC-Clima-MG4",165,null)==0,"REQUIRED: live HVAC-Clima-MG4 SWI165 support");
  check(Compatibility.note("malys/EVTasker",165).contains("on-vehicle testing"),"EVTasker testing caveat retained");
  check(Compatibility.note("ernestomicco2026-cell/HVAC-Clima-MG4",165).contains("SWI165"),"Explicit family member is quoted");
  final Throwable[] error={null};
  for(int fw:new int[]{165,69,133}){
   for(FeedParser.Repo repo:repos)Compatibility.verdict(Compatibility.get(repo.slug),fw);
   runOnMainSync(()->{try{set("firmware",fw);((TextView)field("firmwareButton")).setText("SWI"+fw+" · manual");for(int mode=0;mode<3;mode++){set("sortMode",mode);invoke("render",new Class[]{});LinearLayout rows=(LinearLayout)field("rows");check(((TextView)rows.getChildAt(0)).getText().toString().startsWith(Compatibility.section(0,fw)),"Firmware-specific top group SWI"+fw+" sort "+mode);
     if(fw==165){StringBuilder group=new StringBuilder();for(int j=1;j<rows.getChildCount()&&!(rows.getChildAt(j) instanceof TextView);j++)group.append(text(rows.getChildAt(j)));check(group.toString().contains("EVTasker")&&group.toString().contains("HVAC-Clima-MG4"),"REQUIRED: both requested cards in first SWI165 group, sort "+mode);}}set("sortMode",0);invoke("render",new Class[]{});}catch(Throwable e){error[0]=e;}});
   waitForIdleSync();if(error[0]!=null)throw new Exception(error[0]);screenshot("live-swi"+fw+".png");
   if(fw==165){runOnMainSync(()->{try{((ScrollView)((View)field("rows")).getParent()).scrollTo(0,280);}catch(Exception e){error[0]=e;}});waitForIdleSync();screenshot("live-swi165-second-row.png");runOnMainSync(()->{try{((ScrollView)((View)field("rows")).getParent()).scrollTo(0,0);}catch(Exception e){error[0]=e;}});}

  }
  Compatibility.Entry live=Compatibility.get(zorst);
  Compatibility.Entry cached=LiveCompatibility.decode(LiveCompatibility.encode(live));check(cached.readmeText.equals(live.readmeText)&&Compatibility.verdict(cached,69).state==0,"Fetched evidence survives cache round trip");
  check(LiveCompatibility.releaseBody("<html><include-fragment src='/releases/expanded_assets/v1'></include-fragment></html>").isEmpty(),"Empty release notes are not a fetch failure");
  check(Compatibility.note(zorst,165).contains("Source:")&&Compatibility.note(zorst,165).contains("Last successful check:"),"Evidence has source and fetch time");
  Compatibility.Entry saved=Compatibility.get(zorst);Compatibility.failed(zorst,"Simulated network failure after live fetch");check(Compatibility.project(zorst,165,null)==0&&Compatibility.stale(Compatibility.get(zorst)),"Failure preserves last known support with warning");Compatibility.put(saved);
  check(Compatibility.asset(zorst,165,"unreviewed-beta",-1)==1,"Unfetched beta notes stay unverified");
  getUiAutomation().executeShellCommand("svc wifi disable").close();getUiAutomation().executeShellCommand("svc data disable").close();Thread.sleep(1000);
  runOnMainSync(()->{try{set("firmware",165);((TextView)field("firmwareButton")).setText("SWI165 · manual");invoke("loadStats",new Class[]{List.class},repos);}catch(Throwable e){error[0]=e;}});
  for(int i=0;i<90;i++){Thread.sleep(1000);final boolean[] done={false};runOnMainSync(()->{try{done[0]=!(Boolean)field("metricsLoading");}catch(Exception ignored){}});if(done[0])break;}
  check(Compatibility.project(zorst,165,null)==0&&!Compatibility.get(zorst).error.isEmpty(),"Real offline refresh preserves previous support");
  check(Compatibility.get(zorst).checked==saved.checked&&Compatibility.projectLabel(zorst,165).contains("refresh failed"),"Failure retains timestamp and visible warning");
  check(Compatibility.asset(zorst,165,saved.tag,-1)==1,"Offline installation requires advisory warning");
  check(Compatibility.verdict(LiveCompatibility.decode(LiveCompatibility.encode(Compatibility.get(zorst))),165).state==0,"Failed refresh cache preserves previous evidence");
  for(String slug:supported)check(Compatibility.project(slug,165,null)==0,"Offline retains supported app: "+slug);
  screenshot("live-offline.png");
  getUiAutomation().executeShellCommand("svc wifi enable").close();getUiAutomation().executeShellCommand("svc data enable").close();Thread.sleep(3000);
  long recovery=System.currentTimeMillis();
  runOnMainSync(()->{try{invoke("loadStats",new Class[]{List.class},repos);}catch(Throwable e){error[0]=e;}});
  for(int i=0;i<90;i++){Thread.sleep(1000);final boolean[] done={false};runOnMainSync(()->{try{done[0]=!(Boolean)field("metricsLoading");}catch(Exception ignored){}});if(done[0])break;}
  if(error[0]!=null)throw new Exception(error[0]);
  for(String slug:supported){
   Compatibility.Entry recovered=Compatibility.get(slug);
   check(recovered.checked>=recovery&&!Compatibility.stale(recovered)&&Compatibility.project(slug,165,null)==0,"Live recovery clears warning and confirms: "+slug);
  }
  screenshot("live-recovered.png");
  result.putString("stream","PASS: "+checks+" live GitHub / multi-firmware emulator checks. Captured "+repos.size()+" repositories in "+refreshMillis+"ms. EVTasker and HVAC-Clima-MG4 confirmed in the first SWI165 group.\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}finally{try{getUiAutomation().executeShellCommand("svc wifi enable").close();getUiAutomation().executeShellCommand("svc data enable").close();}catch(Exception ignored){}}}
}
