import { Link } from 'react-router-dom';
import Icon from '../../../components/common/Icon';

const columns = (onDelete) => [
	{
		accessorKey: 'id_users',
		header: 'ID USER',
		cell: (info) => <span className="font-bold text-sm text-[#0B3C65]">#{info.getValue()}</span>,
	},
	{
		accessorKey: 'name',
		header: 'NAMA PENGGUNA',
		cell: (info) => <span className="font-medium text-gray-800">{info.getValue()}</span>,
	},
	{
		accessorKey: 'username',
		header: 'USERNAME',
		cell: (info) => <span className="text-gray-700">{info.getValue()}</span>,
	},
	{
		accessorKey: 'jabatan',
		header: 'JABATAN',
		cell: (info) => <span className="text-gray-700">{info.getValue()}</span>,
	},
	{
		accessorKey: 'role',
		header: 'ROLE',
		cell: (info) => <span className="text-gray-700">{info.getValue()}</span>,
	},
	{
		accessorKey: 'email',
		header: 'EMAIL',
		cell: (info) => <span className="text-xs font-medium text-slate-500">{info.getValue()}</span>,
	},
	{
		id: 'aksi',
		header: 'TINDAKAN',
		cell: (info) => (
			<div className="flex items-center">
				<Link
					to={`/dashboard/pengguna/${info.row.original.id_users}/edit`}
					aria-label={`Edit pengguna ${info.row.original.name}`}
					title="Edit pengguna"
					className="px-2.5 py-1 text-slate-600 hover:text-[#0B3C65]"
				>
					<Icon name="pencil" />
				</Link>
				<button
					type="button"
					onClick={() => onDelete(info.row.original)}
					aria-label={`Hapus pengguna ${info.row.original.name}`}
					title="Hapus pengguna"
					className="px-2.5 py-1 text-slate-600 hover:text-rose-600"
				>
					<Icon name="trash" />
				</button>
			</div>
		),
	},
];

export default columns;
