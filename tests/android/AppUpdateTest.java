package com.mg4.install;
import android.app.*;import android.content.*;import android.content.pm.*;import android.os.*;import com.mg4.install.*;import java.util.concurrent.*;import java.io.*;
public class AppUpdateTest extends Instrumentation {
 int checks;Context c;volatile Intent launched;CountDownLatch launchLatch;
 void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 Intent result(int id,int status,String pkg){return new Intent().putExtra(PackageInstaller.EXTRA_SESSION_ID,id).putExtra(PackageInstaller.EXTRA_STATUS,status).putExtra(PackageInstaller.EXTRA_PACKAGE_NAME,pkg);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 void install(String pkg,int version,boolean replacement)throws Exception{
  PackageInstaller pi=c.getPackageManager().getPackageInstaller();PackageInstaller.SessionParams p=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);p.setAppPackageName(pkg);
  boolean managed=Android9Update.configure(c,p,pkg);check(managed==replacement,"Installed-state detection "+pkg+" v"+version);
  int flags=p.getClass().getField("installFlags").getInt(p);check((flags&0x10)!=0&&((flags&0x1000)!=0)==replacement,"Session flags "+pkg+" v"+version);
  int id=pi.createSession(p);if(managed)Android9Update.remember(c,id,pkg);
  try(PackageInstaller.Session session=pi.openSession(id)){try(InputStream in=new FileInputStream(new File(c.getExternalFilesDir(null),pkg+"-"+version+".apk"));OutputStream out=session.openWrite("base.apk",0,-1)){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);session.fsync(out);}
   PendingIntent callback=PendingIntent.getBroadcast(c,id,new Intent(c,InstallResult.class),PendingIntent.FLAG_UPDATE_CURRENT);session.commit(callback.getIntentSender());
  }
  for(int i=0;i<100;i++){Thread.sleep(100);try{if(c.getPackageManager().getPackageInfo(pkg,0).getLongVersionCode()==version)return;}catch(PackageManager.NameNotFoundException ignored){}}
  throw new AssertionError("Installation did not reach v"+version);
 }
 public void onStart(){Bundle output=new Bundle();c=getTargetContext();BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context x,Intent i){launched=i;if(launchLatch!=null)launchLatch.countDown();}};
 try{
  check(Android9Update.applies(28,Android9Update.LINK,true),"Android9 Link replacement");check(Android9Update.applies(28,Android9Update.DASH,true),"Android9 Dash replacement");
  check(!Android9Update.applies(29,Android9Update.LINK,true)&&!Android9Update.applies(27,Android9Update.DASH,true),"Other Android versions unchanged");
  check(!Android9Update.applies(28,Android9Update.LINK,false)&&!Android9Update.applies(28,"other.app",true),"Fresh and unrelated installs unchanged");
  Android9Update.remember(c,9001,Android9Update.LINK);check(Android9Update.completed(c,result(9001,PackageInstaller.STATUS_PENDING_USER_ACTION,Android9Update.LINK))==null,"No restart before confirmation");
  check(Android9Update.LINK.equals(Android9Update.completed(c,result(9001,PackageInstaller.STATUS_SUCCESS,Android9Update.LINK))),"Successful session retained through confirmation");check(Android9Update.completed(c,result(9001,PackageInstaller.STATUS_SUCCESS,Android9Update.LINK))==null,"Duplicate callback ignored");
  Android9Update.remember(c,9002,Android9Update.LINK);check(Android9Update.completed(c,result(9002,PackageInstaller.STATUS_FAILURE,Android9Update.LINK))==null&&Android9Update.completed(c,result(9002,PackageInstaller.STATUS_SUCCESS,Android9Update.LINK))==null,"Failure clears restart state");
  Android9Update.remember(c,9003,Android9Update.DASH);check(Android9Update.completed(c,result(9003,PackageInstaller.STATUS_SUCCESS,"other.app"))==null,"Wrong package cannot restart");
  final int[] actions={0,0};Android9Update.Actions rescue=new Android9Update.Actions(){public boolean rescue(){actions[0]++;return true;}public void restart(String pkg){actions[1]++;}};
  Android9Update.restart(Android9Update.DASH,rescue);check(actions[0]==1&&actions[1]==0,"Dash hands over to Rescue without competing restart");Android9Update.restart(Android9Update.LINK,rescue);check(actions[0]==1&&actions[1]==1,"Link restarts without Rescue");
  Android9Update.restart(Android9Update.DASH,new Android9Update.Actions(){public boolean rescue(){return false;}public void restart(String pkg){actions[1]++;}});check(actions[1]==2,"Dash fallback without Rescue");
  c.registerReceiver(receiver,new IntentFilter("com.mg4.install.TEST_LAUNCH"));
  for(String pkg:new String[]{Android9Update.LINK,Android9Update.DASH}){
   try{c.getPackageManager().getPackageInfo(pkg,0);throw new AssertionError("Fixture target already installed; refusing overwrite: "+pkg);}catch(PackageManager.NameNotFoundException expected){}
   install(pkg,1,false);launchLatch=new CountDownLatch(1);c.startActivity(c.getPackageManager().getLaunchIntentForPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));check(launchLatch.await(10,TimeUnit.SECONDS),"Initial fixture launch "+pkg);int oldPid=launched.getIntExtra("pid",-1);
   launchLatch=new CountDownLatch(1);install(pkg,2,true);check(launchLatch.await(15,TimeUnit.SECONDS),"Automatic launch after successful replacement "+pkg);
   check(launched.getIntExtra("version",0)==2&&launched.getIntExtra("pid",-1)!=oldPid,"New process loads new APK "+pkg);
   check(launched.getIntExtra("launches",0)==2&&"preserved".equals(launched.getStringExtra("setting")),"Settings preserved through replacement "+pkg);
  }
  check(AppUpdates.compare("v1.10.0","1.9.9")>0&&AppUpdates.compare("1.2","1.2.0")==0&&AppUpdates.compare("1.1","1.2")<0,"Numeric version ordering");
  check(AppUpdates.compare("v1.3-beta","1.2")==null&&AppUpdates.compare("release-5","1.2")==null,"Ambiguous tags require review");
  File files=c.getExternalFilesDir(null);boolean rejected=false;try{AppUpdates.validate(c,new File(files,Android9Update.LINK+"-2.apk"),Android9Update.LINK);}catch(Exception expected){rejected=true;}check(rejected,"Same-version APK rejected");
  rejected=false;try{AppUpdates.validate(c,new File(files,Android9Update.DASH+"-3.apk"),Android9Update.LINK);}catch(Exception expected){rejected=true;}check(rejected,"Wrong-package APK rejected");
  rejected=false;try{AppUpdates.validate(c,new File(files,"wrong-signer.apk"),Android9Update.LINK);}catch(Exception expected){rejected=true;}check(rejected,"Wrong-signature APK rejected");
  AppUpdates.validate(c,new File(files,Android9Update.LINK+"-3.apk"),Android9Update.LINK);check(true,"Valid numeric APK upgrade accepted");
  AppUpdates.link(c,"test/link",Android9Update.LINK);check(AppUpdates.installed(c,"test/link").getLongVersionCode()==2,"Installed version discovered by linked package");
  c.getSharedPreferences("app_update_queue",0).edit().clear().commit();
  final int[] downloads={0};InstallService.downloads=url->{downloads[0]++;if(downloads[0]>1)check(c.getPackageManager().getPackageInfo(Android9Update.LINK,0).getLongVersionCode()==3,"Queue waited for first committed install success");
   return new java.net.HttpURLConnection(new java.net.URL(url)){public void connect(){}public boolean usingProxy(){return false;}public void disconnect(){}public InputStream getInputStream()throws IOException{return new FileInputStream(new File(files,getURL().getPath().substring(1)));}};};
  Network.Asset first=new Network.Asset("Link fixture","https://fixtures.test/"+Android9Update.LINK+"-3.apk","v3","",0);first.repo="test/link";first.expectedPackage=Android9Update.LINK;
  Network.Asset bad=new Network.Asset("Invalid fixture","https://fixtures.test/"+Android9Update.LINK+"-3.apk","v3","",0);bad.repo="test/bad";bad.expectedPackage="missing.package";
  Network.Asset last=new Network.Asset("Dash fixture","https://fixtures.test/"+Android9Update.DASH+"-3.apk","v3","",0);last.repo="test/dash";last.expectedPackage=Android9Update.DASH;
  c.getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  final MainActivity activity=(MainActivity)startActivitySync(new Intent().setClassName(c.getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  Thread.sleep(1000);
  runOnMainSync(()->{activity.loadingDismissed=true;activity.refreshProgress(5,43,"test/first");check(activity.sync.getText().toString().contains("5 / 43"),"Background progress visible");activity.refreshProgress(6,43,"test/second");check(activity.sync.getText().toString().contains("test/second")&&activity.loadingPanel.getVisibility()==android.view.View.GONE,"Background status advances without overlay");});
  org.json.JSONArray previews=new org.json.JSONArray();for(Network.Asset asset:new Network.Asset[]{first,last})previews.put(new org.json.JSONObject().put("repo",asset.repo).put("message","Update available").put("assets",new org.json.JSONArray().put(AppUpdates.asset(asset))));
  AppUpdates.link(c,"test/dash",Android9Update.DASH);c.getSharedPreferences("app_updates",0).edit().putString("rows",previews.toString()).putLong("checked",System.currentTimeMillis()).commit();
  runOnMainSync(()->{activity.appUpdates.show();check(activity.appUpdates.selected.size()==2,"Unambiguous updates selected for update all");AppUpdates.Row variants=new AppUpdates.Row();variants.repo=new FeedParser.Repo("test/variants","");variants.newer=true;variants.assets=java.util.Arrays.asList(first,last);activity.appUpdates.rows.put(variants.repo.slug,variants);activity.appUpdates.defaults();check(!activity.appUpdates.selected.containsKey(variants.repo.slug),"Ambiguous APK variants excluded from update all");activity.appUpdates.rows.remove(variants.repo.slug);activity.appUpdates.selected.clear();activity.appUpdates.selectionTouched=true;activity.appUpdates.defaults();check(activity.appUpdates.selected.isEmpty(),"Deselecting all does not silently reselect updates");activity.appUpdates.selectionTouched=false;activity.appUpdates.defaults();});
  Thread.sleep(300);android.graphics.Bitmap screenshot=getUiAutomation().takeScreenshot();try(FileOutputStream out=new FileOutputStream(new File(files,"app-updates.png"))){screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}screenshot.recycle();
  runOnMainSync(()->activity.finish());
  UpdateQueue.start(c,java.util.Arrays.asList(first,bad,last));for(int i=0;i<300;i++){Thread.sleep(100);if(!UpdateQueue.active(c)&&!InstallService.busy)break;}
  check(!UpdateQueue.active(c)&&!InstallService.busy,"Queue completes and releases install lock");check(downloads[0]==3,"All entries processed exactly once despite middle failure");
  check(c.getPackageManager().getPackageInfo(Android9Update.LINK,0).getLongVersionCode()==3&&c.getPackageManager().getPackageInfo(Android9Update.DASH,0).getLongVersionCode()==3,"Both successful updates installed");
  check(UpdateQueue.results(c).contains("test/bad: Installation failed")&&UpdateQueue.results(c).contains("test/dash: Installed successfully"),"Per-app failure and success retained");
  check(AppUpdates.packageFor(c,"test/dash").equals(Android9Update.DASH),"Successful install learns package mapping");
  rejected=false;try{UpdateQueue.start(c,java.util.Arrays.asList(first,first));}catch(Exception expected){rejected=true;}check(rejected,"Duplicate package queue rejected");
  org.json.JSONArray pending=new org.json.JSONArray().put(AppUpdates.asset(first)).put(AppUpdates.asset(last));c.getSharedPreferences("app_update_queue",0).edit().putString("items",pending.toString()).commit();
  check(UpdateQueue.current(c).getStringExtra("expectedPackage").equals(Android9Update.LINK),"Interrupted queue restores current item");UpdateQueue.cancel(c);check(!UpdateQueue.active(c)&&UpdateQueue.current(c)==null,"Cancellation removes remaining updates");
  InstallService.downloads=Network::connect;
  c.getSharedPreferences("app_packages",0).edit().remove("test/link").remove("test/dash").commit();c.getSharedPreferences("app_updates",0).edit().clear().commit();
  output.putString("stream","PASS: "+checks+" app updater checks, real sequential installation, validation, failure continuation and cancellation, UID "+android.os.Process.myUid());finish(-1,output);
 }catch(Throwable e){output.putString("stream","FAIL: "+e);finish(1,output);}finally{InstallService.downloads=Network::connect;try{c.unregisterReceiver(receiver);}catch(Exception ignored){}}}
}
