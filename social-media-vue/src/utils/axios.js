import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api', // 指向你的 Spring Boot
  timeout: 5000
});

// 自動帶上 Token 的警衛
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('jwtToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default api;