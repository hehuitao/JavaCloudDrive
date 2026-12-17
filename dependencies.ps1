$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
if (!(Test-Path lib)) { New-Item -ItemType Directory lib | Out-Null }
function Install-DriveJar($file,$path,$sha) {
    if (!(Test-Path "lib/$file")) {
        Invoke-WebRequest -UseBasicParsing "https://repo.maven.apache.org/maven2/$path" -OutFile "lib/$file.part"
        if ((Get-FileHash "lib/$file.part").Hash -ne $sha) {throw "Checksum mismatch: $file"}
        Move-Item -LiteralPath "lib/$file.part" -Destination "lib/$file"
    }
    if ((Get-FileHash "lib/$file").Hash -ne $sha) {throw "Unexpected jar: $file"}
}
Install-DriveJar tomcat.jar 'org/apache/tomcat/embed/tomcat-embed-core/9.0.113/tomcat-embed-core-9.0.113.jar' FDD67F6953C538CEBFFAA27DF6384F2C614BF9F5ACA8947D52DB38701BD13957
Install-DriveJar annotations.jar 'org/apache/tomcat/tomcat-annotations-api/9.0.113/tomcat-annotations-api-9.0.113.jar' EDF6EE7FF5A84B43B855734A485C23BBD207F097A406912EDA1999C2F19737D1
Install-DriveJar mysql-connector-j-8.4.0.jar 'com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar' D77962877D010777CFF997015DA90EE689F0F4BB76848340E1488F2B83332AF5
Write-Host 'Dependencies ready.'
