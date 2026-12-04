package com.mg4.install.tests;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import java.lang.reflect.*;import com.mg4.install.*;
public class RenderedReaderTest extends Instrumentation{
 Activity activity;Dialog dialog;NativeDocument web;Throwable error;
 NativeDocument find(View v){if(v instanceof NativeDocument)return (NativeDocument)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){NativeDocument w=find(((ViewGroup)v).getChildAt(i));if(w!=null)return w;}return null;}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
 if(android.os.Process.myUid()==1000){final boolean[] blocked={false};runOnMainSync(()->{try{new android.webkit.WebView(getTargetContext());}catch(UnsupportedOperationException expected){blocked[0]=expected.getMessage().contains("privileged");}});if(!blocked[0])throw new AssertionError("Expected system-UID WebView restriction");}
 java.util.List<NativeDocument.Block> simple=NativeDocument.prepare(MarkdownDocument.render("# Heading\n\n**Bold** and *italic*\n\n<p>Embedded <b>HTML</b></p>\n\n| Firmware | Status |\n|---|---|\n| SWI165 | Supported |","test/project"));
 if(simple.size()<2)throw new AssertionError("Native text and table blocks");
 activity=startActivitySync(new Intent().setClassName(getTargetContext().getPackageName(),"com.mg4.install.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 runOnMainSync(()->{try{Method m=MainActivity.class.getDeclaredMethod("readProject",FeedParser.Repo.class,boolean.class,boolean.class);m.setAccessible(true);m.invoke(activity,new FeedParser.Repo("jamakr4/MG4-360-Camera-App",""),false,false);Field f=MainActivity.class.getDeclaredField("projectReader");f.setAccessible(true);dialog=(Dialog)f.get(activity);}catch(Throwable e){error=e;}});
 for(int i=0;i<70;i++){Thread.sleep(1000);runOnMainSync(()->web=find(dialog.getWindow().getDecorView()));if(web!=null)break;}
 if(error!=null)throw new Exception(error);if(web==null)throw new AssertionError("Live camera README did not render");
 Thread.sleep(2000);
 runOnMainSync(()->{if(web.getAdapter()==null||web.getAdapter().getCount()<1)error=new AssertionError("Reader settings or rendered content");});
 if(error!=null)throw new Exception(error);
 android.graphics.Bitmap shot=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),"rendered-camera.png"))){shot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}shot.recycle();
 result.putString("stream","PASS: live camera README rendered natively; UID="+android.os.Process.myUid()+"\n");finish(-1,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(1,result);}
 finally{if(dialog!=null)runOnMainSync(()->dialog.dismiss());}
 }
}
