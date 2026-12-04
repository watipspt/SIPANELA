import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../components/common/DashboardLayout';
import Icon from '../../components/common/Icon';
import { useAuth } from '../../contexts/authContext.js';
import { getMyLatestReport } from '../../services/reportService.js';
import { getSatisfactionSurveys } from '../../services/surveyService.js';
import {
	getDashboardReports,
	getDashboardAssignees,
	buildDashboardData,
	DASHBOARD_PERIODS,
} from '../../services/dashboardService.js';

const emptyReportStats = [
	{
		label: 'TOTAL ADUAN',
		value: 0,
		icon: 'clipboard-list',
		iconClass: 'bg-[#EAF1FF] text-[#315EAF]',
		note: 'Laporan terakhir akun ini',
		noteClass: 'text-[#315EAF]',
	},
	{
		label: 'DALAM PROSES',
		value: 0,
		icon: 'clock',
		iconClass: 'bg-[#FFF6E8] text-[#D08A16]',
		note: 'Tahap investigasi',
		noteClass: 'text-[#CB7C13]',
	},
	{
		label: 'LAPORAN SELESAI',
		value: 0,
		icon: 'circle-check-outline',
		iconClass: 'bg-[#EAF9F2] text-[#22A96B]',
		note: 'Tuntas Ditangani',
		noteClass: 'text-[#1C9B61]',
	},
	{
		label: 'SURVEY LAYANAN',
		value: 0,
		icon: 'verified-badge',
		iconClass: 'bg-[#EEF0FF] text-[#5C75D8]',
		note: 'Menunggu Ulasan',
		noteClass: 'text-[#536EC8]',
	},
];

const reportingSteps = [
	{
		number: '1',
		title: 'Penerimaan Aduan',
		description: 'Data masuk secara otomatis terenkripsi dan nomor tiket dibuat.',
		color: 'bg-[#28589A]',
	},
	{
		number: '2',
		title: 'Verifikasi Berkas',
		description: 'Validasi bukti awal dan telaah kelengkapan.',
		color: 'bg-[#28589A]',
	},
	{
		number: '3',
		title: 'Investigasi / Asesmen',
		description: 'Pemeriksaan lapangan dan koordinasi tim.',
		color: 'bg-[#D58A24]',
	},
	{
		number: '4',
		title: 'Tindakan / Selesai',
		description: 'Rekomendasi tindak lanjut dan resolusi resmi.',
		color: 'bg-[#168D63]',
	},
];

function Dashboard() {
	const { user } = useAuth();
	const [reportStats, setReportStats] = useState(emptyReportStats);
	const [dashboardError, setDashboardError] = useState('');
	const [reloadKey, setReloadKey] = useState(0);
	const [latestReport, setLatestReport] = useState(null);
	const [isLoadingReporterData, setIsLoadingReporterData] = useState(false);
	const [activeTab, setActiveTab] = useState('Mingguan');
	const [data, setData] = useState({ cards: { masuk: 0, selesai: 0, total: 0 }, chart: [] });
	const [isLoadingStaffData, setIsLoadingStaffData] = useState(false);
	const [staffDashboardError, setStaffDashboardError] = useState('');
	const [assignees, setAssignees] = useState([]);

	useEffect(() => {
		let isActive = true;

		async function loadStaffDashboard() {
			if (!['superadmin', 'petugas'].includes(user?.role)) return;

			setIsLoadingStaffData(true);
			setStaffDashboardError('');

			try {
				const requests = [getDashboardReports()];
				if (user.role === 'superadmin') requests.push(getDashboardAssignees());
				const [reports, users = []] = await Promise.all(requests);
				if (!isActive) return;

				setData(buildDashboardData(reports, activeTab));
				setAssignees(users);
			} catch (error) {
				if (isActive) {
					setStaffDashboardError(error.response?.data?.message || 'Gagal memuat data dashboard.');
					setData({ cards: { masuk: 0, selesai: 0, total: 0 }, chart: [] });
				}
			} finally {
				if (isActive) setIsLoadingStaffData(false);
			}
		}

		loadStaffDashboard();

		return () => {
			isActive = false;
		};
	}, [activeTab, reloadKey, user?.role]);

	useEffect(() => {
		let isActive = true;

		async function loadDashboardData() {
			setDashboardError('');

			if (user?.role !== 'pelapor') {
				return;
			}

			setIsLoadingReporterData(true);

			try {
				const [reportResponse, surveys] = await Promise.all([
					getMyLatestReport(),
					getSatisfactionSurveys(),
				]);

				if (!isActive) return;

				const summary = reportResponse.summary || {};
				const waitingSurveys = surveys.filter((survey) => survey.sudahDiisi === false).length;
				const latest = reportResponse.report || null;

				setLatestReport(latest);

				setReportStats([
					{ ...emptyReportStats[0], value: summary.total ?? 0 },
					{ ...emptyReportStats[1], value: summary.in_process ?? 0 },
					{ ...emptyReportStats[2], value: summary.completed ?? 0 },
					{ ...emptyReportStats[3], value: waitingSurveys },
				]);
			} catch (error) {
				if (isActive) {
					setDashboardError(error.response?.data?.message || 'Gagal memuat data dashboard.');
					setLatestReport(null);
					setReportStats(emptyReportStats);
				}
			} finally {
				if (isActive) setIsLoadingReporterData(false);
			}
		}

		loadDashboardData();

		return () => {
			isActive = false;
		};
	}, [reloadKey, user?.role]);

	const chartPeak = Math.max(1, ...data.chart.map((entry) => Math.max(entry.masuk, entry.selesai)));
	const chartGridLines = [chartPeak, Math.ceil(chartPeak / 2), 0];

	return (
		<DashboardLayout>

			{(user?.role == 'superadmin' || user?.role == 'petugas') && (
				<>
					<section className="relative min-h-49 overflow-hidden rounded-[11px] bg-[#0B3C65] px-6 py-7 mb-5 text-white sm:px-7">
						<div className="absolute -right-16 -top-24 h-72 w-72 rounded-full border-60 border-[#BFD4F1]/10" />
						<div className="absolute bottom-32.5 right-[15%] h-72 w-72 rounded-full border-52 border-[#D3E1F5]/10" />

						<div className="relative z-10 max-w-140">
							<h1 className="text-[23px] font-extrabold leading-tight sm:text-[24px]">Selamat Datang di SIPANELA</h1>
							<p className="mt-2 max-w-full text-sm leading-[1.75] text-[#E6EEF8]">
								Kelola dan verifikasi seluruh laporan masuk secara menyeluruh, koordinasikan tindak lanjut penanganan penyalahgunaan zat/obat terlarang, serta kendalikan sistem demi mewujudkan lingkungan kampus bersih narkoba.
							</p>
						</div>
					</section>
					<div className="flex flex-col md:flex-row md:items-center justify-end mb-8 gap-4">
						{/* Timeframe Selector Pill */}
						<div className="bg-white p-1 rounded-xl border border-gray-200 shadow-xs flex items-center space-x-1 self-start md:self-auto">
							{DASHBOARD_PERIODS.map((tab) => (
								<button
									key={tab}
									onClick={() => setActiveTab(tab)}
									disabled={isLoadingStaffData}
									className={`px-5 py-2 rounded-lg text-sm font-semibold transition-all disabled:cursor-not-allowed disabled:opacity-60 ${activeTab === tab ? 'bg-[#0B3C65] text-white' : 'bg-transparent text-gray-600 hover:bg-gray-50'
										}`}
								>
									{tab}
								</button>
							))}
						</div>
					</div>

					{staffDashboardError && (
						<div className="mb-6 flex items-center justify-between rounded-xl border border-rose-100 bg-white p-4" role="alert">
							<p className="text-sm text-rose-700">{staffDashboardError}</p>
							<button type="button" onClick={() => setReloadKey((key) => key + 1)} className="ml-4 text-sm font-semibold text-[#0B3C65] underline">
								Coba lagi
							</button>
						</div>
					)}

					{isLoadingStaffData ? (
						<p className="mb-8 rounded-xl bg-white p-5 text-sm text-slate-600" role="status">Memuat statistik laporan...</p>
					) : (
					<>
					{/* Metric Cards Grid */}
					<div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
						{/* Card 1 */}
						<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
							<div className="flex justify-between items-start">
								<span className="text-xs font-bold text-gray-400 tracking-wider">TOTAL LAPORAN MASUK</span>
								<div className="w-8 h-8 rounded-full bg-blue-50 flex items-center justify-center text-blue-600">
									<Icon name="box-arrow-in-down" />
								</div>
							</div>
							<div className="mt-6">
								<span className="text-4xl font-semibold text-[#0B3C65]">{data.cards.masuk}</span>
							</div>
						</div>

						{/* Card 2 */}
						<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
							<div className="flex justify-between items-start">
								<span className="text-xs font-bold text-gray-400 tracking-wider">TOTAL LAPORAN SELESAI</span>
								<div className="w-8 h-8 rounded-full bg-emerald-50 flex items-center justify-center text-emerald-600">
									<Icon name="check-circle-fill" />
								</div>
							</div>
							<div className="mt-6">
								<span className="text-4xl font-semibold text-[#0B3C65]">{data.cards.selesai}</span>
							</div>
						</div>

						{/* Card 3 */}
						<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs relative overflow-hidden flex flex-col justify-between">
							<div className="flex justify-between items-start">
								<span className="text-xs font-bold text-gray-400 tracking-wider">TOTAL KESELURUHAN LAPORAN</span>
								<div className="w-8 h-8 rounded-full bg-amber-50 flex items-center justify-center text-amber-600">
									<Icon name="exclamation-triangle-fill" />
								</div>
							</div>
							<div className="mt-6">
								<span className="text-4xl font-semibold text-[#0B3C65]">{data.cards.total}</span>
							</div>
						</div>
					</div>

					{/* Tren Perbandingan Mingguan Section */}
					<div className="bg-white rounded-2xl p-6 border border-gray-100 shadow-xs">
						<div className="flex flex-col sm:flex-row sm:items-center justify-between mb-8 gap-4">
							<div>
								<h3 className="font-bold text-[#0B3C65] text-lg">Tren Laporan {activeTab}</h3>
								<p className="text-xs text-gray-400 mt-0.5">Perbandingan laporan yang masih ditangani dengan laporan selesai pada periode ini.</p>
							</div>

							{/* Legend */}
							<div className="flex items-center space-x-6 text-xs font-medium text-gray-600">
								<div className="flex items-center space-x-2">
									<span className="w-3 h-3 rounded bg-[#0B3C65]"></span>
									<span>Laporan Selesai</span>
								</div>
								<div className="flex items-center space-x-2">
									<span className="w-3 h-3 rounded bg-gray-300"></span>
									<span>Laporan Masuk</span>
								</div>
							</div>
						</div>

						{/* Chart Area */}
						<div className="relative pt-6 pb-2">
							{/* Horizontal grid lines */}
							<div className="absolute inset-x-0 top-6 bottom-10 flex flex-col justify-between pointer-events-none">
								{chartGridLines.slice(0, 2).map((value) => (
									<div key={value} className="border-b border-dashed border-gray-100 w-full relative">
										<span className="absolute -top-3 right-0 text-[10px] text-gray-300 font-semibold">{value}</span>
									</div>
								))}
							</div>

							{/* Bars container */}
							<div className="flex justify-between items-end h-48 px-8 relative z-10">
								{data.chart.map((item, idx) => (
									<div key={idx} className="flex flex-col items-center flex-1 h-full justify-end group">
										<div className="flex items-end justify-center space-x-1.5 w-full h-full">
											{item.masuk > 0 && (
												<div
													className="w-3.5 bg-gray-300 rounded-t-md transition-all duration-300 group-hover:bg-gray-400"
													style={{ height: `${Math.max((item.masuk / chartPeak) * 100, 4)}%` }}
													title={`Laporan Masuk: ${item.masuk}`}
												></div>
											)}
											{item.selesai > 0 && (
												<div
													className="w-3.5 bg-[#0B3C65] rounded-t-md transition-all duration-300 group-hover:bg-blue-900"
													style={{ height: `${Math.max((item.selesai / chartPeak) * 100, 4)}%` }}
													title={`Laporan Selesai: ${item.selesai}`}
												></div>
											)}
										</div>
										<span className="text-xs font-semibold text-gray-400 mt-3">{item.label}</span>
									</div>
								))}
							</div>

							{/* Bottom Baseline */}
							<div className="border-t border-gray-200 mt-2 flex justify-between items-center pt-2">
								<span className="text-[10px] text-transparent">0</span>
								<span className="text-[10px] text-gray-400 font-semibold">0</span>
							</div>
						</div>
					</div>
					</>
					)}
				</>
			)}

			{user?.role == 'pelapor' && (
				<div className="w-full text-[#17314D]">
					<section className="relative min-h-49 overflow-hidden rounded-[11px] bg-[#0B3C65] px-6 py-7 text-white sm:px-7">
						<div className="absolute -right-16 -top-24 h-72 w-72 rounded-full border-60 border-[#BFD4F1]/10" />
						<div className="absolute bottom-32.5 right-[15%] h-72 w-72 rounded-full border-52 border-[#D3E1F5]/10" />

						<div className="relative z-10 max-w-140">
							<h1 className="text-[23px] font-extrabold leading-tight sm:text-[24px]">Selamat Datang di SIPANELA</h1>
							<p className="mt-2 max-w-full text-sm leading-[1.75] text-[#E6EEF8]">
								Pantau status laporan secara berkala, sampaikan informasi terduga
								penyalahgunaan zat/obat terlarang, serta bantu wujudkan lingkungan kampus
								bersih narkoba tanpa ragu.
							</p>
							<Link
								to="/lapor"
								className="mt-4 inline-flex h-9.75 items-center rounded-lg bg-white px-4 text-[12px] font-bold text-[#173E78] shadow-sm"
							>
								<Icon name="plus-lg" className="mr-2 text-sm" />
								Buat Laporan Baru
							</Link>
						</div>
					</section>

					{dashboardError && (
						<div className="mt-6 flex items-center justify-between rounded-[9px] border border-rose-100 bg-white px-4 py-3" role="alert">
							<p className="text-xs text-rose-700">{dashboardError}</p>
							<button
								type="button"
								onClick={() => setReloadKey((key) => key + 1)}
								className="ml-4 text-xs font-bold text-[#173E78] underline"
							>
								Coba lagi
							</button>
						</div>
					)}

					<section className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
						{reportStats.map((stat) => (
							<div key={stat.label} className="min-h-26.75 rounded-[9px] border border-[#EDF1F4] bg-white p-6 shadow-[0_2px_6px_rgba(40,67,96,0.04)]">
								<div className="flex items-start justify-between">
									<span className="text-[12px] font-bold tracking-[0.08em] text-[#8793A2]">{stat.label}</span>
									<span className={`grid h-8 w-8 place-items-center rounded-full ${stat.iconClass}`}>
										<Icon name={stat.icon} className="text-[13px]" />
									</span>
								</div>
								<div className="mt-2 text-[26px] font-extrabold leading-none text-[#17314D]">{stat.value}</div>
								<p className={`mt-2 text-[12px] font-semibold ${stat.noteClass}`}>
									{stat.label === 'TOTAL ADUAN' && <span className="mr-1.5 inline-block h-1.5 w-1.5 rounded-full bg-[#315EAF]" />}
									{isLoadingReporterData
										? 'Memuat data akun...'
										: stat.label === 'DALAM PROSES' && latestReport
											? `Tahap ${latestReport.status}`
											: stat.label === 'TOTAL ADUAN' && latestReport
												? `Laporan terakhir #${latestReport.id_laporan}`
												: stat.note}
								</p>
							</div>
						))}
					</section>

					<section className="mt-6 grid grid-cols-1 gap-4 lg:grid-cols-[minmax(0,1fr)_217px]">
						<div className="rounded-[9px] border border-[#EDF1F4] bg-white p-6 shadow-[0_2px_6px_rgba(40,67,96,0.04)]">
							<h2 className="text-lg font-extrabold text-[#17314D]">Alur Penanganan Aduan Satgas P4GN POLINELA</h2>
							<p className="mt-1 text-xs leading-relaxed text-[#7E8A97]">
								Setiap laporan diklarifikasi secara objektif dan mengikuti alur protokol penanganan pelapor.
							</p>
							<div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2 xl:grid-cols-4">
								{reportingSteps.map((step) => (
									<div key={step.number} className="rounded-lg border border-[#EDF1F4] px-3.5 py-3">
										<span className={`grid h-8 w-8 place-items-center rounded-[7px] text-[14px] font-extrabold text-white ${step.color}`}>{step.number}</span>
										<h3 className="mt-3 text-[14px]] font-extrabold leading-[1.35] text-[#17314D]">{step.title}</h3>
										<p className="mt-1.5 text-[12px] leading-[1.55] text-[#7E8A97]">{step.description}</p>
									</div>
								))}
							</div>
						</div>

						<aside className="rounded-[9px] border border-[#EDF1F4] bg-white p-6 shadow-[0_2px_6px_rgba(40,67,96,0.04)]">
							<div className="mb-4 flex items-start">
								<span className="mr-3 mt-0.5 grid h-7.75 w-7.75 shrink-0 place-items-center rounded-full bg-[#FFF0F2] text-[#EC6575]">
									<Icon name="telephone" className="text-[12px]" />
								</span>
								<div>
									<h2 className="text-[14px] font-extrabold leading-tight text-[#17314D]">Kontak Layanan Satgas</h2>
									<p className="mt-1 text-[12px] leading-[1.45] text-[#7E8A97]">Layanan warga pencegahan 24/7</p>
								</div>
							</div>
							<div className="flex items-start border-t border-[#EDF1F4] pt-3">
								<span className="mr-3 grid h-7.75 w-7.75 shrink-0 place-items-center rounded-full bg-[#EDF6FF] text-[#6579DA]">
									<Icon name="telephone" className="text-[12px]" />
								</span>
								<div>
									<h3 className="text-[14px] font-extrabold text-[#17314D]">Informasi Kontak Satgas</h3>
									<p className="mt-1 text-[12px] text-[#7E8A97]">(0721) 703955 / Ext. 1109</p>
								</div>
							</div>
						</aside>
					</section>
				</div>
			)}
		</DashboardLayout>
	);
}

export default Dashboard;
