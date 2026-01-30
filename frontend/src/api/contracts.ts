import { api, unwrap } from './client';
import type { Contract, ContractItem, PageResponse } from './types';

export const fetchContracts = async (params: {
  page: number;
  pageSize: number;
  projectId?: string;
  sectionId?: string;
  keyword?: string;
}) => {
  const response = await api.get('/contracts', { params });
  return unwrap<PageResponse<Contract>>(response);
};

export const createContract = async (payload: {
  projectId: string;
  sectionId: string;
  contractNo: string;
  name: string;
  partyA?: string;
  partyB?: string;
  pricingMode?: string;
  taxIncluded?: boolean;
  taxRate?: number | string;
  signDate?: string;
  startDate?: string;
  endDate?: string;
  remark?: string;
}) => {
  const response = await api.post('/contracts', payload);
  return unwrap<Contract>(response);
};

export const createContractItems = async (
  contractId: string,
  items: Array<{
    refBoqItemId?: string | null;
    itemCode: string;
    itemName: string;
    unit: string;
    quantity: number | string;
    unitPriceExclTax: number | string;
    taxRate: number | string;
    costCode?: string;
    remark?: string;
  }>,
) => {
  const response = await api.post(`/contracts/${contractId}/items/batch`, items);
  return unwrap<ContractItem[]>(response);
};
