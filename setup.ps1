$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (Get-Command py -ErrorAction SilentlyContinue) {
    & py -3 .\setup.py @args
} elseif (Get-Command python -ErrorAction SilentlyContinue) {
    & python .\setup.py @args
} else {
    throw "Instale Python 3.10+ e Git, ou execute setup.py pelo Codex."
}
if ($LASTEXITCODE -ne 0) { throw "Instalação terminou com erro $LASTEXITCODE." }
