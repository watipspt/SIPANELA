import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Icon from '../../../components/common/Icon';
import DashboardLayout from '../../../components/common/DashboardLayout';
import Toast from '../../../components/common/Toast.jsx';
import { useAuth } from '../../../contexts/authContext.js';
import {
	getReportAssignees,
	getReportById,
	getReportEvidenceUrl,
	updateReport,
} from '../../../services/reportService.js';

const reportStatuses = [
	{ value: 'menunggu', label: 'Menunggu' },
	{ value: 'diverifikasi', label: 'Verifikasi' },
	{ value: 'investigasi', label: 'Investigasi' },
	{ value: 'selesai', label: 'Selesai' },
	{ value: 'ditolak', label: 'Ditolak' },
];

const statusDescriptions = {
	menunggu: 'Registrasi aduan baru',
	diverifikasi: 'Uji validitas bukti',
	investigasi: 'Penanganan laporan sedang berlangsung',
	selesai: 'Kasus dituntaskan',
	ditolak: 'Laporan tidak valid',
};

function formatDateTime(value) {
	if (!value) return 'Tidak tersedia';
	return new Intl.DateTimeFormat('id-ID', {
		dateStyle: 'medium',
		timeStyle: 'short',
		timeZone: 'Asia/Jakarta',
	}).format(new Date(value));
}

function ReadOnlyField({ label, value, icon, trailing }) {
	return (
		<div>
			<p className="mb-3 text-sm font-semibold text-[#163B5B]">{label}</p>
			<div className="flex min-h-10 items-center justify-between gap-2 rounded-lg bg-[#EFF5FF] px-3 py-2 text-sm text-slate-700">
				<span className="flex min-w-0 items-center gap-2">
					{icon && <Icon name={icon} className="shrink-0 text-slate-500" />}
					<span className="truncate">{value || 'Tidak tersedia'}</span>
				</span>
				{trailing && (
					<span className="shrink-0 rounded bg-white px-2 py-1 text-[10px] text-slate-500">
						{trailing}
					</span>
				)}
			</div>
		</div>
	);
}

function FormSectionTitle({ icon, title, description }) {
	return (
		<div className="mb-4 flex items-start justify-between gap-3 border-b border-slate-100 pb-3">
			<div className="flex min-w-0 items-center gap-2">
				<span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-md bg-[#EFF5FF] text-[#0B3C65]">
					<Icon name={icon} />
				</span>
				<div>
					<h3 className="text-lg font-bold text-[#163B5B]">{title}</h3>
					{description && <p className="mt-0.5 text-xs text-slate-500">{description}</p>}
				</div>
			</div>
		</div>
	);
}

export default function DetailLaporanMasuk() {
	const { ticketId } = useParams();
	const navigate = useNavigate();
	const { user } = useAuth();
	const isSuperAdmin = user?.role === 'superadmin';
	const [report, setReport] = useState(null);
	const [status, setStatus] = useState('menunggu');
	const [petugas, setPetugas] = useState('');
	const [assignees, setAssignees] = useState([]);
	const [detail, setDetail] = useState('');
	const [hasilAkhir, setHasilAkhir] = useState('');
	const reportKey = `${ticketId}:${isSuperAdmin}`;
	const [loadedReportKey, setLoadedReportKey] = useState(null);
	const isLoading = loadedReportKey !== reportKey;
	const [isSaving, setIsSaving] = useState(false);
	const [errorMessage, setErrorMessage] = useState('');
	const [toast, setToast] = useState(null);

	useEffect(() => {
		let isActive = true;

		Promise.all([
			getReportById(ticketId),
			isSuperAdmin ? getReportAssignees() : Promise.resolve([]),
		])
			.then(([foundReport, users]) => {
				if (!isActive) return;
				setReport(foundReport);
				setErrorMessage('');
				setStatus(foundReport.status ?? 'menunggu');
				setPetugas(foundReport.id_petugas ? String(foundReport.id_petugas) : '');
				setAssignees(users);
				setDetail(foundReport.detail ?? '');
				setHasilAkhir(foundReport.hasilAkhir ?? '');
			})
			.catch((error) => {
				if (isActive) {
					setReport(null);
					setErrorMessage(error.response?.data?.message || 'Detail laporan gagal dimuat.');
				}
			})
			.finally(() => {
				if (isActive) setLoadedReportKey(reportKey);
			});

		return () => {
			isActive = false;
		};
	}, [isSuperAdmin, reportKey, ticketId]);

	const handleSubmit = async (event) => {
		event.preventDefault();
		const updates = {
			status,
			catatan_penanganan: detail,
			hasil_akhir: hasilAkhir,
		};
		if (isSuperAdmin) {
			updates.id_petugas = petugas || null;
		}

		setIsSaving(true);
		setErrorMessage('');
		setToast(null);
		try {
			await updateReport(report.id_laporan, updates);
			navigate('/dashboard/laporan', {
				replace: true,
				state: {
					toast: {
						type: 'success',
						title: 'Laporan diperbarui',
						message: 'Perubahan laporan berhasil disimpan.',
					},
				},
			});
		} catch (error) {
			setToast({
				type: 'error',
				title: 'Gagal menyimpan laporan',
				message: error.response?.data?.message || 'Silakan coba kembali.',
			});
		} finally {
			setIsSaving(false);
		}
	};

	return (
		<DashboardLayout>
			{isLoading ? (
				<p className="text-sm text-slate-500">Memuat detail laporan...</p>
			) : !report ? (
				<div>
					<p role="alert" className="mb-4 text-sm text-rose-600">
						{errorMessage || 'Laporan tidak ditemukan.'}
					</p>
					<button
						type="button"
						onClick={() => navigate('/dashboard/laporan')}
						className="rounded-lg bg-[#0B3C65] px-4 py-2 text-xs font-semibold text-white"
					>
						Kembali ke Laporan Masuk
					</button>
				</div>
			) : (
			<>
			<header className="mb-5">
				<button
					type="button"
					onClick={() => navigate('/dashboard/laporan')}
					className="mb-3 inline-flex items-center gap-2 text-xs font-semibold text-[#0B3C65] hover:underline"
				>
					<Icon name="arrow-left-outline" />
					Kembali ke Laporan Masuk
				</button>
				<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">
					Edit Data Laporan Masuk
				</h2>
				<p className="mt-1 max-w-2xl text-xs leading-relaxed text-slate-500">
					Perbarui dan sesuaikan rincian informasi laporan dugaan tindak penyalahgunaan atau
					peredaran di lingkungan kampus POLINELA.
				</p>
			</header>
			<form onSubmit={handleSubmit} className="w-full">
			<div className="grid items-start gap-4 lg:grid-cols-[minmax(0,1.55fr)_minmax(280px,1fr)]">
				<section className="rounded-xl border-t-2 min-w-0 border-[#0B3C65] bg-white p-6 shadow-sm">
					<FormSectionTitle
						icon="clipboard2-check"
						title="Informasi Utama Laporan"
						description="Detail kronologi dan identitas pelapor terverifikasi"
					/>

					<div className="space-y-3">
						<ReadOnlyField label="ID Tiket Aduan" value={report.idTiket} icon="lock-keyhole" trailing="Terkunci" />
						<div className="grid gap-3 sm:grid-cols-2">
							<ReadOnlyField label="Pelapor" value={report.pelapor} />
							<ReadOnlyField label="Nomor Pelapor" value={report.no_hp} />
						</div>
						<div className="rounded-lg bg-[#EFF5FF] px-3 py-2 text-[12px] leading-relaxed flex items-center text-slate-500 mb-5">
							<Icon name="shield-check" className="mr-1.5 w-5 h-5 text-[#0B698B]" />
							Kerahasiaan data pelapor dilindungi dan undang-undang perlindungan saksi/pelapor internal POLINELA.
						</div>

						<div className="grid gap-3 sm:grid-cols-2">
							<ReadOnlyField label="Kategori Dugaan Kasus" value={report.kategori} />
							<ReadOnlyField label="Waktu Pelaporan Masuk" value={formatDateTime(report.waktu)} icon="clock" />
						</div>

						<ReadOnlyField label="Lokasi Kejadian (Area Kampus)" value={report.lokasi} icon="geo-alt" />

						<ReadOnlyField label="Detail Kronologi Aduan" value={report.deskripsi_kejadian}/>

						<label className="block">
							<span className="mb-1.5 block text-sm font-semibold text-[#163B5B]">
								Catatan Penanganan
							</span>
							<textarea
								value={detail}
								onChange={(event) => setDetail(event.target.value)}
								rows={7}
								placeholder="Tuliskan catatan penanganan laporan..."
								className="w-full resize-y rounded-lg border border-slate-200 px-3 py-2.5 text-sm leading-relaxed text-slate-700 outline-none placeholder:text-slate-400 focus:border-sky-400"
							/>
						</label>
					</div>
				</section>

				<div className="min-w-0 space-y-4">
					<section className="rounded-xl bg-white shadow-sm p-6">
						<FormSectionTitle
							icon="arrow-right-outline"
							title="Status Penanganan Laporan"
							description="Tahapan alur resolusi dan penugasan tim investigasi"
						/>

						<fieldset>
							<legend className="mb-2 text-sm font-semibold text-[#163B5B]">
								Ubah Status Tiket
							</legend>
							<div className="grid grid-cols-2 gap-2">
								{reportStatuses.map((reportStatus) => (
									<label
										key={reportStatus.value}
										className={`flex cursor-pointer items-center gap-2 rounded-lg border p-2.5 text-sm ${
											status === reportStatus.value
												? 'border-sky-200 bg-[#EFF5FF] text-[#163B5B]'
												: 'border-transparent bg-white text-slate-600'
										}`}
									>
										<input
											type="radio"
											name="report-status"
											value={reportStatus.value}
											checked={status === reportStatus.value}
											onChange={() => setStatus(reportStatus.value)}
											className="mt-0.5 accent-[#0B3C65]"
										/>
										<span>
											<span className="block font-semibold">{reportStatus.label}</span>
											<span className="mt-0.5 block text-slate-500 text-[10px]">
												{statusDescriptions[reportStatus.value]}
											</span>
										</span>
									</label>
								))}
							</div>
						</fieldset>

						{isSuperAdmin ? (
							<label className="mt-4 block">
								<span className="mb-1.5 block text-sm font-semibold text-[#163B5B]">
									Petugas yang Ditugaskan
								</span>
								<select
									value={petugas}
									onChange={(event) => setPetugas(event.target.value)}
									className="w-full rounded-lg border border-slate-200 bg-white px-3 py-2.5 text-sm text-slate-700 outline-none focus:border-sky-400"
								>
									<option value="">-- Belum ditugaskan --</option>
									{assignees.map((assignee) => (
										<option key={assignee.id_users} value={assignee.id_users}>
											{assignee.name}
										</option>
									))}
								</select>
							</label>
						) : (
							<ReadOnlyField label="Petugas yang Ditugaskan" value={report.petugas} />
						)}

						<label className="mt-4 block">
							<span className="mb-1.5 block text-sm font-semibold text-[#163B5B]">
								Hasil Akhir (Berita Acara)
							</span>
							<textarea
								value={hasilAkhir}
								onChange={(event) => setHasilAkhir(event.target.value)}
								rows={4}
								placeholder="Tuliskan hasil penanganan laporan..."
								className="w-full resize-y rounded-lg border border-slate-200 px-3 py-2.5 text-sm leading-relaxed text-slate-700 outline-none placeholder:text-slate-400 focus:border-sky-400"
							/>
						</label>
					</section>

					<section className="rounded-xl bg-white shadow-sm p-6">
						<FormSectionTitle
							icon="image"
							title="Lampiran Bukti Foto"
							description="Dokumentasi visual kejadian terunggah"
						/>
						{report.bukti_pendukung?.length ? (
							<div className="grid gap-3 sm:grid-cols-2">
								{report.bukti_pendukung.map((evidence, index) => (
									<img
										key={evidence.id_bukti}
										crossOrigin="use-credentials"
										src={getReportEvidenceUrl(evidence.id_bukti)}
										alt={`Bukti laporan ${index + 1}`}
										className="max-h-72 w-full rounded-lg border border-slate-100 bg-slate-50 object-contain"
									/>
								))}
							</div>
						) : (
							<p className="text-sm text-slate-500">Tidak ada lampiran bukti untuk laporan ini.</p>
						)}
					</section>
				</div>
			</div>

			<footer className="mt-5 flex flex-wrap justify-end gap-2">
				<button
					type="button"
					onClick={() => navigate('/dashboard/laporan')}
					className="rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50"
				>
					Batal
				</button>
				<button
					type="submit"
					disabled={isSaving}
					className="flex items-center rounded-lg bg-[#0B3C65] px-5 py-3 text-sm font-semibold text-white shadow-sm hover:bg-[#082F50] disabled:cursor-not-allowed disabled:opacity-60"
				>
					<Icon name="file-check" className="mr-1.5" />
					{isSaving ? 'Menyimpan...' : 'Simpan Perubahan'}
				</button>
			</footer>
			</form>
		</>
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
