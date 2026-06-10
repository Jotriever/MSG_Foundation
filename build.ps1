# MSG Foundation — 빌드 & 실행 스크립트 (Java 21 + javac 직접 빌드)
param([switch]$RunOnly)

# PowerShell 5.1 호환: TLS 1.2 강제
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$root    = $PSScriptRoot
$srcDir  = "$root\src\main\java"
$resDir  = "$root\src\main\resources"
$outDir  = "$root\build\classes"
$libDir  = "$root\lib"
$gsonJar = "$libDir\gson-2.10.1.jar"
$gsonUrl = "https://repo1.maven.apache.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"

if (!$RunOnly) {
    # ── 1. Gson 다운로드 (최초 1회) ──────────────────────────────
    New-Item -ItemType Directory -Force -Path $libDir | Out-Null
    if (!(Test-Path $gsonJar)) {
        Write-Host "[1/3] Gson 다운로드 중..." -ForegroundColor Cyan
        Invoke-WebRequest -Uri $gsonUrl -OutFile $gsonJar -UseBasicParsing
        Write-Host "      -> $gsonJar" -ForegroundColor Green
    } else {
        Write-Host "[1/3] Gson 이미 있음: $gsonJar" -ForegroundColor Gray
    }

    # ── 2. 컴파일 ─────────────────────────────────────────────────
    Write-Host "[2/3] 컴파일 중..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    New-Item -ItemType Directory -Force -Path "$env:TEMP\msg_build" | Out-Null

    $sources  = Get-ChildItem -Path $srcDir -Recurse -Filter "*.java" |
                Select-Object -ExpandProperty FullName
    # 한글 경로 회피: sources.txt를 TEMP에 ASCII 경로로 저장
    $listFile = "$env:TEMP\msg_build\sources.txt"
    $sources -join "`n" | Out-File -FilePath $listFile -Encoding utf8

    javac -encoding UTF-8 -cp $gsonJar -d $outDir "@$listFile"
    if ($LASTEXITCODE -ne 0) { Write-Error "컴파일 실패"; exit 1 }

    # ── 3. 리소스 복사 (index.html 등) ───────────────────────────
    Write-Host "[3/3] 리소스 복사 중..." -ForegroundColor Cyan
    Copy-Item -Path "$resDir\*" -Destination $outDir -Recurse -Force
    Write-Host "      빌드 완료." -ForegroundColor Green
}

# ── 서버 실행 ────────────────────────────────────────────────────
Write-Host ""
Write-Host "서버 시작 중 — http://localhost:8080" -ForegroundColor Yellow
java -cp "$outDir;$gsonJar" com.msg.foundation.Main
