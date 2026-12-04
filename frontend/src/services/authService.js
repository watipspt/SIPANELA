import api, { getCsrfCookie } from '../api/axiosConfig.js';

export async function login(credentials) {
	await getCsrfCookie();
	const response = await api.post('/login', credentials);
	return response.data;
}

export async function register(userData) {
	await getCsrfCookie();
	const response = await api.post('/register', userData);
	return response.data;
}

export async function getCurrentUser() {
	const response = await api.get('/user');
	return response.data;
}

export async function logout() {
	await getCsrfCookie();
	const response = await api.post('/logout');
	return response.data;
}

export async function changePassword(passwordData) {
	await getCsrfCookie();
	const response = await api.post('/change-password', passwordData);
	return response.data;
}

export async function requestPasswordReset(email) {
	await getCsrfCookie();
	const response = await api.post('/forgot-password', { email });
	return response.data;
}

export async function verifyPasswordResetOtp(email, otp) {
	await getCsrfCookie();
	const response = await api.post('/verify-password-reset-otp', { email, otp });
	return response.data;
}

export async function resetPassword(resetToken, password, passwordConfirmation) {
	await getCsrfCookie();
	const response = await api.post('/reset-password', {
		reset_token: resetToken,
		password,
		password_confirmation: passwordConfirmation,
	});
	return response.data;
}