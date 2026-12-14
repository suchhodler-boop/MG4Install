param([string]$TargetPackage='com.mg4.install', [string]$Serial='emulator-5582', [string]$Sdk="$env:LOCALAPPDATA\Android\Sdk", [string]$Jdk='C:\Program Files\Android\Android Studio1\jbr')
$ErrorActionPreference='Stop'
$root=$PSScriptRoot
$scratch="$root\.scratch\app-update-test"
$env:JAVA_HOME=$Jdk
$env:PATH="$Jdk\bin;$env:PATH"
$bt="$Sdk\build-tools\36.0.0"
New-Item -ItemType Directory -Force "$scratch\classes","$scratch\dex" | Out-Null
function Check([string]$step){if($LASTEXITCODE -ne 0){throw "$step failed"}}
@"
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.mg4.install.tests"><uses-sdk android:minSdkVersion="28" android:targetSdkVersion="28"/><application android:label="Reader validation"/><instrumentation android:name="com.mg4.install.AppUpdateTest" android:targetPackage="$TargetPackage"/></manifest>
"@ | Set-Content "$scratch\AndroidManifest.xml" -Encoding utf8
& "$Jdk\bin\javac.exe" -encoding UTF-8 -source 8 -target 8 -classpath "$Sdk\platforms\android-34\android.jar;$root\build\emulator\classes.jar" -d "$scratch\classes" "$root\tests\android\AppUpdateTest.java"; Check 'Test compilation'
& "$Jdk\bin\jar.exe" cf "$scratch\test.jar" -C "$scratch\classes" .; Check 'Test jar'
& "$bt\d8.bat" --lib "$Sdk\platforms\android-34\android.jar" --classpath "$root\build\emulator\classes.jar" --min-api 28 --output "$scratch\dex" "$scratch\test.jar"; Check 'Dex'
& "$bt\aapt2.exe" link -o "$scratch\base.apk" --manifest "$scratch\AndroidManifest.xml" -I "$Sdk\platforms\android-34\android.jar"; Check 'Link'
& "$Jdk\bin\jar.exe" uf "$scratch\base.apk" -C "$scratch\dex" classes.dex; Check 'Assembly'
& "$bt\zipalign.exe" -f 4 "$scratch\base.apk" "$scratch\aligned.apk"; Check 'Align'
& "$bt\apksigner.bat" sign --key "$root\keys\platform.pk8" --cert "$root\keys\platform.x509.pem" --out "$scratch\test.apk" "$scratch\aligned.apk"; Check 'Signing'
# Test package IDs must not already exist on this disposable emulator.
if($Serial -notlike 'emulator-*' -or $TargetPackage -ne 'com.mg4.install'){throw 'Requires disposable emulator and car APK'}
foreach($pkg in @('com.allgo.app.androidauto','app.mg4dash','app.mg4dash.rescue')){
 $existing=& "$Sdk\platform-tools\adb.exe" -s $Serial shell pm path $pkg
 if($existing -match 'package:'){throw "Refusing to replace existing $pkg"}
}
New-Item -ItemType Directory -Force "$scratch\fixture-classes","$scratch\fixture-dex" | Out-Null
& "$Jdk\bin\javac.exe" -source 8 -target 8 -classpath "$Sdk\platforms\android-34\android.jar" -d "$scratch\fixture-classes" "$root\tests\android\fixture\MainActivity.java"; Check 'Fixture compile'
& "$Jdk\bin\jar.exe" cf "$scratch\fixture.jar" -C "$scratch\fixture-classes" .
& "$bt\d8.bat" --lib "$Sdk\platforms\android-34\android.jar" --min-api 28 --output "$scratch\fixture-dex" "$scratch\fixture.jar"; Check 'Fixture dex'
& "$Sdk\platform-tools\adb.exe" -s $Serial shell mkdir -p /sdcard/Android/data/com.mg4.install/files
foreach($pkg in @('com.allgo.app.androidauto','app.mg4dash')){foreach($version in @(1,2,3)){
 @"
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$pkg" android:versionCode="$version" android:versionName="$version"><uses-sdk android:minSdkVersion="28" android:targetSdkVersion="28"/><application android:label="Update regression fixture"><activity android:name="com.mg4.fixture.MainActivity" android:exported="true"><intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter></activity></application></manifest>
"@ | Set-Content "$scratch\fixture-manifest.xml" -Encoding utf8
 & "$bt\aapt2.exe" link -o "$scratch\fixture-base.apk" --manifest "$scratch\fixture-manifest.xml" -I "$Sdk\platforms\android-34\android.jar"; Check 'Fixture link'
 & "$Jdk\bin\jar.exe" uf "$scratch\fixture-base.apk" -C "$scratch\fixture-dex" classes.dex
 & "$bt\zipalign.exe" -f 4 "$scratch\fixture-base.apk" "$scratch\fixture-aligned.apk"
 & "$bt\apksigner.bat" sign --key "$root\keys\platform.pk8" --cert "$root\keys\platform.x509.pem" --out "$scratch\$pkg-$version.apk" "$scratch\fixture-aligned.apk"; Check 'Fixture sign'
 & "$Sdk\platform-tools\adb.exe" -s $Serial push "$scratch\$pkg-$version.apk" /sdcard/Android/data/com.mg4.install/files/; Check 'Fixture push'
}}

if(!(Test-Path "$scratch\fixture.p12")){ & "$Jdk\bin\keytool.exe" -genkeypair -keystore "$scratch\fixture.p12" -storepass android -keypass android -alias fixture -dname 'CN=Update Test' -keyalg RSA -validity 3650 | Out-Null; Check 'Test key' }
& "$bt\apksigner.bat" sign --ks "$scratch\fixture.p12" --ks-pass pass:android --out "$scratch\wrong-signer.apk" "$scratch\com.allgo.app.androidauto-3.apk"; Check 'Wrong-signer fixture'
& "$Sdk\platform-tools\adb.exe" -s $Serial push "$scratch\wrong-signer.apk" /sdcard/Android/data/com.mg4.install/files/
& "$Sdk\platform-tools\adb.exe" -s $Serial install -r "$scratch\test.apk"; Check 'Install'
try {
 $result=& "$Sdk\platform-tools\adb.exe" -s $Serial shell am instrument -w com.mg4.install.tests/com.mg4.install.AppUpdateTest
 $result | Write-Output
 if(($result -join "`n") -notmatch 'PASS:'){throw 'Reader device regression failed'}
} finally { foreach($pkg in @('com.allgo.app.androidauto','app.mg4dash')){ if((& "$Sdk\platform-tools\adb.exe" -s $Serial shell pm path $pkg) -match "package:"){ & "$Sdk\platform-tools\adb.exe" -s $Serial uninstall $pkg } }; & "$Sdk\platform-tools\adb.exe" -s $Serial uninstall com.mg4.install.tests }
