# Script para iniciar todos os 6 microsserviços da ATVV simultaneamente
# Uso: .\iniciar-servicos.ps1

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

$servicos = @(
    @{ Nome = "automanager";      Porta = 8080 },
    @{ Nome = "api-clientes";     Porta = 8081 },
    @{ Nome = "api-funcionarios"; Porta = 8082 },
    @{ Nome = "api-catalogo";     Porta = 8083 },
    @{ Nome = "api-vendas";       Porta = 8084 },
    @{ Nome = "api-veiculos";     Porta = 8085 }
)

Write-Host "Iniciando arquitetura de microsserviços AutoBots ATVV..." -ForegroundColor Cyan

foreach ($svc in $servicos) {
    $dir = Join-Path $root $svc.Nome
    Write-Host " -> Iniciando $($svc.Nome) na porta $($svc.Porta)..." -ForegroundColor Green
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$dir'; .\mvnw.cmd spring-boot:run"
    if ($svc.Nome -eq "automanager") {
        Start-Sleep -Seconds 5
    }
}

Write-Host "`nTodos os 6 microsserviços foram disparados!" -ForegroundColor Cyan
Write-Host "Autenticação (POST /login): http://localhost:8080/login" -ForegroundColor Yellow
