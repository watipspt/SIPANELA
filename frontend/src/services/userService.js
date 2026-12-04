import api from '../api/axiosConfig.js';

export function getUsers() {
	return api.get('/users').then((response) => response.data.users);
}

export function getUserById(id) {
	return api.get(`/users/${encodeURIComponent(id)}`).then((response) => response.data.user);
}

export function createUser(user) {
	return api.post('/users', user).then((response) => response.data.user);
}

export function updateUser(id, user) {
	return api.put(`/users/${encodeURIComponent(id)}`, user)
		.then((response) => response.data.user);
}

export function deleteUser(id) {
	return api.delete(`/users/${encodeURIComponent(id)}`).then((response) => response.data);
}
