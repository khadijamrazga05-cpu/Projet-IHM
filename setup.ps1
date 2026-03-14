# ══════════════════════════════════════════════════════
# setup.ps1 — Configure JavaFX pour VS Code
# Lance ce script UNE SEULE FOIS depuis le dossier CinemaFX
# ══════════════════════════════════════════════════════

$javafxPath = "C:\javafx-sdk\lib"

# Vérifier que JavaFX est bien installé
if (-Not (Test-Path $javafxPath)) {
    Write-Host "ERREUR : JavaFX SDK non trouvé dans C:\javafx-sdk" -ForegroundColor Red
    Write-Host "Téléchargez-le sur https://openjfx.io et décompressez dans C:\javafx-sdk" -ForegroundColor Yellow
    exit 1
}

# Créer le dossier lib dans le projet
New-Item -ItemType Directory -Force -Path ".\lib" | Out-Null

# Copier tous les JARs JavaFX
Write-Host "Copie des JARs JavaFX..." -ForegroundColor Cyan
Copy-Item "$javafxPath\*.jar" ".\lib\" -Force

Write-Host "OK ! JARs copiés dans .\lib\" -ForegroundColor Green
Write-Host ""
Write-Host "Maintenant dans VS Code :" -ForegroundColor Yellow
Write-Host "  1. Ctrl+Shift+P → Java: Clean Java Language Server Workspace" -ForegroundColor White
Write-Host "  2. Ctrl+Shift+P → Java: Force Java Compilation" -ForegroundColor White
Write-Host "  3. F5 pour lancer l'application" -ForegroundColor White
