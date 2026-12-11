[CmdletBinding()]
param([string]$Lab)

$ErrorActionPreference = 'Stop'
try {
    if (-not $Lab) {
        Write-Host 'Версии редактора: ЛР 01, 02, 03, 04, 05, 06, 07.'
        $Lab = Read-Host 'Введите номер работы (Enter — ЛР 07)'
        if (-not $Lab) { $Lab = '7' }
    }
    if ($Lab -notmatch '^0?[1-7]$') { throw 'Укажите номер лабораторной работы от 1 до 7.' }
    $number = [int]$Lab
    $folder = Join-Path $PSScriptRoot ('ЛР {0:00}' -f $number)
    $mainClass = if ($number -eq 1) { 'gui.DrawGUI' } else { 'view.DrawGUI' }

    $compiler = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/javac.exe' }
    if (-not $compiler -or -not (Test-Path -LiteralPath $compiler -PathType Leaf)) {
        $compiler = (Get-Command javac.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1).Source
    }
    if (-not $compiler) { throw 'Нужен JDK 17 или новее. Укажите JAVA_HOME или добавьте каталог bin JDK в PATH.' }
    $java = Join-Path (Split-Path -Parent $compiler) 'java.exe'
    $tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
    $build = Join-Path $tempRoot ('draw-lab-' + [guid]::NewGuid().ToString('N'))
    Push-Location -LiteralPath $folder
    try {
        $null = [IO.Directory]::CreateDirectory($build)
        $sources = @(Get-ChildItem -LiteralPath src -Recurse -Filter '*.java' -File | Resolve-Path -Relative)
        if ($sources.Count -eq 0) { throw 'Исходники Java не найдены.' }
        Write-Host ('Сборка ЛР {0:00}…' -f $number)
        & $compiler --release 17 -encoding UTF-8 -d $build @sources
        if ($LASTEXITCODE -ne 0) { throw 'Ошибка сборки. Проверьте сообщения javac и версию JDK (17 или новее).' }
        & $java -cp $build $mainClass
        if ($LASTEXITCODE -ne 0) { throw "Редактор завершился с кодом $LASTEXITCODE." }
    } finally {
        Pop-Location
        if (Test-Path -LiteralPath $build) {
            $resolved = (Resolve-Path -LiteralPath $build).ProviderPath
            if ($resolved -eq $build -and [IO.Path]::GetDirectoryName($resolved) -eq $tempRoot.TrimEnd('\')) {
                Remove-Item -LiteralPath $resolved -Recurse -Force
            }
        }
    }
} catch {
    [Console]::Error.WriteLine($_.Exception.Message)
    exit 1
}
