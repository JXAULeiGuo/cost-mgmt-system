import { api, unwrap, setToken } from './client';
import type { LoginResponse } from './types';

export const login = async (payload: {
  username: string;
  password: string;
  orgId: string;
}) => {
  const response = await api.post('/auth/login', payload);
  const data = unwrap<LoginResponse>(response);
  setToken(data.token);
  return data;
};

export const me = async () => {
  const response = await api.get('/auth/me');
  return unwrap(response);
};
