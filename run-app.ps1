# PowerShell script to run Spring Boot with proper PATH
Write-Host "Setting up Java and Maven environment..." -ForegroundColor Green

# Add Java and Maven to PATH for this session
$env:PATH += ";C:\Program Files\Microsoft\jdk-17.0.16.8-hotspot\bin;C:\apache-maven-3.9.5\bin"

Write-Host "Checking Java version..." -ForegroundColor Yellow
java -version

Write-Host "`nChecking Maven version..." -ForegroundColor Yellow
mvn --version

Write-Host "`nStarting Spring Boot application..." -ForegroundColor Green
Write-Host "Application will be available at: http://localhost:8080" -ForegroundColor Cyan
Write-Host "Press Ctrl+C to stop the application" -ForegroundColor Red

mvn spring-boot:run