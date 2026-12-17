$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
if (!(Test-Path runtime)) { New-Item -ItemType Directory runtime | Out-Null }
if (!(Test-Path runtime/db.properties)) {
    $user='drive_'+[guid]::NewGuid().ToString('N').Substring(0,12)
    $pass='Jc8!'+[guid]::NewGuid().ToString('N')
    "user=$user`npassword=$pass" | Set-Content runtime/db.properties -Encoding ascii
}
$config=ConvertFrom-StringData (Get-Content runtime/db.properties -Raw)
$user=$config.user
$pass=$config.password
if ($user -notmatch '^drive_[a-f0-9]{12}$' -or $pass -notmatch '^Jc8![a-f0-9]{32}$') { throw 'Unexpected local configuration' }
$schema=Get-Content sql/init.sql -Raw -Encoding UTF8
$sql=@"
CREATE DATABASE IF NOT EXISTS java_cloud_drive CHARACTER SET utf8mb4;
USE java_cloud_drive;
$schema
CREATE USER IF NOT EXISTS '$user'@'localhost' IDENTIFIED BY '$pass';
GRANT SELECT, INSERT, UPDATE, DELETE ON java_cloud_drive.* TO '$user'@'localhost';
SHOW TABLES;
"@
try {
    $sql | Set-Content runtime/bootstrap.sql -Encoding ascii
    mysql --host=127.0.0.1 --port=3306 --user=root --password --default-character-set=utf8mb4 --execute="source runtime/bootstrap.sql"
    if ($LASTEXITCODE -ne 0) {throw 'Database setup failed'}
    Write-Host 'Check the four table names above. Start Main in IDEA.'
} finally {
    Remove-Item -LiteralPath runtime/bootstrap.sql -ErrorAction SilentlyContinue
}
