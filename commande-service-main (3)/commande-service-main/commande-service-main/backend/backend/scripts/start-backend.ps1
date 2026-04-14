# Starts the Spring Boot backend after loading local env vars from ../.env
# Usage: from backend/scripts -> ./start-backend.ps1

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Split-Path -Parent $scriptDir
$envFile = Join-Path $backendDir ".env"

function Set-EnvVarFromLine([string]$line) {
    if ([string]::IsNullOrWhiteSpace($line)) { return }
    if ($line.TrimStart().StartsWith('#')) { return }

    $m = [regex]::Match($line, '^(?<key>[^=]+)=(?<value>.*)$')
    if (-not $m.Success) { return }

    $key = $m.Groups['key'].Value.Trim()
    $value = $m.Groups['value'].Value.Trim()

    # Strip surrounding quotes if present
    if (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'"))) {
        $value = $value.Substring(1, $value.Length - 2)
    }

    if (-not [string]::IsNullOrWhiteSpace($key)) {
        Set-Item -Path ("env:" + $key) -Value $value
    }
}

if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object { Set-EnvVarFromLine $_ }
    Write-Host "Loaded env vars from $envFile"
} else {
    Write-Host "No .env found at $envFile (copy .env.example -> .env)"
}

Set-Location -LiteralPath $backendDir

# Free the HTTP port if another process is already listening.
$port = 3001
if ($env:PORT) {
    [int]$parsed = 0
    if ([int]::TryParse($env:PORT, [ref]$parsed)) {
        $port = $parsed
    }
}

try {
    $listeners = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Where-Object { $_.State -eq 'Listen' }
    $pids = $listeners | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($procId in $pids) {
        if (-not $procId -or $procId -eq 0) { continue }
        $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
        if ($proc) {
            Write-Host "Port $port is in use by PID $procId ($($proc.ProcessName)). Stopping it..."
            Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
        }
    }
} catch {
    Write-Host "Unable to auto-free port $port. If startup fails, stop the process using the port."
}

./mvnw.cmd clean spring-boot:run
