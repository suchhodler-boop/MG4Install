// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import java.util.*;
import java.util.regex.*;
/** Interpret tables and capability lists in their surrounding documentation, without project allowlists. */
final class CompatibilityContext {
 static final class Section {String title;List<String> lines=new ArrayList<>();Section(String t){title=t;}}
 static List<Section> sections(String text){
  List<Section> out=new ArrayList<>();Section current=new Section("");out.add(current);boolean code=false;
  for(String raw:text.replaceAll("(?s)<!--.*?-->","").split("\\r?\\n")){
   String line=raw.trim();if(line.startsWith("```")||line.startsWith("~~~")){code=!code;continue;}if(code)continue;
   if(line.matches("#{1,3} .*")){current=new Section(Compatibility.clean(line));out.add(current);}else current.lines.add(Compatibility.clean(line));
  }return out;
 }
 static String[] cells(String line){String s=line.trim();if(s.startsWith("|"))s=s.substring(1);if(s.endsWith("|"))s=s.substring(0,s.length()-1);return s.split("\\|",-1);}
 static boolean has(String s,String pattern){return Pattern.compile(pattern,Pattern.CASE_INSENSITIVE).matcher(s).find();}
 static Compatibility.Verdict parse(String text,int fw,String url){
  Compatibility.Verdict found=null;
  for(Section section:sections(text)){
   String context=String.join("\n",section.lines),flat=context.replaceAll("\\s+"," ");
   boolean compatibility=has(section.title,"compatib|firmware support|supported firmware");
   boolean install=has(section.title,"which version.*install|quale versione.*install|supported (?:vehicles|models)|compatib|firmware support");
   boolean singleApk=has(flat,"(?:one|single) APK (?:for (?:every|all)|supports all)|un solo APK per tutte");
   boolean adaptive=compatibility&&has(flat,"(?:one|single) APK adapts to (?:the car|the firmware)|(?:one|single) APK.*(?:detects|adapts to).*firmware")&&has(flat,"entries supported|supported entries|runtime filter");
   int firmwareColumn=-1,statusColumn=-1;boolean familyTable=false;
   for(int i=0;i<section.lines.size();i++){
    String line=section.lines.get(i);
    if(line.startsWith("|")){
     String[] row=cells(line);int headerFirmware=-1,headerStatus=-1;boolean vehicle=false;
     for(int c=0;c<row.length;c++){
      String h=row[c].trim().toLowerCase(Locale.ROOT);
      if(h.matches("(?:firmware(?: version)?|software(?: dell'auto)?|swi(?: version)?)"))headerFirmware=c;
      if(h.matches("(?:status|support|compatibility|supported|compatibilit[aà])"))headerStatus=c;
      if(h.matches("(?:auto|car|vehicle|model|vehicle model)"))vehicle=true;
     }
     if(headerFirmware>=0){firmwareColumn=headerFirmware;statusColumn=headerStatus;familyTable=install&&singleApk&&vehicle;continue;}
     if(firmwareColumn<0||firmwareColumn>=row.length||!Compatibility.firmwares(row[firmwareColumn]).contains(fw))continue;
     if(statusColumn>=0&&statusColumn<row.length){
      String status=row[statusColumn];int state=Compatibility.negative(status)?Compatibility.UNSUPPORTED:Compatibility.uncertain(status)?Compatibility.UNVERIFIED:Compatibility.positive(status)?Compatibility.CONFIRMED:Compatibility.UNVERIFIED;
      Compatibility.Verdict v=new Compatibility.Verdict(state,section.title+"\n"+line,url);
      if(state!=Compatibility.CONFIRMED)return v;found=v;
     }else if(familyTable){
      int state=Compatibility.negative(line)||Compatibility.uncertain(line)?Compatibility.UNVERIFIED:Compatibility.CONFIRMED;
      Compatibility.Verdict v=new Compatibility.Verdict(state,"Firmware family explicitly listed in the single-APK installation table. Hardware and feature limits still apply.\n"+section.title+"\n"+line,url);
      if(state!=Compatibility.CONFIRMED)return v;found=v;
     }
    }else if(!line.isEmpty()){firmwareColumn=-1;statusColumn=-1;familyTable=false;}
    if(!adaptive||!line.matches("[-*+] .*"))continue;
    // Read wrapped capability bullets as a single statement, but do not cross another bullet or paragraph.
    StringBuilder bullet=new StringBuilder(line);
    for(int j=i+1;j<section.lines.size();j++){String next=section.lines.get(j);if(next.isEmpty()||next.matches("[-*+] .*" )||next.startsWith("#")||next.startsWith("|"))break;bullet.append(' ').append(next);}
    String capability=bullet.toString();String[] parts=capability.split("\\s+[—–]\\s+",2);if(parts.length!=2)continue;
    String scope=parts[1].split("[.(]",2)[0];if(!Compatibility.firmwares(scope).contains(fw))continue;
    if(has(capability,"\\b(fix(?:ed|es)?|planned|todo|expected|except|not supported|unsupported|untested|unverified)\\b"))continue;
    StringBuilder caveats=new StringBuilder();
    for(String detail:section.lines)if(has(detail,"not.*on.vehicle testing|diagnostic|hardware|runtime filter|one APK adapts")){if(caveats.length()<1400)caveats.append(detail).append('\n');}
    found=new Compatibility.Verdict(Compatibility.CONFIRMED,"Firmware-adaptive app with documented capabilities; this does not confirm every feature or on-car testing.\n"+section.title+"\n"+capability+"\n"+caveats,url);
   }
  }return found;
 }
}
