import React, { useState, useRef, useEffect } from 'react';
import ReactCrop, { Crop, PixelCrop } from 'react-image-crop';
import 'react-image-crop/dist/ReactCrop.css';
import './ImageCropper.css';

interface ImageCropperProps {
  imageSrc: string;
  onCropComplete: (croppedImageData: string) => void;
  cropConfig?: {
    unit?: '%' | 'px';
    width?: number;
    height?: number;
    aspect?: number;
  };
}

const ImageCropper: React.FC<ImageCropperProps> = ({ 
  imageSrc, 
  onCropComplete,
  cropConfig = { unit: '%', width: 30, aspect: 1 }
}) => {
  const [crop, setCrop] = useState<Crop>({
    unit: cropConfig.unit || '%',
    width: cropConfig.width || 30,
    height: cropConfig.height,
    x: 25,
    y: 25,
    aspect: cropConfig.aspect
  });
  
  const [completedCrop, setCompletedCrop] = useState<PixelCrop | null>(null);
  const imgRef = useRef<HTMLImageElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  // Function to generate cropped image
  const getCroppedImg = async (): Promise<string | null> => {
    if (!completedCrop || !imgRef.current || !canvasRef.current) {
      return null;
    }

    const image = imgRef.current;
    const canvas = canvasRef.current;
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

  // Listen for crop request from wrapper
  useEffect(() => {
    const handleCropRequest = async (event: any) => {
      const croppedData = await getCroppedImg();
      if (croppedData && event.detail?.callback) {
        event.detail.callback(croppedData);
      }
      if (croppedData) {
        onCropComplete(croppedData);
      }
    };

    document.addEventListener('request-crop', handleCropRequest);
    return () => {
      document.removeEventListener('request-crop', handleCropRequest);
    };
  }, [completedCrop, onCropComplete]);

  // Auto-trigger crop when crop is completed
  useEffect(() => {
    if (completedCrop) {
      getCroppedImg().then(data => {
        if (data) {
          onCropComplete(data);
        }
      });
    }
  }, [completedCrop, onCropComplete]);

  return (
    <div className="image-cropper-container">
      <div className="crop-area">
        <ReactCrop
          crop={crop}
          onChange={(_, percentCrop) => setCrop(percentCrop)}
          onComplete={(c) => setCompletedCrop(c)}
          aspect={cropConfig.aspect}
        >
          <img
            ref={imgRef}
            alt="Crop me"
            src={imageSrc}
            style={{ maxWidth: '100%', maxHeight: '400px' }}
            onLoad={(e) => {
              const { width, height } = e.currentTarget;
              // Set initial crop to center
              const cropWidth = cropConfig.width || 30;
              const x = (100 - cropWidth) / 2;
              const y = (100 - cropWidth) / 2;
              setCrop({
                unit: '%',
                width: cropWidth,
                x,
                y,
                aspect: cropConfig.aspect
              });
            }}
          />
        </ReactCrop>
      </div>
      <canvas
        ref={canvasRef}
        style={{ display: 'none' }}
      />
      <div className="crop-preview">
        {completedCrop && (
          <div className="preview-container">
            <h4>Preview</h4>
            <canvas
              style={{
                width: Math.round(completedCrop.width),
                height: Math.round(completedCrop.height),
                border: '1px solid #ccc',
                borderRadius: cropConfig.aspect === 1 ? '50%' : '0'
              }}
            />
          </div>
        )}
      </div>
    </div>
  );
};

export default ImageCropper;