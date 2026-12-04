import { Link } from 'react-router-dom';
import Icon from '../../../components/common/Icon';

const columns = (onDelete) => [
	{
		accessorKey: 'no',
		header: 'NO',
		cell: (info) => <span className="font-bold text-[#0B3C65] text-sm">{info.row.index + 1}</span>,
	},
	{
		accessorKey: 'nama_kategori',
		header: 'NAMA KATEGORI',
		cell: (info) => (
			<div className="flex items-center space-x-2">
				<span className="font-medium text-gray-800">{info.getValue()}</span>
			</div>
		),
	},
	{
		id: 'aksi',
		header: 'AKSI',
		cell: (info) => (
			<div className="flex items-center">
				<Link
					to={`/dashboard/kategori/${info.row.original.id_category}/edit`}
					aria-label={`Edit kategori ${info.row.original.nama_kategori}`}
					title="Edit kategori"
					className="px-2.5 py-1 text-slate-600 hover:text-[#0B3C65]"
				>
					<Icon name="pencil" />
				</Link>
				<button
					type="button"
					onClick={() => onDelete(info.row.original)}
					aria-label={`Hapus kategori ${info.row.original.nama_kategori}`}
					title="Hapus kategori"
					className="px-2.5 py-1 text-slate-600 hover:text-rose-600"
				>
					<Icon name="trash" />
				</button>
			</div>
		),
	},
];

export default columns;