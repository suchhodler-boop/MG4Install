// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import org.json.*;
import java.util.*;
/** Fetch and cache upstream evidence. There are no shipped repository compatibility verdicts. */
public final class LiveCompatibility {
 public static volatile boolean apiLimited=false;
 public static final class Result {public Compatibility.Entry evidence;public Ranking.Stats stats;}
 public static Result fetch(String slug)throws Exception{
  String url="https://raw.githubusercontent.com/"+slug+"/HEAD/README.md",readme;
  try{readme=Network.get(url);}catch(Exception missing){
   if(missing.getMessage()==null||!missing.getMessage().contains("404"))throw missing;
   JSONObject r=new JSONObject(Network.get("https://api.github.com/repos/"+slug+"/readme"));readme=new String(android.util.Base64.decode(r.getString("content"),android.util.Base64.DEFAULT),"UTF-8");url=r.optString("html_url",url);
  }
  Result result=new Result();String tag="",notes="",releaseUrl="https://github.com/"+slug+"/releases";
  try{
   if(apiLimited)throw new java.io.IOException("GitHub request limit reached");
   JSONArray releases=new JSONArray(Network.get("https://api.github.com/repos/"+slug+"/releases?per_page=100"));
   result.stats=Popularity.parse(releases);tag=result.stats.latestTag;
   for(int i=0;i<releases.length();i++){JSONObject r=releases.getJSONObject(i);if(r.optString("tag_name").equals(tag)){notes=r.optString("body");releaseUrl=r.optString("html_url",releaseUrl);break;}}
  }catch(Exception unavailable){
   apiLimited|=unavailable.getMessage()!=null&&unavailable.getMessage().contains("limit");
   java.net.HttpURLConnection page=Network.connect("https://github.com/"+slug+"/releases/latest");
   releaseUrl=page.getURL().toString();String html=Network.read(page);String prefix="https://github.com/"+slug+"/releases/tag/";
   if(releaseUrl.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))){tag=java.net.URLDecoder.decode(releaseUrl.substring(prefix.length()),"UTF-8");notes=releaseBody(html);}
   else if(!html.contains("any releases here"))throw new java.io.IOException("Stable release could not be identified");
  }
  result.evidence=new Compatibility.Entry(slug,url,releaseUrl,tag,readme,notes,System.currentTimeMillis(),"");return result;
 }
 public static String releaseBody(String html)throws Exception{
  java.util.regex.Matcher opening=java.util.regex.Pattern.compile("<div[^>]*data-test-selector=\"body-content\"[^>]*>").matcher(html);
  if(!opening.find()){if(html.contains("/releases/expanded_assets/")&&!html.contains("markdown-body"))return "";throw new java.io.IOException("GitHub release-note markup was not recognised");}
  int start=opening.end(),depth=1,end=-1;java.util.regex.Matcher div=java.util.regex.Pattern.compile("</?div\\b[^>]*>").matcher(html);div.region(start,html.length());
  while(div.find()){depth+=div.group().startsWith("</")?-1:1;if(depth==0){end=div.start();break;}}
  if(end<0)throw new java.io.IOException("Incomplete release notes");
  String body=html.substring(start,end).replaceAll("(?i)<tr[^>]*>","\n|").replaceAll("(?i)</t[dh]>"," | ").replaceAll("(?i)</tr>","\n").replaceAll("(?i)<li[^>]*>","\n- ");
  return android.text.Html.fromHtml(body,0).toString();
 }

 // Small, versioned startup snapshot; never includes README or release-note bodies.
 public static JSONObject summary(Compatibility.Entry e)throws Exception{
  JSONObject verdicts=new JSONObject();for(Map.Entry<Integer,Compatibility.Verdict> item:e.parsed.entrySet()){Compatibility.Verdict v=item.getValue();verdicts.put(item.getKey().toString(),new JSONObject().put("state",v.state).put("quote",v.quote).put("source",v.source));}
  return new JSONObject().put("schema",1).put("slug",e.slug).put("readme",e.readme).put("release",e.release).put("tag",e.tag).put("checked",e.checked).put("error",e.error).put("verdicts",verdicts);
 }
 public static Compatibility.Entry summaryEntry(JSONObject j,int firmware)throws Exception{
  if(j.optInt("schema")!=1)return null;
  JSONObject v=j.getJSONObject("verdicts").optJSONObject(Integer.toString(firmware));if(v==null)return null;
  int state=v.getInt("state");if(state<0||state>2)return null;
  Compatibility.Entry e=decode(j);e.parsed.put(firmware,new Compatibility.Verdict(state,v.getString("quote"),v.getString("source")));return e;
 }
 public static JSONObject encode(Compatibility.Entry e)throws Exception{return new JSONObject().put("slug",e.slug).put("readme",e.readme).put("release",e.release).put("tag",e.tag).put("body",e.readmeText).put("notes",e.releaseText).put("checked",e.checked).put("error",e.error);}
 public static Compatibility.Entry decode(JSONObject j){return new Compatibility.Entry(j.optString("slug"),j.optString("readme"),j.optString("release"),j.optString("tag"),j.optString("body"),j.optString("notes"),j.optLong("checked"),j.optString("error"));}
}
