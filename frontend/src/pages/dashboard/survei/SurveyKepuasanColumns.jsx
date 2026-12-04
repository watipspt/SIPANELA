import { Link } from 'react-router-dom';

const columns = () => [
	{
		accessorKey: 'idTiket',
		header: 'ID TIKET',
		cell: (info) => (
			<span className="font-bold text-[#0B3C65]">{info.getValue()}</span>
		),
	},
	{
		accessorKey: 'pelapor',
		header: 'NAMA PELAPOR',
		cell: (info) => (
			<span className="font-medium text-[#53647a]">{info.getValue()}</span>
		),
	},
	{
		accessorKey: 'kategori',
		header: 'KATEGORI KASUS',
		cell: (info) => (
			<span className="font-medium text-[#53647a]">{info.getValue()}</span>
		),
	},
	{
		accessorKey: 'tanggal',
		header: 'TANGGAL LAPORAN',
		cell: (info) => (
			<p className="font-medium text-[#53647a]">
				{new Intl.DateTimeFormat('id-ID', { dateStyle: 'medium' }).format(new Date(info.getValue()))}
			</p>
		),
	},
	{
		id: 'tindakan',
		header: 'TINDAKAN',
		cell: (info) => {
			const canSubmit = info.row.original.canSubmit;
			const reportId = encodeURIComponent(info.row.original.id_laporan);

			return (
				<div className="flex">
					<Link
						to={`/dashboard/survey/${reportId}`}
						className={`rounded-lg px-4 py-2 text-xs font-semibold text-white shadow-sm transition-colors ${canSubmit ? 'bg-[#0B3C65] hover:bg-[#092f50]' : 'bg-emerald-600 hover:bg-emerald-700'}`}
					>
						{canSubmit ? 'Isi Survei' : 'Lihat Hasil'}
					</Link>
				</div>
			);
		},
	},
];

export default columns;
