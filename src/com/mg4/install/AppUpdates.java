// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.content.*;import android.content.pm.*;import org.json.*;import java.util.*;import java.io.*;
/** Package identity is learned from successfully installed APKs, never guessed from a display name. */
public final class AppUpdates {
 public static String packageFor(Context c,String repo){String saved=c.getSharedPreferences("app_packages",0).getString(repo.toLowerCase(Locale.ROOT),"");if(!saved.isEmpty())return saved;if(repo.equalsIgnoreCase("Skittle6938/MG4Link"))return Android9Update.LINK;if(repo.equalsIgnoreCase("Skittle6938/MG4Dash"))return Android9Update.DASH;return "";}
 public static void link(Context c,String repo,String pkg){c.getSharedPreferences("app_packages",0).edit().putString(repo.toLowerCase(Locale.ROOT),pkg).apply();}
 public static PackageInfo installed(Context c,String repo){try{return c.getPackageManager().getPackageInfo(packageFor(c,repo),0);}catch(Exception absent){return null;}}
 // Only plain numeric release versions are compared. Other schemes need a manual APK review.
 public static Integer compare(String online,String installed){
  String a=online==null?"":online.trim().replaceFirst("^[vV]", ""),b=installed==null?"":installed.trim().replaceFirst("^[vV]", "");
  if(!a.matches("[0-9]+(\\.[0-9]+){0,3}")||!b.matches("[0-9]+(\\.[0-9]+){0,3}"))return null;
  String[] x=a.split("\\."),y=b.split("\\.");try{for(int i=0;i<Math.max(x.length,y.length);i++){long l=i<x.length?Long.parseLong(x[i]):0,r=i<y.length?Long.parseLong(y[i]):0;if(l!=r)return Long.compare(l,r);}return 0;}catch(NumberFormatException invalid){return null;}
 }
 public static void validate(Context c,File apk,String expected)throws Exception{
  PackageManager pm=c.getPackageManager();PackageInfo old=pm.getPackageInfo(expected,PackageManager.GET_SIGNATURES),next=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNATURES);
  if(next==null||!expected.equals(next.packageName))throw new IOException("APK package does not match the installed app");
  if(next.getLongVersionCode()<=old.getLongVersionCode())throw new IOException("Skipped: installed version is already the same or newer");
  if(!UpdatePolicy.signatures(SelfUpdater.signatures(old),SelfUpdater.signatures(next)))throw new IOException("APK signing certificate does not match the installed app");
 }
 static JSONObject asset(Network.Asset a)throws Exception{return new JSONObject().put("name",a.name).put("url",a.url).put("version",a.version).put("digest",a.digest==null?"":a.digest).put("size",a.size).put("id",a.id).put("repo",a.repo).put("package",a.expectedPackage).put("firmware",a.reviewedFirmware);}
 static Network.Asset asset(JSONObject j){Network.Asset a=new Network.Asset(j.optString("name"),j.optString("url"),j.optString("version"),j.optString("digest"),j.optLong("size"));a.id=j.optLong("id");a.repo=j.optString("repo");a.expectedPackage=j.optString("package");a.reviewedFirmware=j.optInt("firmware");return a;}
 static Intent intent(Context c,Network.Asset a){return new Intent(c,InstallService.class).putExtra("confirmedInstall",true).putExtra("url",a.url).putExtra("name",a.name).putExtra("size",a.size).putExtra("digest",a.digest).putExtra("repo",a.repo).putExtra("version",a.version).putExtra("expectedPackage",a.expectedPackage).putExtra("reviewed",a.reviewedFirmware);}
 public static final class Row {FeedParser.Repo repo;PackageInfo installed;List<Network.Asset> assets=new ArrayList<>();String message="";boolean newer;}
 static Row check(Context c,FeedParser.Repo repo,boolean beta){Row r=new Row();r.repo=repo;r.installed=installed(c,repo.slug);if(r.installed==null)return r;
  try{r.assets=Network.assets(repo.slug,beta);if(r.assets.isEmpty()){r.message="No published APK";return r;}for(Network.Asset a:r.assets){a.repo=repo.slug;a.expectedPackage=r.installed.packageName;}
   Integer order=compare(r.assets.get(0).version,r.installed.versionName);r.newer=order!=null&&order>0;r.message=order==null?"Version format needs manual review":order>0?"Update available": "No newer release version";
  }catch(Exception e){r.message="Check failed: "+e.getMessage();}return r;
 }
}
