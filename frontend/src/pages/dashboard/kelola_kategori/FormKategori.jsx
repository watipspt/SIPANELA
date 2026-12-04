import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import DashboardLayout from '../../../components/common/DashboardLayout';
import Icon from '../../../components/common/Icon';
import Toast from '../../../components/common/Toast.jsx';
import { createCategory, getCategoryById, updateCategory } from '../../../services/categoryService.js';

export default function FormKategori({ mode = 'create', initialValues = {} }) {
	const { id } = useParams();
	const navigate = useNavigate();
	const isEditing = mode === 'edit';
	const [namaKategori, setNamaKategori] = useState(initialValues.nama_kategori ?? '');
	const [isLoading, setIsLoading] = useState(isEditing);
	const [loadError, setLoadError] = useState('');
	const [reloadKey, setReloadKey] = useState(0);
	const [fieldErrors, setFieldErrors] = useState({});
	const [isSaving, setIsSaving] = useState(false);
	const [toast, setToast] = useState(null);

	useEffect(() => {
		if (!isEditing) return undefined;
		let isActive = true;
		setIsLoading(true);
		setLoadError('');

		getCategoryById(id)
			.then((category) => {
				if (isActive) setNamaKategori(category.nama_kategori);
			})
			.catch((error) => {
				if (isActive) setLoadError(error.response?.data?.message || 'Gagal memuat kategori.');
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, [id, isEditing, reloadKey]);

	async function handleSubmit(event) {
		event.preventDefault();
		setFieldErrors({});
		setToast(null);
		setIsSaving(true);

		try {
			const payload = { nama_kategori: namaKategori.trim() };
			if (isEditing) {
				await updateCategory(id, payload);
			} else {
				await createCategory(payload);
			}
			navigate('/dashboard/kategori', {
				replace: true,
				state: {
					toast: {
						type: 'success',
						title: isEditing ? 'Kategori diperbarui' : 'Kategori ditambahkan',
						message: isEditing
							? 'Perubahan kategori berhasil disimpan.'
							: 'Kategori berhasil ditambahkan.',
					},
				},
			});
		} catch (error) {
			const errors = error.response?.data?.data?.errors;
			if (errors) {
				setFieldErrors(errors);
			} else {
				setToast({
					type: 'error',
					title: 'Kategori gagal disimpan',
					message: error.response?.data?.message || 'Silakan coba kembali.',
				});
			}
		} finally {
			setIsSaving(false);
		}
	}

	if (isEditing && isLoading) {
		return (
			<DashboardLayout>
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">Memuat kategori...</p>
			</DashboardLayout>
		);
	}

	if (isEditing && loadError) {
		return (
			<DashboardLayout>
				<div className="rounded-xl border border-rose-100 bg-white p-6 shadow-sm">
					<p className="text-sm text-rose-700" role="alert">{loadError}</p>
					<button
						type="button"
						onClick={() => setReloadKey((key) => key + 1)}
						className="mt-3 text-sm font-semibold text-[#0B3C65] underline"
					>
						Coba lagi
					</button>
					<Link to="/dashboard/kategori" className="ml-4 mt-3 inline-block text-sm font-medium text-sky-700 hover:underline">
						Kembali ke Kelola Kategori
					</Link>
				</div>
			</DashboardLayout>
		);
	}

	return (
		<DashboardLayout>
			<div className="max-w-full">
				<div className="mb-6">
					<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">
						{isEditing ? 'Edit Kategori' : 'Tambah Kategori'}
					</h2>
					<p className="mt-1 max-w-2xl text-sm text-gray-500">
						Manajemen publikasi berita, edukasi bahaya narkoba, dan sosialisasi kampus POLINELA.
					</p>
				</div>

				<form onSubmit={handleSubmit} className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
					<label htmlFor="nama-kategori" className="block text-sm font-semibold text-slate-700">
						Nama Kategori <span className="text-rose-500">*</span>
					</label>
					<input
						id="nama-kategori"
						name="nama_kategori"
						type="text"
						required
						maxLength={50}
						value={namaKategori}
						aria-invalid={Boolean(fieldErrors.nama_kategori)}
						aria-describedby={fieldErrors.nama_kategori ? 'nama-kategori-error' : undefined}
						onChange={(event) => {
							setNamaKategori(event.target.value);
							setFieldErrors((current) => ({ ...current, nama_kategori: undefined }));
						}}
						placeholder="Contoh: Edukasi Narkotika"
						className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-sm text-slate-700 outline-none transition placeholder:text-slate-400 focus:border-sky-500 focus:ring-4 focus:ring-sky-100"
					/>
					{fieldErrors.nama_kategori?.[0] && (
						<p id="nama-kategori-error" role="alert" className="mt-1 text-xs text-rose-600">
							{fieldErrors.nama_kategori[0]}
						</p>
					)}
					<p className="mt-2 text-xs text-slate-500">
						Nama kategori akan tampil sebagai filter utama artikel edukasi bagi pembaca di portal publik SIPANELA.
					</p>

					<div className="mt-6 flex gap-3 rounded-xl border border-slate-200 bg-slate-50 p-4 text-sm">
						<Icon name="info-circle" className="mt-0.5 text-lg text-sky-600" />
						<div>
							<p className="font-semibold text-[#0B3C65]">Catatan Kategori:</p>
							<p className="mt-0.5 max-w-2xl text-xs leading-5 text-slate-500">
								Pastikan nama kategori belum pernah terdaftar sebelumnya agar memudahkan pengelompokan artikel mahasiswa dan kegiatan Satgas P4GN POLINELA.
							</p>
						</div>
					</div>

					<div className="mt-6 flex flex-col-reverse justify-end gap-3 border-t border-slate-200 pt-4 sm:flex-row">
						<Link
							to="/dashboard/kategori"
							className="rounded-xl border border-slate-200 px-5 py-3 text-center text-sm font-medium text-slate-700 transition hover:bg-slate-50"
						>
							Batal
						</Link>
						<button
							type="submit"
							disabled={isSaving}
							className="rounded-xl bg-[#0B3C65] px-5 py-3 text-sm font-semibold text-white transition hover:bg-[#0A2E4D]"
						>
							{isSaving ? 'Menyimpan...' : isEditing ? 'Simpan Perubahan' : 'Simpan Kategori'}
						</button>
					</div>
				</form>
			</div>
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
