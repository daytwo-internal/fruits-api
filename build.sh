#!/bin/bash
set -euo pipefail

echo "Building the application..."
./mvnw clean package

echo "Building the container image..."
podman build -t fruits-api -f src/main/docker/Dockerfile.jvm .

echo "Tagging the container image..."
podman tag fruits-api default-route-openshift-image-registry.apps.openshift.daytwo.cloud/fruits-api/fruits-api:latest

echo "Pushing the container image to the registry..."
podman push fruits-api default-route-openshift-image-registry.apps.openshift.daytwo.cloud/fruits-api/fruits-api:latest

echo "Applying the manifests..."
oc apply -k src/manifests
