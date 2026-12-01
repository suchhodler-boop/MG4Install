import com.mg4.install.*;
import java.util.*;
public class RankFirmwareTest {
 static int checks;static void check(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
 static int parse(String text,int fw){return Compatibility.parse(text,fw,"https://github.com/test/app").state;}
 public static void main(String[] args){
  check(Firmware.parse("SWI165-29176-1300R32")==165,"165 detection");check(Firmware.parse(" swi133-xyz ")==133,"case");check(Firmware.parse("DBI68-build")==68,"DBI");check(Firmware.parse("SWI167-build")==167,"additional firmware");check(Firmware.parse("SWI1650-build")==0&&Firmware.parse("ABC165")==0,"reject unknown prefixes");
  String list="## Compatibility\nSupport is confirmed for:\n\n- SWI69\n- SWI165\n\nExpected to work on other models, but unconfirmed.";
  check(parse(list,165)==0&&parse(list,69)==0,"explicit multi-firmware list");check(parse(list,133)==1&&parse(list,0)==1,"unlisted and unknown firmware");
  check(parse("| Firmware SWI165 | Compatible ✅ |",165)==0,"compatibility table");
  check(parse("| SWI165 | Unknown ⚠️ |",165)==1,"unknown table");check(parse("| SWI165 | Not supported |",165)==2,"unsupported table");
  check(parse("| SWI165 | Not yet tested |",165)==1,"not tested is not tested");
  check(parse("This app supports SWI165 but not SWI69.",69)==2,"per-firmware negation");
  check(parse("This app only works on SWI69.",165)==2,"exclusive firmware restriction");
  check(parse("This app works on SWI131/132/173.",132)==0,"slash shorthand");check(parse("This app works on SWI1650.",165)==1,"no prefix matching");
  check(parse("Fixed SWI165 telemetry.\nSWI165 appears in filenames.",165)==1,"mentions and fixes not support");
  check(parse("## Firmware compatibility\n- Seat heating: SWI165 only.",165)==1,"feature support not app support");
  check(parse("```\nThis app supports SWI165.\n```",165)==1,"ignore example code");
  check(parse("<!-- This app supports SWI165. -->",165)==1,"ignore comments");
  check(parse("This app should work on SWI165.",165)==1,"speculation");
  check(parse("| SWI165 | Compatible |\n| SWI165 | Unknown |",165)==1,"conflicting uncertainty");

  String family="## Which version should I install?\nThere is one APK for every MG4.\n| Software dell'auto | Auto | Note |\n|---|---|---|\n| SWI68 (including SWI165, SWI167) | MG4 | Requires factory hardware |";
  check(parse(family,165)==0&&parse(family,167)==0,"explicit firmware-family members in install table");
  check(parse(family,69)==1,"no inference for absent family member");
  check(parse(family.replace("There is one APK for every MG4.","Possible future hardware targets."),165)==1,"hardware table alone not support");
  check(parse(family.replace("Requires factory hardware","Planned, untested"),165)==1,"uncertain family table");
  check(parse("## Compatibility\n| Notes | Firmware | Status |\n|---|---|---|\n| Requires hardware | SWI165 | Supported |",165)==0,"table header locates status and firmware");
  check(parse("## Compatibility\n| Status | Firmware |\n|---|---|\n| Not supported | SWI165 |",165)==2,"reordered restriction");
  String adaptive="## Firmware compatibility\nThe runtime filter offers entries supported on the connected car. One APK adapts to the car.\nThe matrix is not from on-vehicle testing; use Diagnostic.\n- Climate, charging, radio and calls — SWI68 and SWI165. They use vendor services.\n  Diagnostic confirms which services respond.";
  check(parse(adaptive,165)==0,"adaptive app capability support");
  check(Compatibility.parse(adaptive,165,"readme").quote.contains("not from on-vehicle testing"),"preserve testing limitation");
  check(parse(adaptive,69)==1,"no inference for other firmware");
  check(parse(adaptive.replace("One APK adapts to the car.","Some features may work."),165)==1,"isolated feature mention not full context");
  check(parse(adaptive.replace("— SWI68 and SWI165.","— SWI68 and SWI165, planned and untested."),165)==1,"planned capabilities not support");
  check(parse(adaptive.replace("## Firmware compatibility","## Changelog"),165)==1,"changelog feature mention not support");
  check(parse(adaptive+"\n| Firmware | Status |\n|---|---|\n| SWI165 | Not supported |",165)==2,"restriction overrides capability context");
  check(parse(adaptive.replace("SWI68 and SWI165.","SWI68 (SWI165 lacks hardware)."),165)==1,"negative parenthetical is not supported scope");
  long now=System.currentTimeMillis();Compatibility.clear();String app="test/app";
  check(Compatibility.project("suchhodler-boop/MG4Zorst",165,null)==1,"no built-in project verdict");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,""));
  check(Compatibility.project(app,165,"v2")==0,"new tag does not erase README support");check(Compatibility.asset(app,165,"beta",1)==1,"other release is unverified");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"This app is not supported on SWI165.",now,""));
  check(Compatibility.project(app,165,null)==2,"release restriction overrides README");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"| SWI165 | Unknown |",now,""));check(Compatibility.project(app,165,null)==1,"release uncertainty overrides README");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now-Compatibility.MAX_AGE-1,""));check(Compatibility.project(app,165,null)==0&&Compatibility.projectLabel(app,165).contains("saved result")&&Compatibility.asset(app,165,"v1",1)==1,"stale catalog retained but APK warns");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,"network failed"));check(Compatibility.project(app,165,null)==0&&Compatibility.projectLabel(app,165).contains("refresh failed")&&Compatibility.asset(app,165,"v1",1)==1,"failed refresh keeps result with warning");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,""));
  Map<String,Ranking.Stats> stats=new HashMap<>();Ranking.Stats popular=new Ranking.Stats();popular.downloads=1000000;stats.put("test/unknown",popular);
  for(int mode=0;mode<3;mode++){List<FeedParser.Repo> repos=new ArrayList<>(Arrays.asList(new FeedParser.Repo("test/unknown",""),new FeedParser.Repo(app,"")));repos.sort(Ranking.order(stats,mode,165,now));check(repos.get(0).slug.equals(app),"compatibility precedes popularity sort "+mode);}
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v2","Support documentation removed.","",now,""));check(Compatibility.project(app,165,null)==1,"Removed upstream support does not persist");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v2","This app is not supported on SWI165.","",now,"network failed"));check(Compatibility.project(app,165,null)==2,"failed refresh preserves negative evidence too");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","","","",0,"network failed"));check(Compatibility.project(app,165,null)==1&&Compatibility.projectLabel(app,165).equals("Couldn't refresh compatibility"),"no cached evidence has distinct unavailable label");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v3",list,"",now,""));check(!Compatibility.stale(Compatibility.get(app))&&!Compatibility.projectLabel(app,165).contains("Last known"),"successful refresh clears stale indicator");
  Compatibility.clear();System.out.println(checks+" live-evidence parser, firmware and ranking checks passed");
 }
}
