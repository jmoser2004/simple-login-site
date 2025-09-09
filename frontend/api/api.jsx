import axios from "axios";

const base_url = "http://localhost:8080/api";

const api = axios.create({
    baseURL: base_url,
    withCredentials: true
});

export default api;