$env:JAVA_HOME = "C:\Users\DELL\.jdks\jbr-21.0.11"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Set-Location $PSScriptRoot
.\mvnw.cmd spring-boot:run
