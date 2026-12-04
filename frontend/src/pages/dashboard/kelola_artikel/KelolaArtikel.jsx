import { useCallback, useEffect, useMemo, useState } from 'react';
import DashboardLayout from '../../../components/common/DashboardLayout';
import DataTable from '../../../components/common/DataTable';
import KelolaArtikelColumns from './KelolaArtikelColumns';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Icon from '../../../components/common/Icon';
import Toast from '../../../components/common/Toast.jsx';
import Modal from '../../../components/common/Modal.jsx';
import {
	deleteArticle,
	getArticleFilterCategories,
	getArticles,
} from '../../../services/articleService.js';

export default function KelolaArtikel() {
	const location = useLocation();
	const navigate = useNavigate();
	const [activeCategory, setActiveCategory] = useState('Semua Artikel');
	const [articles, setArticles] = useState([]);
	const [categories, setCategories] = useState([]);
	const [isLoading, setIsLoading] = useState(true);
	const [errorMessage, setErrorMessage] = useState('');
	const [reloadKey, setReloadKey] = useState(0);
	const [toast, setToast] = useState(() => location.state?.toast ?? null);
	const [pendingDelete, setPendingDelete] = useState(null);
	const [isDeleting, setIsDeleting] = useState(false);

	useEffect(() => {
		if (!location.state?.toast) return;

		navigate(`${location.pathname}${location.search}${location.hash}`, {
			replace: true,
			state: null,
		});
	}, [location.hash, location.pathname, location.search, location.state, navigate]);

	useEffect(() => {
		let isActive = true;
		setIsLoading(true);
		setErrorMessage('');

		Promise.all([getArticles(), getArticleFilterCategories()])
			.then(([articleList, articleCategories]) => {
				if (!isActive) return;
				setArticles(articleList);
				setCategories(articleCategories);
			})
			.catch((error) => {
				if (isActive) {
					setErrorMessage(error.response?.data?.message || 'Gagal memuat daftar artikel.');
				}
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, [reloadKey]);

	const handleDelete = useCallback(async () => {
		if (!pendingDelete) return;
		setToast(null);
		try {
			setIsDeleting(true);
			await deleteArticle(pendingDelete.id);
			setArticles((current) => current.filter((item) => item.id !== pendingDelete.id));
			setToast({
				type: 'success',
				title: 'Artikel dihapus',
				message: 'Artikel berhasil dihapus.',
			});
		} catch (error) {
			setToast({
				type: 'error',
				title: 'Artikel gagal dihapus',
				message: error.response?.data?.message || 'Silakan coba kembali.',
			});
		} finally {
			setIsDeleting(false);
			setPendingDelete(null);
		}
	}, [pendingDelete]);

	const requestDelete = useCallback((article) => {
		setPendingDelete(article);
	}, []);

	const filteredData = useMemo(() => {
		if (activeCategory === 'Semua Artikel') {
			return articles;
		}
		if (activeCategory === 'Draf') {
			return articles.filter((item) => item.status === 'Draf');
		}
		return articles.filter((item) => item.kategori === activeCategory);
	}, [activeCategory, articles]);

	const columns = useMemo(() => KelolaArtikelColumns(requestDelete), [requestDelete]);

	function retryLoadArticles() {
		setReloadKey((key) => key + 1);
	}

	const publishedCount = articles.filter((article) => article.status === 'Diterbitkan').length;
	const draftCount = articles.filter((article) => article.status === 'Draf').length;

	return (
		<DashboardLayout>
			{/* Top Header */}
			<div className="flex flex-wrap items-center justify-between mb-6">
				<div className="mb-6 lg:mb-0">
					<h2 className="text-2xl font-bold text-[#0B3C65] tracking-tight">Kelola Artikel</h2>
					<p className="text-sm text-gray-500 mt-1">Pengelolaan artikel edukasi di lingkungan kampus.</p>
				</div>
					<Link to="/dashboard/artikel/tambah" className="flex items-center px-4 py-3 bg-[#0B3C65] text-white rounded-xl text-sm font-medium hover:bg-[#0A2E4D] transition-colors">
						<Icon name="plus-lg" className="me-2" /> Tambah Artikel Baru
					</Link>
			</div>

			{/* Metric Cards Grid */}
				<div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
					{/* Card 1 */}
					<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
						<div className="flex justify-between items-start">
							<span className="text-xs font-bold text-gray-400 tracking-wider">TOTAL ARTIKEL TERBIT</span>
							<div className="w-8 h-8 rounded-full bg-blue-50 flex items-center justify-center text-blue-600">
								<Icon name="box-arrow-in-down" />
							</div>
						</div>
						<div className="mt-6">
							<span className="text-4xl font-semibold text-[#0B3C65]">{publishedCount}</span>
						</div>
					</div>

					{/* Card 2 */}
					<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
						<div className="flex justify-between items-start">
							<span className="text-xs font-bold text-gray-400 tracking-wider">DRAF ARTIKEL</span>
							<div className="w-8 h-8 rounded-full bg-emerald-50 flex items-center justify-center text-emerald-600">
								<Icon name="check-circle-fill" />
							</div>
						</div>
						<div className="mt-6">
							<span className="text-4xl font-semibold text-[#0B3C65]">{draftCount}</span>
						</div>
					</div>

					{/* Card 3 */}
					<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
						<div className="flex justify-between items-start">
							<span className="text-xs font-bold text-gray-400 tracking-wider">KATEGORI ARTIKEL</span>
							<div className="w-8 h-8 rounded-full bg-amber-50 flex items-center justify-center text-amber-600">
								<Icon name="exclamation-triangle-fill" />
							</div>
						</div>
						<div className="mt-6">
							<span className="text-4xl font-semibold text-[#0B3C65]">{categories.length}</span>
						</div>
					</div>
				</div>

			{/* Category Filter Pills */}
			<div className="flex flex-wrap items-center gap-2 mb-6">
				{['Semua Artikel', ...categories, 'Draf'].map((cat) => (
					<button
						key={cat}
						onClick={() => setActiveCategory(cat)}
						className={`px-4 py-2 rounded-xl text-sm font-medium transition-all ${activeCategory === cat
								? 'bg-[#0B3C65] text-white shadow-xs'
								: 'bg-white text-gray-600 border border-gray-200 hover:bg-gray-50'
							}`}
					>
						{cat}
					</button>
				))}
			</div>

			{errorMessage ? (
				<div className="rounded-xl border border-rose-100 bg-white p-5">
					<p className="text-sm text-rose-700" role="alert">{errorMessage}</p>
					<button type="button" onClick={retryLoadArticles} className="mt-3 text-sm font-semibold text-[#0B3C65] underline">
						Coba lagi
					</button>
				</div>
			) : isLoading ? (
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">
					Memuat artikel...
				</p>
			) : (
				<DataTable
					data={filteredData}
					columns={columns}
					pageSizeOptions={[5, 10, 25, 50, 100]}
					searchPlaceholder="Cari judul atau penulis"
					infoLabel="artikel"
					emptyMessage="Tidak ada artikel yang ditemukan."
				/>
			)}
			<Toast
				isOpen={Boolean(toast)}
				type={toast?.type}
				title={toast?.title}
				message={toast?.message}
				onClose={() => setToast(null)}
			/>
			<Modal
				isOpen={Boolean(pendingDelete)}
				title="Konfirmasi Hapus Artikel"
				message={`Apakah Anda yakin ingin menghapus artikel "${pendingDelete?.judul}"? Tindakan ini tidak dapat dibatalkan.`}
				icon="trash"
				confirmText="Ya, Hapus"
				cancelText="Tidak, Batalkan"
				isLoading={isDeleting}
				onConfirm={handleDelete}
				onClose={() => setPendingDelete(null)}
			/>
		</DashboardLayout>
	);
}