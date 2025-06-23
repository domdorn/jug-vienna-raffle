import { LitElement, html, css, PropertyValues } from 'lit';
import React from 'react';
import ReactDOM from 'react-dom/client';
import ImageCropper from './ImageCropper';

// Import the CSS as a string to inject into shadow DOM
const reactImageCropStyles = `
  .ReactCrop {
    position: relative;
    display: inline-block;
    cursor: crosshair;
    overflow: hidden;
    max-width: 100%;
    background-color: #000;
  }
  
  .ReactCrop__image {
    display: block;
    max-width: 100%;
    max-height: 100%;
    touch-action: none;
  }
  
  .ReactCrop__crop-selection {
    position: absolute;
    top: 0;
    left: 0;
    transform: translate3d(0, 0, 0);
    box-sizing: border-box;
    cursor: move;
    box-shadow: 0 0 0 9999em rgba(0, 0, 0, 0.5);
    touch-action: none;
    border: 1px solid;
    border-color: rgba(255, 255, 255, 0.7);
    background-color: transparent;
  }
  
  .ReactCrop--disabled .ReactCrop__crop-selection {
    cursor: inherit;
  }
  
  .ReactCrop__drag-handle {
    position: absolute;
    width: 9px;
    height: 9px;
    background-color: rgba(0, 0, 0, 0.2);
    border: 1px solid rgba(255, 255, 255, 0.7);
    box-sizing: border-box;
    outline-width: 0;
  }
  
  .ReactCrop .ord-nw {
    top: 0;
    left: 0;
    margin-top: -5px;
    margin-left: -5px;
    cursor: nw-resize;
  }
  
  .ReactCrop .ord-n {
    top: 0;
    left: 50%;
    margin-top: -5px;
    margin-left: -5px;
    cursor: n-resize;
  }
  
  .ReactCrop .ord-ne {
    top: 0;
    right: 0;
    margin-top: -5px;
    margin-right: -5px;
    cursor: ne-resize;
  }
  
  .ReactCrop .ord-e {
    top: 50%;
    right: 0;
    margin-top: -5px;
    margin-right: -5px;
    cursor: e-resize;
  }
  
  .ReactCrop .ord-se {
    bottom: 0;
    right: 0;
    margin-bottom: -5px;
    margin-right: -5px;
    cursor: se-resize;
  }
  
  .ReactCrop .ord-s {
    bottom: 0;
    left: 50%;
    margin-bottom: -5px;
    margin-left: -5px;
    cursor: s-resize;
  }
  
  .ReactCrop .ord-sw {
    bottom: 0;
    left: 0;
    margin-bottom: -5px;
    margin-left: -5px;
    cursor: sw-resize;
  }
  
  .ReactCrop .ord-w {
    top: 50%;
    left: 0;
    margin-top: -5px;
    margin-left: -5px;
    cursor: w-resize;
  }
  
  .ReactCrop__disabled .ReactCrop__drag-handle {
    cursor: inherit;
  }
  
  .ReactCrop__drag-bar {
    position: absolute;
  }
  
  .ReactCrop__drag-bar.ord-n {
    top: 0;
    left: 0;
    width: 100%;
    height: 6px;
    margin-top: -3px;
  }
  
  .ReactCrop__drag-bar.ord-e {
    right: 0;
    top: 0;
    width: 6px;
    height: 100%;
    margin-right: -3px;
  }
  
  .ReactCrop__drag-bar.ord-s {
    bottom: 0;
    left: 0;
    width: 100%;
    height: 6px;
    margin-bottom: -3px;
  }
  
  .ReactCrop__drag-bar.ord-w {
    top: 0;
    left: 0;
    width: 6px;
    height: 100%;
    margin-left: -3px;
  }
  
  .ReactCrop--new-crop .ReactCrop__drag-bar,
  .ReactCrop--new-crop .ReactCrop__drag-handle,
  .ReactCrop--fixed-aspect .ReactCrop__drag-bar {
    display: none;
  }
  
  .ReactCrop--fixed-aspect .ReactCrop__drag-handle.ord-n,
  .ReactCrop--fixed-aspect .ReactCrop__drag-handle.ord-e,
  .ReactCrop--fixed-aspect .ReactCrop__drag-handle.ord-s,
  .ReactCrop--fixed-aspect .ReactCrop__drag-handle.ord-w {
    display: none;
  }
  
  @media (pointer: coarse) {
    .ReactCrop .ord-n,
    .ReactCrop .ord-e,
    .ReactCrop .ord-s,
    .ReactCrop .ord-w {
      display: none;
    }
    
    .ReactCrop__drag-handle {
      width: 24px;
      height: 24px;
    }
  }
`;

/**
 * Wrapper component that bridges between Vaadin and the React ImageCropper component.
 * This uses Lit to create a web component that Vaadin can interact with.
 */
export class ImageCropperWrapper extends LitElement {
  static get properties() {
    return {
      imageSrc: { type: String },
      cropConfig: { type: Object }
    };
  }

  imageSrc: string = '';
  cropConfig: any = {
    unit: '%',
    width: 30,
    aspect: 1, // 1:1 aspect ratio for profile pictures
  };

  private reactRoot: any;
  private croppedImageData: string | null = null;

  static styles = css`
    :host {
      display: block;
      width: 100%;
      height: 100%;
    }
    #cropper-container {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  `;

  render() {
    return html`
      <style>
        ${reactImageCropStyles}
      </style>
      <div id="cropper-container"></div>
    `;
  }

  firstUpdated() {
    const container = this.shadowRoot?.getElementById('cropper-container');
    if (container) {
      this.reactRoot = ReactDOM.createRoot(container);
      this.renderReactComponent();
    }
  }

  updated(changedProperties: PropertyValues) {
    if (changedProperties.has('imageSrc') || changedProperties.has('cropConfig')) {
      this.renderReactComponent();
    }
  }

  private renderReactComponent() {
    if (!this.reactRoot || !this.imageSrc) return;

    this.reactRoot.render(
      React.createElement(ImageCropper, {
        imageSrc: this.imageSrc,
        onCropComplete: (croppedData: string) => {
          this.croppedImageData = croppedData;
        },
        cropConfig: this.cropConfig,
      })
    );
  }

  /**
   * Called from Vaadin to get the cropped image data
   */
  getCroppedImage(): Promise<string | null> {
    return new Promise((resolve) => {
      // Create a custom event to request the crop from React component
      const event = new CustomEvent('request-crop', { 
        detail: { 
          callback: (data: string) => {
            resolve(data);
          }
        },
        bubbles: true,
        composed: true
      });
      
      // Dispatch to window where React component is listening
      window.dispatchEvent(event);
      
      // Fallback: if we already have cropped data, return it
      setTimeout(() => {
        if (this.croppedImageData) {
          resolve(this.croppedImageData);
        } else {
          resolve(null);
        }
      }, 500);
    });
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    if (this.reactRoot) {
      this.reactRoot.unmount();
    }
  }
}

// Register the custom element
customElements.define('image-cropper', ImageCropperWrapper);