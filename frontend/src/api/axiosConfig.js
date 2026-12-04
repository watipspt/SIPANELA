import axios from 'axios';

const apiBaseUrl =
	import.meta.env.VITE_API_URL ||
	import.meta.env.REACT_APP_API_URL ||
	'http://localhost:8000/api';
const apiOrigin = new URL(
	apiBaseUrl,
	typeof window === 'undefined' ? 'http://localhost' : window.location.origin,
).origin;

const api = axios.create({
	baseURL: apiBaseUrl,
	withCredentials: true,
	withXSRFToken: true,
});

export async function getCsrfCookie() {
	await axios.get(`${apiOrigin}/sanctum/csrf-cookie`, {
		withCredentials: true,
		withXSRFToken: true,
	});
}

api.interceptors.response.use(
	(response) => {
		const payload = response.data;
		if (
			payload &&
			typeof payload === 'object' &&
			payload.status === 'success' &&
			Object.prototype.hasOwnProperty.call(payload, 'data')
		) {
			response.data = payload.data && typeof payload.data === 'object' && !Array.isArray(payload.data)
				? { ...payload.data, status: payload.status, message: payload.message }
				: { status: payload.status, message: payload.message, data: payload.data };
		}

		return response;
	},
	(error) => {
		if (error.response?.status === 401 && typeof window !== 'undefined') {
			window.dispatchEvent(new CustomEvent('auth:unauthorized'));
		}

		return Promise.reject(error);
	},
);

export default api;
