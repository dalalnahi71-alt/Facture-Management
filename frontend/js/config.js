// Browser frontend talks only to the API Gateway. Do not point pages at individual services.
const API_BASE_URL = "http://localhost:8080";
const TOKEN_KEY = "invoiceflow_access_token";
const USER_KEY = "invoiceflow_user";
const AUTH_ENDPOINTS = { login: "/auth/login", register: "/auth/register", me: "/auth/me" };
