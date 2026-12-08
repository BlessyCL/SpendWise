$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location (Join-Path $root "backend")
$process = Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run" -PassThru -WindowStyle Minimized
Start-Sleep -Seconds 12
Start-Process "http://localhost:8080/index.html"
