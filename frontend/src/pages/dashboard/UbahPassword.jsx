import { useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Icon from '../../components/common/Icon';
import Toast from '../../components/common/Toast';
import { changePassword } from '../../services/authService.js';

export default function UbahPassword() {
	const [values, setValues] = useState({
		currentPassword: '',
		newPassword: '',
		confirmPassword: '',
	});
	const [visible, setVisible] = useState({
		currentPassword: false,
		newPassword: false,
		confirmPassword: false,
	});
	const [toast, setToast] = useState(null);
	const [isSubmitting, setIsSubmitting] = useState(false);

	function showToast(type, title, message) {
		setToast({ type, title, message });
	}

	function updateField(event) {
		const { name, value } = event.target;
		setValues((current) => ({ ...current, [name]: value }));
	}

	function toggleVisibility(field) {
		setVisible((current) => ({ ...current, [field]: !current[field] }));
	}

	async function submitPassword(event) {
		event.preventDefault();

		if (!values.currentPassword || !values.newPassword || !values.confirmPassword) {
			showToast('error', 'Gagal Mengubah Password', 'Semua kolom password wajib diisi.');
			return;
		}

		if (values.newPassword.length < 8) {
			showToast('error', 'Gagal Mengubah Password', 'Password baru minimal 8 karakter.');
			return;
		}

		if (values.newPassword !== values.confirmPassword) {
			showToast('error', 'Gagal Mengubah Password', 'Konfirmasi password baru tidak sama.');
			return;
		}

		setIsSubmitting(true);

		try {
			await changePassword({
				current_password: values.currentPassword,
				password: values.newPassword,
				password_confirmation: values.confirmPassword,
			});

			setValues({ currentPassword: '', newPassword: '', confirmPassword: '' });
			showToast(
				'success',
				'Password Berhasil Diubah',
				'Password akun Anda telah diperbarui.'
			);
		} catch (requestError) {
			const validationErrors = requestError.response?.data?.errors;
			const firstValidationError = validationErrors
				? Object.values(validationErrors).flat()[0]
				: null;

			showToast(
				'error',
				'Gagal Mengubah Password',
				firstValidationError ||
					requestError.response?.data?.message ||
					'Gagal mengubah password. Silakan coba lagi.'
			);
		} finally {
			setIsSubmitting(false);
		}
	}

	function passwordField(field, label, placeholder, autoComplete) {
		return (
			<label className="block text-sm font-semibold text-slate-700" htmlFor={field}>
				{label}
				<div className="mt-2 flex h-11 items-center rounded-lg border border-slate-200 bg-slate-50 px-3 transition focus-within:border-[#0B3C65] focus-within:ring-2 focus-within:ring-blue-100">
					<input
						id={field}
						name={field}
						type={visible[field] ? 'text' : 'password'}
						autoComplete={autoComplete}
						value={values[field]}
						onChange={updateField}
						placeholder={placeholder}
						className="min-w-0 flex-1 bg-transparent text-sm font-normal text-slate-700 outline-none placeholder:text-slate-400"
					/>
					<button
						type="button"
						onClick={() => toggleVisibility(field)}
						className="ml-2 flex h-8 w-8 shrink-0 items-center justify-center text-slate-400 transition hover:text-[#0B3C65]"
						aria-label={visible[field] ? `Sembunyikan ${label.toLowerCase()}` : `Tampilkan ${label.toLowerCase()}`}
					>
						<Icon name={visible[field] ? 'eye-slash-outline' : 'eye-outline'} className="h-4 w-4" />
					</button>
				</div>
			</label>
		);
	}

	return (
		<DashboardLayout>
			<div className="w-full">
				<div className="mb-5">
					<h1 className="text-2xl font-bold tracking-tight text-slate-800">Ubah Password</h1>
					<p className="mt-1 text-xs text-slate-500">
						Masukkan password lama Anda, kemudian buat password baru yang aman.
					</p>
				</div>

				<form
					onSubmit={submitPassword}
					className="rounded-xl border border-slate-200 bg-white shadow-sm"
				>
					<div className="p-5 sm:p-6">
						<h2 className="mb-5 text-base font-bold text-slate-800">Keamanan Akun</h2>
						<div className="space-y-4">
							{passwordField('currentPassword', 'Password Lama', 'Masukkan password lama', 'current-password')}
							{passwordField('newPassword', 'Password Baru', 'Masukkan password baru', 'new-password')}
							{passwordField('confirmPassword', 'Konfirmasi Password Baru', 'Ulangi password baru', 'new-password')}
						</div>

						<p className="mt-2 text-[11px] text-slate-500">
							Minimal 8 karakter dengan kombinasi huruf dan angka.
						</p>

					</div>

					<div className="flex justify-end border-t border-slate-100 px-5 py-4 sm:px-6">
						<button
							type="submit"
							disabled={isSubmitting}
							className="rounded-lg bg-[#0B3C65] px-5 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-[#092d4e] focus:outline-none focus:ring-2 focus:ring-[#0B3C65]/30 disabled:cursor-not-allowed disabled:opacity-60"
						>
							{isSubmitting ? 'Menyimpan...' : 'Simpan Password'}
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