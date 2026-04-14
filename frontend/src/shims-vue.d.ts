/* eslint-disable */
declare module "*.vue" {
  import type { DefineComponent } from "vue";
  const component: DefineComponent<{}, {}, any>;
  export default component;
}
interface AMap {
  Map: any;
  Marker: any;
  PlaceSearch: any;
  LatLng: any;
}

interface Window {
  AMap: AMap;
  _AMapSecurityConfig: {
    securityJsCode: string;
  };
}
