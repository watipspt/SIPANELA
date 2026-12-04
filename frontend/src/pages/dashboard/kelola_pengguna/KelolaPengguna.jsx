import { useCallback, useEffect, useMemo, useState } from 'react';
import DashboardLayout from '../../../components/common/DashboardLayout';
import DataTable from '../../../components/common/DataTable';
import KelolaPenggunaColumns from './KelolaPenggunaColumns';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Icon from '../../../components/common/Icon';
import Toast from '../../../components/common/Toast.jsx';
import Modal from '../../../components/common/Modal.jsx';
import { deleteUser, getUsers } from '../../../services/userService.js';

export default function KelolaPengguna() {
	const location = useLocation();
	const navigate = useNavigate();
	const [users, setUsers] = useState([]);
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

		getUsers()
			.then((items) => {
				if (isActive) setUsers(items);
			})
			.catch((error) => {
				if (isActive) {
					setErrorMessage(error.response?.data?.message || 'Gagal memuat daftar pengguna.');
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
			await deleteUser(pendingDelete.id_users);
			setUsers((current) => current.filter((item) => item.id_users !== pendingDelete.id_users));
			setToast({
				type: 'success',
				title: 'Pengguna dihapus',
				message: 'Akun pengguna berhasil dihapus.',
			});
		} catch (error) {
			setToast({
				type: 'error',
				title: 'Pengguna gagal dihapus',
				message: error.response?.data?.message || 'Silakan coba kembali.',
			});
		} finally {
			setIsDeleting(false);
			setPendingDelete(null);
		}
	}, [pendingDelete]);

	const requestDelete = useCallback((user) => {
		setPendingDelete(user);
	}, []);

	const columns = useMemo(() => KelolaPenggunaColumns(requestDelete), [requestDelete]);

	return (
		<DashboardLayout>
			<div className="mb-6 flex flex-wrap items-center justify-between gap-4">
				<div>
					<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">Kelola Pengguna</h2>
					<p className="mt-1 text-sm text-gray-500">Manajemen akun admin, satgas, dan pengguna sistem.</p>
				</div>
				<Link
					to="/dashboard/pengguna/tambah"
					className="flex items-center rounded-xl bg-[#0B3C65] px-4 py-3 text-sm font-medium text-white transition-colors hover:bg-[#0A2E4D]"
				>
					<Icon name="plus-lg" className="me-2" /> Tambah Pengguna
				</Link>
			</div>

			{errorMessage ? (
				<div className="rounded-xl border border-rose-100 bg-white p-5">
					<p className="text-sm text-rose-700" role="alert">{errorMessage}</p>
					<button
						type="button"
						onClick={() => setReloadKey((key) => key + 1)}
						className="mt-3 text-sm font-semibold text-[#0B3C65] underline"
					>
						Coba lagi
					</button>
				</div>
			) : isLoading ? (
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">Memuat pengguna...</p>
			) : (
				<DataTable
					data={users}
					columns={columns}
					pageSizeOptions={[5, 10, 25, 50, 100]}
					searchPlaceholder="Cari nama atau id pengguna"
					infoLabel="pengguna terdaftar"
					emptyMessage="Tidak ada pengguna yang ditemukan."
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
				title="Konfirmasi Hapus Pengguna"
				message={`Apakah Anda yakin ingin menghapus akun "${pendingDelete?.name}"? Tindakan ini tidak dapat dibatalkan.`}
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
