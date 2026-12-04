// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import java.util.*;
import java.net.URI;
import org.commonmark.Extension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.safety.*;
/** Render upstream Markdown/HTML as a passive, styled document. */
public final class MarkdownDocument {
 public static String render(String markdown,String slug) {
  List<Extension> extensions=Arrays.asList(TablesExtension.create(),StrikethroughExtension.create());
  String html=HtmlRenderer.builder().extensions(extensions).build().render(Parser.builder().extensions(extensions).build().parse(markdown));
  String base="https://github.com/"+slug+"/blob/HEAD/";
  Document parsed=Jsoup.parseBodyFragment(html,base);
  for(Element image:parsed.select("img[src]")){
   String src=image.attr("src").replace(" ","%20");
   if(src.startsWith("//"))src="https:"+src;
   try{
    if(!src.startsWith("https://")&&!src.startsWith("http://")&&!src.startsWith("//"))
     src=URI.create("https://raw.githubusercontent.com/"+slug+"/HEAD/").resolve(src.startsWith("/")?src.substring(1):src).toString();
    else if(src.startsWith("https://github.com/")&&src.contains("/blob/"))src=src.replace("https://github.com/","https://raw.githubusercontent.com/").replace("/blob/","/");
    image.attr("src",src);
   }catch(Exception ignored){image.removeAttr("src");}
  }
  // Anchor destinations remain local; all other relative links resolve against the repository.
  for(Element a:parsed.select("a[href]"))if(!a.attr("href").startsWith("#"))a.attr("href",a.absUrl("href"));
  Set<String> ids=new HashSet<>();
  for(Element h:parsed.select("h1,h2,h3,h4,h5,h6")){
   String id=h.text().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]","").replace(' ','-');
   String unique=id;int n=1;while(!ids.add(unique))unique=id+"-"+n++;
   h.attr("id",unique);
  }
  Safelist safe=Safelist.relaxed().addTags("del","s","details","summary","kbd")
   .addAttributes(":all","id").addAttributes("p","align").addAttributes("details","open")
   .removeProtocols("img","src","http").removeProtocols("a","href","ftp","mailto").addProtocols("a","href","#")
   .preserveRelativeLinks(true);
  Document clean=new Cleaner(safe).clean(parsed);
  return "<!doctype html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>"
   +"<meta http-equiv='Content-Security-Policy' content=\"default-src 'none'; img-src https:; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'\">"
   +"<style>html{color-scheme:dark}body{margin:20px;background:#16191f;color:#f0f4f6;font:22px/1.5 sans-serif;overflow-wrap:anywhere}"
   +"h1{font-size:34px}h2{font-size:29px}h3{font-size:25px}h1,h2{border-bottom:1px solid #39434c;padding-bottom:8px}"
   +"a{color:#45d5a6}img{max-width:100%;height:auto}pre{overflow:auto;background:#0a0c0f;padding:16px;border-radius:8px}"
   +"code,kbd{font-family:monospace;background:#0a0c0f}pre code{white-space:pre}blockquote{border-left:4px solid #45d5a6;margin-left:0;padding-left:18px;color:#bac4cd}"
   +"table{display:block;overflow-x:auto;border-collapse:collapse;margin:18px 0}th,td{border:1px solid #46515c;padding:10px 14px}th{background:#252c34}"
   +"li{margin:7px 0}summary{cursor:pointer;color:#45d5a6}hr{border:0;border-top:1px solid #46515c}</style></head><body>"+clean.body().html()+"</body></html>";
 }
}
