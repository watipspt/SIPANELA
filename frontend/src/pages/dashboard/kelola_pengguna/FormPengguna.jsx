import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import DashboardLayout from '../../../components/common/DashboardLayout';
import Toast from '../../../components/common/Toast.jsx';
import { createUser, getUserById, updateUser } from '../../../services/userService.js';

const EMPTY_USER = {
	name: '',
	username: '',
	jabatan: '',
	email: '',
	no_hp: '',
	role: 'petugas',
	password: '',
};

export default function FormPengguna({ mode = 'create' }) {
	const { id } = useParams();
	const navigate = useNavigate();
	const isEditing = mode === 'edit';
	const [form, setForm] = useState(EMPTY_USER);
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

		getUserById(id)
			.then((user) => {
				if (!isActive) return;
				setForm({
					name: user.name ?? '',
					username: user.username ?? '',
					jabatan: user.jabatan ?? '',
					email: user.email ?? '',
					no_hp: user.no_hp == null ? '' : String(user.no_hp),
					role: user.role ?? 'petugas',
					password: '',
				});
			})
			.catch((error) => {
				if (isActive) setLoadError(error.response?.data?.message || 'Gagal memuat data pengguna.');
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, [id, isEditing, reloadKey]);

	function updateField(event) {
		const { name, value } = event.target;
		setForm((current) => ({ ...current, [name]: value }));
		setFieldErrors((current) => ({ ...current, [name]: undefined }));
	}

	async function handleSubmit(event) {
		event.preventDefault();
		setFieldErrors({});
		setToast(null);
		setIsSaving(true);

		try {
			const payload = {
				...form,
				jabatan: form.jabatan.trim() || null,
				no_hp: form.no_hp.trim() || null,
			};
			if (isEditing && !payload.password) delete payload.password;

			if (isEditing) {
				await updateUser(id, payload);
			} else {
				await createUser(payload);
			}
			navigate('/dashboard/pengguna', {
				replace: true,
				state: {
					toast: {
						type: 'success',
						title: isEditing ? 'Pengguna diperbarui' : 'Pengguna ditambahkan',
						message: isEditing
							? 'Perubahan akun berhasil disimpan.'
							: 'Akun pengguna berhasil ditambahkan.',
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
					title: 'Pengguna gagal disimpan',
					message: error.response?.data?.message || 'Silakan coba kembali.',
				});
			}
		} finally {
			setIsSaving(false);
		}
	}

	if (isLoading) {
		return (
			<DashboardLayout>
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">Memuat pengguna...</p>
			</DashboardLayout>
		);
	}

	if (loadError) {
		return (
			<DashboardLayout>
				<div className="rounded-xl border border-rose-100 bg-white p-6 shadow-sm">
					<p className="text-sm text-rose-700" role="alert">{loadError}</p>
					<button type="button" onClick={() => setReloadKey((key) => key + 1)} className="mt-3 text-sm font-semibold text-[#0B3C65] underline">
						Coba lagi
					</button>
					<Link to="/dashboard/pengguna" className="mt-4 inline-block text-sm font-medium text-sky-700 hover:underline">
						Kembali ke Kelola Pengguna
					</Link>
				</div>
			</DashboardLayout>
		);
	}

	return (
		<DashboardLayout>
			<div className="max-w-full">
				<div className="mb-5 flex flex-wrap items-start justify-between gap-3">
					<div>
						<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">
							{isEditing ? 'Edit Pengguna' : 'Tambah Pengguna'}
						</h2>
						<p className="mt-1 text-sm text-gray-500">
							{isEditing ? 'Perbarui data akun pengguna.' : 'Buat akun pengguna baru untuk sistem.'}
						</p>
					</div>
				</div>

				<form onSubmit={handleSubmit} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6">

					<div className="grid gap-x-3 gap-y-3 sm:grid-cols-2">
						<label htmlFor="nama-pengguna" className="text-xs font-semibold text-slate-700">
							Nama
							<input
								id="nama-pengguna"
								name="name"
								type="text"
								required
								maxLength={75}
								value={form.name}
								aria-invalid={Boolean(fieldErrors.name)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.name?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.name[0]}</span>}
						</label>
						<label htmlFor="nip-pengguna" className="text-xs font-semibold text-slate-700">
							Username / NPM
							<input
								id="nip-pengguna"
								name="username"
								type="text"
								required
								maxLength={30}
								value={form.username}
								aria-invalid={Boolean(fieldErrors.username)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.username?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.username[0]}</span>}
						</label>
						<label htmlFor="jabatan-pengguna" className="text-xs font-semibold text-slate-700">
							Jabatan
							<input
								id="jabatan-pengguna"
								name="jabatan"
								type="text"
								maxLength={25}
								value={form.jabatan}
								aria-invalid={Boolean(fieldErrors.jabatan)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.jabatan?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.jabatan[0]}</span>}
						</label>
						<label htmlFor="email-pengguna" className="text-xs font-semibold text-slate-700">
							Email
							<input
								id="email-pengguna"
								name="email"
								type="email"
								required
								maxLength={75}
								value={form.email}
								aria-invalid={Boolean(fieldErrors.email)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.email?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.email[0]}</span>}
						</label>
						<label htmlFor="no-hp-pengguna" className="text-xs font-semibold text-slate-700">
							No HP
							<input
								id="no-hp-pengguna"
								name="no_hp"
								type="tel"
								inputMode="numeric"
								pattern="[0-9]{9,13}"
								maxLength={13}
								value={form.no_hp}
								aria-invalid={Boolean(fieldErrors.no_hp)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.no_hp?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.no_hp[0]}</span>}
						</label>
						<label htmlFor="role-pengguna" className="text-xs font-semibold text-slate-700">
							Role
							<select
								id="role-pengguna"
								name="role"
								required
								value={form.role}
								aria-invalid={Boolean(fieldErrors.role)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-normal text-slate-700 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							>
								<option value="superadmin">Superadmin</option>
								<option value="petugas">Petugas</option>
								<option value="pelapor">Pelapor</option>
							</select>
							{fieldErrors.role?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.role[0]}</span>}
						</label>
						<label htmlFor="password-pengguna" className="text-xs font-semibold text-slate-700">
							Password {isEditing ? '(kosongkan jika tidak diubah)' : ''}
							<input
								id="password-pengguna"
								name="password"
								type="password"
								autoComplete="new-password"
								required={!isEditing}
								minLength={8}
								maxLength={255}
								placeholder="Kosongkan jika tidak diubah"
								value={form.password}
								aria-invalid={Boolean(fieldErrors.password)}
								onChange={updateField}
								className="mt-1 block w-full rounded-lg border border-slate-200 px-3 py-2 text-sm font-normal text-slate-700 outline-none transition placeholder:text-slate-400 focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
							/>
							{fieldErrors.password?.[0] && <span role="alert" className="mt-1 block text-xs text-rose-600">{fieldErrors.password[0]}</span>}
						</label>
					</div>

					<div className="mt-4 flex flex-col-reverse justify-end gap-2 border-t border-slate-200 pt-3 sm:flex-row">
						<Link
							to="/dashboard/pengguna"
							className="rounded-lg border border-slate-200 px-5 py-3 text-center text-sm font-medium text-slate-700 transition hover:bg-slate-50"
						>
							Batal
						</Link>
						<button
							type="submit"
							disabled={isSaving}
							className="rounded-lg bg-[#0B3C65] px-5 py-3 text-sm font-semibold text-white transition hover:bg-[#0A2E4D] disabled:cursor-not-allowed disabled:opacity-60"
						>
							{isSaving ? 'Menyimpan...' : isEditing ? 'Simpan Perubahan' : 'Tambah Pengguna'}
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
