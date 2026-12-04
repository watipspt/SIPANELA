import { useEffect, useMemo, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import DashboardLayout from '../../../components/common/DashboardLayout';
import DataTable from '../../../components/common/DataTable';
import Toast from '../../../components/common/Toast.jsx';
import LaporanMasukColumns from './LaporanMasukColumns';
import { getIncomingReports } from '../../../services/reportService.js';

export default function LaporanMasuk() {
	const navigate = useNavigate();
	const location = useLocation();
	const [toast, setToast] = useState(() => location.state?.toast ?? null);
	const [laporan, setLaporan] = useState([]);
	const [activeCategory, setActiveCategory] = useState('Semua Kategori');
	const [categories, setCategories] = useState(['Semua Kategori']);
	const [isLoading, setIsLoading] = useState(true);
	const [errorMessage, setErrorMessage] = useState('');
	const [reloadKey, setReloadKey] = useState(0);

	useEffect(() => {
		if (!location.state?.toast) return;

		navigate(`${location.pathname}${location.search}${location.hash}`, {
			replace: true,
			state: null,
		});
	}, [location.hash, location.pathname, location.search, location.state, navigate]);

	useEffect(() => {
		let isActive = true;

		getIncomingReports()
			.then((reports) => {
				if (!isActive) return;
				setLaporan(reports);
				setCategories([
					'Semua Kategori',
					...new Set(reports.map((report) => report.kategori)),
				]);
			})
			.catch((error) => {
				if (isActive) {
					setErrorMessage(error.response?.data?.message || 'Gagal memuat laporan masuk.');
				}
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, [reloadKey]);

	function retryLoadReports() {
		setIsLoading(true);
		setErrorMessage('');
		setReloadKey((key) => key + 1);
	}

	const filteredData = useMemo(() => {
		if (activeCategory === 'Semua Kategori') {
			return laporan;
		}
		return laporan.filter((item) => item.kategori === activeCategory);
	}, [activeCategory, laporan]);

	const columns = useMemo(
		() =>
			LaporanMasukColumns((report) =>
				navigate(`/dashboard/laporan/${encodeURIComponent(report.id_laporan)}`),
			),
		[navigate],
	);

	return (
		<DashboardLayout>
			<div className="mb-6">
				<h2 className="text-2xl font-bold text-[#0B3C65] tracking-tight">Laporan Masuk</h2>
				<p className="text-sm text-gray-500 mt-1">Pemantauan laporan di lingkungan kampus.</p>
			</div>

			<div className="flex flex-wrap items-center gap-2 mb-6">
				{categories.map((cat) => (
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
					<button
						type="button"
						onClick={retryLoadReports}
						className="mt-3 text-sm font-semibold text-[#0B3C65] underline"
					>
						Coba lagi
					</button>
				</div>
			) : isLoading ? (
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">
					Memuat laporan masuk...
				</p>
			) : (
				<DataTable
					data={filteredData}
					columns={columns}
					pageSizeOptions={[5, 10, 25, 50, 100]}
					searchPlaceholder="Cari nama pelapor atau ID tiket"
					infoLabel="laporan masuk"
					emptyMessage="Tidak ada laporan yang ditemukan."
				/>
			)}
			<Toast
				isOpen={Boolean(toast)}
				type={toast?.type}
				title={toast?.title}
				message={toast?.message}
				onClose={() => setToast(null)}
			/>
		</DashboardLayout>
	);
}
