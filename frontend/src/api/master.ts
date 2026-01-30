import { api, unwrap } from './client';
import type { CostCode, PageResponse, PriceBook, PriceItem, Resource } from './types';

export const fetchCostCodes = async () => {
  const response = await api.get('/master/cost-codes');
  return unwrap<CostCode[]>(response);
};

export const createCostCode = async (payload: {
  code: string;
  name: string;
  parentCode?: string | null;
  level: number;
}) => {
  const response = await api.post('/master/cost-codes', payload);
  return unwrap<CostCode>(response);
};

export const fetchResources = async (params: {
  type?: string;
  keyword?: string;
  page: number;
  pageSize: number;
}) => {
  const response = await api.get('/master/resources', { params });
  return unwrap<PageResponse<Resource>>(response);
};

export const createResource = async (payload: {
  type: string;
  code: string;
  name: string;
  spec?: string;
  unit: string;
}) => {
  const response = await api.post('/master/resources', payload);
  return unwrap<Resource>(response);
};

export const fetchPriceBooks = async (params: { page: number; pageSize: number }) => {
  const response = await api.get('/master/price-books', { params });
  return unwrap<PageResponse<PriceBook>>(response);
};

export const createPriceBook = async (payload: {
  region: string;
  priceMonth: string;
  source: string;
}) => {
  const response = await api.post('/master/price-books', payload);
  return unwrap<PriceBook>(response);
};

export const createPriceItems = async (
  priceBookId: string,
  items: Array<{
    resourceId: string;
    unitPriceExclTax: number | string;
    taxRate: number | string;
  }>,
) => {
  const response = await api.post(`/master/price-books/${priceBookId}/items/batch`, items);
  return unwrap<PriceItem[]>(response);
};
