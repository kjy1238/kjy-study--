param(
    [string]$ProjectPath = "",
    [int]$Hours = 24
)

$ErrorActionPreference = "Stop"

# Resolve project path from study-config.json when not explicitly passed
$workspaceRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..\..\..")
$configPath = Join-Path $workspaceRoot "study-config.json"

$excludeDirs = @(".git", ".idea", ".gradle", "build", "out", "target", "node_modules", ".agents")
if (Test-Path $configPath) {
    $config = Get-Content $configPath -Raw -Encoding UTF8 | ConvertFrom-Json
    if ([string]::IsNullOrWhiteSpace($ProjectPath) -and -not [string]::IsNullOrWhiteSpace($config.intellijProjectPath)) {
        $ProjectPath = $config.intellijProjectPath
    }
    if ($config.excludeDirs) {
        $excludeDirs = @($config.excludeDirs)
    }
}

if ([string]::IsNullOrWhiteSpace($ProjectPath)) {
    $ProjectPath = $workspaceRoot.Path
}

if (-not (Test-Path $ProjectPath)) {
    Write-Error "Project path not found: $ProjectPath"
    exit 1
}

$cutoff = (Get-Date).AddHours(-$Hours)
$allowedExt = @(".java", ".kt", ".jsp", ".html", ".css", ".js", ".ts", ".sql", ".xml", ".yml", ".yaml", ".properties", ".md", ".txt")

$escapedExcludes = ($excludeDirs | ForEach-Object { [regex]::Escape($_) }) -join "|"
$excludeRegex = "(^|[\\/])$escapedExcludes([\\/]|$)"

$files = Get-ChildItem -Path $ProjectPath -Recurse -File -ErrorAction SilentlyContinue |
    Where-Object {
        ($_.FullName -notmatch $excludeRegex) -and
        ($allowedExt -contains $_.Extension.ToLower()) -and
        ($_.LastWriteTime -ge $cutoff)
    } |
    Sort-Object LastWriteTime -Descending

Write-Output "=== Scan Target: $ProjectPath (last $Hours hours) ==="
if ($files.Count -eq 0) {
    Write-Output "No modified study files found in the last $Hours hours."
} else {
    $files | ForEach-Object {
        $rel = $_.FullName.Substring($ProjectPath.TrimEnd('\', '/').Length).TrimStart('\', '/')
        Write-Output ("{0} | {1}" -f $_.LastWriteTime.ToString("yyyy-MM-dd HH:mm"), $rel)
    }
}

if (Test-Path (Join-Path $ProjectPath ".git")) {
    Write-Output ""
    Write-Output "=== Git Status ==="
    git -C $ProjectPath status --short
}
