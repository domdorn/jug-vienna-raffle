package com.dominikdorn.javavienna.portal.adapter.in.views.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import elemental.json.Json;
import elemental.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;
import java.util.function.Consumer;

/**
 * Dialog component that integrates with the React ImageCropper component.
 * This provides a Vaadin wrapper around the React component for image cropping functionality.
 */
public class ImageCropperDialog extends Dialog {
    
    private static final Logger log = LoggerFactory.getLogger(ImageCropperDialog.class);
    
    private final ImageCropperComponent cropper;
    private final Consumer<String> onCropComplete;
    private String originalImageData;
    private final ImageUploadField.CropConfig cropConfig;
    
    public ImageCropperDialog(String imageData, Consumer<String> onCropComplete) {
        this(imageData, onCropComplete, ImageUploadField.CropConfig.SQUARE);
    }
    
    public ImageCropperDialog(String imageData, Consumer<String> onCropComplete, ImageUploadField.CropConfig cropConfig) {
        this.originalImageData = imageData;
        this.onCropComplete = onCropComplete;
        this.cropConfig = cropConfig;
        
        setHeaderTitle("Crop Image");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("1400px");
        setHeight("700px");
        
        // Prevent dialog content from scrolling
        getElement().getStyle().set("display", "flex");
        getElement().getStyle().set("flex-direction", "column");
        
        // Create the React cropper component
        cropper = new ImageCropperComponent();
        cropper.setImageSrc(imageData);
        cropper.setWidthFull();
        cropper.setHeight("600px");
        
        // Configure crop settings based on the crop config
        JsonObject config = Json.createObject();
        config.put("unit", "%");
        config.put("width", 30);
        if (cropConfig.getAspectRatio() != null) {
            config.put("aspect", cropConfig.getAspectRatio());
        }
        cropper.setCropConfig(config);
        
        // Create container with fixed height to prevent scrolling
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.setSizeFull();
        content.getStyle().set("overflow", "hidden");
        content.add(cropper);
        
        add(content);
        
        // Create footer buttons
        Button cancelButton = new Button("Cancel", e -> close());
        
        Button cropButton = new Button("Crop & Save", e -> performCrop());
        cropButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        getFooter().add(cancelButton, cropButton);
    }
    
    private void performCrop() {
        log.debug("Performing crop operation");
        cropper.getCroppedImage(croppedData -> {
            log.debug("Received cropped data: {}", croppedData != null ? croppedData.substring(0, Math.min(50, croppedData.length())) + "..." : "null");
            if (croppedData != null && !croppedData.isEmpty()) {
                onCropComplete.accept(croppedData);
                close();
            } else {
                log.error("Cropped data is null or empty");
                Notification.show("Failed to crop image", 3000, Notification.Position.BOTTOM_CENTER);
            }
        });
    }
    
    /**
     * The actual Vaadin component that wraps the React ImageCropper
     */
    @Tag("image-cropper")
    @JsModule("./components/image-cropper/ImageCropperWrapper.tsx")
    @NpmPackage(value = "react-image-crop", version = "11.0.7")
    public static class ImageCropperComponent extends Component implements HasSize {
        
        public ImageCropperComponent() {
            // Initialize component
        }
        
        public void setImageSrc(String imageData) {
            getElement().setProperty("imageSrc", imageData);
        }
        
        public void getCroppedImage(Consumer<String> callback) {
            getElement().callJsFunction("getCroppedImage").then(result -> {
                if (result != null && !result.asString().equals("null")) {
                    String croppedData = result.asString();
                    callback.accept(croppedData);
                } else {
                    callback.accept(null);
                }
            }, error -> {
                // Log the error and call callback with null
                callback.accept(null);
            });
        }
        
        public void setCropConfig(JsonObject config) {
            getElement().setPropertyJson("cropConfig", config);
        }
    }
}