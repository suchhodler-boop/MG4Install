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
  long now=System.currentTimeMillis();Compatibility.clear();String app="test/app";
  check(Compatibility.project("suchhodler-boop/MG4Zorst",165,null)==1,"no built-in project verdict");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,""));
  check(Compatibility.project(app,165,"v2")==0,"new tag does not erase README support");check(Compatibility.asset(app,165,"beta",1)==1,"other release is unverified");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"This app is not supported on SWI165.",now,""));
  check(Compatibility.project(app,165,null)==2,"release restriction overrides README");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"| SWI165 | Unknown |",now,""));check(Compatibility.project(app,165,null)==1,"release uncertainty overrides README");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now-Compatibility.MAX_AGE-1,""));check(Compatibility.project(app,165,null)==1,"stale cache");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,"network failed"));check(Compatibility.project(app,165,null)==1,"failed refresh");
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v1",list,"",now,""));
  Map<String,Ranking.Stats> stats=new HashMap<>();Ranking.Stats popular=new Ranking.Stats();popular.downloads=1000000;stats.put("test/unknown",popular);
  for(int mode=0;mode<3;mode++){List<FeedParser.Repo> repos=new ArrayList<>(Arrays.asList(new FeedParser.Repo("test/unknown",""),new FeedParser.Repo(app,"")));repos.sort(Ranking.order(stats,mode,165,now));check(repos.get(0).slug.equals(app),"compatibility precedes popularity sort "+mode);}
  Compatibility.put(new Compatibility.Entry(app,"readme","release","v2","Support documentation removed.","",now,""));check(Compatibility.project(app,165,null)==1,"Removed upstream support does not persist");
  Compatibility.clear();System.out.println(checks+" live-evidence parser, firmware and ranking checks passed");
 }
}
