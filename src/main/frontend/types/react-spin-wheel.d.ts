declare module 'react-spin-wheel' {
  import { CSSProperties, ReactElement } from 'react';

  export interface SpinWheelProps {
    items: string[];
    onFinishSpin?: (result: string) => void;
    spinContainerStyle?: CSSProperties;
  }

  export function SpinWheel(props: SpinWheelProps): ReactElement;
}
