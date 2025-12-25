$ErrorActionPreference = "Stop"

Write-Host "=== Lancement Automatique ===" -ForegroundColor Cyan

# Check if mvn exists globally
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Write-Host "Maven détecté. Lancement de l'application..." -ForegroundColor Green
    mvn -q exec:java -Dexec.mainClass=com.streamingplatform.Main
    exit
}

# Setup portable Maven
$mvnVer = "3.9.6"
$mvnDir = "$PWD\apache-maven-$mvnVer"
$mvnBin = "$mvnDir\bin\mvn.cmd"
$zipFile = "$PWD\maven.zip"
$url = "https://archive.apache.org/dist/maven/maven-3/$mvnVer/binaries/apache-maven-$mvnVer-bin.zip"

if (-not (Test-Path $mvnBin)) {
    Write-Host "Maven non trouvé. Téléchargement de la version portable..." -ForegroundColor Yellow
    
    if (-not (Test-Path $zipFile)) {
        try {
            Write-Host "Téléchargement en cours avec curl..."
            & curl.exe -L -o $zipFile $url
        } catch {
            Write-Host "ERREUR de téléchargement: $_" -ForegroundColor Red
            exit 1
        }
    }
    
    if (Test-Path $zipFile) {
        Write-Host "Extraction de Maven..." -ForegroundColor Yellow
        Expand-Archive -Path $zipFile -DestinationPath . -Force
        Remove-Item $zipFile
    } else {
        Write-Host "ERREUR: Le fichier zip n'a pas pu être téléchargé." -ForegroundColor Red
        exit 1
    }
}

if (Test-Path $mvnBin) {
    Write-Host "Maven portable prêt. Compilation et lancement..." -ForegroundColor Green
    & $mvnBin -q exec:java -Dexec.mainClass=com.streamingplatform.Main
} else {
    Write-Host "ERREUR: Impossible d'installer Maven automatiquement." -ForegroundColor Red
}
