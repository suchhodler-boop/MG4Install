package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.content.pm.*;import android.os.*;import com.mg4.install.*;import java.util.concurrent.*;import java.io.*;
public class UpdateRestartTest extends Instrumentation {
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
  output.putString("stream","PASS: "+checks+" Android9 update checks, actual package replacement/relaunch with settings preserved, UID "+android.os.Process.myUid());finish(-1,output);
 }catch(Throwable e){output.putString("stream","FAIL: "+e);finish(1,output);}finally{try{c.unregisterReceiver(receiver);}catch(Exception ignored){}}}
}
