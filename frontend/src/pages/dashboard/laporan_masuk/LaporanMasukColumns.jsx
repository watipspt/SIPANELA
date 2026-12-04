import Icon from '../../../components/common/Icon';

const statusLabels = {
	menunggu: 'Menunggu',
	diverifikasi: 'Verifikasi',
	investigasi: 'Investigasi',
	selesai: 'Selesai',
	ditolak: 'Ditolak',
};

const statusClasses = {
	menunggu: 'bg-gray-100 text-gray-700',
	diverifikasi: 'bg-sky-100 text-sky-700',
	investigasi: 'bg-amber-100 text-amber-700',
	selesai: 'bg-emerald-100 text-emerald-700',
	ditolak: 'bg-rose-100 text-rose-700',
};

const columns = (onOpen) => [
	{
		accessorKey: 'idTiket',
		header: 'ID TIKET',
		cell: (info) => <span className="font-bold text-[#0B3C65]">#{info.getValue()}</span>,
	},
	{
		accessorKey: 'pelapor',
		header: 'PELAPOR',
		cell: (info) => <span className="text-gray-700 font-medium">{info.getValue()}</span>,
	},
	{
		accessorKey: 'kategori',
		header: 'KATEGORI KASUS',
		cell: (info) => <span className="text-gray-700">{info.getValue()}</span>,
	},
	{
		accessorKey: 'lokasi',
		header: 'LOKASI KEJADIAN (KAMPUS)',
		cell: (info) => (
			<div className="text-gray-600 flex items-center space-x-1.5">
				<Icon name="geo-alt" className="text-gray-400 text-base shrink-0" />
				<span className="leading-tight">{info.getValue()}</span>
			</div>
		),
	},
	{
		accessorKey: 'waktu',
		header: 'WAKTU LAPORAN',
		cell: (info) => (
			<span className="text-gray-500 text-xs leading-relaxed">
				{new Intl.DateTimeFormat('id-ID', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(info.getValue()))}
			</span>
		),
	},
	{
		accessorKey: 'status',
		header: 'STATUS',
		cell: (info) => (
			<span className={`inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold ${statusClasses[info.getValue()] || 'bg-slate-100 text-slate-700'}`}>
				<span className={`mr-1.5 h-1.5 w-1.5 rounded-full ${statusClasses[info.getValue()]?.split(' ')[0]?.replace('100', '500') || 'bg-slate-400'}`} />
				{statusLabels[info.getValue()] || info.getValue()}
			</span>
		),
	},
	{
		id: 'tindakan',
		header: 'TINDAKAN',
		cell: (info) => (
			<div className="text-center">
				<button
					type="button"
					onClick={() => onOpen(info.row.original)}
					className="px-5 py-1.5 bg-[#0B3C65] hover:bg-blue-900 text-white font-medium text-xs rounded-xl shadow-xs transition-colors"
				>
					Buka Laporan
				</button>
			</div>
		),
	},
];

export default columns;
