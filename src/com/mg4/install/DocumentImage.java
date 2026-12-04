// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import android.graphics.*;
import com.caverock.androidsvg.SVG;
import java.io.*;
import java.net.*;
/** Bounded native decoding for repository pictures, GIF previews and SVG badges. */
public final class DocumentImage {
 public static Bitmap load(String url)throws Exception{
  HttpURLConnection c=Network.connect(url);byte[] bytes;String type=c.getContentType();
  try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] chunk=new byte[8192];int n;
   while((n=in.read(chunk))!=-1){if(Thread.currentThread().isInterrupted())throw new IOException("Image loading cancelled");if(out.size()+n>20*1024*1024)throw new IOException("Image exceeds 20 MB");out.write(chunk,0,n);}
   bytes=out.toByteArray();
  }finally{c.disconnect();}
  return decode(bytes,type);
 }
 public static Bitmap decode(byte[] bytes,String type)throws Exception{
  String prefix=new String(bytes,0,Math.min(bytes.length,2048),java.nio.charset.StandardCharsets.UTF_8);
  if((type!=null&&type.toLowerCase(java.util.Locale.ROOT).contains("svg"))||prefix.contains("<svg")){
   SVG.setInternalEntitiesEnabled(false);
   SVG svg=SVG.getFromInputStream(new ByteArrayInputStream(bytes));
   float w=svg.getDocumentWidth(),h=svg.getDocumentHeight();
   RectF vb=svg.getDocumentViewBox();if(w<=0||h<=0){w=vb==null?800:vb.width();h=vb==null?400:vb.height();}
   if(!Float.isFinite(w)||!Float.isFinite(h)||w<=0||h<=0)throw new IOException("Invalid SVG dimensions");
   float scale=Math.min(2f,Math.min(1600f/w,1200f/h));int width=Math.max(1,Math.round(w*scale)),height=Math.max(1,Math.round(h*scale));
   Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);svg.setDocumentWidth(width);svg.setDocumentHeight(height);svg.renderToCanvas(new Canvas(bitmap));return bitmap;
  }
  BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
  if(options.outWidth<=0||options.outHeight<=0)throw new IOException("Image format not supported");
  options.inSampleSize=1;while(options.outWidth/options.inSampleSize>1600||options.outHeight/options.inSampleSize>1200)options.inSampleSize*=2;
  options.inJustDecodeBounds=false;Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
  if(bitmap==null)throw new IOException("Image format not supported");return bitmap;
 }
}
