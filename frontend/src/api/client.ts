import axios from 'axios';
import type { ApiResponse } from './types';

const API_BASE = import.meta.env.VITE_API_BASE ?? '/api';
const TOKEN_KEY = 'cost_mgmt_token';

export const api = axios.create({
  baseURL: API_BASE,
});

api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error?.response?.data?.code === 40101) {
      clearToken();
    }
    return Promise.reject(error);
  },
);

export const unwrap = <T>(response: { data: ApiResponse<T> }): T => {
  if (response.data.code !== 0) {
    throw new Error(response.data.message || 'Request failed');
  }
  return response.data.data;
};

export const getToken = () => localStorage.getItem(TOKEN_KEY);

export const setToken = (token: string) => {
  localStorage.setItem(TOKEN_KEY, token);
};

export const clearToken = () => {
  localStorage.removeItem(TOKEN_KEY);
};
