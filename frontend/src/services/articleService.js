import api from '../api/axiosConfig.js';
import { getCategories } from './categoryService.js';

function mapArticle(article) {
	return {
		id: article.id_artikel,
		id_category: article.id_category,
		image: api.getUri({ url: article.image_url }),
		judul: article.judul,
		kategori: article.kategori,
		status: article.status,
		penulis: article.penulis,
		konten: article.deskripsi,
		visibility: article.visibility,
		tanggal_upload: article.tanggal_upload,
	};
}

function toFormData(article) {
	const formData = new FormData();
	formData.append('judul', article.judul);
	formData.append('id_category', String(article.id_category));
	formData.append('deskripsi', article.konten);
	if (article.visibility) {
		formData.append('visibility', article.visibility);
	}
	if (article.thumbnail) {
		formData.append('thumbnail', article.thumbnail);
	}
	return formData;
}

export function getArticles() {
	return api.get('/articles')
		.then((response) => response.data.articles.map(mapArticle));
}

export function getArticleFilterCategories() {
	return getCategories().then((categories) => categories.map((category) => category.nama_kategori));
}

export function getArticleFormCategories() {
	return getCategories();
}

export function getArticleById(id) {
	return api.get(`/articles/${encodeURIComponent(id)}`)
		.then((response) => mapArticle(response.data.article));
}

export function createArticle(article) {
	return api.post('/articles', toFormData(article))
		.then((response) => mapArticle(response.data.article));
}

export function updateArticle(id, article) {
	const formData = toFormData(article);
	formData.append('_method', 'PUT');
	return api.post(`/articles/${encodeURIComponent(id)}`, formData)
		.then((response) => mapArticle(response.data.article));
}

export function deleteArticle(id) {
	return api.delete(`/articles/${encodeURIComponent(id)}`).then((response) => response.data);
}
