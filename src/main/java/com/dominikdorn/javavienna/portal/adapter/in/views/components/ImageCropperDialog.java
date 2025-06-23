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

import java.util.Base64;
import java.util.function.Consumer;

/**
 * Dialog component that integrates with the React ImageCropper component.
 * This provides a Vaadin wrapper around the React component for image cropping functionality.
 */
public class ImageCropperDialog extends Dialog {
    
    private final ImageCropperComponent cropper;
    private final Consumer<String> onCropComplete;
    private String originalImageData;
    
    public ImageCropperDialog(String imageData, Consumer<String> onCropComplete) {
        this.originalImageData = imageData;
        this.onCropComplete = onCropComplete;
        
        setHeaderTitle("Crop Image");
        setModal(true);
        setDraggable(false);
        setResizable(false);
        setWidth("800px");
        setHeight("600px");
        
        // Create the React cropper component
        cropper = new ImageCropperComponent();
        cropper.setImageSrc(imageData);
        cropper.setWidthFull();
        cropper.setHeight("500px");
        
        // Create container
        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.add(cropper);
        
        add(content);
        
        // Create footer buttons
        Button cancelButton = new Button("Cancel", e -> close());
        
        Button cropButton = new Button("Crop & Save", e -> performCrop());
        cropButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        getFooter().add(cancelButton, cropButton);
    }
    
    private void performCrop() {
        cropper.getCroppedImage(croppedData -> {
            if (croppedData != null && !croppedData.isEmpty()) {
                onCropComplete.accept(croppedData);
                close();
            } else {
                Notification.show("Failed to crop image", 3000, Notification.Position.BOTTOM_CENTER);
            }
        });
    }
    
    /**
     * The actual Vaadin component that wraps the React ImageCropper
     */
    @Tag("image-cropper")
    @JsModule("./components/image-cropper/ImageCropperWrapper.tsx")
    @NpmPackage(value = "react-image-crop", version = "10.1.8")
    public static class ImageCropperComponent extends Component implements HasSize {
        
        public ImageCropperComponent() {
            // Initialize component
        }
        
        public void setImageSrc(String imageData) {
            getElement().setProperty("imageSrc", imageData);
        }
        
        public void getCroppedImage(Consumer<String> callback) {
            getElement().callJsFunction("getCroppedImage").then(result -> {
                if (result != null) {
                    String croppedData = result.asString();
                    callback.accept(croppedData);
                } else {
                    callback.accept(null);
                }
            });
        }
        
        public void setCropConfig(JsonObject config) {
            getElement().setPropertyJson("cropConfig", config);
        }
    }
}