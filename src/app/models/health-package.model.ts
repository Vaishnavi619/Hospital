export interface HealthPackage {
  id: number;
  packageName: string;
  actualPrice: number;
  offerPrice: number;
  testsIncluded: string[];
  status: string;
}
