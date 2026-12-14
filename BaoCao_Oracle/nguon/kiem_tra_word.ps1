$ErrorActionPreference = 'Stop'
$reportRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$previewRoot = [IO.Path]::GetFullPath((Join-Path $reportRoot '../target/report-build/oracle-word-review'))
$null = New-Item -ItemType Directory -Path $previewRoot -Force
$word = $null
$document = $null
$checks = @()
try {
    $word = New-Object -ComObject Word.Application
    $word.Visible = $false
    $word.DisplayAlerts = 0
    foreach ($reportName in @('BaoCao_Oracle_Nhom21','ThuyetTrinh_Oracle_Nhom21')) {
        $document = $word.Documents.Open((Join-Path $reportRoot ($reportName + '.docx')), $false, $true, $false)
        $document.Repaginate()
        $actualPages = $document.ComputeStatistics(2)
        $pageChecks = @()
        foreach ($bookmark in $document.Bookmarks) {
            if ($bookmark.Name -match '^page_(\d+)$') {
                $expected = [int]$Matches[1]
                $actual = $bookmark.Range.Information(3)
                $pageChecks += [pscustomobject]@{Bookmark=$bookmark.Name;Expected=$expected;Actual=$actual;Matches=($actual -eq $expected)}
            }
        }
        $document.ExportAsFixedFormat((Join-Path $previewRoot ($reportName + '.pdf')), 17)
        $checks += [pscustomobject]@{File=$reportName;Pages=$actualPages;Bookmarks=$pageChecks;AllPagesMatch=(@($pageChecks | Where-Object {-not $_.Matches}).Count -eq 0)}
        $document.Close(0)
        [void][Runtime.InteropServices.Marshal]::FinalReleaseComObject($document)
        $document = $null
    }
} finally {
    if ($document) { $document.Close(0); [void][Runtime.InteropServices.Marshal]::FinalReleaseComObject($document) }
    if ($word) { $word.Quit(); [void][Runtime.InteropServices.Marshal]::FinalReleaseComObject($word) }
    [GC]::Collect()
    [GC]::WaitForPendingFinalizers()
}
$checks | ConvertTo-Json -Depth 6 | Set-Content -Encoding UTF8 (Join-Path $previewRoot 'kiem_tra_word.json')
$checks | Select-Object File,Pages,AllPagesMatch | Format-Table -AutoSize
