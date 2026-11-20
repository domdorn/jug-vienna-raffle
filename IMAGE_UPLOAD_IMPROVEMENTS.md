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

---

## Localizing external images (`localize-images` shell command)

### Why
The public static site (separate repo) was hot-linking speaker photos and sponsor/company logos
straight from third-party hosts — `github.com/<user>.png` avatars, `secure.meetupstatic.com`,
`media.licdn.com`, etc. Loading these on every page view leaks visitor IPs to those hosts, and
several URLs rot (LinkedIn photo URLs carry expiry tokens; GitHub avatars change). Since this app is
the content master, the images must be **owned here**. The exporter must not scrape the web; the
one-time fetch belongs on the admin side.

### Storage model (unchanged — reused, not reinvented)
Images already live in the local image store: file bytes under `app.images.storage-path` (default
`./images`, path derived from a UUID), a row in the `image` table, served by `GET /api/images/{uuid}`
(`ImageController` / `ImageStorageAdapter` / `ImagePort`). Entities reference it by UUID:
- **Speaker**: `profile_pic_url` (external URL) **and** `profile_image_id` → `image.uuid`
  (local). `SpeakerRecord.profileImageUuid`.
- **Company** (sponsors are companies): `logo_url` (external URL) **and** `logo_image_uuid`
  (local). `CompanyRecord.logoImageUuid`.

"Localize" = for each entity whose external URL is set but local image UUID is null, fetch the bytes
once, store them in that same store, and set the local UUID. No new storage mechanism.

### Flow (hexagonal + event-sourced)
`localize-images` (shell) → `LocalizeExternalImagesUseCase`:
1. Lists speakers + companies, finds candidates (external URL present, no local image).
2. Fetches bytes via the **`ImageFetchPort`** out-port (`HttpImageFetchAdapter`, `java.net.http`),
   keeping the network call out of the domain/use-case code.
3. Stores via `ImageServicePort.uploadImage(...)` (same store as the admin upload UI).
4. Links through the existing audited write use cases — `SetSpeakerPhotoUseCase` /
   `UpdateCompanyUseCase` — which publish `SPEAKER_UPDATED` / `COMPANY_UPDATED` domain events. No
   new event types, no bulk SQL.

### Idempotency
An entity that already has a local image UUID is skipped (`SKIPPED_ALREADY_LOCAL`), so the command
is safe to re-run. A `--limit N` caps how many images are actually fetched in one run.

### LinkedIn / PII handling (explicit decision)
`media.licdn.com` photos are **skipped by default** (`SKIPPED_LINKEDIN`) because they are personal
data, their hosted URLs expire, and scraping them is ToS-sensitive. They are fetched only when the
operator passes `--include-linkedin`, a deliberate opt-in. Skipped LinkedIn candidates are reported
so they can be handled manually. (Other hosts — GitHub avatars, meetupstatic, azul, openforce,
wikimedia — are fine to re-host.)

### HTTP redirects (fix)
`HttpImageFetchAdapter` builds its `HttpClient` with `.followRedirects(HttpClient.Redirect.NORMAL)`.
This is required because GitHub avatar URLs (`https://github.com/<user>.png`) answer `302` with a
`Location` of `https://avatars.githubusercontent.com/...`; without redirect-following every GitHub
avatar fetch failed with `HTTP 302`. `NORMAL` follows same-scheme redirects but refuses an
`https`→`http` downgrade. Only a final `2xx` with a non-empty body counts as success.

### SVG company logos (fix — accept, not skip)
Some company logos are SVG (Azul, Oracle, OpenForce, bimspot). `ImageIO` cannot decode SVG and
returned `null`, so the store rejected them with "Invalid image file". The store now **accepts**
`image/svg+xml`: it persists the raw bytes, skips raster decoding, and reads width/height from the
root `<svg>` tag's attributes (falling back to `0x0` for viewBox-only SVGs — SVG has no intrinsic
pixel size). No SVG library is pulled in; a small regex reads the attributes. Raster uploads are
unchanged — they still go through `ImageIO.read` and are still rejected if undecodable, so the admin
crop/upload flow (which uploads raster PNG/JPEG) keeps its invariants. `GET /api/images/{uuid}`
already serves by the stored content-type, so SVGs render in the browser.

Decision rationale: skipping SVGs would leave a hot-linking leak or a missing logo, defeating the
point of `localize-images`. Accepting them fit the store cleanly (one branch, no change to the crop
path), so accept was chosen over a `SKIPPED_SVG` outcome.

### Note on timing
The one-time fetch needs the external URLs to **still resolve**. Run `localize-images` before those
URLs rot (especially any LinkedIn photos captured with `--include-linkedin`).

### Usage
```
localize-images --dry-run                 # preview candidates, write nothing
localize-images                           # re-host speaker photos + company logos (no LinkedIn)
localize-images --scope COMPANIES         # only company/sponsor logos
localize-images --include-linkedin        # also fetch media.licdn.com photos
localize-images --limit 20                # cautious first run: fetch at most 20
```
Launch the shell with `./start-postgres.sh` then `./shell.sh` (see `SPRING_SHELL_DATA_IMPORT.md`).

### Remaining TODO (downstream, different repo)
The static-site generator / exporter must be switched to emit the now-local image paths
(`/api/images/{uuid}` or the mirrored local asset) instead of the external URLs, once a speaker/company
has a local image. That change lives in the `static-site-generator` / exporter repo — not done here.