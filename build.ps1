$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $MyInvocation.MyCommand.Path
$client = 'D:\minecraft\Plain Craft Launcher 2\.minecraft\versions\【云游四海】WAYFARING'
$jdk = 'C:\Program Files\Java\jdk-21\bin'
$loader = 'D:\minecraft\Plain Craft Launcher 2\.minecraft\libraries\net\fabricmc\fabric-loader\0.19.3\fabric-loader-0.19.3.jar'
$voicechat = Join-Path $client 'mods\[简单的语音聊天] voicechat-fabric-1.21.1-2.6.21.jar'
$slf4j = 'D:\minecraft\Plain Craft Launcher 2\.minecraft\libraries\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar'
$build = Join-Path $project 'build'
$classes = Join-Path $build 'classes'
$output = Join-Path $build 'plaincraft-voicechat-auth-retry-0.1.0-local.jar'

if (Test-Path -LiteralPath $build) {
    Remove-Item -LiteralPath $build -Recurse -Force
}
New-Item -ItemType Directory -Path $classes -Force | Out-Null

$sources = Get-ChildItem -LiteralPath (Join-Path $project 'src\main\java') `
    -Recurse -File -Filter '*.java'
& (Join-Path $jdk 'javac.exe') --release 21 -encoding UTF-8 -proc:none `
    -classpath "$loader;$voicechat;$slf4j" -d $classes $sources.FullName
if ($LASTEXITCODE -ne 0) {
    throw "Voice retry compilation failed: $LASTEXITCODE"
}

$tests = Get-ChildItem -LiteralPath (Join-Path $project 'src\test\java') `
    -Recurse -File -Filter '*.java'
& (Join-Path $jdk 'javac.exe') --release 21 -encoding UTF-8 -proc:none `
    -classpath $classes -d $classes $tests.FullName
if ($LASTEXITCODE -ne 0) {
    throw "Voice retry test compilation failed: $LASTEXITCODE"
}
& (Join-Path $jdk 'java.exe') -Xverify:all -classpath $classes `
    local.plaincraftvoicechatauthretry.VoicechatRetryScheduleSelfTest
if ($LASTEXITCODE -ne 0) {
    throw "Voice retry self-test failed: $LASTEXITCODE"
}

& (Join-Path $jdk 'jar.exe') --create --file $output `
    -C $classes local/plaincraftvoicechatauthretry/PlainCraftVoicechatAuthRetryClient.class `
    -C $classes local/plaincraftvoicechatauthretry/RetrySchedule.class `
    -C (Join-Path $project 'src\main\resources') fabric.mod.json
if ($LASTEXITCODE -ne 0) {
    throw "Voice retry JAR packaging failed: $LASTEXITCODE"
}

& (Join-Path $jdk 'jar.exe') tf $output | Out-Null
Write-Output "OUTPUT=$output"
Write-Output "SHA256=$((Get-FileHash -LiteralPath $output -Algorithm SHA256).Hash)"
