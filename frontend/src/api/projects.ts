import { api, unwrap } from './client';
import type { PageResponse, Project, Section } from './types';

export const fetchProjects = async (params: {
  page: number;
  pageSize: number;
  keyword?: string;
}) => {
  const response = await api.get('/projects', { params });
  return unwrap<PageResponse<Project>>(response);
};

export const createProject = async (payload: {
  code: string;
  name: string;
  location?: string;
  ownerUnit?: string;
  contractorUnit?: string;
}) => {
  const response = await api.post('/projects', payload);
  return unwrap<Project>(response);
};

export const fetchProject = async (projectId: string) => {
  const response = await api.get(`/projects/${projectId}`);
  return unwrap<Project>(response);
};

export const fetchSections = async (projectId: string) => {
  const response = await api.get(`/projects/${projectId}/sections`);
  return unwrap<Section[]>(response);
};

export const createSection = async (projectId: string, payload: {
  code: string;
  name: string;
}) => {
  const response = await api.post(`/projects/${projectId}/sections`, payload);
  return unwrap<Section>(response);
};
