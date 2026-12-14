$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'toolchain.ps1')
try {
    $java = Find-Java
    $jar = Join-Path $PSScriptRoot 'build\uvm.jar'
    if (-not (Test-Path -LiteralPath $jar)) {
        & (Join-Path $PSScriptRoot 'build.ps1')
    }
    & $java -jar $jar @args
    exit $LASTEXITCODE
} catch {
    [Console]::Error.WriteLine($_.Exception.Message)
    exit 1
}

