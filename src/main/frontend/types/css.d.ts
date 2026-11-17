// Allow side-effect imports of CSS files (e.g. `import './x.css'`).
// Vite bundles these; TypeScript needs an ambient module declaration so the
// side-effect import type-checks under the stricter TS config used by Vaadin 25.
declare module '*.css';
