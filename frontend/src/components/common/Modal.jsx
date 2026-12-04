import { useEffect, useId, useRef } from 'react';
import Icon from './Icon.jsx';

export default function Modal({
	isOpen,
	title,
	message,
	icon = 'log-out',
	confirmText = 'Ya, Keluar',
	cancelText = 'Tidak, Tetap Masuk',
	isLoading = false,
	onConfirm,
	onClose,
}) {
	const dialogRef = useRef(null);
	const titleId = useId();
	const messageId = useId();

	useEffect(() => {
		const dialog = dialogRef.current;
		if (!dialog) return;

		if (isOpen && !dialog.open) {
			dialog.showModal();
		} else if (!isOpen && dialog.open) {
			dialog.close();
		}
	}, [isOpen]);

	if (!isOpen) return null;

	return (
		<dialog
			ref={dialogRef}
			aria-labelledby={titleId}
			aria-describedby={messageId}
			onCancel={(event) => {
				event.preventDefault();
				if (!isLoading) onClose();
			}}
			onClick={(event) => {
				if (event.target === event.currentTarget && !isLoading) onClose();
			}}
			className="m-auto w-[calc(100%-2rem)] max-w-md rounded-xl border-0 bg-transparent p-0 text-[#0B3C65] shadow-2xl backdrop:bg-[#082b49]/50"
		>
			<div className="rounded-xl border border-slate-200 bg-white px-6 py-7 text-center shadow-xl sm:px-8">
				<div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full border border-sky-200 bg-sky-100 text-[#0B3C65]">
					<Icon name={icon} className="h-5 w-5" />
				</div>
				<h2 id={titleId} className="text-xl font-bold tracking-tight">
					{title}
				</h2>
				<p id={messageId} className="mt-2 text-sm leading-6 text-slate-600">
					{message}
				</p>
				<div className="mt-6 flex flex-col-reverse gap-3 sm:flex-row">
					<button
						type="button"
						onClick={onConfirm}
						disabled={isLoading}
						className="flex-1 rounded-lg bg-[#dc3438] px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-[#c92d31] disabled:cursor-not-allowed disabled:opacity-60"
					>
						{isLoading ? 'Memproses...' : confirmText}
					</button>
					<button
						type="button"
						onClick={onClose}
						disabled={isLoading}
						className="flex-1 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-[#0B3C65] transition-colors hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-60"
					>
						{cancelText}
					</button>
				</div>
			</div>
		</dialog>
	);
}