// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.content.*;import android.content.pm.*;import org.json.*;
public final class InstallSessions {
 static boolean pending(Context c){return !c.getSharedPreferences("install_sessions",0).getAll().isEmpty();}
 static void save(Context c,int id,String pkg,Intent request)throws Exception{JSONObject j=new JSONObject().put("package",pkg).put("repo",request.getStringExtra("repo")).put("queued",request.getBooleanExtra("queued",false));if(!c.getSharedPreferences("install_sessions",0).edit().putString("s"+id,j.toString()).commit())throw new java.io.IOException("Could not save install session");}
 static void remove(Context c,int id){c.getSharedPreferences("install_sessions",0).edit().remove("s"+id).commit();}
 static synchronized JSONObject take(Context c,int id){String text=c.getSharedPreferences("install_sessions",0).getString("s"+id,"");if(text.isEmpty())return null;remove(c,id);try{return new JSONObject(text);}catch(Exception e){return null;}}
 static void result(Context c,Intent result){c.startForegroundService(new Intent(c,InstallService.class).setAction("result").putExtra("session",result.getIntExtra(PackageInstaller.EXTRA_SESSION_ID,-1)).putExtra("success",result.getIntExtra(PackageInstaller.EXTRA_STATUS,1)==PackageInstaller.STATUS_SUCCESS).putExtra("package",result.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME)).putExtra("message",result.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)));}
}
