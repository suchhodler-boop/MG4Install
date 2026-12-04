// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import org.json.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import java.io.IOException;
/** API notes with a public-page fallback independent of the API request quota. */
public final class ReleaseNotes {
 public interface Fetcher {String get(String url)throws Exception;}
 public static String fetch(String slug)throws Exception{return fetch(slug,Network::get,LiveCompatibility.apiLimited);}
 public static String fetch(String slug,Fetcher fetcher,boolean apiLimited)throws Exception{
  if(!apiLimited)try{
   JSONArray all=new JSONArray(fetcher.get("https://api.github.com/repos/"+slug+"/releases?per_page=10"));
   StringBuilder out=new StringBuilder();
   for(int i=0;i<all.length();i++){
    JSONObject release=all.getJSONObject(i);if(release.optBoolean("draft"))continue;
    out.append("## ").append(release.optString("name",release.optString("tag_name"))).append(" · ").append(release.optString("tag_name"));
    if(release.optBoolean("prerelease"))out.append(" (pre-release)");
    String body=release.optString("body","");out.append("\n\n").append(body.isEmpty()?"No notes published.":body).append("\n\n---\n\n");
   }
   return out.length()==0?"No published release notes.":out.toString();
  }catch(Exception apiFailure){/* Public HTML remains available when the API quota is exhausted. */}
  return fromPage(fetcher.get("https://github.com/"+slug+"/releases"),slug);
 }
 public static String fromPage(String html,String slug)throws Exception{
  Document page=Jsoup.parse(html,"https://github.com/"+slug+"/releases");
  StringBuilder out=new StringBuilder();int count=0;
  for(Element section:page.select("section[data-release-anchor]")){
   Element title=section.selectFirst("a[href*='/releases/tag/']");if(title==null)continue;
   String url=title.absUrl("href");if(!url.startsWith("https://github.com/"+slug+"/releases/tag/"))continue;
   String tag=url.substring(url.indexOf("/releases/tag/")+14);
   out.append("<h2>").append(org.jsoup.nodes.Entities.escape(title.text())).append(" · ").append(org.jsoup.nodes.Entities.escape(tag)).append("</h2>\n");
   if(section.select(".Label").text().contains("Pre-release"))out.append("<p><b>Pre-release</b></p>\n");
   Element body=section.selectFirst("[data-test-selector=body-content]");
   out.append(body==null||body.text().trim().isEmpty()?"<p>No notes published.</p>":body.html()).append("\n<hr>\n");
   if(++count==10)break;
  }
  if(count>0)return out.toString();
  if(page.text().contains("There aren’t any releases here")||page.text().contains("There aren't any releases here"))return "No published release notes.";
  throw new IOException("GitHub release notes could not be read. Please retry.");
 }
}
