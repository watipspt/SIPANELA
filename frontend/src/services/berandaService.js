import api from '../api/axiosConfig.js';
import DOMPurify from 'dompurify';
import { withMockDelay } from './mockUtils.js';

export const PREVENTION_PILLARS = [
	{
		title: 'Penguatan Literasi Bahaya Zat Psikoaktif Baru (NPS)',
		description:
			'Membedah mitos obat penunjang konsentrasi saat skripsi, serta identifikasi bahaya tembakau sintetis dan cairan rokok elektronik ilegal yang menyasar mahasiswa.',
	},
	{
		title: 'Keterampilan Asertif Teman Sebaya (Peer Refusal)',
		description:
			'Pelatihan intensif bagi Badan Eksekutif Mahasiswa (BEM) dan Unit Kegiatan Mahasiswa (UKM) untuk menolak desakan pergaulan tanpa rasa canggung atau terkucilkan.',
	},
	{
		title: 'Hotline Pelaporan Aman & Kerahasiaan Identitas (Whistleblower)',
		description:
			'Jaminan perlindungan identitas 100% bagi civitas akademika yang melaporkan indikasi peredaran gelap di area indeks maupun asrama kampus.',
	},
	{
		title: 'Rehabilitasi Humanis Tanpa Pengucilan',
		description:
			'Penegakan klausul rehabilitasi medis dan konseling psikologis sebelum penjatuhan sanksi akademik bagi korban penyalahgunaan zat.',
	},
];

export const HERO_IMAGES = [
	{
		src: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSNuVA_8s_RSw64TP8cOureZ-Hibw7FRRDlMvS8NMXTkUlCmXlJ5yAO46PC&s=10',
		alt: 'Gedung kampus',
	},
	{
		src: 'https://lampungpro.co/laravel-filemanager/photos/32/Polinela/IMG-20230429-WA0002.jpg',
		alt: 'Suasana lingkungan perguruan tinggi',
	},
];

function mapEducationArticle(article) {
	const template = document.createElement('template');
	template.innerHTML = DOMPurify.sanitize(article.deskripsi);
	template.content.querySelectorAll('p,h1,h2,h3,h4,h5,h6,li,blockquote,div,pre,hr,br').forEach((element) => {
		if (element.tagName === 'BR') {
			element.replaceWith(document.createTextNode(' '));
		} else {
			element.append(document.createTextNode(' '));
		}
	});
	const excerpt = template.content.textContent.replace(/\s+/g, ' ').trim();

	return {
		id: article.id_artikel,
		category: article.kategori,
		readTime: `${Math.max(1, Math.ceil(excerpt.split(/\s+/).filter(Boolean).length / 200))} menit baca`,
		publisher: article.penulis,
		title: article.judul,
		description: article.deskripsi,
		excerpt,
		date: article.tanggal_upload,
		image: api.getUri({ url: article.image_url }),
		imageAlt: article.judul,
		imageClass: 'object-cover',
	};
}

export function getEducationArticles() {
	return api.get('/public/articles')
		.then((response) => response.data.articles.map(mapEducationArticle));
}

export function getEducationArticle(id) {
	return api.get(`/public/articles/${encodeURIComponent(id)}`)
		.then((response) => mapEducationArticle(response.data.article));
}

export function getPreventionPillars() {
	return withMockDelay(PREVENTION_PILLARS);
}

export function getHeroImages() {
	return withMockDelay(HERO_IMAGES);
}
