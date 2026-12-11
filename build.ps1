$ErrorActionPreference = "Stop"

$javaHomeLine = (& java -XshowSettings:properties -version 2>&1 | Select-String "java.home\s*=\s*(.+)") | Select-Object -First 1
if (-not $javaHomeLine) { throw "Could not locate java.home" }
$javaHome = $javaHomeLine.Matches[0].Groups[1].Value.Trim()
$javaBin = Join-Path $javaHome "bin"
$env:JAVA_HOME = $javaHome
$env:PATH = "$javaBin;$env:PATH"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$androidJar = "$sdk\platforms\android-34\android.jar"
$bt = "$sdk\build-tools\35.0.0"
$aapt2 = "$bt\aapt2.exe"
$d8 = "$bt\d8.bat"
$zipalign = "$bt\zipalign.exe"
$apksigner = "$bt\apksigner.bat"

$build = Join-Path $root "build"
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
$stubClasses = Join-Path $build "stub-classes"
$appClasses = Join-Path $build "classes"
$genDir = Join-Path $build "gen"
$dexDir = Join-Path $build "dex"
New-Item -ItemType Directory -Force -Path $stubClasses, $appClasses, $genDir, $dexDir | Out-Null

# 1. Keystore
$ks = Join-Path $root "keystore.jks"
if (-not (Test-Path $ks)) {
    & (Join-Path $javaBin "keytool.exe") -genkeypair -v -keystore $ks -storepass android -keypass android `
        -alias miuihomestatic -keyalg RSA -keysize 2048 -validity 10000 `
        -dname "CN=Local, OU=Dev, O=Local, L=Beijing, S=Beijing, C=CN" | Out-Null
}

# 2. Compile compile-only Xposed stubs
$stubFiles = Get-ChildItem -Path (Join-Path $root "stubs") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& (Join-Path $javaBin "javac.exe") -source 11 -target 11 -Xlint:-options -encoding UTF-8 -cp $androidJar -d $stubClasses @stubFiles
if ($LASTEXITCODE -ne 0) { throw "Stub javac failed" }
$stubsJar = Join-Path $build "xposed-stubs.jar"
& (Join-Path $javaBin "jar.exe") cf $stubsJar -C $stubClasses .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }

# 3. Compile & link resources with aapt2
$resZip = Join-Path $build "res.zip"
$unsignedApk = Join-Path $build "unsigned.apk"
& $aapt2 compile --dir (Join-Path $root "res") -o $resZip
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }
& $aapt2 link -I $androidJar --manifest (Join-Path $root "AndroidManifest.xml") `
    -A (Join-Path $root "assets") --java $genDir -o $unsignedApk $resZip
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

# 4. Compile module Java + generated R.java
$appFiles = @()
$appFiles += Get-ChildItem -Path (Join-Path $root "src") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
$appFiles += Get-ChildItem -Path $genDir -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& (Join-Path $javaBin "javac.exe") -source 11 -target 11 -Xlint:-options -encoding UTF-8 -cp "$androidJar;$stubsJar" -d $appClasses @appFiles
if ($LASTEXITCODE -ne 0) { throw "App javac failed" }

# 5. Dex ONLY build/classes (never xposed-stubs.jar)
$classFiles = Get-ChildItem -Path $appClasses -Recurse -Filter "*.class" | ForEach-Object { $_.FullName }
& $d8 --min-api 31 --lib $androidJar --output $dexDir @classFiles
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

# 6. Insert classes.dex into unsigned.apk
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open($unsignedApk, [System.IO.Compression.ZipArchiveMode]::Update)
try {
    $entry = $zip.GetEntry("classes.dex")
    if ($entry) { $entry.Delete() }
    [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, (Join-Path $dexDir "classes.dex"), "classes.dex") | Out-Null
} finally {
    $zip.Dispose()
}

# 7. Zipalign & Sign
$alignedApk = Join-Path $build "aligned.apk"
$finalApk = Join-Path $build "MiuiHomeStaticIcons.apk"
& $zipalign -f -p 4 $unsignedApk $alignedApk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }
& $apksigner sign --ks $ks --ks-pass pass:android --key-pass pass:android --ks-key-alias miuihomestatic --out $finalApk $alignedApk
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host "Built APK: $finalApk"
