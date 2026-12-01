# Compila e executa o projeto (Windows / PowerShell)
#   .\executar.ps1         -> menu interativo
#   .\executar.ps1 -Demo   -> roteiro automático de demonstração
param([switch]$Demo)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

if (Test-Path out) { Remove-Item -Recurse -Force out }
$fontes = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $fontes

if ($Demo) {
    java "-Dstdout.encoding=UTF-8" -cp out pousada.Main demo
} else {
    java "-Dstdout.encoding=UTF-8" -cp out pousada.Main
}
