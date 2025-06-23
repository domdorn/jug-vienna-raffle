declare module 'react-image-crop' {
  import { ReactElement, CSSProperties } from 'react';

  export interface Crop {
    unit?: 'px' | '%';
    x?: number;
    y?: number;
    width?: number;
    height?: number;
    aspect?: number;
  }

  export type PixelCrop = Crop & {
    unit: 'px';
    x: number;
    y: number;
    width: number;
    height: number;
  };

  export type PercentCrop = Crop & {
    unit: '%';
    x: number;
    y: number;
    width: number;
    height: number;
  };

  export interface ReactCropProps {
    crop?: Crop;
    onChange?: (pixelCrop: PixelCrop, percentCrop: PercentCrop) => void;
    onComplete?: (pixelCrop: PixelCrop) => void;
    onImageLoaded?: (image: HTMLImageElement) => void;
    onDragStart?: () => void;
    onDragEnd?: () => void;
    disabled?: boolean;
    locked?: boolean;
    keepSelection?: boolean;
    minWidth?: number;
    minHeight?: number;
    maxWidth?: number;
    maxHeight?: number;
    style?: CSSProperties;
    className?: string;
    children: ReactElement;
    circularCrop?: boolean;
    aspect?: number;
    ruleOfThirds?: boolean;
  }

  function ReactCrop(props: ReactCropProps): ReactElement;
  export default ReactCrop;
}