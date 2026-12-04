import api from '../api/axiosConfig.js';

export function getCategories() {
	return api.get('/categories').then((response) => response.data.categories);
}

export function getCategoryById(id) {
	return api.get(`/categories/${encodeURIComponent(id)}`).then((response) => response.data.category);
}

export function createCategory(category) {
	return api.post('/categories', category).then((response) => response.data.category);
}

export function updateCategory(id, category) {
	return api.put(`/categories/${encodeURIComponent(id)}`, category)
		.then((response) => response.data.category);
}

export function deleteCategory(id) {
	return api.delete(`/categories/${encodeURIComponent(id)}`).then((response) => response.data);
}
