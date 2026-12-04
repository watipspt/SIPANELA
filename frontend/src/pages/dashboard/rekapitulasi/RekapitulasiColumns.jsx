import Icon from '../../../components/common/Icon';

const columns = ({ onViewBeritaAcara }) => [
    {
        accessorKey: 'idTiket',
        header: 'ID TIKET',
        cell: ({ row }) => (
            <span className="block max-w-16 leading-[1.35] font-bold text-[#26384c]">
                #{row.original.idTiket}
            </span>
        ),
    },
    {
        accessorKey: 'pelapor',
        header: 'PELAPOR',
        cell: ({ row }) => (
            <span className="block min-w-20 font-medium text-[#26384c]">
                {row.original.pelapor || '-'}
            </span>
        ),
    },
    {
        accessorKey: 'kategori',
        header: 'KATEGORI KASUS',
        cell: ({ row }) => (
            <span className="block min-w-24 font-medium text-[#26384c]">
                {row.original.kategori || '-'}
            </span>
        ),
    },
    {
        accessorKey: 'lokasi',
        header: 'LOKASI KEJADIAN (KAMPUS)',
        cell: ({ row }) => (
            <span className="flex min-w-28 items-start leading-[1.45] text-[#26384c]">
                <Icon name="geo-alt" className="mr-1 mt-0.5 shrink-0 text-[#91A2B5]" />
                {row.original.lokasi || '-'}
            </span>
        ),
    },
    {
        accessorKey: 'waktu',
        header: 'WAKTU LAPORAN',
        cell: ({ row }) => {
            const date = row.original.waktu ? new Date(row.original.waktu) : null;
            if (!date || Number.isNaN(date.getTime())) {
                return <span className="text-[12px] text-[#26384c]">-</span>;
            }

            const dateText = new Intl.DateTimeFormat('id-ID', {
                day: '2-digit',
                month: 'short',
                year: 'numeric',
            }).format(date);
            const timeText = new Intl.DateTimeFormat('id-ID', {
                hour: '2-digit',
                minute: '2-digit',
                hour12: false,
                timeZone: 'Asia/Jakarta',
            }).format(date);

            return (
                <span className="block min-w-20 text-[12px] leading-[1.45] text-[#26384c]">
                    {dateText}<br />{timeText} WIB
                </span>
            );
        },
    },
    {
        accessorKey: 'status',
        header: 'STATUS',
        cell: ({ row }) => {
            const status = row.original.status || '-';
            const statusStyle = {
                selesai: 'bg-emerald-50 text-emerald-600 ring-emerald-200',
                investigasi: 'bg-amber-50 text-amber-700 ring-amber-200',
                diverifikasi: 'bg-sky-50 text-sky-600 ring-sky-200',
                verifikasi: 'bg-sky-50 text-sky-600 ring-sky-200',
                menunggu: 'bg-slate-100 text-slate-500 ring-slate-200',
                ditolak: 'bg-rose-50 text-rose-600 ring-rose-200',
            }[status];
            const label = status === '-' ? '-' : status.charAt(0).toUpperCase() + status.slice(1);

            return (
                <span className={`inline-flex whitespace-nowrap rounded-full px-2.5 py-1 font-semibold text-[12px] ring-1 ring-inset ${statusStyle || 'bg-slate-100 text-slate-600 ring-slate-200'}`}>
                    <span className="mr-1.5 mt-1 h-1.5 w-1.5 rounded-full bg-current" />
                    {label}
                </span>
            );
        },
    },
    {
        id: 'beritaAcara',
        header: 'BERITA ACARA',
        enableGlobalFilter: false,
        cell: ({ row }) => {
            const report = row.original;
            const isComplete = report.status?.toLowerCase() === 'selesai';

            return (
                <button
                    type="button"
                    onClick={() => onViewBeritaAcara(report)}
                    disabled={!isComplete}
                    className="inline-flex items-center gap-1.5 whitespace-nowrap rounded-lg border border-[#0B3C65] px-3 py-2 text-xs font-semibold text-[#0B3C65] hover:bg-slate-50 disabled:cursor-not-allowed disabled:border-slate-200 disabled:text-slate-400 disabled:hover:bg-white"
                    aria-label={`Lihat Berita Acara ${report.idTiket}`}
                >
                    <Icon name="file-text" /> Lihat Berita Acara
                </button>
            );
        },
    },
];

export default columns;