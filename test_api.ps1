# Test API Access Script
Write-Host "Testing user stats API access..." -ForegroundColor Green

# Use admin user ID for testing (According to RbacService logic, user ID 1 or 510004 is admin)
$headers = @{
    "X-User-Id" = "1"
}

try {
    Write-Host "Sending request to http://localhost:8080/api/auth/users/stats ..." -ForegroundColor Yellow
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/users/stats" -Headers $headers -Method GET
    Write-Host "Response Status Code: $($response.StatusCode)" -ForegroundColor Cyan
    Write-Host "Response Content:" -ForegroundColor Cyan
    Write-Host $response.Content -ForegroundColor White
} catch {
    Write-Host "Request failed:" -ForegroundColor Red
    Write-Host "Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error Details: $($_.Exception.Message)" -ForegroundColor Red
    
    # Try to read response content
    try {
        $responseStream = $_.Exception.Response.GetResponseStream()
        $reader = New-Object System.IO.StreamReader($responseStream)
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Red
    } catch {
        Write-Host "Could not read response body" -ForegroundColor Red
    }
}