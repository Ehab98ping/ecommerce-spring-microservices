#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

for service in naming-server api-gateway product-service order-service inventory-service notification-service; do
  service_dir="$ROOT_DIR/$service"
  dockerfile="$service_dir/Dockerfile"
  image_tag="spring-microservice/$service:latest"

  echo "Building $service..."
  docker build -f "$dockerfile" -t "$image_tag" "$service_dir"
done

echo "Applying Kubernetes manifests..."
kubectl apply -f kubernetes/namespace.yaml
kubectl apply -f kubernetes/config.yaml
kubectl apply -f kubernetes/infrastructure.yaml
kubectl apply -f kubernetes/applications.yaml

echo "Waiting for deployments to become ready..."
kubectl rollout status deployment/naming-server -n spring-microservices --timeout=900s
kubectl rollout status deployment/api-gateway -n spring-microservices --timeout=900s
kubectl rollout status deployment/product-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/order-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/inventory-service -n spring-microservices --timeout=900s
kubectl rollout status deployment/notification-service -n spring-microservices --timeout=900s

echo "Deployment complete."
echo "Use: kubectl get svc -n spring-microservices"
