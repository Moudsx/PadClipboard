$ErrorActionPreference = "Stop"

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

function Get-PreviewText {
    param(
        [string]$Value,
        [int]$Limit = 240
    )

    if ([string]::IsNullOrWhiteSpace($Value)) {
        return $Value
    }

    $normalized = $Value.Replace("`r", "\r").Replace("`n", "\n")
    if ($normalized.Length -le $Limit) {
        return $normalized
    }

    return $normalized.Substring(0, $Limit) + "..."
}

$dataObject = [System.Windows.Forms.Clipboard]::GetDataObject()

if ($null -eq $dataObject) {
    Write-Output "Clipboard data object is null."
    exit 0
}

$formats = $dataObject.GetFormats()
Write-Output "Formats:"
$formats | ForEach-Object { Write-Output " - $_" }

Write-Output ""
Write-Output "Details:"

foreach ($format in $formats) {
    try {
        $value = $dataObject.GetData($format)

        switch ($value) {
            { $_ -is [string] } {
                Write-Output "[$format] string length=$($value.Length)"
                Write-Output "[$format] preview=$(Get-PreviewText -Value $value)"
            }
            { $_ -is [byte[]] } {
                Write-Output "[$format] byte[] length=$($value.Length)"
            }
            { $_ -is [System.IO.MemoryStream] } {
                Write-Output "[$format] MemoryStream length=$($value.Length)"
            }
            { $_ -is [System.IO.Stream] } {
                Write-Output "[$format] Stream type=$($value.GetType().FullName)"
            }
            { $_ -is [System.Drawing.Image] } {
                Write-Output "[$format] Image size=$($value.Width)x$($value.Height) rawFormat=$($value.RawFormat)"
            }
            { $_ -is [System.Array] } {
                Write-Output "[$format] array type=$($value.GetType().FullName) count=$($value.Count)"
            }
            default {
                if ($null -eq $value) {
                    Write-Output "[$format] <null>"
                } else {
                    Write-Output "[$format] type=$($value.GetType().FullName)"
                }
            }
        }
    } catch {
        Write-Output "[$format] error=$($_.Exception.Message)"
    }

    Write-Output ""
}
