package com.dominikdorn.javavienna.portal.adapter.in.views.components;

import com.dominikdorn.javavienna.portal.domain.model.ImageRecord;
import com.dominikdorn.javavienna.portal.port.in.ImageServicePort;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.data.value.ValueChangeMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Custom field for uploading and managing images with cropping support.
 */
public class ImageUploadField extends VerticalLayout {
    
    private static final Logger log = LoggerFactory.getLogger(ImageUploadField.class);
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    
    private final ImageServicePort imageService;
    private final Upload upload;
    private final MemoryBuffer buffer;
    private final TextField urlField;
    private final Button fetchButton;
    private final Div previewContainer;
    private final Button cropButton;
    private final Button removeButton;
    
    private ImageRecord currentImage;
    private String tempImageData;
    private Consumer<ImageRecord> onImageChange;
    private CropConfig cropConfig;
    private boolean requireCropping;
    
    public ImageUploadField(ImageServicePort imageService) {
        this(imageService, CropConfig.SQUARE, true);
    }
    
    public ImageUploadField(ImageServicePort imageService, CropConfig cropConfig, boolean requireCropping) {
        this.imageService = imageService;
        this.cropConfig = cropConfig;
        this.requireCropping = requireCropping;
        this.buffer = new MemoryBuffer();
        this.upload = new Upload(buffer);
        this.urlField = new TextField();
        this.fetchButton = new Button("Fetch", VaadinIcon.DOWNLOAD.create());
        this.previewContainer = new Div();
        this.cropButton = new Button("Crop", VaadinIcon.CROP.create());
        this.removeButton = new Button("Remove", VaadinIcon.TRASH.create());
        
        configureUpload();
        configureUrlField();
        configureLayout();
    }
    
    public enum CropConfig {
        SQUARE(1.0, "Square (1:1)"),
        RECTANGLE_16_9(16.0/9.0, "Rectangle (16:9)"),
        RECTANGLE_4_3(4.0/3.0, "Rectangle (4:3)"),
        RECTANGLE_3_2(3.0/2.0, "Rectangle (3:2)"),
        FREE(null, "Free form");
        
        private final Double aspectRatio;
        private final String label;
        
        CropConfig(Double aspectRatio, String label) {
            this.aspectRatio = aspectRatio;
            this.label = label;
        }
        
        public Double getAspectRatio() {
            return aspectRatio;
        }
        
        public String getLabel() {
            return label;
        }
    }
    
    private void configureUpload() {
        upload.setMaxFiles(1);
        upload.setMaxFileSize((int) MAX_FILE_SIZE);
        upload.setAcceptedFileTypes("image/jpeg", "image/jpg", "image/png", "image/gif");
        
        upload.addSucceededListener(event -> {
            try {
                String fileName = event.getFileName();
                String mimeType = event.getMIMEType();
                InputStream inputStream = buffer.getInputStream();
                
                // Read the file data
                byte[] imageBytes = inputStream.readAllBytes();
                
                // Convert to base64 for temporary storage and cropping
                tempImageData = "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);
                
                // Show cropper dialog or save directly based on configuration
                if (requireCropping) {
                    openCropperDialog(tempImageData);
                } else {
                    // Save without cropping
                    saveImageWithoutCropping(imageBytes, fileName, mimeType);
                }
                
            } catch (IOException e) {
                log.error("Error processing uploaded file", e);
                Notification.show("Error uploading file: " + e.getMessage(), 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        
        upload.addFileRejectedListener(event -> {
            String errorMessage = event.getErrorMessage();
            Notification.show(errorMessage, 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        });
        
        upload.getElement().addEventListener("file-remove", e -> {
            clearImage();
        });
    }
    
    private void configureUrlField() {
        urlField.setPlaceholder("Enter image URL");
        urlField.setPrefixComponent(VaadinIcon.LINK.create());
        urlField.setWidthFull();
        urlField.setClearButtonVisible(true);
        urlField.setValueChangeMode(ValueChangeMode.EAGER);
        
        fetchButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        fetchButton.setEnabled(false);
        
        urlField.addValueChangeListener(e -> {
            String url = e.getValue();
            fetchButton.setEnabled(url != null && !url.trim().isEmpty() && isValidUrl(url));
        });
        
        fetchButton.addClickListener(e -> fetchImageFromUrl(urlField.getValue()));
    }
    
    private void configureLayout() {
        setPadding(false);
        setSpacing(true);
        
        previewContainer.addClassName("image-preview-container");
        previewContainer.getStyle()
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius)")
            .set("padding", "var(--lumo-space-m)")
            .set("background-color", "var(--lumo-contrast-5pct)");
        
        cropButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        cropButton.setVisible(false);
        cropButton.addClickListener(e -> {
            if (tempImageData != null) {
                openCropperDialog(tempImageData);
            }
        });
        
        removeButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        removeButton.setVisible(false);
        removeButton.addClickListener(e -> clearImage());
        
        updatePreview();
        
        // Create URL input section
        HorizontalLayout urlSection = new HorizontalLayout();
        urlSection.setWidthFull();
        urlSection.setAlignItems(FlexComponent.Alignment.BASELINE);
        urlSection.add(urlField, fetchButton);
        urlSection.setFlexGrow(1, urlField);
        
        // Add divider
        Span orLabel = new Span("— OR —");
        orLabel.getStyle()
            .set("text-align", "center")
            .set("color", "var(--lumo-secondary-text-color)")
            .set("font-size", "var(--lumo-font-size-s)")
            .set("display", "block")
            .set("margin", "var(--lumo-space-m) 0");
        
        add(upload, orLabel, urlSection, previewContainer);
    }
    
    private void openCropperDialog(String imageData) {
        ImageCropperDialog dialog = new ImageCropperDialog(imageData, croppedData -> {
            // Handle cropped image
            processCroppedImage(croppedData);
        }, cropConfig);
        dialog.open();
    }
    
    private void processCroppedImage(String croppedData) {
        try {
            log.debug("Processing cropped image data: {}", croppedData != null ? croppedData.substring(0, Math.min(50, croppedData.length())) + "..." : "null");
            
            if (croppedData == null || croppedData.isEmpty()) {
                log.error("Cropped data is null or empty");
                Notification.show("No cropped data received", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            
            // Extract base64 data
            String base64Data = croppedData.substring(croppedData.indexOf(",") + 1);
            byte[] imageBytes = Base64.getDecoder().decode(base64Data);
            
            log.debug("Decoded image bytes: {} bytes", imageBytes.length);
            
            // Save image through service
            ImageRecord savedImage = imageService.saveImage(
                new ByteArrayInputStream(imageBytes),
                "profile-image.jpg",
                "image/jpeg",
                imageBytes.length
            );
            
            log.info("Saved image with UUID: {}", savedImage.uuid());
            
            // Update current image
            setCurrentImage(savedImage);
            
            // Clear temp data
            tempImageData = null;
            
            Notification.show("Image uploaded successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
        } catch (Exception e) {
            log.error("Error saving cropped image", e);
            Notification.show("Error saving image: " + e.getMessage(), 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void saveImageWithoutCropping(byte[] imageBytes, String fileName, String mimeType) {
        try {
            log.debug("Saving image without cropping: {} bytes", imageBytes.length);
            
            // Save image through service
            ImageRecord savedImage = imageService.saveImage(
                new ByteArrayInputStream(imageBytes),
                fileName,
                mimeType,
                imageBytes.length
            );
            
            log.info("Saved image without cropping with UUID: {}", savedImage.uuid());
            
            // Update current image
            setCurrentImage(savedImage);
            
            // Clear temp data
            tempImageData = null;
            
            Notification.show("Image uploaded successfully", 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                
        } catch (Exception e) {
            log.error("Error saving image without cropping", e);
            Notification.show("Error saving image: " + e.getMessage(), 3000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
    
    private void updatePreview() {
        previewContainer.removeAll();
        
        if (currentImage != null) {
            VerticalLayout content = new VerticalLayout();
            content.setPadding(false);
            content.setSpacing(true);
            content.setDefaultHorizontalComponentAlignment(FlexComponent.Alignment.CENTER);
            
            // Image preview
            Image preview = new Image();
            preview.setSrc("/api/images/" + currentImage.uuid());
            preview.setAlt("Uploaded image");
            preview.setMaxWidth("200px");
            preview.setMaxHeight("200px");
            preview.getStyle()
                .set("border-radius", "var(--lumo-border-radius)")
                .set("object-fit", "cover");
            
            // Image info
            Span info = new Span(String.format("Size: %.1f KB", currentImage.fileSize() / 1024.0));
            info.getStyle().set("font-size", "var(--lumo-font-size-s)");
            
            // Action buttons
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);
            actions.add(cropButton, removeButton);
            
            content.add(preview, info, actions);
            previewContainer.add(content);
            
            // Show buttons
            cropButton.setVisible(true);  // Always allow cropping after upload
            removeButton.setVisible(true);
            
            // Hide upload and URL section
            upload.setVisible(false);
            urlField.setVisible(false);
            fetchButton.setVisible(false);
            // Hide the OR label
            getChildren()
                .filter(c -> c instanceof Span && "— OR —".equals(((Span) c).getText()))
                .forEach(c -> c.setVisible(false));
        } else {
            // Show upload and URL section when no image
            upload.setVisible(true);
            urlField.setVisible(true);
            fetchButton.setVisible(true);
            cropButton.setVisible(false);
            removeButton.setVisible(false);
            // Show the OR label
            getChildren()
                .filter(c -> c instanceof Span && "— OR —".equals(((Span) c).getText()))
                .forEach(c -> c.setVisible(true));
            
            Span placeholder = new Span("No image uploaded");
            placeholder.getStyle()
                .set("color", "var(--lumo-secondary-text-color)")
                .set("font-style", "italic");
            previewContainer.add(placeholder);
        }
    }
    
    private void clearImage() {
        currentImage = null;
        tempImageData = null;
        updatePreview();
        
        if (onImageChange != null) {
            onImageChange.accept(null);
        }
    }
    
    private void setCurrentImage(ImageRecord image) {
        log.info("Setting current image: {}", image != null ? image.uuid() : "null");
        this.currentImage = image;
        updatePreview();
        
        if (onImageChange != null) {
            onImageChange.accept(image);
        }
    }
    
    /**
     * Set the image by UUID
     */
    public void setImage(UUID imageUuid) {
        if (imageUuid != null) {
            try {
                ImageRecord image = imageService.getImage(imageUuid);
                setCurrentImage(image);
                
                // Convert image to base64 for potential re-cropping
                Optional<byte[]> imageBytesOpt = imageService.getImageData(imageUuid);
                if (imageBytesOpt.isPresent()) {
                    byte[] imageBytes = imageBytesOpt.get();
                    String mimeType = image.contentType() != null ? image.contentType() : "image/jpeg";
                    tempImageData = "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);
                } else {
                    log.warn("Could not load image data for UUID: {}", imageUuid);
                    tempImageData = null;
                }
            } catch (Exception e) {
                log.error("Error loading image: " + imageUuid, e);
                clearImage();
            }
        } else {
            clearImage();
        }
    }
    
    /**
     * Get the current image UUID
     */
    public UUID getCurrentImageUuid() {
        UUID uuid = currentImage != null ? currentImage.uuid() : null;
        log.info("Getting current image UUID: {}", uuid);
        return uuid;
    }
    
    /**
     * Set listener for image changes
     */
    public void setOnImageChange(Consumer<ImageRecord> listener) {
        this.onImageChange = listener;
    }
    
    /**
     * Enable/disable the field
     */
    public void setEnabled(boolean enabled) {
        upload.setVisible(enabled && currentImage == null);
        urlField.setEnabled(enabled);
        fetchButton.setEnabled(enabled && urlField.getValue() != null && !urlField.getValue().trim().isEmpty());
        cropButton.setEnabled(enabled);
        removeButton.setEnabled(enabled);
    }
    
    private boolean isValidUrl(String url) {
        try {
            new URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void fetchImageFromUrl(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            return;
        }
        
        fetchButton.setEnabled(false);
        fetchButton.setText("Fetching...");
        
        try {
            URL url = new URL(urlString.trim());
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; ImageFetcher/1.0)");
            
            String contentType = connection.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IOException("URL does not point to an image");
            }
            
            // Read image data
            try (InputStream inputStream = connection.getInputStream();
                 ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                
                byte[] buffer = new byte[4096];
                int bytesRead;
                long totalBytes = 0;
                
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    totalBytes += bytesRead;
                    if (totalBytes > MAX_FILE_SIZE) {
                        throw new IOException("Image too large (max 5MB)");
                    }
                    outputStream.write(buffer, 0, bytesRead);
                }
                
                byte[] imageBytes = outputStream.toByteArray();
                
                // Convert to base64 for cropping
                tempImageData = "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);
                
                // Clear URL field after successful fetch
                urlField.clear();
                
                // Show cropper dialog or save directly based on configuration
                if (requireCropping) {
                    openCropperDialog(tempImageData);
                } else {
                    // Extract filename from URL
                    String fileName = urlString.substring(urlString.lastIndexOf('/') + 1);
                    if (fileName.isEmpty()) fileName = "downloaded-image";
                    
                    // Save without cropping
                    saveImageWithoutCropping(imageBytes, fileName, contentType);
                }
                
                Notification.show("Image fetched successfully", 3000, Notification.Position.BOTTOM_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
            
        } catch (Exception e) {
            log.error("Error fetching image from URL: " + urlString, e);
            Notification.show("Error fetching image: " + e.getMessage(), 5000, Notification.Position.BOTTOM_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            fetchButton.setEnabled(true);
            fetchButton.setText("Fetch");
        }
    }
}