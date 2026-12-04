// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.text.method.LinkMovementMethod;
import android.view.*;
import android.widget.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import java.util.*;
import java.io.*;
import java.util.concurrent.*;
/** Native document rows: safe for the system UID, no browser engine required. */
public final class NativeDocument extends ListView {
 public static final class Block {
  Spanned text;String code,url,alt;List<List<Spanned>> cells;
 }
 public static List<Block> prepare(String html){
  List<Block> out=new ArrayList<>();walk(Jsoup.parse(html).body(),out);
  return out;
 }
 private static void text(String html,List<Block> out){
  Spanned formatted=Html.fromHtml(html,Html.FROM_HTML_MODE_COMPACT);
  if(!formatted.toString().trim().isEmpty()){Block b=new Block();b.text=formatted;out.add(b);}
 }
 private static void walk(Element parent,List<Block> out){
  StringBuilder buffer=new StringBuilder();
  for(Node node:parent.childNodes()){
   if(node instanceof Element){
    Element e=(Element)node;String tag=e.tagName();
    if(tag.equals("table")||tag.equals("pre")||tag.equals("img")||!e.select("table,pre,img").isEmpty()){
     text(buffer.toString(),out);buffer.setLength(0);
     if(tag.equals("table")){
      Block b=new Block();b.cells=new ArrayList<>();
      for(Element row:e.select("tr")){List<Spanned> cells=new ArrayList<>();for(Element cell:row.children())if(cell.tagName().equals("td")||cell.tagName().equals("th"))cells.add(Html.fromHtml(cell.tagName().equals("th")?"<b>"+cell.html()+"</b>":cell.html(),Html.FROM_HTML_MODE_COMPACT));if(!cells.isEmpty())b.cells.add(cells);}
      out.add(b);
     }else if(tag.equals("pre")){Block b=new Block();b.code=e.wholeText();out.add(b);}
     else if(tag.equals("img")){if(e.attr("src").startsWith("https://")){Block b=new Block();b.url=e.attr("src");b.alt=e.attr("alt");out.add(b);}}
     else walk(e,out);
     continue;
    }
   }
   buffer.append(node.outerHtml());
   if(node instanceof Element&&((Element)node).tagName().matches("p|h[1-6]|ul|ol|blockquote|hr|details")){text(buffer.toString(),out);buffer.setLength(0);}
  }
  text(buffer.toString(),out);
 }
 final ExecutorService images=Executors.newSingleThreadExecutor();
 final Map<String,Bitmap> imageCache=new LinkedHashMap<>();
 final Set<String> loadingImages=new HashSet<>();
 final Map<String,String> imageErrors=new HashMap<>();
 volatile boolean closed;
 final Set<String> availableImages=new HashSet<>();
 final Map<String,File> imageFiles=new HashMap<>(); // Worker-owned, cleared after pending tasks stop.
 final Set<String> imageUrls=new LinkedHashSet<>();
 long diskBytes;
 boolean loadAll;
 TextView allImagesButton;
 void changed(){((BaseAdapter)getAdapter()).notifyDataSetChanged();updateImageButton();}
 public void bindImageButton(TextView button){allImagesButton=button;button.setVisibility(imageUrls.isEmpty()?View.GONE:View.VISIBLE);button.setOnClickListener(v->loadAllImages());updateImageButton();}
 void updateImageButton(){if(allImagesButton==null)return;boolean busy=!loadingImages.isEmpty();allImagesButton.setEnabled(!busy);allImagesButton.setText(busy?"Loading images · "+availableImages.size()+" / "+imageUrls.size():availableImages.containsAll(imageUrls)?"All images loaded":loadAll?"Retry missing images ("+imageErrors.size()+")":"Load all images ("+imageUrls.size()+")");if(!busy&&availableImages.containsAll(imageUrls))allImagesButton.setEnabled(false);}
 public void loadAllImages(){if(closed)return;loadAll=true;for(String url:imageUrls)if(!availableImages.contains(url))requestImage(url);updateImageButton();}
 void requestImage(String url){
  if(closed||!loadingImages.add(url))return;
  imageErrors.remove(url);updateImageButton();
  images.execute(()->{
   if(closed)return;
   Bitmap bitmap=null;
   try{
    File file=imageFiles.get(url);
    bitmap=file==null?DocumentImage.load(url):BitmapFactory.decodeFile(file.getAbsolutePath());
    if(bitmap==null)throw new IOException("Image unavailable");
    if(closed){bitmap.recycle();return;}
    if(file==null){
     file=File.createTempFile("readme-", ".png",getContext().getCacheDir());
     try(FileOutputStream out=new FileOutputStream(file)){if(!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Could not cache image");}
     catch(Exception e){file.delete();throw e;}
     if(diskBytes+file.length()>64L*1024*1024){file.delete();throw new IOException("Document image cache is full");}
     diskBytes+=file.length();imageFiles.put(url,file);
    }
    final Bitmap ready=bitmap;
    post(()->{if(closed){ready.recycle();return;}loadingImages.remove(url);availableImages.add(url);
     long bytes=ready.getAllocationByteCount();for(Bitmap b:imageCache.values())bytes+=b.getAllocationByteCount();
     Iterator<Bitmap> it=imageCache.values().iterator();while(bytes>32L*1024*1024&&it.hasNext()){bytes-=it.next().getAllocationByteCount();it.remove();}
     imageCache.put(url,ready);changed();});
   }catch(Exception failure){if(bitmap!=null)bitmap.recycle();post(()->{if(!closed){loadingImages.remove(url);String message=failure.getMessage();imageErrors.put(url,message==null?"Image unavailable":message);changed();}});}
  });
 }

 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(CharSequence s){TextView t=new TextView(getContext());t.setText(s);t.setTextSize(22);t.setTextColor(0xfff0f4f6);t.setLinkTextColor(0xff45d5a6);t.setMovementMethod(LinkMovementMethod.getInstance());t.setPadding(dp(12),dp(10),dp(12),dp(10));t.setLineSpacing(dp(3),1);return t;}
 public NativeDocument(Context context,List<Block> blocks){
  super(context);setTag("native-document");setBackgroundColor(0xff16191f);setDivider(null);setCacheColorHint(0xff16191f);
  for(Block b:blocks)if(b.url!=null)imageUrls.add(b.url);
  setAdapter(new BaseAdapter(){
   public int getCount(){return blocks.size();}
   public Object getItem(int i){return blocks.get(i);}
   public long getItemId(int i){return i;}
   public boolean isEnabled(int i){return false;}
   public View getView(int i,View recycled,ViewGroup parent){
    Block b=blocks.get(i);
    if(b.text!=null)return label(b.text);
    if(b.code!=null){TextView t=label(b.code);t.setTypeface(Typeface.MONOSPACE);t.setTextSize(20);t.setTextIsSelectable(true);t.setBackgroundColor(0xff0a0c0f);HorizontalScrollView h=new HorizontalScrollView(getContext());h.addView(t);return h;}
    if(b.cells!=null){
     TableLayout table=new TableLayout(getContext());for(List<Spanned> row:b.cells){TableRow tr=new TableRow(getContext());for(Spanned cell:row){TextView t=label(cell);t.setMinWidth(dp(190));t.setMaxWidth(dp(420));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff1e222a);bg.setStroke(dp(1),0xff46515c);t.setBackground(bg);tr.addView(t);}table.addView(tr);}
     HorizontalScrollView h=new HorizontalScrollView(getContext());h.addView(table);return h;
    }
    LinearLayout box=new LinearLayout(getContext());box.setOrientation(1);Bitmap cached=imageCache.get(b.url);
    if(cached!=null){addImage(box,cached);return box;}
    String error=imageErrors.get(b.url);
    TextView load=label(loadingImages.contains(b.url)?"Loading image…":error!=null?error+" · tap to retry":"View image · "+(b.alt.isEmpty()?"project image":b.alt));
    load.setTextColor(0xff45d5a6);load.setMinHeight(dp(56));load.setEnabled(!loadingImages.contains(b.url));box.addView(load);
    load.setOnClickListener(v->{requestImage(b.url);notifyDataSetChanged();});
    if(availableImages.contains(b.url)&&!loadingImages.contains(b.url)&&error==null)requestImage(b.url);
    return box;
   }
  });
 }
 void addImage(LinearLayout box,Bitmap bitmap){ImageView image=new ImageView(getContext());image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setImageBitmap(bitmap);int available=Math.max(1,(getWidth()>0?getWidth():getResources().getDisplayMetrics().widthPixels)-dp(24));float scale=Math.min(1f,Math.min((float)available/bitmap.getWidth(),(float)dp(700)/bitmap.getHeight()));box.addView(image,new LinearLayout.LayoutParams(Math.max(1,Math.round(bitmap.getWidth()*scale)),Math.max(1,Math.round(bitmap.getHeight()*scale))));}
 public void close(){if(closed)return;closed=true;images.execute(()->{for(File file:imageFiles.values())file.delete();imageFiles.clear();});images.shutdown();imageCache.clear();setAdapter(null);}
}
