package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import android.graphics.*;
import java.lang.reflect.*;import java.util.*;import com.mg4.install.*;
public class ImageReleaseTest extends Instrumentation {
 Activity activity;Dialog dialog;NativeDocument document;Throwable error;int checks;
 Object field(Object object,String name)throws Exception{Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
 void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 NativeDocument find(View v){if(v instanceof NativeDocument)return (NativeDocument)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){NativeDocument n=find(((ViewGroup)v).getChildAt(i));if(n!=null)return n;}return null;}
 boolean hasImage(View v){if(v instanceof ImageView)return ((ImageView)v).getDrawable()!=null;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)if(hasImage(((ViewGroup)v).getChildAt(i)))return true;return false;}
 void open(boolean notes)throws Exception{
  document=null;runOnMainSync(()->{try{if(dialog!=null)dialog.dismiss();Method m=MainActivity.class.getDeclaredMethod("readProject",FeedParser.Repo.class,boolean.class,boolean.class);m.setAccessible(true);m.invoke(activity,new FeedParser.Repo("jamakr4/MG4-360-Camera-App",""),notes,false);dialog=(Dialog)field(activity,"projectReader");}catch(Throwable e){error=e;}});
  for(int i=0;i<60;i++){Thread.sleep(500);runOnMainSync(()->document=find(dialog.getWindow().getDecorView()));if(error!=null)throw new Exception(error);if(document!=null)return;}
  throw new AssertionError("Reader did not display native content");
 }
 void imageRow(String alt)throws Exception{
  final int[] index={-1};final String[] url={null};
  runOnMainSync(()->{try{for(int i=0;i<document.getAdapter().getCount();i++){Object b=document.getAdapter().getItem(i);if(alt.equals(field(b,"alt"))){index[0]=i;url[0]=(String)field(b,"url");break;}}if(index[0]<0)throw new AssertionError("Image row "+alt);document.setSelection(index[0]);}catch(Throwable e){error=e;}});
  if(error!=null)throw new Exception(error);Thread.sleep(250);
  runOnMainSync(()->{View row=document.getAdapter().getView(index[0],null,document);((ViewGroup)row).getChildAt(0).performClick();document.invalidateViews();});
  boolean loaded=false;for(int i=0;i<60;i++){Thread.sleep(500);final boolean[] ready={false};runOnMainSync(()->{try{ready[0]=((Map)field(document,"imageCache")).containsKey(url[0]);}catch(Throwable e){error=e;}});if(ready[0]){loaded=true;break;}}
  check(loaded,"Image loaded after row redraw: "+alt);
  runOnMainSync(()->{check(hasImage(document.getAdapter().getView(index[0],null,document)),"Redrawn row contains bitmap: "+alt);document.setSelection(index[0]);});
 }
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
  Bitmap png=DocumentImage.load("https://raw.githubusercontent.com/jamakr4/MG4-360-Camera-App/HEAD/images/app-icon/ic_launcher_512.png");check(png.getWidth()==512,"Live camera PNG decoded");png.recycle();
  Bitmap gif=DocumentImage.load("https://raw.githubusercontent.com/jamakr4/MG4-360-Camera-App/HEAD/images/blinker_cam_v2.gif");check(gif.getWidth()>0&&gif.getWidth()<=1600,"Live camera GIF preview decoded");gif.recycle();
  Bitmap svg=DocumentImage.load("https://img.shields.io/badge/platform-MG4%20AAOS%209-0a7f5a");check(svg.getWidth()>0&&svg.getHeight()>0,"Live camera SVG badge decoded");svg.recycle();
  for(String slug:Arrays.asList("jamakr4/MG4-360-Camera-App","suchhodler-boop/MG4Zorst","malys/EVTasker")){
   String notes=ReleaseNotes.fetch(slug,url->{if(url.startsWith("https://api.github.com/"))throw new java.io.IOException("GitHub request limit reached");return Network.get(url);},false);
   check(notes.contains("<h2>")&&!notes.contains("request limit reached"),"Real public notes after simulated API limit: "+slug);
  }
  String skip=ReleaseNotes.fetch("jamakr4/MG4-360-Camera-App",url->{if(url.startsWith("https://api.github.com/"))throw new AssertionError("API called despite known limit");return Network.get(url);},true);
  check(skip.contains("<h2>"),"Known API limit skips API request");
  check(ReleaseNotes.fromPage("<p>There aren’t any releases here</p>","test/empty").contains("No published"),"No release page");
  boolean rejected=false;try{ReleaseNotes.fromPage("<p>Sign in</p>","test/repo");}catch(java.io.IOException expected){rejected=true;}check(rejected,"Unexpected HTML not reported as empty notes");
  getTargetContext().getSharedPreferences("updates",0).edit().putBoolean("autoCheck",false).commit();
  activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  open(false);imageRow("MG4 Camera Mod app icon");imageRow("Platform");
  Thread.sleep(400);android.graphics.Bitmap shot=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"reader-svg.png"))){shot.compress(Bitmap.CompressFormat.PNG,100,out);}shot.recycle();
  runOnMainSync(()->document.loadAllImages());
  for(int i=0;i<180;i++){Thread.sleep(500);final boolean[] done={false};runOnMainSync(()->{try{done[0]=((Set)field(document,"loadingImages")).isEmpty();}catch(Exception e){error=e;}});if(done[0])break;}
  runOnMainSync(()->{try{check(((Set)field(document,"availableImages")).size()==((Set)field(document,"imageUrls")).size(),"Every image in the live camera README loaded; errors: "+field(document,"imageErrors"));document.setSelection(0);}catch(Exception e){error=e;}});
  if(error!=null)throw new Exception(error);
  Thread.sleep(400);shot=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"reader-all-images.png"))){shot.compress(Bitmap.CompressFormat.PNG,100,out);}shot.recycle();
  final NativeDocument[] bulk={null};final TextView[] bulkButton={null};
  final String bulkHtml="<img src='https://raw.githubusercontent.com/jamakr4/MG4-360-Camera-App/HEAD/images/app-icon/ic_launcher_512.png'><img src='https://raw.githubusercontent.com/jamakr4/MG4-360-Camera-App/HEAD/images/blinker_cam_v2.gif'><img src='https://img.shields.io/badge/platform-MG4%20AAOS%209-0a7f5a'><img src='https://img.shields.io/badge/platform-MG4%20AAOS%209-0a7f5a'>";
  runOnMainSync(()->{bulk[0]=new NativeDocument(activity,NativeDocument.prepare(bulkHtml));bulkButton[0]=new TextView(activity);bulk[0].bindImageButton(bulkButton[0]);dialog.dismiss();dialog=new AppDialog(activity).setTitle("Bulk image test").setView(bulk[0]).setPositiveButton("Close",null).show();bulkButton[0].performClick();check(!bulkButton[0].isEnabled(),"Bulk button disabled while downloading");});
  for(int i=0;i<120;i++){Thread.sleep(500);final boolean[] done={false};runOnMainSync(()->done[0]=bulkButton[0].getText().toString().equals("All images loaded"));if(done[0])break;}
  runOnMainSync(()->{try{check(((Set)field(bulk[0],"availableImages")).size()==3,"All three unique live images loaded (including offscreen)");check(((Map)field(bulk[0],"imageErrors")).isEmpty(),"Bulk image load has no failures");check(bulkButton[0].getText().toString().equals("All images loaded"),"Bulk progress completes");((Map)field(bulk[0],"imageCache")).clear();bulk[0].getAdapter().getView(0,null,bulk[0]);}catch(Exception e){error=e;}});
  if(error!=null)throw new Exception(error);
  for(int i=0;i<40;i++){Thread.sleep(100);final boolean[] ready={false};runOnMainSync(()->{try{ready[0]=!((Map)field(bulk[0],"imageCache")).isEmpty();}catch(Exception e){error=e;}});if(ready[0])break;}
  runOnMainSync(()->check(hasImage(bulk[0].getAdapter().getView(0,null,bulk[0])),"Evicted image reloads from local cache"));
  java.util.concurrent.ExecutorService executor=(java.util.concurrent.ExecutorService)field(bulk[0],"images");runOnMainSync(()->{bulk[0].close();bulk[0].close();});check(executor.awaitTermination(10,java.util.concurrent.TimeUnit.SECONDS),"Bulk image worker stops on close");check(((Map)field(bulk[0],"imageFiles")).isEmpty(),"Temporary image files cleaned on close");
  LiveCompatibility.apiLimited=true;open(true);check(document.getAdapter().getCount()>1,"Release notes open natively in app");
  Thread.sleep(400);shot=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"reader-releases.png"))){shot.compress(Bitmap.CompressFormat.PNG,100,out);}shot.recycle();
  result.putString("stream","PASS: "+checks+" image/release-note checks on UID "+android.os.Process.myUid()+"\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}
 finally{if(dialog!=null)runOnMainSync(()->dialog.dismiss());}
 }
}
