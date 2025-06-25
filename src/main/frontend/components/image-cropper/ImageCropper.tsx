import React, { useState, useRef, useEffect } from 'react';
import ReactCrop, { Crop, PixelCrop, PercentCrop } from 'react-image-crop';
import 'react-image-crop/dist/ReactCrop.css';
import './ImageCropper.css';

interface ImageCropperProps {
  imageSrc: string;
  onCropComplete: (croppedImageData: string) => void;
  cropConfig?: {
    unit?: '%' | 'px';
    width?: number;
    height?: number;
    aspect?: number | undefined;
  };
}

const ImageCropper: React.FC<ImageCropperProps> = ({ 
  imageSrc, 
  onCropComplete,
  cropConfig = { unit: '%', width: 30, aspect: undefined }
}) => {
  // Initialize with empty crop, will be set properly when image loads
  const [crop, setCrop] = useState<Crop>();
  
  const [completedCrop, setCompletedCrop] = useState<PixelCrop | null>(null);
  const imgRef = useRef<HTMLImageElement>(null);
  const previewCanvasRef = useRef<HTMLCanvasElement>(null);
  const exportCanvasRef = useRef<HTMLCanvasElement>(null);

  // Function to generate cropped image
  const getCroppedImg = async (): Promise<string | null> => {
    if (!completedCrop || !imgRef.current) {
      return null;
    }

    const image = imgRef.current;
    const canvas = document.createElement('canvas');
    const crop = completedCrop;

    const scaleX = image.naturalWidth / image.width;
    const scaleY = image.naturalHeight / image.height;
    const ctx = canvas.getContext('2d');

    if (!ctx) {
      return null;
    }

    const pixelRatio = window.devicePixelRatio || 1;

    canvas.width = crop.width * pixelRatio * scaleX;
    canvas.height = crop.height * pixelRatio * scaleY;

    ctx.setTransform(pixelRatio, 0, 0, pixelRatio, 0, 0);
    ctx.imageSmoothingQuality = 'high';

    ctx.drawImage(
      image,
      crop.x * scaleX,
      crop.y * scaleY,
      crop.width * scaleX,
      crop.height * scaleY,
      0,
      0,
      crop.width * scaleX,
      crop.height * scaleY
    );

    return new Promise((resolve) => {
      canvas.toBlob(
        (blob) => {
          if (!blob) {
            resolve(null);
            return;
          }
          
          const reader = new FileReader();
          reader.onloadend = () => {
            const base64data = reader.result as string;
            resolve(base64data);
          };
          reader.readAsDataURL(blob);
        },
        'image/jpeg',
        0.95
      );
    });
  };

  // Update preview canvas when crop changes
  useEffect(() => {
    if (!completedCrop || !imgRef.current || !previewCanvasRef.current) {
      return;
    }

    const image = imgRef.current;
    const canvas = previewCanvasRef.current;
    const crop = completedCrop;

    const scaleX = image.naturalWidth / image.width;
    const scaleY = image.naturalHeight / image.height;
    const ctx = canvas.getContext('2d');

    if (!ctx) {
      return;
    }

    const pixelRatio = window.devicePixelRatio || 1;

    canvas.width = crop.width * pixelRatio;
    canvas.height = crop.height * pixelRatio;

    ctx.setTransform(pixelRatio, 0, 0, pixelRatio, 0, 0);
    ctx.imageSmoothingQuality = 'high';

    // Draw the cropped area to the preview canvas
    ctx.drawImage(
      image,
      crop.x * scaleX,
      crop.y * scaleY,
      crop.width * scaleX,
      crop.height * scaleY,
      0,
      0,
      crop.width,
      crop.height
    );
  }, [completedCrop]);

  // Listen for crop request from wrapper - this is when the user clicks "Save"
  useEffect(() => {
    const handleCropRequest = async (event: any) => {
      const croppedData = await getCroppedImg();
      if (croppedData && event.detail?.callback) {
        event.detail.callback(croppedData);
      }
    };

    window.addEventListener('request-crop', handleCropRequest);
    return () => {
      window.removeEventListener('request-crop', handleCropRequest);
    };
  }, [completedCrop]);

  // Only call onCropComplete immediately after generating the cropped image
  useEffect(() => {
    const generateAndSendCrop = async () => {
      if (completedCrop) {
        const croppedData = await getCroppedImg();
        if (croppedData) {
          onCropComplete(croppedData);
        }
      }
    };
    generateAndSendCrop();
  }, [completedCrop]);

  return (
    <div className="image-cropper-container">
      <div className="image-cropper-main">
        <div className="crop-column">
          <h3>Original Image - Select Area to Crop</h3>
          <div className="crop-area">
            <ReactCrop
              crop={crop}
              onChange={(_: PixelCrop, percentCrop: PercentCrop) => setCrop(percentCrop)}
              onComplete={(c: PixelCrop) => setCompletedCrop(c)}
              aspect={cropConfig.aspect}
              style={{ maxHeight: '450px', maxWidth: '100%' }}
              keepSelection={true}
              minWidth={50}
              minHeight={50}
            >
              <img
                ref={imgRef}
                alt="Crop me"
                src={imageSrc}
                style={{ maxWidth: '100%', maxHeight: '450px', display: 'block' }}
                onLoad={(e) => {
                  const { width, height } = e.currentTarget;
                  // Set initial crop to center with proper height
                  const cropWidth = cropConfig.width || 30;
                  const cropHeight = cropConfig.aspect ? cropWidth / cropConfig.aspect : cropWidth;
                  const x = (100 - cropWidth) / 2;
                  const y = (100 - cropHeight) / 2;
                  const initialCrop: any = {
                    unit: '%',
                    width: cropWidth,
                    height: cropHeight,
                    x,
                    y
                  };
                  // Only set aspect if it's defined
                  if (cropConfig.aspect !== undefined) {
                    initialCrop.aspect = cropConfig.aspect;
                  }
                  setCrop(initialCrop as Crop);
                }}
              />
            </ReactCrop>
          </div>
        </div>
        <div className="preview-column">
          <h3>Cropped Preview</h3>
          <div className="crop-preview">
            {completedCrop ? (
              <div className="preview-container">
                <canvas
                  ref={previewCanvasRef}
                  style={{
                    width: Math.min(300, Math.round(completedCrop.width)),
                    height: Math.min(300, Math.round(completedCrop.height)),
                    border: '2px solid #ccc',
                    borderRadius: cropConfig.aspect === 1 ? '50%' : '4px',
                    objectFit: 'cover',
                    boxShadow: '0 4px 12px rgba(0, 0, 0, 0.15)'
                  }}
                />
                <p className="preview-dimensions">
                  {Math.round(completedCrop.width)} × {Math.round(completedCrop.height)} pixels
                </p>
              </div>
            ) : (
              <div className="preview-placeholder">
                <p>Drag on the image to select crop area</p>
              </div>
            )}
          </div>
          <canvas ref={exportCanvasRef} style={{ display: 'none' }} />
        </div>
      </div>
    </div>
  );
};

export default ImageCropper;