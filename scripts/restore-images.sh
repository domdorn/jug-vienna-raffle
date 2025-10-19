#!/bin/bash
set -e

# Script to restore images from tar.gz archive
# Run this ON THE PRODUCTION SERVER

if [ $# -lt 1 ]; then
    echo "Usage: $0 <images-archive.tar.gz>"
    echo ""
    echo "Example:"
    echo "  $0 /data/java-vienna/backups/images.tar.gz"
    exit 1
fi

ARCHIVE_FILE="$1"
DATA_DIR="/data/java-vienna"
IMAGES_DIR="${DATA_DIR}/images"

# Check if archive file exists
if [ ! -f "${ARCHIVE_FILE}" ]; then
    echo "❌ Archive file not found: ${ARCHIVE_FILE}"
    exit 1
fi

echo "======================================"
echo "Images Restore"
echo "======================================"
echo "Archive:    ${ARCHIVE_FILE}"
echo "Target dir: ${IMAGES_DIR}"
echo ""

# Check if running as root or with sudo
if [ "$EUID" -ne 0 ]; then
   echo "⚠️  This script should be run with sudo for proper permissions"
   echo "   Run: sudo $0 ${ARCHIVE_FILE}"
   exit 1
fi

# Create images directory if it doesn't exist
if [ ! -d "${IMAGES_DIR}" ]; then
    echo "📁 Creating images directory..."
    mkdir -p "${IMAGES_DIR}"
fi

# Ask for confirmation if images directory is not empty
if [ "$(ls -A ${IMAGES_DIR})" ]; then
    echo "⚠️  WARNING: Images directory is not empty!"
    echo "   Existing files will be overwritten if they have the same name."
    echo ""
    read -p "Are you sure you want to continue? (yes/no): " -r
    echo
    if [[ ! $REPLY =~ ^[Yy][Ee][Ss]$ ]]; then
        echo "Restore cancelled."
        exit 0
    fi
fi

# Restore images
echo "📥 Extracting images..."
tar -xzf "${ARCHIVE_FILE}" -C "${IMAGES_DIR}"

if [ $? -eq 0 ]; then
    # Set proper permissions
    chmod 755 "${IMAGES_DIR}"
    find "${IMAGES_DIR}" -type f -exec chmod 644 {} \;
    find "${IMAGES_DIR}" -type d -exec chmod 755 {} \;

    # Count files
    FILE_COUNT=$(find "${IMAGES_DIR}" -type f | wc -l)

    echo ""
    echo "✅ Images restored successfully!"
    echo "   Total files: ${FILE_COUNT}"
    echo "   Location: ${IMAGES_DIR}"
else
    echo ""
    echo "❌ Images restore failed!"
    exit 1
fi

# Show disk usage
echo ""
echo "Disk usage:"
du -sh "${IMAGES_DIR}"
