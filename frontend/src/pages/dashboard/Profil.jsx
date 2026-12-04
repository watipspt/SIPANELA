import { useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Icon from '../../components/common/Icon';
import Toast from '../../components/common/Toast.jsx';
import { useAuth } from '../../contexts/authContext.js';

function profileFromUser(user) {
	return {
		nama: user?.name ?? '',
		username: user?.username ?? '',
		jabatan: user?.jabatan ?? '',
		email: user?.email ?? '',
		whatsapp: user?.no_hp ?? '',
		kontakDarurat: '',
		deskripsi: '',
	};
}

function Toggle({ label, description, checked, onChange }) {
	return (
		<div className="flex items-center justify-between gap-4 border-t border-slate-100 py-3">
			<div>
				<p className="text-xs font-semibold text-slate-700">{label}</p>
				<p className="mt-0.5 text-[10px] leading-4 text-slate-500">{description}</p>
			</div>
			<button
				type="button"
				role="switch"
				aria-checked={checked}
				aria-label={label}
				onClick={() => onChange(!checked)}
				className={`relative h-5 w-9 shrink-0 rounded-full transition-colors ${checked ? 'bg-[#0B3C65]' : 'bg-slate-500'}`}
			>
				<span className={`absolute top-0.5 h-4 w-4 rounded-full bg-white transition-transform ${checked ? 'translate-x-0' : '-translate-x-4'}`} />
			</button>
		</div>
	);
}

export default function Profil() {
	const { user } = useAuth();
	const [profile, setProfile] = useState(() => profileFromUser(user));
	const [smsEnabled, setSmsEnabled] = useState(false);
	const [twoFactorEnabled, setTwoFactorEnabled] = useState(false);
	const [toast, setToast] = useState(null);
	const displayName = profile.nama || profile.username || 'Pengguna';
	const initials = displayName
		.trim()
		.split(/\s+/)
		.filter(Boolean)
		.slice(0, 2)
		.map((part) => part[0])
		.join('')
		.toUpperCase();
	const roleLabels = {
		superadmin: 'Superadmin',
		petugas: 'Petugas',
		pelapor: 'Pelapor',
	};
	const roleLabel = roleLabels[user?.role] || user?.role || 'Tidak diketahui';

	function updateField(event) {
		const { name, value } = event.target;
		setProfile((current) => ({ ...current, [name]: value }));
		setToast(null);
	}

	function saveChanges(event) {
		event.preventDefault();
		setToast({
			type: 'success',
			title: 'Profil diperbarui',
			message: 'Perubahan profil tersimpan pada sesi ini.',
		});
	}

	function inputField(label, name, type = 'text') {
		return (
			<label className="block min-w-0 text-[11px] font-medium text-slate-500">
				{label}
				<input
					type={type}
					name={name}
					value={profile[name]}
					onChange={updateField}
					disabled
					className="mt-1 block w-full rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-xs text-slate-700 outline-none transition focus:border-[#0B3C65] focus:ring-2 focus:ring-blue-100"
				/>
			</label>
		);
	}

	return (
		<DashboardLayout>
			<div className="space-y-5">
					<div className="mb-5">
						<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">Profil Akun</h2>
						<p className="mt-1 text-xs text-slate-500">Kelola identitas akun Anda.</p>
					</div>

				<section className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:px-5">
					<div className="relative flex h-14 w-14 shrink-0 items-center justify-center rounded-full bg-linear-to-br from-sky-700 to-[#0B3C65] text-lg font-bold text-white shadow-sm">
						{initials}
					</div>
					<div className="min-w-0">
						<div className="flex flex-wrap items-center gap-2">
							<h3 className="text-base font-bold text-slate-800">{displayName}</h3>
							<span className="inline-flex items-center rounded-full border border-blue-200 bg-blue-50 px-2 py-0.5 text-[10px] font-semibold text-blue-700">
								{roleLabel}
							</span>
						</div>
						<p className="mt-0.5 text-xs font-medium text-slate-600">
							{profile.jabatan || 'Jabatan belum diisi'}
						</p>
						<p className="mt-1 inline-block rounded bg-slate-100 px-1.5 py-0.5 text-[10px] font-semibold text-slate-500">
							{profile.jabatan == "dosen" ? "NIP" : "NPM"}: {profile.username || 'Tidak tersedia'}
						</p>
					</div>
				</section>

				<div className="grid items-start gap-4 xl:grid-cols-[minmax(0,1fr)_300px]">
					<form id="profile-form" onSubmit={saveChanges} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6">
						<div className="border-b border-slate-100 pb-3">
							<h3 className="text-sm font-bold text-slate-800">Informasi Identitas</h3>
							<p className="text-[10px] text-slate-500">Perbarui informasi personal Anda.</p>
						</div>

						<div className="mt-4 grid gap-4 sm:grid-cols-2">
							{inputField('Nama Lengkap', 'nama')}
							{inputField('Username / NPM', 'username')}
							{inputField('Jabatan', 'jabatan')}
							{inputField('Alamat Email', 'email', 'email')}
							{inputField('Nomor WhatsApp', 'whatsapp', 'tel')}
						</div>

					</form>

					<aside className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
						<h3 className="border-b border-slate-100 pb-3 text-xs font-bold text-slate-800">
							Hak Akses &amp; Otoritas Sistem
						</h3>
						<div className="py-3">
							<p className="mb-1.5 text-[10px] font-semibold text-slate-600">Peran Akses Sistem SIPANELA</p>
							<div className="flex items-center justify-between rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-2">
								<span className="text-[10px] font-semibold text-[#0B3C65]">{roleLabel}</span>
							</div>
						</div>

						<div className="border-t border-slate-100 py-3">
							<p className="mb-1.5 text-[10px] font-semibold text-slate-600">Hak Akses Akun</p>
							<div className="rounded-lg border border-slate-200 bg-slate-50 p-2.5">
								<p className="flex items-center gap-1 text-[10px] font-semibold leading-4 text-emerald-700">
									<Icon name="shield-check" className="shrink-0" />
									Akses mengikuti peran {roleLabel}
								</p>
								<p className="mt-1 text-[9px] leading-4 text-slate-500">
									Menu dan data yang tersedia disesuaikan dengan hak akses akun Anda.
								</p>
							</div>
						</div>

						<Toggle
							label="Peringatan Kritis SMS / WA"
							description="Notifikasi siaga real-time laporan darurat masuk"
							checked={smsEnabled}
							onChange={setSmsEnabled}
						/>
						<Toggle
							label="Autentikasi 2 Faktor (2FA)"
							description="Google Authenticator / Token Kampus Polinela"
							checked={twoFactorEnabled}
							onChange={setTwoFactorEnabled}
						/>
					</aside>
				</div>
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
