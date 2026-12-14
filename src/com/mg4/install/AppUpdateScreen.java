// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.app.*;import android.content.*;import android.content.pm.*;import android.view.*;import android.widget.*;import org.json.*;import java.util.*;import java.util.concurrent.*;
/** UI and lightweight release checks. APK downloads start only after review. */
final class AppUpdateScreen {
 final MainActivity a;final ExecutorService worker=Executors.newSingleThreadExecutor();final Map<String,AppUpdates.Row> rows=new LinkedHashMap<>();final Map<String,Network.Asset> selected=new LinkedHashMap<>();
 boolean checking,closed,selectionTouched;String progress="";Dialog panel;LinearLayout content;
 AppUpdateScreen(MainActivity a){this.a=a;}
 boolean available(String repo){AppUpdates.Row r=rows.get(repo);PackageInfo installed=AppUpdates.installed(a,repo);if(r==null||installed==null||r.assets.isEmpty())return false;Integer order=AppUpdates.compare(r.assets.get(0).version,installed.versionName);return order!=null&&order>0;}
 void close(){closed=true;worker.shutdownNow();if(panel!=null)panel.dismiss();}
 void check(boolean manual){
  if(checking||closed)return;
  long last=a.getSharedPreferences("app_updates",0).getLong("checked",0);if(!manual&&System.currentTimeMillis()-last<6*3600000L){restore();a.render();return;}
  checking=true;selectionTouched=false;selected.clear();List<FeedParser.Repo> projects=new ArrayList<>(a.repos);progress="Finding installed apps…";draw();
  worker.execute(()->{List<AppUpdates.Row> found=new ArrayList<>();int total=0;for(FeedParser.Repo r:projects)if(AppUpdates.installed(a,r.slug)!=null)total++;final int count=total;int done=0;
   for(FeedParser.Repo r:projects){if(closed||Thread.currentThread().isInterrupted())return;if(AppUpdates.installed(a,r.slug)==null)continue;final int index=++done;a.runOnUiThread(()->{if(closed)return;progress="Checking app updates · "+index+" / "+count+" · "+r.name();draw();if(!a.loading&&!a.metricsLoading)a.sync.setText(progress);if(!InstallService.busy)a.status.setText(progress);});found.add(AppUpdates.check(a,r,a.beta));}
   a.runOnUiThread(()->{if(closed)return;checking=false;rows.clear();for(AppUpdates.Row r:found)rows.put(r.repo.slug,r);progress="Checked "+found.size()+" installed apps";defaults();save();draw();a.render();String summary=progress+" · "+rows.values().stream().filter(r->r.newer).count()+" updates available";if(!a.loading&&!a.metricsLoading)a.sync.setText(summary);if(!InstallService.busy)a.status.setText(summary);});
  });
 }
 void defaults(){if(selectionTouched)return;selected.clear();for(AppUpdates.Row r:rows.values())if(r.newer&&r.assets.size()==1)selected.put(r.repo.slug,r.assets.get(0));}
 void save(){try{JSONArray array=new JSONArray();for(AppUpdates.Row r:rows.values()){JSONArray assets=new JSONArray();for(Network.Asset asset:r.assets)assets.put(AppUpdates.asset(asset));array.put(new JSONObject().put("repo",r.repo.slug).put("message",r.message).put("assets",assets));}a.getSharedPreferences("app_updates",0).edit().putString("rows",array.toString()).putLong("checked",System.currentTimeMillis()).apply();}catch(Exception ignored){}}
 void restore(){try{JSONArray array=new JSONArray(a.getSharedPreferences("app_updates",0).getString("rows","[]"));rows.clear();for(int i=0;i<array.length();i++){JSONObject j=array.getJSONObject(i);AppUpdates.Row r=new AppUpdates.Row();r.repo=new FeedParser.Repo(j.getString("repo"),"");r.installed=AppUpdates.installed(a,r.repo.slug);if(r.installed==null)continue;r.message=j.optString("message");JSONArray assets=j.getJSONArray("assets");for(int k=0;k<assets.length();k++)r.assets.add(AppUpdates.asset(assets.getJSONObject(k)));if(!r.assets.isEmpty()){Integer comparison=AppUpdates.compare(r.assets.get(0).version,r.installed.versionName);r.newer=comparison!=null&&comparison>0;if(comparison!=null&&comparison<=0)r.message="No newer release version";}rows.put(r.repo.slug,r);}progress="Saved update check · use Check now to refresh";defaults();draw();}catch(Exception ignored){}}
 void show(){if(panel!=null&&panel.isShowing())return;if(!checking)restore();content=new LinearLayout(a);content.setOrientation(1);panel=new AppDialog(a).setTitle("App updates").setView(content).setPositiveButton("Review / Update all",(d,w)->review()).setNeutralButton("Check now",(d,w)->{check(true);show();}).setNegativeButton("Close",null).show();draw();if(rows.isEmpty()&&!checking)check(true);}
 void draw(){if(content==null||panel==null||!panel.isShowing())return;content.removeAllViews();content.addView(a.text(progress,18,MainActivity.ACCENT));
  content.addView(a.text("Updates install only when the downloaded APK is newer and matches the installed app. Nothing installs until you confirm.",15,MainActivity.MUTED));
  content.addView(a.button("Link an app installed elsewhere",false,()->linkProject()));
  if(UpdateQueue.active(a)){content.addView(a.text("Update queue in progress. Android may be waiting for installation confirmation.",17,MainActivity.ACCENT));if(!InstallService.busy&&!InstallSessions.pending(a))content.addView(a.button("Resume interrupted queue",false,()->{Intent next=UpdateQueue.current(a);if(next!=null)a.startForegroundService(next);}));content.addView(a.button("Cancel remaining updates",false,()->{a.startService(new Intent(a,InstallService.class).setAction("cancel"));draw();}));}
  String results=UpdateQueue.results(a);if(!results.isEmpty())content.addView(a.button("Last update results",false,()->a.dialog("App update results",results)));
  for(AppUpdates.Row r:rows.values()){
   r.installed=AppUpdates.installed(a,r.repo.slug);if(r.installed==null)continue;
   if(!r.assets.isEmpty()){Integer order=AppUpdates.compare(r.assets.get(0).version,r.installed.versionName);r.newer=order!=null&&order>0;if(order!=null)r.message=r.newer?"Update available":"No newer release version";}
   String label=r.repo.name()+" · installed "+r.installed.versionName+(r.assets.isEmpty()?"":" → release "+r.assets.get(0).version)+"\n"+r.message;
   content.addView(a.text(label,18,MainActivity.TEXT));
   if(r.newer&&!r.assets.isEmpty()){
    CheckBox choose=new CheckBox(a);choose.setTextSize(22);choose.setTextColor(MainActivity.TEXT);choose.setText("Include in update queue");choose.setMinHeight(a.dp(56));choose.setChecked(selected.containsKey(r.repo.slug));choose.setEnabled(!checking&&!UpdateQueue.active(a));content.addView(choose);
    choose.setOnCheckedChangeListener((b,on)->{selectionTouched=true;if(!on){selected.remove(r.repo.slug);return;}if(r.assets.size()==1){selected.put(r.repo.slug,r.assets.get(0));}else chooseAsset(r);});
    Network.Asset picked=selected.get(r.repo.slug);if(picked!=null)content.addView(a.text("Selected APK: "+picked.name,15,MainActivity.MUTED));
    if(r.assets.size()>1)content.addView(a.button("Choose APK variant",false,()->chooseAsset(r)));
   }else if(!r.assets.isEmpty()&&AppUpdates.compare(r.assets.get(0).version,r.installed.versionName)==null)content.addView(a.button("Review APK manually",false,()->{if(panel!=null)panel.dismiss();a.resolve(r.repo);}));
  }
  if(rows.isEmpty()&&!checking)content.addView(a.text("No tracked installed apps found. MG4Link and MG4Dash are recognised automatically. Successful installs made with this version are tracked; link older installs above.",18,MainActivity.TEXT));
 }
 void chooseAsset(AppUpdates.Row r){String[] labels=new String[r.assets.size()];for(int i=0;i<labels.length;i++)labels[i]=r.assets.get(i).label();new AppDialog(a).setTitle(r.repo.name()+" · choose update APK").setItems(labels,(d,n)->{selectionTouched=true;selected.put(r.repo.slug,r.assets.get(n));draw();}).setNegativeButton("Cancel",(d,w)->draw()).show();}
 void review(){
  if(checking){a.dialog("Check in progress","Wait for the current update check to finish.");return;}if(InstallService.busy||UpdateQueue.active(a)){a.dialog("Installation in progress","Wait for the current installation or cancel remaining queued updates.");return;}
  // With no explicit selection, Update all selects unambiguous releases only.

  List<Network.Asset> list=new ArrayList<>(selected.values());int ambiguous=0;for(AppUpdates.Row r:rows.values())if(r.newer&&r.assets.size()>1&&!selected.containsKey(r.repo.slug))ambiguous++;
  if(list.isEmpty()){a.dialog("Choose updates",ambiguous>0?"Choose an APK variant for each app before reviewing the queue.":"No updates selected or detected. Use Check now, or link installed apps.");show();return;}
  StringBuilder review=new StringBuilder("Your firmware: "+a.firmwareText()+"\n\n");for(Network.Asset asset:list){PackageInfo installed=AppUpdates.installed(a,asset.repo);review.append(asset.repo).append("\nInstalled ").append(installed==null?"not found":installed.versionName).append(" → ").append(asset.version).append("\n").append(asset.name).append("\n").append(Compatibility.label(Compatibility.asset(asset.repo,a.firmware,asset.version,asset.id),a.firmware)).append("\n\n");}
  if(ambiguous>0)review.append(ambiguous).append(" apps excluded: choose their APK variants first.\n\n");
  review.append("Compatibility is advisory. Unverified, unsupported or stale evidence may not suit your car. Confirm the selected APK variants. Updates install one at a time; failures are recorded and the queue continues. Cancellation stops remaining downloads, not an installation already committed to Android.");
  new AppDialog(a).setTitle("Review "+list.size()+" app updates").setMessage(review.toString()).setPositiveButton("Install "+list.size()+" updates",(d,w)->{try{
   if(a.checkSelfPermission("android.permission.INSTALL_PACKAGES")!=PackageManager.PERMISSION_GRANTED&&!a.getPackageManager().canRequestPackageInstalls()){a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+a.getPackageName())));a.dialog("Allow installation","Enable installation permission, then review the update queue again.");return;}
   for(Network.Asset asset:list)asset.reviewedFirmware=a.firmware;UpdateQueue.start(a,list);selected.clear();a.status.setText("Starting app update queue…");
  }catch(Exception e){a.dialog("Cannot start updates",e.getMessage());}}).setNegativeButton("Back",(d,w)->show()).show();
 }
 void linkProject(){List<FeedParser.Repo> projects=new ArrayList<>(a.repos);projects.sort(Comparator.comparing(r->r.slug.toLowerCase(Locale.ROOT)));String[] names=new String[projects.size()];for(int i=0;i<names.length;i++)names[i]=projects.get(i).slug;new AppDialog(a).setTitle("Choose the GitHub project").setItems(names,(d,n)->linkPackage(projects.get(n))).setNegativeButton("Cancel",null).show();}
 void linkPackage(FeedParser.Repo repo){List<PackageInfo> installed=new ArrayList<>();for(PackageInfo p:a.getPackageManager().getInstalledPackages(0))if(!p.packageName.equals(a.getPackageName())&&a.getPackageManager().getLaunchIntentForPackage(p.packageName)!=null)installed.add(p);installed.sort(Comparator.comparing(p->p.packageName));String[] names=new String[installed.size()];for(int i=0;i<names.length;i++){PackageInfo p=installed.get(i);names[i]=a.getPackageManager().getApplicationLabel(p.applicationInfo)+" · "+p.versionName+"\n"+p.packageName;}
  new AppDialog(a).setTitle("Link "+repo.name()+" to installed app").setItems(names,(d,n)->{PackageInfo p=installed.get(n);new AppDialog(a).setTitle("Confirm app link").setMessage(repo.slug+"\n→ "+p.packageName+"\n\nUpdates will require this package and its signing certificate. Wrong links will not install.").setPositiveButton("Link and check",(x,w)->{AppUpdates.link(a,repo.slug,p.packageName);check(true);draw();}).setNegativeButton("Cancel",null).show();}).setNegativeButton("Cancel",null).show();
 }
}
