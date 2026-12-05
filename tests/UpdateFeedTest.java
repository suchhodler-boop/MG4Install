import com.mg4.install.*;
import java.util.*;
public class UpdateFeedTest {
 static int count=0;static void check(boolean value,String why){count++;if(!value)throw new AssertionError(why);}
 static void rejected(Runnable r,String why){boolean failed=false;try{r.run();}catch(IllegalArgumentException e){failed=true;}check(failed,why);}
 public static void main(String[] args){
  List<FeedParser.Repo> merged=FeedSources.merge(Collections.emptyList());check(merged.size()==9,"extras exist offline");
  List<FeedParser.Repo> upstream=Arrays.asList(new FeedParser.Repo("SUCHHODLER-BOOP/mg4zorst","upstream description"),new FeedParser.Repo("suchhodler-boop/MG4WirelessADP","ADB"),new FeedParser.Repo("ANDNEG7/Rivela360-MG4","upstream camera description"),new FeedParser.Repo("a/other","other"));
  merged=FeedSources.merge(upstream);check(merged.size()==10,"extras do not duplicate upstream even with different casing");check(merged.get(0).description.equals("upstream description"),"upstream description wins");check(FeedSources.merge(merged).size()==10,"merge is idempotent");
  check(merged.stream().filter(r->r.slug.equalsIgnoreCase("andneg7/rivela360-mg4")).count()==1,"Rivela appears exactly once");
  check(merged.stream().filter(r->r.slug.equalsIgnoreCase("andneg7/rivela360-mg4")).findFirst().get().description.equals("upstream camera description"),"Rivela upstream description preserved");
  check(Compatibility.project("andneg7/rivela360-mg4",165,null)==Compatibility.UNVERIFIED,"Rivela SWI165 remains unverified");
  for(String name:Arrays.asList("EVTasker","EVABRPUploader","EVChargePilot","EVLauncher","EVSwipe")){
   List<FeedParser.Repo> entries=FeedSources.merge(Arrays.asList(new FeedParser.Repo("MALYS/"+name.toLowerCase(Locale.ROOT),"live description")));
   check(entries.size()==9,"all supplements retained with upstream "+name);
   check(entries.stream().filter(r->r.slug.equalsIgnoreCase("malys/"+name)).count()==1,"one card for "+name);
   check(entries.get(0).description.equals("live description"),"live description retained for "+name);
  }
  for(String name:Arrays.asList("EVABRPUploader","EVChargePilot","EVLauncher","EVSwipe"))check(Compatibility.project("malys/"+name,165,null)==Compatibility.UNVERIFIED,"new source remains unverified: "+name);
  List<FeedParser.Repo> link=FeedSources.merge(Arrays.asList(new FeedParser.Repo("SKITTLE6938/mg4link","live link description")));
  check(link.size()==9&&link.stream().filter(r->r.slug.equalsIgnoreCase("Skittle6938/MG4Link")).count()==1,"MG4Link deduplicates case-insensitively");
  check(link.get(0).description.equals("live link description"),"MG4Link upstream description retained");
  List<FeedParser.Repo> self=FeedSources.merge(Arrays.asList(new FeedParser.Repo("SUCHHODLER-BOOP/mg4install","self"),new FeedParser.Repo("a/other","keep")));
  check(self.stream().noneMatch(r->r.slug.equalsIgnoreCase("suchhodler-boop/MG4Install")),"self excluded from live and saved feed");
  check(self.size()==10&&FeedSources.merge(self).size()==10,"self exclusion preserves other apps and supplements");
  check(UpdatePolicy.newer(5,6),"upgrade offered");check(!UpdatePolicy.newer(6,6)&&!UpdatePolicy.newer(7,6),"no repeated update or downgrade");
  String url="https://github.com/suchhodler-boop/MG4Install/releases/download/v1.4.0/update.json";
  check(UpdatePolicy.releaseUrl(url,"v1.4.0","update.json"),"official stable URL");check(!UpdatePolicy.releaseUrl(url.replace("https:","http:"),"v1.4.0","update.json"),"HTTPS required");
  check(!UpdatePolicy.releaseUrl(url.replace("MG4Install/","Other/"),"v1.4.0","update.json"),"other repo rejected");check(!UpdatePolicy.releaseUrl(url,"v1.4.0-beta","update.json"),"beta rejected");check(!UpdatePolicy.releaseUrl(url+"?redirect=x","v1.4.0","update.json"),"unexpected URL rejected");
  check(UpdatePolicy.digest(new String(new char[64]).replace('\0','a')),"sha256 accepted");check(!UpdatePolicy.digest("abc")&&!UpdatePolicy.digest(null),"missing/short checksum rejected");
  UpdatePolicy.validatePackage("app",5,new String[]{"key"},"app",6,new String[]{"key"},6);check(true,"matching upgrade accepted");
  rejected(()->UpdatePolicy.validatePackage("app",5,new String[]{"key"},"other",6,new String[]{"key"},6),"wrong package");
  rejected(()->UpdatePolicy.validatePackage("app",5,new String[]{"key"},"app",6,new String[]{"other"},6),"wrong signer");
  rejected(()->UpdatePolicy.validatePackage("app",5,new String[]{"key"},"app",5,new String[]{"key"},5),"same version");
  rejected(()->UpdatePolicy.validatePackage("app",5,new String[]{"key"},"app",4,new String[]{"key"},4),"downgrade");
  rejected(()->UpdatePolicy.validatePackage("app",5,new String[]{"key"},"app",7,new String[]{"key"},6),"manifest and APK version disagree");
  check(!UpdatePolicy.signatures(null,new String[]{"key"})&&!UpdatePolicy.signatures(new String[0],new String[0]),"missing signatures");
  System.out.println(count+" updater and supplemental feed checks passed");
 }
}
