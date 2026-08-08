$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$Jdk = 'C:\Bee\tools\jdk-26'
$Out = Join-Path $ProjectRoot 'build\classes'
New-Item -ItemType Directory -Force -Path $Out | Out-Null
& "$Jdk\bin\javac.exe" --release 26 -d $Out "$ProjectRoot\src\main\java\wildhome\WildHome.java" "$ProjectRoot\src\test\java\wildhome\WildHomeTest.java"
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }
& "$Jdk\bin\java.exe" -cp $Out wildhome.WildHomeTest
if ($LASTEXITCODE -ne 0) { throw "tests failed with exit code $LASTEXITCODE" }
Write-Host 'Build complete.'
