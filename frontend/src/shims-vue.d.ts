/* eslint-disable */
declare module "*.vue" {
  import type { DefineComponent } from "vue";
  const component: DefineComponent<{}, {}, any>;
  export default component;
}

// 高德地图类型声明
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
