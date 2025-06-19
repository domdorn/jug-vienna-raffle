#!/bin/bash

# Script to properly merge all files from modules back to single module structure

set -e  # Exit on error

echo "Deep merging module files back to single module structure..."

# Function to move files preserving directory structure
move_files() {
    local src_base=$1
    local dst_base=$2
    
    if [ ! -d "$src_base" ]; then
        return
    fi
    
    # Find all files (not directories) and move them one by one
    find "$src_base" -type f | while read -r file; do
        # Calculate relative path from source base
        rel_path=${file#$src_base/}
        
        # Calculate destination path
        dst_path="$dst_base/$rel_path"
        dst_dir=$(dirname "$dst_path")
        
        # Create destination directory if it doesn't exist
        mkdir -p "$dst_dir"
        
        # Check if file is tracked by git
        if git ls-files --error-unmatch "$file" &>/dev/null; then
            # File is tracked, use git mv
            echo "  git mv: $file -> $dst_path"
            git mv "$file" "$dst_path" 2>/dev/null || {
                # If git mv fails (e.g., file already exists), try regular mv
                echo "  mv: $file -> $dst_path (git mv failed)"
                mv "$file" "$dst_path"
            }
        else
            # File is not tracked, use regular mv
            echo "  mv: $file -> $dst_path"
            mv "$file" "$dst_path"
        fi
    done
}

# Move main Java sources
echo "Moving main Java sources..."
move_files "model/src/main/java" "src/main/java"
move_files "application/src/main/java" "src/main/java"
move_files "adapter/src/main/java" "src/main/java"
move_files "bootstrap/src/main/java" "src/main/java"

# Move test Java sources
echo "Moving test Java sources..."
move_files "model/src/test/java" "src/test/java"
move_files "application/src/test/java" "src/test/java"
move_files "adapter/src/test/java" "src/test/java"
move_files "bootstrap/src/test/java" "src/test/java"

# Move main resources
echo "Moving main resources..."
move_files "model/src/main/resources" "src/main/resources"
move_files "application/src/main/resources" "src/main/resources"
move_files "adapter/src/main/resources" "src/main/resources"
move_files "bootstrap/src/main/resources" "src/main/resources"

# Move test resources
echo "Moving test resources..."
move_files "model/src/test/resources" "src/test/resources"
move_files "application/src/test/resources" "src/test/resources"
move_files "adapter/src/test/resources" "src/test/resources"
move_files "bootstrap/src/test/resources" "src/test/resources"

# Count files to verify
echo ""
echo "File count verification:"
echo "  Java files in modules: $(find model application adapter bootstrap -name "*.java" -type f 2>/dev/null | wc -l)"
echo "  Java files in src: $(find src -name "*.java" -type f | wc -l)"
echo ""
echo "Deep merge complete!"