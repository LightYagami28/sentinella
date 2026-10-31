# Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
# Uso: ./build.ps1 [build|test|clean]   (solo JDK: javac + jar)
param([ValidateSet('build', 'test', 'clean')][string]$Task = 'build')
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function Run { & $args[0] $args[1..($args.Length - 1)]; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } }
switch ($Task) {
    'clean' { Remove-Item -Recurse -Force out -ErrorAction SilentlyContinue }
    'build' {
        Remove-Item -Recurse -Force out/classes -ErrorAction SilentlyContinue
        New-Item -ItemType Directory -Force out/classes | Out-Null
        $src = (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
        Run javac --release 25 '-Xlint:all' -Werror -d out/classes @src
        Copy-Item rules/default.rules out/classes/default.rules
        Run jar --create --file out/sentinella.jar --main-class sentinella.Main -C out/classes .
        Write-Host 'creato out/sentinella.jar'
    }
    'test' {
        Remove-Item -Recurse -Force out/test -ErrorAction SilentlyContinue
        New-Item -ItemType Directory -Force out/test | Out-Null
        $src = (Get-ChildItem src/main/java, src/test/java -Recurse -Filter *.java).FullName
        Run javac --release 25 '-Xlint:all' -Werror -d out/test @src
        Copy-Item rules/default.rules out/test/default.rules
        Run java -cp out/test sentinella.Tests
    }
}
