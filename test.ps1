param([string]$Jdk='C:\Program Files\Android\Android Studio1\jbr', [string]$LiveFixture='')
$ErrorActionPreference='Stop'
$root=$PSScriptRoot
New-Item -ItemType Directory -Force "$root\build\tests" | Out-Null
& "$Jdk\bin\javac.exe" -d "$root\build\tests" "$root\src\com\mg4\install\FeedParser.java" "$root\tests\FeedParserTest.java" "$root\tests\RankFirmwareTest.java" "$root\src\com\mg4\install\Ranking.java" "$root\src\com\mg4\install\Firmware.java" "$root\src\com\mg4\install\Compatibility.java" "$root\src\com\mg4\install\CompatibilityContext.java" "$root\src\com\mg4\install\FeedSources.java" "$root\src\com\mg4\install\UpdatePolicy.java" "$root\tests\UpdateFeedTest.java"
if($LASTEXITCODE -ne 0){throw 'Test compilation failed'}
if($LiveFixture){ & "$Jdk\bin\java.exe" -cp "$root\build\tests" FeedParserTest $LiveFixture }
else { & "$Jdk\bin\java.exe" -cp "$root\build\tests" FeedParserTest }
if($LASTEXITCODE -ne 0){throw 'Tests failed'}

& "$Jdk\bin\java.exe" -cp "$root\build\tests" RankFirmwareTest
if($LASTEXITCODE -ne 0){throw 'Ranking/firmware tests failed'}

& "$Jdk\bin\java.exe" -cp "$root\build\tests" UpdateFeedTest
if($LASTEXITCODE -ne 0){throw 'Updater/feed tests failed'}

& "$Jdk\bin\javac.exe" -encoding UTF-8 -cp "$root\libs\*" -d "$root\build\tests" "$root\src\com\mg4\install\MarkdownDocument.java" "$root\tests\MarkdownDocumentTest.java"
if($LASTEXITCODE -ne 0){throw 'Markdown test compilation failed'}
& "$Jdk\bin\java.exe" -cp "$root\build\tests;$root\libs\*" MarkdownDocumentTest
if($LASTEXITCODE -ne 0){throw 'Markdown tests failed'}
