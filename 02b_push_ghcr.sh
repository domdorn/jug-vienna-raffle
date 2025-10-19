#!/bin/bash
set -e

# Load environment variables from .env or .envrc if they exist
if [ -f .env ]; then
    echo "Loading environment variables from .env..."
    source .env
elif [ -f .envrc ]; then
    echo "Loading environment variables from .envrc..."
    source .envrc
fi

# Configuration
# Set GITHUB_ORG to your GitHub username or organization name
# If pushing to organization, you need admin access to that org
GITHUB_ORG="${GITHUB_ORG:-javavienna}"
IMAGE_NAME="portal"
REGISTRY="ghcr.io"
VERSION="${1:-latest}"

# Full image name
FULL_IMAGE="${REGISTRY}/${GITHUB_ORG}/${IMAGE_NAME}:${VERSION}"

echo "Pushing Docker image to GHCR..."
echo "Image: ${FULL_IMAGE}"
echo ""

# Try to log in to GHCR if GITHUB_TOKEN and GITHUB_USERNAME are set
if [ -n "$GITHUB_TOKEN" ] && [ -n "$GITHUB_USERNAME" ]; then
    echo "Logging in to GHCR using credentials from environment..."
    echo "$GITHUB_TOKEN" | docker login ${REGISTRY} -u "$GITHUB_USERNAME" --password-stdin
elif ! docker info 2>/dev/null | grep -q "${REGISTRY}"; then
    echo "⚠️  You need to log in to GHCR first!"
    echo ""
    echo "Option 1: Set environment variables in .env file (recommended)"
    echo "  cp .env.example .env"
    echo "  # Edit .env and add your GITHUB_TOKEN and GITHUB_USERNAME"
    echo ""
    echo "Option 2: Log in manually"
    echo "  echo \$GITHUB_TOKEN | docker login ghcr.io -u YOUR_GITHUB_USERNAME --password-stdin"
    echo ""
    echo "Option 3: Use direnv with .envrc"
    echo "  cp .env.example .envrc"
    echo "  # Edit .envrc and add your credentials"
    echo "  direnv allow"
    echo ""
    exit 1
fi

# Push the image
docker push ${FULL_IMAGE}

echo ""
echo "✓ Docker image pushed successfully!"
echo "  Image: ${FULL_IMAGE}"
echo ""
echo "To pull this image on your server, run:"
echo "  docker pull ${FULL_IMAGE}"
