$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$services = @(
    @{ Name = 'naming-server'; Tag = 'spring-microservice/naming-server:latest' },
    @{ Name = 'api-gateway'; Tag = 'spring-microservice/api-gateway:latest' },
    @{ Name = 'product-service'; Tag = 'spring-microservice/product-service:latest' },
    @{ Name = 'order-service'; Tag = 'spring-microservice/order-service:latest' },
    @{ Name = 'inventory-service'; Tag = 'spring-microservice/inventory-service:latest' },
    @{ Name = 'notification-service'; Tag = 'spring-microservice/notification-service:latest' }
)

foreach ($service in $services) {
    $serviceDir = Join-Path $root $service.Name
    $dockerfile = Join-Path $serviceDir 'Dockerfile'

    Write-Host "Building $($service.Name)..."
    & docker build -f $dockerfile -t $service.Tag $serviceDir
}

Write-Host 'Applying Kubernetes manifests...'
kubectl apply -f kubernetes/namespace.yaml
kubectl apply -f kubernetes/config.yaml
kubectl apply -f kubernetes/infrastructure.yaml
kubectl apply -f kubernetes/applications.yaml

Write-Host 'Waiting for deployments to become ready...'
kubectl rollout status deployment/naming-server -n spring-microservices --timeout=900s
kubectl rollout status deployment/api-gateway -n spring-microservices --timeout=900s
kubectl rollout status deployment/product-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/order-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/inventory-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/notification-service -n spring-microservices --timeout=900s

Write-Host 'Deployment complete.'
Write-Host 'Use: kubectl get svc -n spring-microservices'
