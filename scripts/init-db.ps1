param(
    [string]$MySqlUser = "ESD",
    [string]$MySqlPassword = "ESD"
)

$ErrorActionPreference = "Stop"
$MysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$DbDir = Join-Path (Split-Path -Parent $PSScriptRoot) "database"

$scripts = @(
    "create_faculty_timetable.sql",
    "alter_faculty_timetable.sql",
    "insert_faculty_timetable.sql"
)

foreach ($script in $scripts) {
    $path = Join-Path $DbDir $script
    Write-Host "Executing $script..." -ForegroundColor Cyan
    Get-Content $path -Raw | & $MysqlExe -u $MySqlUser "-p$MySqlPassword"
    if ($LASTEXITCODE -ne 0) {
        throw "Failed executing $script"
    }
}

Write-Host "Database academic_erp initialized successfully!" -ForegroundColor Green
