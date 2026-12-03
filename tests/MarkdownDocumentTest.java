import com.mg4.install.MarkdownDocument;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
public class MarkdownDocumentTest {
 static int checks;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 public static void main(String[] args)throws Exception{
  String md="# Heading\n\n**Bold** and *italic* &amp; ~~old~~\n\n- first\n- second\n\n| Firmware | Status |\n|---|---|\n| SWI165 | Supported |\n\n[Guide](docs/guide.md) [Jump](#heading)\n\n![Screenshot](images/car.png)\n\n<p align=\"center\"><img alt=\"Release\" src=\"https://img.shields.io/badge/test-green\"></p>\n\n~~~html\n<b>literal</b>\n~~~\n\n<script>alert(1)</script><iframe src=\"https://example.com\"></iframe><img src=\"file:///secret\" onerror=\"bad()\"><a href=\"javascript:bad()\">bad</a><style>body{display:none}</style>";
  String html=MarkdownDocument.render(md,"owner/repo");Document doc=Jsoup.parse(html);
  check(doc.select("h1#heading").size()==1,"Heading and anchor");
  check(doc.select("strong").text().equals("Bold")&&doc.select("em").text().equals("italic"),"Emphasis");
  check(doc.select("del").text().equals("old"),"Strikethrough");
  check(doc.select("li").size()==2,"List");
  check(doc.select("table td").text().contains("SWI165"),"GFM table");
  check(doc.select("a[href='https://github.com/owner/repo/blob/HEAD/docs/guide.md']").size()==1,"Relative link");
  check(doc.select("a[href='#heading']").size()==1,"Local anchor");
  check(doc.select("img[src='https://raw.githubusercontent.com/owner/repo/HEAD/images/car.png']").size()==1,"Relative image");
  check(doc.select("p[align=center] img").size()==1,"Embedded HTML badge");
  check(doc.select("pre code").text().equals("<b>literal</b>"),"Code preserved");
  check(doc.select("script,iframe,[onerror],img[src^=file],a[href^=javascript]").isEmpty(),"Active content removed");
  check(doc.select("style").size()==1&&!doc.select("style").html().contains("display:none"),"Only app styles");
  check(doc.body().text().contains("&"),"Entities loaded");
  if(args.length>0){
   String live=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[0])),java.nio.charset.StandardCharsets.UTF_8);
   Document camera=Jsoup.parse(MarkdownDocument.render(live,"jamakr4/MG4-360-Camera-App"));
   check(camera.select("h1,h2,h3").size()>0&&camera.select("img").size()>0,"Live camera README rendered");
   check(!camera.body().text().contains("<p align=")&&!camera.body().text().contains("<img alt="),"HTML not exposed as source");
  }
  System.out.println("PASS: "+checks+" Markdown rendering checks");
 }
}