# CometGUI -- Comet to Percolator proteomics search workflow with provenance.
# Copyright (C) 2026 Michael Riffle and the University of Washington
# SPDX-License-Identifier: GPL-3.0-only (see LICENSE at the repository root)
#
# release-msi-tables.ps1 -- list a built MSI's Binary table names and its File
# table, read-only, through the WindowsInstaller.Installer COM object Windows
# itself provides (PHASE-16 unit 16e).  scripts/ci/release-msi-tables.sh starts
# it on the Windows release runner and says why; by hand:
#
#   powershell.exe -NoProfile -ExecutionPolicy Bypass -File release-msi-tables.ps1 -Msi C:\path\CometGUI-1.0.0.msi
#
# Prints "MSI: <path> (<bytes> bytes)", "Binary table: N row(s)" and one
# "  Binary  <Name>" line per row, then "File table: N row(s)" and one
# "  File  <File><TAB><FileName><TAB><FileSize>" line per row.  Exits 1, naming
# why, if the MSI cannot be opened or read, or if either table has no row;
# 0 otherwise.  Nothing is installed, downloaded or written.

param(
    [Parameter(Mandatory = $true)][string]$Msi
)

$ErrorActionPreference = 'Stop'

$InvokeMethod = [System.Reflection.BindingFlags]::InvokeMethod
$GetProperty = [System.Reflection.BindingFlags]::GetProperty

# Late-bound calls: Windows PowerShell does not see the Installer objects'
# members through their type information, so every call goes through
# InvokeMember on the object's IDispatch.
function Invoke-Com($Target, [string]$Member, $Flags, [object[]]$Arguments) {
    return $Target.GetType().InvokeMember($Member, $Flags, $null, $Target, $Arguments)
}

# Every row of a one-table query, each row's columns joined by a tab.
function Read-Table($Database, [string]$Query, [int]$Columns) {
    $view = Invoke-Com $Database 'OpenView' $InvokeMethod @($Query)
    [void](Invoke-Com $view 'Execute' $InvokeMethod @())
    $rows = New-Object System.Collections.Generic.List[string]
    while ($true) {
        $record = Invoke-Com $view 'Fetch' $InvokeMethod @()
        if ($null -eq $record) { break }
        $fields = @()
        for ($i = 1; $i -le $Columns; $i++) {
            $fields += [string](Invoke-Com $record 'StringData' $GetProperty @($i))
        }
        $rows.Add(($fields -join "`t"))
    }
    [void](Invoke-Com $view 'Close' $InvokeMethod @())
    return ,$rows
}

try {
    if (-not (Test-Path -LiteralPath $Msi -PathType Leaf)) {
        throw "there is no file at $Msi"
    }
    $item = Get-Item -LiteralPath $Msi
    Write-Output ("MSI: {0} ({1} bytes)" -f $item.FullName, $item.Length)
    $installer = New-Object -ComObject WindowsInstaller.Installer
    # 0 is msiOpenDatabaseModeReadOnly: the MSI is read, never changed.
    $database = Invoke-Com $installer 'OpenDatabase' $InvokeMethod @($item.FullName, 0)

    $binary = Read-Table $database 'SELECT `Name` FROM `Binary`' 1
    Write-Output ("Binary table: {0} row(s)" -f $binary.Count)
    foreach ($row in $binary) { Write-Output ("  Binary  " + $row) }

    $files = Read-Table $database 'SELECT `File`, `FileName`, `FileSize` FROM `File`' 3
    Write-Output ("File table: {0} row(s)" -f $files.Count)
    foreach ($row in $files) { Write-Output ("  File  " + $row) }
}
catch {
    Write-Output ("release-msi-tables.ps1: FAILED: the MSI's tables could not be read: " + $_.Exception.Message)
    exit 1
}

if ($binary.Count -eq 0 -or $files.Count -eq 0) {
    Write-Output ("release-msi-tables.ps1: FAILED: the Binary table has {0} row(s) and the File table {1}; an MSI jpackage built has rows in both" -f $binary.Count, $files.Count)
    exit 1
}
exit 0
