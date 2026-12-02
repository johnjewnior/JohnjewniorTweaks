# Windows media session bridge, adapted from lurda55's CrazyMusic.
param([int]$GamePid)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
Add-Type -AssemblyName System.Runtime.WindowsRuntime
Add-Type -AssemblyName System.Drawing
$asTask = [System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
    $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
    $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1'
} | Select-Object -First 1

function Wait-MediaOperation($operation, [Type]$type) {
    $task = $asTask.MakeGenericMethod($type).Invoke($null, @($operation))
    if (!$task.Wait(5000)) { throw 'Windows media session timed out.' }
    return $task.Result
}

[void][Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
[void][Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties, Windows.Media.Control, ContentType = WindowsRuntime]
[void][Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]
[void][Windows.Storage.Streams.DataReader, Windows.Storage.Streams, ContentType = WindowsRuntime]
$readerConstructor = [Windows.Storage.Streams.DataReader].GetConstructor(@([Windows.Storage.Streams.IInputStream]))
$managerType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]
$manager = Wait-MediaOperation ($managerType::RequestAsync()) $managerType
$game = Get-Process -Id $GamePid

function Get-Cover($thumbnail) {
    if (!$thumbnail) { return '' }
    $stream = $reader = $inputImage = $image = $bitmap = $graphics = $output = $null
    try {
        $stream = Wait-MediaOperation ($thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])
        if ($stream.Size -gt 4000000 -or $stream.Size -eq 0) { return '' }
        $reader = $readerConstructor.Invoke(@($stream))
        $length = Wait-MediaOperation ($reader.LoadAsync([uint32]$stream.Size)) ([uint32])
        if ($length -eq 0) { return '' }
        $bytes = New-Object byte[] $length
        $reader.ReadBytes($bytes)
        $inputImage = [System.IO.MemoryStream]::new($bytes)
        $image = [System.Drawing.Image]::FromStream($inputImage)
        $bitmap = [System.Drawing.Bitmap]::new(64, 64)
        $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
        $graphics.InterpolationMode = 'HighQualityBicubic'
        $side = [Math]::Min($image.Width, $image.Height)
        $square = [System.Drawing.Rectangle]::new(0, 0, 64, 64)
        $graphics.DrawImage($image, $square, [int](($image.Width - $side) / 2), [int](($image.Height - $side) / 2), $side, $side, 'Pixel')
        $output = [System.IO.MemoryStream]::new()
        $bitmap.Save($output, [System.Drawing.Imaging.ImageFormat]::Png)
        return [Convert]::ToBase64String($output.ToArray())
    } catch {
        return ''
    } finally {
        foreach ($resource in @($output, $graphics, $bitmap, $image, $inputImage)) {
            if ($resource -is [IDisposable]) {
                try { $resource.Dispose() } catch { }
            }
        }
    }
}

function Write-MediaState($state) {
    [Console]::Out.WriteLine(($state | ConvertTo-Json -Compress))
    [Console]::Out.Flush()
}

function Select-Session($mgr) {
    $sessions = $mgr.GetSessions()
    if ($sessions) {
        foreach ($s in $sessions) {
            try {
                if ($s.GetPlaybackInfo().PlaybackStatus -eq 'Playing') { return $s }
            } catch { }
        }
    }
    $cur = $mgr.GetCurrentSession()
    if ($cur) { return $cur }
    if ($sessions -and $sessions.Count -gt 0) { return $sessions[0] }
    return $null
}

$appNames = @{}
try {
    foreach ($app in Get-StartApps) {
        if ($app.AppID -and !$appNames.ContainsKey($app.AppID)) { $appNames[$app.AppID] = $app.Name }
    }
} catch { }

$lastTrack = $null
$lastApp = $null
$properties = $null
$poll = 0
Write-MediaState @{ none = $true }
while (!$game.HasExited) {
    try {
        $session = Select-Session $manager
        foreach ($command in Get-ChildItem -LiteralPath $PSScriptRoot -Filter '*.cmd' -File | Sort-Object Name) {
            $action = (Get-Content -LiteralPath $command.FullName -Raw).Trim()
            Remove-Item -LiteralPath $command.FullName
            if (!$session) { continue }
            try {
                switch ($action) {
                    'playpause' { [void](Wait-MediaOperation ($session.TryTogglePlayPauseAsync()) ([bool])) }
                    'next' { [void](Wait-MediaOperation ($session.TrySkipNextAsync()) ([bool])); $properties = $null }
                    'prev' { [void](Wait-MediaOperation ($session.TrySkipPreviousAsync()) ([bool])); $properties = $null }
                }
            } catch { }
        }

        if ($session) {
            $id = $session.SourceAppUserModelId
            $poll++
            if ($null -eq $properties -or $id -ne $lastApp -or $poll % 6 -eq 0) {
                $properties = Wait-MediaOperation ($session.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
                $lastApp = $id
            }
            if ($properties) {
                $timeline = $session.GetTimelineProperties()
                $state = @{
                    title = [string]$properties.Title; artist = [string]$properties.Artist
                    app = [string]$id; appName = [string]$appNames[$id]
                    playing = ($session.GetPlaybackInfo().PlaybackStatus -eq 'Playing')
                    pos = $timeline.Position.TotalSeconds; dur = $timeline.EndTime.TotalSeconds
                    upd = $timeline.LastUpdatedTime.ToUnixTimeMilliseconds()
                }
                $track = "$id|$($properties.Title)|$($properties.Artist)|$($properties.AlbumTitle)"
                if ($track -ne $lastTrack) {
                    $lastTrack = $track
                    $state.cover = Get-Cover $properties.Thumbnail
                }
                Write-MediaState $state
            }
        } elseif ($lastTrack) {
            $properties = $lastTrack = $lastApp = $null
            Write-MediaState @{ none = $true }
        }
    } catch {
        if ($lastTrack) { Write-MediaState @{ none = $true } }
        $properties = $lastTrack = $lastApp = $null
    }
    Start-Sleep -Milliseconds 500
}
