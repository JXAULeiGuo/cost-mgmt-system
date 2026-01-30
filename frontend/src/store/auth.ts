import { reactive, readonly } from 'vue';
import { clearToken, getToken } from '../api/client';
import { login as loginApi, me as meApi } from '../api/auth';
import type { LoginResponse } from '../api/types';

interface AuthState {
  token: string | null;
  user: LoginResponse['user'] | null;
  loading: boolean;
}

const state = reactive<AuthState>({
  token: getToken(),
  user: null,
  loading: false,
});

const setUser = (user: LoginResponse['user'] | null) => {
  state.user = user;
};

const setToken = (token: string | null) => {
  state.token = token;
};

const login = async (payload: { username: string; password: string; orgId: string }) => {
  state.loading = true;
  try {
    const data = await loginApi(payload);
    setToken(getToken());
    setUser(data.user);
    return data;
  } finally {
    state.loading = false;
  }
};

const loadMe = async () => {
  if (!state.token) {
    return null;
  }
  state.loading = true;
  try {
    const user = await meApi();
    setUser(user);
    return user;
  } catch (error) {
    clearToken();
    setToken(null);
    setUser(null);
    return null;
  } finally {
    state.loading = false;
  }
};

const logout = () => {
  clearToken();
  setToken(null);
  setUser(null);
};

export const useAuthStore = () => ({
  state: readonly(state),
  login,
  loadMe,
  logout,
});
