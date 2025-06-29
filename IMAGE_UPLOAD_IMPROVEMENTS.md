# Image Upload Improvements

## Overview
Enhanced the image upload functionality to support:
1. **Flexible aspect ratios** - No longer limited to square cropping
2. **Optional cropping** - Images can be uploaded without requiring cropping
3. **Multiple preset aspect ratios** for different use cases

## Changes Made

### ImageUploadField Component
- Added `CropConfig` enum with predefined aspect ratios:
  - `SQUARE` (1:1) - For profile pictures
  - `RECTANGLE_16_9` (16:9) - Wide format
  - `RECTANGLE_4_3` (4:3) - Standard photo
  - `RECTANGLE_3_2` (3:2) - Classic photo
  - `FREE` (no fixed aspect) - Free-form cropping
  
- Added `requireCropping` parameter to allow skipping the crop dialog
- New constructor: `ImageUploadField(ImageServicePort, CropConfig, boolean requireCropping)`
- Default constructor maintains backward compatibility (square crop, required)

### ImageCropperDialog
- Now accepts `CropConfig` parameter to configure aspect ratio
- Passes configuration to React component via JSON

### React Components
- Updated to handle undefined aspect ratio for free-form cropping
- Properly initializes crop area based on configuration

## Usage Examples

### Profile Pictures (Square, Required Cropping)
```java
// Default behavior - square cropping required
ImageUploadField profileField = new ImageUploadField(imageService);
```

### Company Logos (Free-form, Optional Cropping)
```java
// Free aspect ratio, cropping not required
ImageUploadField logoField = new ImageUploadField(
    imageService, 
    ImageUploadField.CropConfig.FREE, 
    false
);
```

### Banner Images (16:9, Required Cropping)
```java
// Wide format with required cropping
ImageUploadField bannerField = new ImageUploadField(
    imageService, 
    ImageUploadField.CropConfig.RECTANGLE_16_9, 
    true
);
```

## Implementation in CompanyDialog
The company logo field has been updated to use free-form cropping without requiring it:
```java
this.logoImageField = new ImageUploadField(imageService, ImageUploadField.CropConfig.FREE, false);
```

This allows company logos to:
- Be uploaded in their original aspect ratio
- Skip the cropping step entirely if desired
- Still allow cropping if the user wants to adjust the image

## Benefits
1. **Better UX** - Users aren't forced to crop images when unnecessary
2. **Flexibility** - Different image types can have appropriate aspect ratios
3. **Time Saving** - Skip cropping step when uploading logos or other images that don't need it
4. **Backward Compatible** - Existing code continues to work with default square cropping