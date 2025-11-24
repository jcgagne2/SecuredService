#$body = @{ userId = "tutu"; password = "x" } | ConvertTo-Json
#$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $body -ContentType "application/json"
#$token = $response.token

# Admin
# $token="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIlJFQUQiLCJXUklURSIsIkRFTEVURSJdLCJpYXQiOjE3NjI3OTY5MzcsImV4cCI6MTc2MjgwMDUzN30.Piz6SoXt6JZmGinbtBuQ0Y7GgWHDu4lenpHBmhwHG9g"

# Tutu
$token="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0dXR1Iiwicm9sZXMiOlsiUkVBRCJdLCJpYXQiOjE3NjI3OTcwODEsImV4cCI6MTc2MjgwMDY4MX0.Nk4e2ODiSU2mCKC20daCXrj7pfX4p4vK5kHNTkCSHbk"

# Invalied
$token="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0dXR1Iiwicm9sZXMiOlsiUkVBRCJdLCJpYXQiOjE3NjI3OTcwODEsImV4cCI6MTc2MjgwMDY4MX0.Nk4e2ODiSU2mCKC20daCXrj7pfX4p4vK5kHNTkCSHbl"

Write-Host $token

$headers = @{ Authorization = "Bearer $token" }
Invoke-RestMethod -Uri "http://localhost:8080/api/data" -Headers $headers -Method Get
