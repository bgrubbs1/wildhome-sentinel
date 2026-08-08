$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
& "$ProjectRoot\build.ps1"
& 'C:\Bee\tools\jdk-26\bin\java.exe' -cp "$ProjectRoot\build\classes" wildhome.WildHome
