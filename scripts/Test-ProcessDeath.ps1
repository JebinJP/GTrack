# Run Start, Kill and Verify for each tab. Use one authorized device.
param(
    [Parameter(Mandatory)][ValidateSet('Start','Kill','Verify')][string]$Phase,
    [Parameter(Mandatory)][ValidateSet('Home','Workout','Schedule','Progress','Profile')][string]$Tab,
    [string]$Observed
)
$ErrorActionPreference = 'Stop'
$package = 'com.fittrack.app'
$adb = Join-Path $PSScriptRoot '../.sdk/platform-tools/adb.exe'
$record = Join-Path $PSScriptRoot "../.tools/m10-$Tab.json"
if ((& $adb get-state) -ne 'device') { throw 'Select one authorized device.' }

function Get-FitTrackActivity {
    $rows = & $adb shell dumpsys activity activities |
        Select-String 'Hist  #|mHaveState|state=' | ForEach-Object { $_.Line }
    $hits = @($rows | Select-String 'Hist .*com\.fittrack\.app/\.MainActivity ' -Context 0,2)
    if ($hits.Count -ne 1) { throw "Expected one MainActivity, found $($hits.Count)" }
    $hit = $hits[0]
    if ($hit.Line -notmatch 'ActivityRecord\{(\w+).* t(\d+)') { throw 'Unknown activity format' }
    [pscustomobject]@{
        Token = $Matches[1]
        Task = $Matches[2]
        State = $hit.Context.PostContext -join ' '
        Process = (& $adb shell pidof $package)
    }
}

if ($Phase -eq 'Start') {
    # Reset only before the trial. Never use this command to restore.
    & $adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n "$package/.MainActivity" -f 0x10008000
    Start-Sleep 2
    $start = Get-FitTrackActivity
    if (!$start.Process -or $start.State -notmatch 'state=RESUMED') { throw 'Launch failed' }
    $start | ConvertTo-Json | Set-Content $record
    $start
    "Select $Tab, confirm content, press system Home and open two other apps."
    return
}

$start = Get-Content $record -Raw | ConvertFrom-Json
$now = Get-FitTrackActivity
if ($now.Task -ne $start.Task -or $now.Token -ne $start.Token) { throw 'Task or activity changed' }
if ($Phase -eq 'Kill') {
    if ($now.Process -ne $start.Process -or $now.State -notmatch 'mHaveState=true.*state=STOPPED') {
        throw 'Original activity must be stopped with saved state'
    }
    & $adb shell am kill $package
    if ($LASTEXITCODE) { throw 'am kill failed' }
    foreach ($attempt in 1..10) {
        Start-Sleep 1
        $dead = Get-FitTrackActivity
        if (!$dead.Process -and $dead.State -match 'state=DESTROYED') { break }
    }
    if ($dead.Process -or $dead.State -notmatch 'state=DESTROYED' -or
        $dead.Task -ne $start.Task -or $dead.Token -ne $start.Token) {
        throw 'Death unconfirmed. Keep FitTrack backgrounded and retry Kill.'
    }
    $start | Add-Member -NotePropertyName Killed -NotePropertyValue $true
    $start | ConvertTo-Json | Set-Content $record
    "PID $($start.Process) gone. Open only from Recents and observe the tab."
    return
}
if (!$start.Killed -or !$now.Process -or $now.Process -eq $start.Process -or $now.State -notmatch 'state=RESUMED') {
    throw 'Restoration unconfirmed'
}
"$Tab task=$($now.Task) token=$($now.Token) PID=$($start.Process)->$($now.Process) observed=$Observed"
if ($Observed -ne $Tab) { throw 'Missing or mismatched screen confirmation' }
