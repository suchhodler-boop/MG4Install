// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
/** Compatibility comes only from fetched upstream text, never repository names or packaged verdicts. */
public final class Compatibility {
 public static final int CONFIRMED=0,UNVERIFIED=1,UNSUPPORTED=2,REFERENCE=3;
 public static final long MAX_AGE=24*3600000L;
 public static final class Entry {
  public final String slug,readme,release,tag,readmeText,releaseText,error;public final long checked;
  final Map<Integer,Verdict> parsed=new ConcurrentHashMap<>();
  public Entry(String s,String m,String r,String t,String body,String notes,long time,String failure){slug=s;readme=m;release=r;tag=t;readmeText=body;releaseText=notes;checked=time;error=failure;}
 }
 public static final class Verdict {
  public final int state;public final String quote,source;
  Verdict(int s,String q,String u){state=s;quote=q;source=u;}
 }
 static final Map<String,Entry> entries=new ConcurrentHashMap<>();
 static String key(String s){return s.toLowerCase(Locale.ROOT);}
 public static void put(Entry e){entries.put(key(e.slug),e);}
 public static void clear(){entries.clear();}
 public static Entry get(String s){Entry e=entries.get(key(s));return e!=null?e:new Entry(s,"https://github.com/"+s+"/blob/HEAD/README.md","https://github.com/"+s+"/releases","","","",0,"Compatibility has not been fetched yet.");}
 public static void failed(String s,String error){Entry e=get(s);put(new Entry(s,e.readme,e.release,e.tag,e.readmeText,e.releaseText,e.checked,error));}
 static Set<Integer> firmwares(String text){Set<Integer> values=new HashSet<>();Matcher m=Pattern.compile("(?i)\\b(?:SWI|DBI)[ _-]?(\\d{2,3})(?!\\d)((?:\\s*/\\s*(?:(?:SWI|DBI)[ _-]?)?\\d{2,3}(?!\\d))*)").matcher(text);while(m.find()){values.add(Integer.parseInt(m.group(1)));Matcher tail=Pattern.compile("\\d{2,3}").matcher(m.group(2));while(tail.find())values.add(Integer.parseInt(tail.group()));}return values;}
 static String clean(String line){return line.replaceAll("!?\\[([^\\]]*)\\]\\([^)]*\\)","$1").replaceAll("<[^>]*>"," ").replace("**","").replace("__","").replace("`","").replaceAll("\\s+"," ").trim();}
 static boolean uncertain(String s){return Pattern.compile("(?i)\\b(unknown|untested|unverified|not (?:yet )?tested|not (?:yet )?confirmed|may work|might work|should work|expected to work|not guaranteed|planned|todo)\\b|❓|⚠").matcher(s).find();}
 static boolean negative(String s){return Pattern.compile("(?i)\\b(not supported|unsupported|incompatible|does not work|doesn't work|do not install|must not (?:be )?install|non compatibile|not compatible)\\b|❌").matcher(s).find();}
 static boolean positive(String s){return Pattern.compile("(?i)\\b(compatible|supported|confirmed|tested|works|working)\\b|✅").matcher(s).find();}
 /** Deliberately limited grammar: unfamiliar prose stays unverified instead of guessing. */
 public static Verdict parse(String text,int fw,String url){
  if(fw<=0)return new Verdict(UNVERIFIED,"Select or detect a firmware version first.",url);
  boolean code=false,list=false,compat=false,yes=false,no=false,unknown=false;String yesQuote="",noQuote="",unknownQuote="",listIntro="";
  text=text.replaceAll("(?s)<!--.*?-->","");
  for(String raw:text.split("\\r?\\n")){
   if(raw.trim().startsWith("```")||raw.trim().startsWith("~~~")){code=!code;continue;}if(code)continue;
   String line=clean(raw),lower=line.toLowerCase(Locale.ROOT);if(line.isEmpty())continue;
   if(raw.trim().startsWith("#")){compat=lower.matches(".*(compatib|firmware support|supported firmware|before you install).*" );list=false;continue;}
   if(lower.matches(".*(?:support is confirmed for|supported firmwares?|supported firmware versions|compatible firmwares?|tested firmwares?)\\s*[:：].*")){list=true;listIntro=line;}
   boolean bullet=raw.trim().matches("[-*+] .*"),table=raw.trim().startsWith("|");
   String subject=line,status=line;
   if(table){String[] cells=line.split("\\|",-1);if(cells.length>2){subject=cells[1];status=cells[2];}else continue;}
   Set<Integer> fws=firmwares(subject);boolean selected=fws.contains(fw);
   boolean firmwareBullet=bullet&&line.matches("[-*+] (?:SWI|DBI).*" );
   boolean sentence=lower.matches("(?:[-*+] |>)?\\s*(?:(?:this|the) (?:app|application|apk)|it) (?:is (?:not supported|unsupported|untested|not tested|incompatible) (?:on|with)|does not work on|is compatible with|supports|runs on|works (?:on|with)|only works on).*" ) || lower.matches("(?:[-*+] )?(?:support (?:is )?(?:confirmed|added) for|supported (?:on|firmwares?:)|compatible with|tested on) .*" );
   boolean supportLine=selected&&(table&&positive(status)||list&&firmwareBullet||sentence);
   boolean relevant=selected&&(table||sentence||compat&&firmwareBullet);
   if(relevant&&Pattern.compile("(?i)\\b(?:not|except)\\s+(?:SWI|DBI)[ _-]?"+fw+"(?!\\d)").matcher(status).find()){no=true;noQuote=line;}
   else if(relevant&&negative(status)){no=true;noQuote=line;}
   else if(relevant&&uncertain(status)){unknown=true;unknownQuote=line;}
   else if(supportLine&&!negative(status)&&!uncertain(status)){yes=true;yesQuote=list&&firmwareBullet?listIntro+"\n"+line:line;}
   // Exclusive whole-app support statements constrain other firmware, never feature-specific lists.
   boolean exclusive=sentence&&lower.matches(".*(?:only works on|supports only|only supports|works only on|only compatible with).*" );
   if(exclusive&&!fws.isEmpty()&&!selected){no=true;noQuote=line;}
   if(!bullet&&!table&&!lower.endsWith(":"))list=false;
  }
  Verdict contextual=CompatibilityContext.parse(text,fw,url);
  if(no)return new Verdict(UNSUPPORTED,noQuote,url);
  if(contextual!=null&&contextual.state!=CONFIRMED)return contextual;
  if(unknown)return new Verdict(UNVERIFIED,unknownQuote,url);
  if(yes)return new Verdict(CONFIRMED,yesQuote,url);
  if(contextual!=null)return contextual;
  return new Verdict(UNVERIFIED,"No unambiguous support statement found for SWI"+fw+". Mentions of fixes or individual features are not treated as full-app support.",url);
 }
 public static boolean hasEvidence(Entry e){return e.checked>0;}
 public static boolean stale(Entry e){return !e.error.isEmpty()||e.checked<=0||System.currentTimeMillis()-e.checked>MAX_AGE;}
 public static Verdict verdict(Entry e,int fw){
  if(!hasEvidence(e))return new Verdict(UNVERIFIED,"No successful compatibility check yet. "+e.error,e.readme);
  return e.parsed.computeIfAbsent(fw,ignored->parseEntry(e,fw));
 }
 public static String projectLabel(String slug,int fw){
  Entry e=get(slug);if(!hasEvidence(e))return e.error.startsWith("Compatibility has not")?"Compatibility not checked":"Couldn't refresh compatibility";
  String suffix=!e.error.isEmpty()?" · refresh failed":stale(e)?" · saved result":"";
  return (stale(e)?"Last known: ":"")+label(verdict(e,fw).state,fw)+suffix;
 }
 static Verdict parseEntry(Entry e,int fw){
  Verdict r=parse(e.readmeText,fw,e.readme),n=parse(e.releaseText,fw,e.release);
  if(n.state==UNSUPPORTED)return n;
  if(r.state==UNSUPPORTED)return r;
  // An explicit unknown status in current release notes overrides a general README claim.
  if(n.state==UNVERIFIED&&!n.quote.startsWith("No unambiguous"))return n;
  if(r.state==UNVERIFIED&&!r.quote.startsWith("No unambiguous"))return r;
  return r.state==CONFIRMED?r:n.state==CONFIRMED?n:r;
 }
 public static int project(String slug,int fw,String latest){return verdict(get(slug),fw).state;}
 public static int asset(String slug,int fw,String tag,long id){Entry e=get(slug);return !stale(e)&&tag.equals(e.tag)?verdict(e,fw).state:UNVERIFIED;}
 public static String note(String slug,int fw){Entry e=get(slug);Verdict v=verdict(e,fw);return (!e.error.isEmpty()?"Couldn’t refresh compatibility. "+e.error+"\n"+(hasEvidence(e)?"Showing the last successful result; support has not been rechecked.":"No previous result is available.")+"\n\n":stale(e)&&hasEvidence(e)?"Saved compatibility is over 24 hours old; refresh to recheck.\n\n":"")+v.quote+"\n\nSource: "+v.source+"\nLast successful check: "+(e.checked==0?"not yet":new java.text.SimpleDateFormat("dd MMM yyyy HH:mm",Locale.US).format(new Date(e.checked)))+"\nRelease checked: "+(e.tag.isEmpty()?"no stable APK release":e.tag)+"\n\nThis is upstream documentation, not a test on your car. Hardware, features and APK variants may differ. Refresh checks GitHub again.";}
 public static String label(int s,int fw){return new String[]{"Documented SWI"+fw+" support","Unverified for selected firmware","Not supported on SWI"+fw,"Reference project"}[s];}
 public static String section(int s,int fw){return new String[]{"SWI"+fw+" · DOCUMENTED SUPPORT","UNVERIFIED / NOT CHECKED · REVIEW COMPATIBILITY","SWI"+fw+" · EXPLICITLY UNSUPPORTED","REFERENCE PROJECTS"}[s];}
}
