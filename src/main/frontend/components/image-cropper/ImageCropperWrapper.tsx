import { LitElement, html, css, PropertyValues } from 'lit';
import { customElement, property, state } from 'lit/decorators.js';
import React from 'react';
import ReactDOM from 'react-dom/client';
import ImageCropper from './ImageCropper';

/**
 * Wrapper component that bridges between Vaadin and the React ImageCropper component.
 * This uses Lit to create a web component that Vaadin can interact with.
 */
@customElement('image-cropper')
export class ImageCropperWrapper extends LitElement {
  @property({ type: String })
  imageSrc: string = '';

  @property({ type: Object })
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
    return html`<div id="cropper-container"></div>`;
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
      // Trigger the crop operation in the React component
      const event = new CustomEvent('request-crop', { detail: { callback: (data: string) => {
        this.croppedImageData = data;
        resolve(data);
      }}});
      
      // Dispatch event to React component
      const container = this.shadowRoot?.getElementById('cropper-container');
      if (container && container.firstChild) {
        // Access the React component instance and trigger crop
        // This is a simplified approach - in production you might want to use a more robust method
        setTimeout(() => {
          resolve(this.croppedImageData);
        }, 100);
      } else {
        resolve(null);
      }
    });
  }

  disconnectedCallback() {
    super.disconnectedCallback();
    if (this.reactRoot) {
      this.reactRoot.unmount();
    }
  }
}