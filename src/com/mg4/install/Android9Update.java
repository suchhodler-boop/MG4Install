// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.app.ActivityManager;
import android.content.*;
import android.content.pm.*;
import android.os.Build;
/** Android 9 replacement workaround requested by upstream MG4Link/MG4Dash (#3). */
public final class Android9Update {
 public static final String LINK="com.allgo.app.androidauto",DASH="app.mg4dash",RESCUE="app.mg4dash.rescue";
 public static boolean applies(int sdk,String pkg,boolean installed){return sdk==28&&installed&&(LINK.equals(pkg)||DASH.equals(pkg));}
 public static boolean configure(Context c,PackageInstaller.SessionParams params,String pkg)throws Exception{
  boolean installed;try{c.getPackageManager().getPackageInfo(pkg,0);installed=true;}catch(PackageManager.NameNotFoundException absent){installed=false;}
  boolean keep=applies(Build.VERSION.SDK_INT,pkg,installed);setFlags(params,keep);return keep;
 }
 public static void setFlags(PackageInstaller.SessionParams params,boolean keep)throws Exception{
  try{java.lang.reflect.Field f=params.getClass().getField("installFlags");f.setInt(params,f.getInt(params)|0x10|(keep?0x1000:0));}
  catch(Exception unavailable){if(keep)throw new java.io.IOException("Cannot apply Android 9 safe-update flags",unavailable);}
 }
 public static void remember(Context c,int session,String pkg)throws Exception{if(!c.getSharedPreferences("install_restarts",0).edit().putString(Integer.toString(session),pkg).commit())throw new java.io.IOException("Cannot save update restart state");}
 public static void forget(Context c,int session){c.getSharedPreferences("install_restarts",0).edit().remove(Integer.toString(session)).commit();}
 /** Pending confirmation keeps the record; only a matching successful session can restart. */
 public static synchronized String completed(Context c,Intent result){
  int status=result.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);if(status==PackageInstaller.STATUS_PENDING_USER_ACTION)return null;
  int session=result.getIntExtra(PackageInstaller.EXTRA_SESSION_ID,-1);String pkg=c.getSharedPreferences("install_restarts",0).getString(Integer.toString(session),null);
  if(pkg==null)return null;forget(c,session);
  return status==PackageInstaller.STATUS_SUCCESS&&applies(Build.VERSION.SDK_INT,pkg,true)&&pkg.equals(result.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME))?pkg:null;
 }
 public interface Actions { boolean rescue()throws Exception;void restart(String pkg)throws Exception; }
 public static String restart(String pkg,Actions actions)throws Exception{
  if(!LINK.equals(pkg)&&!DASH.equals(pkg))throw new IllegalArgumentException("Not a managed update");
  if(DASH.equals(pkg)&&actions.rescue())return "MG4Dash Rescue is restarting the updated app";
  actions.restart(pkg);return "Restarted updated app · "+pkg;
 }
 public static String restart(Context c,String pkg)throws Exception{return restart(pkg,new Actions(){
  public boolean rescue(){try{
   if(c.getPackageManager().getPackageInfo(RESCUE,0).getLongVersionCode()<4)return false;
   Intent updated=new Intent(RESCUE+".UPDATED").setPackage(RESCUE).addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES|Intent.FLAG_RECEIVER_FOREGROUND);
   if(c.getPackageManager().queryBroadcastReceivers(updated,0).isEmpty())return false;
   c.sendBroadcast(updated);return true;
  }catch(Exception unavailable){return false;}}
  public void restart(String name)throws Exception{
   Intent launch=c.getPackageManager().getLaunchIntentForPackage(name);if(launch==null)throw new java.io.IOException("No launcher activity; reopen the app manually");
   ActivityManager am=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);
   ActivityManager.class.getMethod("forceStopPackage",String.class).invoke(am,name);
   c.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
  }
 });}
}
