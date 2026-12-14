function Find-Java {
    if ($env:JAVA_HOME) {
        $java = Join-Path $env:JAVA_HOME 'bin\java.exe'
        if (Test-Path -LiteralPath $java -PathType Leaf) { return $java }
        throw 'JAVA_HOME must point to a valid JDK.'
    }

    $locations = @(
        (Join-Path $HOME '.jdks'),
        (Join-Path $env:ProgramFiles 'Java'),
        (Join-Path $env:ProgramFiles 'Microsoft')
    )
    $jdks = @(
        foreach ($location in $locations) {
            if (Test-Path -LiteralPath $location) {
                Get-ChildItem -LiteralPath $location -Directory | Where-Object {
                    (Test-Path (Join-Path $_.FullName 'bin\java.exe')) -and
                    (Test-Path (Join-Path $_.FullName 'bin\javac.exe'))
                }
            }
        }
    )
    $jdk = $jdks | Where-Object Name -Match '(^|\D)17(\D|$)' | Select-Object -First 1
    if (-not $jdk) { $jdk = $jdks | Select-Object -First 1 }
    if ($jdk) {
        $env:JAVA_HOME = $jdk.FullName
        return (Join-Path $env:JAVA_HOME 'bin\java.exe')
    }
    $command = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    throw 'JDK not found. Set JAVA_HOME to the installed JDK directory.'
}

function Find-Kotlin {
    if ($env:KOTLIN_HOME) {
        $compiler = Join-Path $env:KOTLIN_HOME 'bin\kotlinc.bat'
        if (Test-Path -LiteralPath $compiler -PathType Leaf) { return $compiler }
        throw 'KOTLIN_HOME must point to a valid Kotlin compiler directory.'
    }

    $command = Get-Command kotlinc.bat -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    $jetBrains = Join-Path $env:ProgramFiles 'JetBrains'
    if (Test-Path -LiteralPath $jetBrains) {
        $ides = Get-ChildItem -LiteralPath $jetBrains -Directory -Filter 'IntelliJ IDEA*'
        foreach ($ide in $ides) {
            $compiler = Join-Path $ide.FullName 'plugins\Kotlin\kotlinc\bin\kotlinc.bat'
            if (Test-Path -LiteralPath $compiler -PathType Leaf) { return $compiler }
        }
    }
    throw 'Kotlin compiler not found. Set KOTLIN_HOME or add kotlinc.bat to PATH.'
}

