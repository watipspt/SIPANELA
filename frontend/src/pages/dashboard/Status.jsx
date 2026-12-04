import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/common/DashboardLayout';
import Icon from '../../components/common/Icon';
import { getMyLatestReport, getReportEvidenceUrl } from '../../services/reportService.js';

const STATUS_DETAILS = {
	menunggu: {
		label: 'Menunggu',
		className: 'bg-amber-100 text-amber-800',
		description: 'Laporan telah diterima dan menunggu tindak lanjut.',
	},
	diverifikasi: {
		label: 'Diverifikasi',
		className: 'bg-blue-100 text-blue-800',
		description: 'Laporan sedang diverifikasi oleh petugas.',
	},
	investigasi: {
		label: 'Investigasi',
		className: 'bg-amber-100 text-amber-800',
		description: 'Laporan sedang ditangani melalui proses investigasi.',
	},
	selesai: {
		label: 'Selesai',
		className: 'bg-emerald-100 text-emerald-800',
		description: 'Laporan telah selesai ditangani.',
	},
	ditolak: {
		label: 'Ditolak',
		className: 'bg-rose-100 text-rose-800',
		description: 'Laporan ditolak. Hubungi petugas untuk informasi lebih lanjut.',
	},
};

const STATUS_FLOW = [
	{ key: 'menunggu', title: 'Menunggu' },
	{ key: 'diverifikasi', title: 'Diverifikasi' },
	{ key: 'investigasi', title: 'Investigasi' },
	{ key: 'selesai', title: 'Selesai' },
];

function formatDateTime(value) {
	if (!value) return '—';

	return new Intl.DateTimeFormat('id-ID', {
		dateStyle: 'long',
		timeStyle: 'short',
		timeZone: 'Asia/Jakarta',
	}).format(new Date(value));
}

function getStageState(status, stageIndex) {
	if (status === 'ditolak') {
		return stageIndex === 0 ? 'complete' : 'current';
	}

	const currentIndex = STATUS_FLOW.findIndex((stage) => stage.key === status);
	if (currentIndex === -1) return 'upcoming';
	if (stageIndex < currentIndex) return 'complete';
	if (stageIndex === currentIndex) return 'current';
	return 'upcoming';
}

function ReportDetail({ icon, label, value }) {
	return (
		<div className="flex min-w-0 items-center gap-2.5">
			<span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-sky-100 text-sky-700">
				<Icon name={icon} size={17} />
			</span>
			<div className="min-w-0">
				<p className="text-[10px] text-slate-500">{label}</p>
				<p className="truncate text-[11px] font-semibold text-slate-700">{value}</p>
			</div>
		</div>
	);
}

function EvidencePreview({ evidence, index }) {
	const [hasError, setHasError] = useState(false);

	if (hasError) {
		return (
			<p className="rounded-lg bg-rose-50 p-3 text-xs text-rose-700" role="alert">
				Gambar bukti {index + 1} gagal dimuat.
			</p>
		);
	}

	return (
		<img
			crossOrigin="use-credentials"
			src={getReportEvidenceUrl(evidence.id_bukti)}
			alt={`Bukti pendukung ${index + 1}`}
			onError={() => setHasError(true)}
			className="h-auto max-h-70 w-full rounded-lg border border-slate-200 object-contain"
		/>
	);
}

export default function Status() {
	const [report, setReport] = useState(null);
	const [isLoading, setIsLoading] = useState(true);
	const [errorMessage, setErrorMessage] = useState('');

	useEffect(() => {
		let isActive = true;

		getMyLatestReport()
			.then((response) => {
				if (isActive) setReport(response.report);
			})
			.catch((error) => {
				if (isActive) {
					setErrorMessage(error.response?.data?.message || 'Gagal memuat status laporan.');
				}
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, []);

	async function retryLoadReport() {
		setIsLoading(true);
		setErrorMessage('');

		try {
			const response = await getMyLatestReport();
			setReport(response.report);
		} catch (error) {
			setErrorMessage(error.response?.data?.message || 'Gagal memuat status laporan.');
		} finally {
			setIsLoading(false);
		}
	}

	const content = isLoading ? (
		<p className="rounded-xl border border-slate-100 bg-white p-6 text-sm text-slate-600" role="status">
			Memuat status laporan...
		</p>
	) : errorMessage ? (
		<div className="rounded-xl border border-rose-100 bg-white p-6">
			<p className="text-sm text-rose-700" role="alert">{errorMessage}</p>
			<button type="button" onClick={retryLoadReport} className="mt-3 text-sm font-semibold text-[#0B3C65] underline">
				Coba lagi
			</button>
		</div>
	) : !report ? (
		<div className="rounded-xl border border-slate-100 bg-white p-8 text-center shadow-sm">
			<Icon name="file-earmark-text" size={28} className="mx-auto text-slate-400" />
			<h2 className="mt-3 text-lg font-bold text-slate-800">Belum ada laporan</h2>
			<p className="mt-1 text-sm text-slate-500">Laporan yang Anda kirim akan tampil di halaman ini.</p>
		</div>
	) : (
		<ReportStatus report={report} />
	);

	return (
		<DashboardLayout>
			<div className="w-full space-y-5">
				<header>
					<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">Status Laporan</h2>
					<p className="mt-1 text-xs text-slate-500">
						Status yang ditampilkan hanya untuk laporan terbaru milik akun Anda.
					</p>
				</header>
				{content}
			</div>
		</DashboardLayout>
	);
}

function ReportStatus({ report }) {
	const evidence = Array.isArray(report.bukti_pendukung) ? report.bukti_pendukung : [];
	const status = STATUS_DETAILS[report.status] || {
		label: report.status,
		className: 'bg-slate-100 text-slate-700',
		description: 'Status laporan sedang diperbarui.',
	};
	const stages = report.status === 'ditolak'
		? [...STATUS_FLOW.slice(0, 1), { key: 'ditolak', title: 'Ditolak' }]
		: STATUS_FLOW;

	return (
		<>
			<section className="relative overflow-hidden rounded-xl border border-slate-100 bg-white p-5 shadow-sm sm:p-6" aria-labelledby="report-title">
				<div className="pointer-events-none absolute -right-5 -top-4 flex h-30 w-30 items-center justify-center rounded-full bg-blue-50 text-blue-100 sm:-right-4">
					<Icon name="shield-check" size={60} />
				</div>
				<div className="relative">
					<div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
						<div>
							<p className="text-[10px] font-semibold uppercase tracking-wider text-slate-500">
								Laporan #{report.id_laporan} · {report.kategori}
							</p>
							<h1 id="report-title" className="mt-1 text-xl font-bold leading-tight text-slate-800 sm:text-2xl">
								{status.description}
							</h1>
						</div>
						<span className={`inline-flex w-fit items-center gap-1.5 rounded-full px-2.5 py-1 text-[10px] font-semibold ${status.className}`}>
							<span className="h-1.5 w-1.5 rounded-full bg-current" />
							{status.label}
						</span>
					</div>
					<div className="mt-4 grid gap-4 border-t border-blue-100 pt-4 sm:grid-cols-3">
						<ReportDetail icon="calendar3" label="Waktu Masuk" value={formatDateTime(report.tanggal_laporan)} />
						<ReportDetail icon="clock" label="Waktu Kejadian" value={formatDateTime(report.waktu_kejadian)} />
						<ReportDetail icon="geo-alt" label="Lokasi Kejadian" value={`${report.nama_tempat} — ${report.detail_tempat}`} />
					</div>
				</div>
			</section>

			<div className="grid items-start gap-4 lg:grid-cols-[minmax(0,2fr)_minmax(240px,1fr)]">
				<section className="rounded-xl border border-slate-100 bg-white p-4 shadow-sm sm:p-5" aria-labelledby="timeline-title">
					<div className="mb-5 flex items-center gap-2">
						<span className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#0B3C65] text-white">
							<Icon name="activity" size={17} />
						</span>
						<div>
							<h2 id="timeline-title" className="text-sm font-bold text-slate-800">Tahapan Penanganan</h2>
							<p className="text-[9px] text-slate-500">Mengikuti status terbaru yang tercatat untuk laporan ini.</p>
						</div>
					</div>

					<ol className="space-y-0">
						{stages.map((stage, index) => {
							const stageState = getStageState(report.status, index);
							const isComplete = stageState === 'complete';
							const isCurrent = stageState === 'current';
							const markerClass = isComplete
								? 'bg-emerald-600 text-white ring-4 ring-emerald-100'
								: isCurrent
									? 'bg-amber-600 text-white ring-4 ring-amber-100'
									: 'bg-blue-100 text-slate-400 ring-4 ring-white';

							return (
								<li key={stage.key} className="relative flex gap-3 pb-5 last:pb-0 sm:gap-4">
									{index < stages.length - 1 && (
										<span className={`absolute bottom-0 left-2.75 top-6 w-px ${isComplete ? 'bg-emerald-500' : 'bg-blue-100'}`} aria-hidden="true" />
									)}
									<span className={`relative z-10 mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full ${markerClass}`}>
										{isComplete ? <Icon name="check" size={15} /> : isCurrent ? <Icon name="clock" size={14} /> : <span className="h-2 w-2 rounded-full bg-slate-400/50" />}
									</span>
									<div className="min-w-0 flex-1">
										<div className="flex flex-wrap items-center gap-2">
											<h3 className={`text-sm font-bold ${isCurrent ? 'text-slate-800' : isComplete ? 'text-slate-700' : 'text-slate-500'}`}>
												{stage.title}
											</h3>
											{isCurrent && <span className="rounded-full bg-amber-100 px-2 py-0.5 text-[9px] font-semibold text-amber-800">Status Saat Ini</span>}
										</div>
									</div>
								</li>
							);
						})}
					</ol>

					<div className="mt-4 border-t border-slate-100 pt-4">
						<h3 className="text-xs font-semibold text-slate-700">Kronologi laporan</h3>
						<p className="mt-1 whitespace-pre-wrap text-xs leading-relaxed text-slate-600">{report.deskripsi_kejadian}</p>
					</div>
				</section>

				<section className="rounded-xl border border-slate-100 bg-white p-4 shadow-sm sm:p-5" aria-labelledby="evidence-title">
					<h2 id="evidence-title" className="flex items-center gap-1.5 text-sm font-bold text-slate-800">
						<Icon name="image" size={15} className="text-sky-700" />
						Bukti Pendukung
					</h2>
					{evidence.length > 0 ? (
						<div className="mt-3 space-y-3">
							{evidence.map((item, index) => (
								<EvidencePreview key={item.id_bukti} evidence={item} index={index} />
							))}
						</div>
					) : (
						<p className="mt-3 text-xs leading-relaxed text-slate-500">
							Belum ada gambar bukti pendukung untuk laporan ini.
						</p>
					)}
					<p className="mt-3 text-xs font-semibold text-slate-600">
						{report.bukti_pendukung_count ?? evidence.length} berkas
					</p>
				</section>
			</div>
		</>
	);
}
