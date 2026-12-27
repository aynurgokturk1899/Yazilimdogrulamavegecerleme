$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$previousPassword = $env:DB_PASSWORD
try {
    if (!(Test-Path 'target/demo6.jar')) {
        & .\mvnw.cmd -B -ntp -DskipTests package
        if ($LASTEXITCODE -ne 0) { throw 'Maven build failed.' }
    }
    if (!$env:DB_PASSWORD) {
        $secret = Read-Host 'PostgreSQL password (saglik_db3)' -AsSecureString
        $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
        $secret.Dispose()
    }
    & java -jar target/demo6.jar --spring.profiles.active=default --server.address=127.0.0.1 --server.port=8082
    if ($LASTEXITCODE -ne 0) { throw 'Spring Boot startup or execution failed.' }
} finally {
    $env:DB_PASSWORD = $previousPassword
    Pop-Location
}
