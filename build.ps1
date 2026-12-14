param([switch]$Test)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'toolchain.ps1')
$java = Find-Java
$compiler = Find-Kotlin
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Path build -Force | Out-Null
    $sources = @(Get-ChildItem src -Filter '*.kt' | ForEach-Object FullName)
    if ($Test) {
        $sources += @(Get-ChildItem tests -Filter '*.kt' | ForEach-Object FullName)
        $target = 'build\checks.jar'
    } else {
        $target = 'build\uvm.jar'
    }
    & $compiler @sources -include-runtime -d $target
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    if ($Test) {
        & $java -cp $target ChecksKt
        if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
    }
} finally {
    Pop-Location
}

