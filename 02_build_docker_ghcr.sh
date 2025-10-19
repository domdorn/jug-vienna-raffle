#!/bin/bash
set -e

# Configuration
# Set GITHUB_ORG to your GitHub username or organization name
# If pushing to organization, you need admin access to that org
GITHUB_ORG="${GITHUB_ORG:-javavienna}"
IMAGE_NAME="portal"
REGISTRY="ghcr.io"
VERSION="${1:-latest}"

# Full image name
FULL_IMAGE="${REGISTRY}/${GITHUB_ORG}/${IMAGE_NAME}:${VERSION}"

echo "Building Docker image for GHCR..."
echo "Image: ${FULL_IMAGE}"
echo ""

# Build the Docker image with production profile
docker build \
  --build-arg BUILD_PROFILE=production \
  -t ${FULL_IMAGE} \
  .

echo ""
echo "✓ Docker image built successfully!"
echo "  Image: ${FULL_IMAGE}"
echo ""
echo "To push this image to GHCR, run: ./02b_push_ghcr.sh ${VERSION}"
