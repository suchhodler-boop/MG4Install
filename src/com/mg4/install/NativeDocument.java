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
 boolean closed;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(CharSequence s){TextView t=new TextView(getContext());t.setText(s);t.setTextSize(22);t.setTextColor(0xfff0f4f6);t.setLinkTextColor(0xff45d5a6);t.setMovementMethod(LinkMovementMethod.getInstance());t.setPadding(dp(12),dp(10),dp(12),dp(10));t.setLineSpacing(dp(3),1);return t;}
 public NativeDocument(Context context,List<Block> blocks){
  super(context);setTag("native-document");setBackgroundColor(0xff16191f);setDivider(null);setCacheColorHint(0xff16191f);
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
    TextView load=label("View image · "+(b.alt.isEmpty()?"project image":b.alt));load.setTextColor(0xff45d5a6);load.setMinHeight(dp(56));box.addView(load);
    load.setOnClickListener(v->{load.setEnabled(false);load.setText("Loading image…");images.execute(()->{
     try{
      java.net.HttpURLConnection c=Network.connect(b.url);byte[] bytes;
      try(java.io.InputStream in=c.getInputStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream()){
       byte[] chunk=new byte[8192];int n;while((n=in.read(chunk))!=-1){if(out.size()+n>5*1024*1024)throw new java.io.IOException("Image exceeds 5 MB");out.write(chunk,0,n);}bytes=out.toByteArray();
      }finally{c.disconnect();}
      BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
      if(options.outWidth<=0||options.outHeight<=0)throw new java.io.IOException("Image format not supported");
      options.inSampleSize=1;while(options.outWidth/options.inSampleSize>1600||options.outHeight/options.inSampleSize>1200)options.inSampleSize*=2;
      options.inJustDecodeBounds=false;Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
      if(bitmap==null)throw new java.io.IOException("Image format not supported");
      post(()->{if(closed){bitmap.recycle();return;}if(imageCache.size()>=4)imageCache.remove(imageCache.keySet().iterator().next());imageCache.put(b.url,bitmap);box.removeAllViews();addImage(box,bitmap);});
     }catch(Exception failure){post(()->{if(!closed){load.setText("Image unavailable · tap to retry");load.setEnabled(true);}});}
    });});
    return box;
   }
  });
 }
 void addImage(LinearLayout box,Bitmap bitmap){ImageView image=new ImageView(getContext());image.setAdjustViewBounds(true);image.setMaxHeight(dp(700));image.setImageBitmap(bitmap);box.addView(image,new LinearLayout.LayoutParams(-1,-2));}
 public void close(){closed=true;images.shutdownNow();imageCache.clear();setAdapter(null);}
}
