# Run this while books-api is running on port 8080.
# Saves the OpenAPI specification as openapi.json and openapi.yaml in this folder.
Invoke-WebRequest -Uri "http://localhost:8080/v3/api-docs"      -OutFile "openapi.json"
Invoke-WebRequest -Uri "http://localhost:8080/v3/api-docs.yaml" -OutFile "openapi.yaml"
Write-Host "Saved openapi.json and openapi.yaml"
