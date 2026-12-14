// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.content.*;import org.json.*;import java.util.*;
/** Durable sequential queue. A committed install advances only on its terminal result. */
public final class UpdateQueue {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("app_update_queue",0);}
 public static boolean active(Context c){return !prefs(c).getString("items","[]").equals("[]");}
 static synchronized void start(Context c,List<Network.Asset> assets)throws Exception{
  if(active(c)||InstallService.busy)throw new IllegalStateException("An installation is already in progress");JSONArray list=new JSONArray();Set<String> packages=new HashSet<>();for(Network.Asset a:assets){if(a.expectedPackage.isEmpty()||!packages.add(a.expectedPackage))throw new IllegalArgumentException("Choose only one project per installed app");list.put(AppUpdates.asset(a));}
  if(!prefs(c).edit().putString("items",list.toString()).putString("results","").putInt("done",0).putInt("total",assets.size()).commit())throw new java.io.IOException("Could not save update queue");
  Intent next=current(c);if(next!=null)c.startForegroundService(next);
 }
 static Intent current(Context c){try{JSONArray a=new JSONArray(prefs(c).getString("items","[]"));if(a.length()==0)return null;return AppUpdates.intent(c,AppUpdates.asset(a.getJSONObject(0))).putExtra("queued",true);}catch(Exception e){return null;}}
 static String progress(Context c){return "Update "+(prefs(c).getInt("done",0)+1)+" / "+prefs(c).getInt("total",0)+" · ";}
 static synchronized Intent complete(Context c,String result){try{JSONArray a=new JSONArray(prefs(c).getString("items","[]"));if(a.length()==0)return null;JSONArray rest=new JSONArray();for(int i=1;i<a.length();i++)rest.put(a.get(i));String line=a.getJSONObject(0).optString("repo")+": "+result;
  prefs(c).edit().putString("items",rest.toString()).putInt("done",prefs(c).getInt("done",0)+1).putString("results",prefs(c).getString("results","")+line+"\n").commit();return current(c);
 }catch(Exception e){cancel(c);return null;}}
 public static synchronized void cancel(Context c){prefs(c).edit().putString("items","[]").putString("results",prefs(c).getString("results","")+"Remaining updates cancelled.\n").commit();}
 public static String results(Context c){return prefs(c).getString("results","");}
}
