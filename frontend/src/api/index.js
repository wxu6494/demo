import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

export const companyApi = {
  list: () => axios.get(`${API_BASE_URL}/company`),
  get: (code) => axios.get(`${API_BASE_URL}/company/${code}`),
  add: (data) => axios.post(`${API_BASE_URL}/company`, data),
  update: (code, data) => axios.put(`${API_BASE_URL}/company/${code}`, data),
  delete: (code) => axios.delete(`${API_BASE_URL}/company/${code}`),
  // 查某公司的股东
  getShareholders: (code) =>
    axios.get(`${API_BASE_URL}/company/${code}/shareholders`),
};

export const shareholderApi = {
  list: () => axios.get(`${API_BASE_URL}/shareholder`),
  getById: (id) => axios.get(`${API_BASE_URL}/shareholder/${id}`),
  add: (data) => axios.post(`${API_BASE_URL}/shareholder`, data),
  update: (id, data) => axios.put(`${API_BASE_URL}/shareholder/${id}`, data),
  delete: (id) => axios.delete(`${API_BASE_URL}/shareholder/${id}`),
  getPortfolio: (id) =>
    axios.get(`${API_BASE_URL}/shareholder/${id}/portfolio`),
};
