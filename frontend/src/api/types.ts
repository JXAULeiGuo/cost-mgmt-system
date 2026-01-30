export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  traceId?: string | null;
}

export interface PageResponse<T> {
  items: T[];
  total: number;
  page: number;
  pageSize: number;
}

export interface LoginResponse {
  token: string;
  expiresIn: number;
  user: {
    id: string;
    orgId: string;
    username: string;
    displayName: string;
  };
}

export interface Project {
  id: string;
  orgId: string;
  code: string;
  name: string;
  location?: string;
  ownerUnit?: string;
  contractorUnit?: string;
  status: string;
}

export interface Section {
  id: string;
  projectId: string;
  code: string;
  name: string;
  status: string;
}

export interface CostCode {
  id: string;
  code: string;
  name: string;
  parentCode?: string | null;
  level: number;
  isEnabled: boolean;
}

export interface Resource {
  id: string;
  type: string;
  code: string;
  name: string;
  spec?: string;
  unit: string;
  isEnabled: boolean;
}

export interface PriceBook {
  id: string;
  region: string;
  priceMonth: string;
  source: string;
  currency?: string;
}

export interface PriceItem {
  id: string;
  priceBookId: string;
  resourceId: string;
  unitPriceExclTax: number;
  taxRate: number;
  unitPriceInclTax: number;
}

export interface Contract {
  id: string;
  projectId: string;
  sectionId: string;
  contractNo: string;
  name: string;
  partyA?: string;
  partyB?: string;
  pricingMode: string;
  taxIncluded: boolean;
  taxRate: number;
  amountExclTax: number;
  taxAmount: number;
  amountInclTax: number;
  signDate?: string;
  startDate?: string;
  endDate?: string;
  status: string;
  remark?: string;
}

export interface ContractItem {
  id: string;
  contractId: string;
  refBoqItemId?: string | null;
  itemCode: string;
  itemName: string;
  unit: string;
  quantity: number;
  unitPriceExclTax: number;
  amountExclTax: number;
  taxRate: number;
  taxAmount: number;
  amountInclTax: number;
  costCode?: string;
  remark?: string;
}
