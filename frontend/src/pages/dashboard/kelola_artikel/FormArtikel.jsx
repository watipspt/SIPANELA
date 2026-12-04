import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { EditorContent, useEditor } from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import DashboardLayout from '../../../components/common/DashboardLayout';
import Icon from '../../../components/common/Icon';
import Toast from '../../../components/common/Toast.jsx';
import { useAuth } from '../../../contexts/authContext.js';
import {
	createArticle,
	getArticleById,
	getArticleFormCategories,
	updateArticle,
} from '../../../services/articleService.js';

function formatEditorContent(content = '') {
	if (!content) return '';
	if (/<\/?(?:p|h1|h2|strong|b|em|i|u|ul|ol|li|br|blockquote|hr|pre|code|a)\b/i.test(content)) return content;

	return content
		.split(/\r?\n/)
		.map((line) => {
			const escapedLine = line
				.replaceAll('&', '&amp;')
				.replaceAll('<', '&lt;')
				.replaceAll('>', '&gt;');
			return `<p>${escapedLine || '<br>'}</p>`;
		})
		.join('');
}

function EditorToolbarButton({ label, title, active = false, disabled = false, onClick }) {
	return (
		<button
			type="button"
			title={title}
			aria-label={title}
			aria-pressed={active}
			disabled={disabled}
			onMouseDown={(event) => event.preventDefault()}
			onClick={onClick}
			className={`flex h-8 min-w-8 items-center justify-center rounded px-2 text-xs font-semibold hover:bg-white disabled:opacity-50 ${active ? 'bg-white text-[#0B3C65] shadow-sm' : ''}`}
		>
			{label}
		</button>
	);
}

export default function FormArtikel({ mode = 'create', initialValues = {} }) {
	const { id } = useParams();
	const navigate = useNavigate();
	const { user } = useAuth();
	const isEditing = mode === 'edit';
	const canSetVisibility = user?.role === 'superadmin';
	const [categories, setCategories] = useState([]);
	const [article, setArticle] = useState(null);
	const [isLoading, setIsLoading] = useState(true);
	const [loadError, setLoadError] = useState('');
	const [reloadKey, setReloadKey] = useState(0);
	const [judul, setJudul] = useState(initialValues.judul ?? '');
	const [idCategory, setIdCategory] = useState('');
	const [thumbnail, setThumbnail] = useState(null);
	const [visibility, setVisibility] = useState(initialValues.visibility ?? (canSetVisibility ? 'publik' : 'privasi'));
	const [fieldErrors, setFieldErrors] = useState({});
	const [isSaving, setIsSaving] = useState(false);
	const [toast, setToast] = useState(null);
	const [isLinkPanelOpen, setIsLinkPanelOpen] = useState(false);
	const [linkHref, setLinkHref] = useState('');
	const [linkError, setLinkError] = useState('');
	const editor = useEditor({
		extensions: [StarterKit.configure({
			heading: { levels: [1, 2] },
			link: { openOnClick: false },
		})],
		content: formatEditorContent(initialValues.konten),
		immediatelyRender: false,
		shouldRerenderOnTransaction: true,
		editorProps: {
			attributes: {
				'aria-labelledby': 'isi-artikel-label',
			},
		},
		onUpdate: () => {
			setFieldErrors((current) => ({ ...current, deskripsi: undefined }));
		},
	});
	const toolbarButtons = [
		{ label: 'B', title: 'Tebal', active: editor?.isActive('bold'), onClick: () => editor?.chain().focus().toggleBold().run() },
		{ label: 'I', title: 'Miring', active: editor?.isActive('italic'), onClick: () => editor?.chain().focus().toggleItalic().run() },
		{ label: 'U', title: 'Garis bawah', active: editor?.isActive('underline'), onClick: () => editor?.chain().focus().toggleUnderline().run() },
		{ label: 'H1', title: 'Judul 1', active: editor?.isActive('heading', { level: 1 }), onClick: () => editor?.chain().focus().toggleHeading({ level: 1 }).run() },
		{ label: 'H2', title: 'Judul 2', active: editor?.isActive('heading', { level: 2 }), onClick: () => editor?.chain().focus().toggleHeading({ level: 2 }).run() },
		{ label: 'P', title: 'Paragraf', active: editor?.isActive('paragraph'), onClick: () => editor?.chain().focus().setParagraph().run() },
		{ label: '• List', title: 'Daftar bullet', active: editor?.isActive('bulletList'), onClick: () => editor?.chain().focus().toggleBulletList().run() },
		{ label: '1. List', title: 'Daftar bernomor', active: editor?.isActive('orderedList'), onClick: () => editor?.chain().focus().toggleOrderedList().run() },
		{ label: 'Kutip', title: 'Kutipan', active: editor?.isActive('blockquote'), onClick: () => editor?.chain().focus().toggleBlockquote().run() },
		{ label: '</>', title: 'Kode inline', active: editor?.isActive('code'), onClick: () => editor?.chain().focus().toggleCode().run() },
		{ label: '{ }', title: 'Blok kode', active: editor?.isActive('codeBlock'), onClick: () => editor?.chain().focus().toggleCodeBlock().run() },
		{ label: 'Link', title: 'Sisipkan tautan', active: editor?.isActive('link'), onClick: () => {
			setLinkHref(editor?.getAttributes('link').href ?? '');
			setLinkError('');
			setIsLinkPanelOpen((isOpen) => !isOpen);
		} },
		{ label: '—', title: 'Garis pemisah', onClick: () => editor?.chain().focus().setHorizontalRule().run() },
	];

	function handleLinkSubmit(event) {
		event.preventDefault();
		let href = linkHref.trim();
		if (!href) {
			setLinkError('Masukkan URL tautan.');
			return;
		}

		if (!/^(https?:\/\/|mailto:|tel:|\/|#)/i.test(href)) {
			href = `https://${href}`;
		}

		try {
			const parsedUrl = new URL(href, window.location.origin);
			if (!['http:', 'https:', 'mailto:', 'tel:'].includes(parsedUrl.protocol)) {
				setLinkError('Gunakan URL http(s), mailto, tel, atau tautan relatif.');
				return;
			}
		} catch {
			setLinkError('URL tautan tidak valid.');
			return;
		}

		editor?.chain().focus().extendMarkRange('link').setLink({ href }).run();
		setIsLinkPanelOpen(false);
		setLinkError('');
	}

	useEffect(() => {
		let isActive = true;
		setIsLoading(true);
		setLoadError('');
		setArticle(null);

		Promise.all([
			getArticleFormCategories(),
			isEditing ? getArticleById(id) : Promise.resolve(null),
		])
			.then(([articleCategories, foundArticle]) => {
				if (!isActive) return;
				setCategories(articleCategories);
				if (foundArticle) {
					setArticle(foundArticle);
					setJudul(foundArticle.judul);
					setIdCategory(String(foundArticle.id_category));
					setVisibility(foundArticle.visibility);
				}
			})
			.catch((error) => {
				if (isActive) setLoadError(error.response?.data?.message || 'Gagal memuat data artikel.');
			})
			.finally(() => {
				if (isActive) setIsLoading(false);
			});

		return () => {
			isActive = false;
		};
	}, [id, isEditing, reloadKey]);

	useEffect(() => {
		if (editor && article) {
			editor.commands.setContent(formatEditorContent(article.konten), { emitUpdate: false });
		}
	}, [article, editor]);

	async function handleSubmit(event) {
		event.preventDefault();
		setFieldErrors({});
		setToast(null);

		if (!editor?.getText().trim()) {
			setFieldErrors({ deskripsi: ['Isi konten artikel wajib diisi.'] });
			return;
		}

		setIsSaving(true);

		try {
			const payload = {
				judul: judul.trim(),
				id_category: Number(idCategory),
				konten: editor.getHTML(),
				thumbnail,
			};
			if (canSetVisibility) payload.visibility = visibility;
			if (isEditing) {
				await updateArticle(id, payload);
			} else {
				await createArticle(payload);
			}
			navigate('/dashboard/artikel', {
				replace: true,
				state: {
					toast: {
						type: 'success',
						title: isEditing ? 'Artikel diperbarui' : 'Artikel ditambahkan',
						message: isEditing
							? 'Perubahan artikel berhasil disimpan.'
							: 'Artikel berhasil ditambahkan.',
					},
				},
			});
		} catch (error) {
			const errors = error.response?.data?.data?.errors;
			if (errors) {
				setFieldErrors(errors);
			} else {
				setToast({
					type: 'error',
					title: 'Artikel gagal disimpan',
					message: error.response?.data?.message || 'Silakan coba kembali.',
				});
			}
		} finally {
			setIsSaving(false);
		}
	}

	if (isLoading) {
		return (
			<DashboardLayout>
				<p className="rounded-xl bg-white p-5 text-sm text-slate-600" role="status">Memuat formulir artikel...</p>
			</DashboardLayout>
		);
	}

	if (loadError) {
		return (
			<DashboardLayout>
				<div className="rounded-xl border border-rose-100 bg-white p-6 shadow-sm">
					<p className="text-sm text-rose-700" role="alert">{loadError}</p>
					<button
						type="button"
						onClick={() => setReloadKey((key) => key + 1)}
						className="mt-3 text-sm font-semibold text-[#0B3C65] underline"
					>
						Coba lagi
					</button>
					<Link to="/dashboard/artikel" className="ml-4 mt-3 inline-block text-sm font-medium text-sky-700 hover:underline">
						Kembali ke Kelola Artikel
					</Link>
				</div>
			</DashboardLayout>
		);
	}

	return (
		<DashboardLayout>
			<div className="mx-auto max-w-full">
				<div className="mb-6">
					<h2 className="text-2xl font-bold tracking-tight text-[#0B3C65]">
						{isEditing ? 'Edit Artikel' : 'Tambah Artikel'}
					</h2>
					<p className="mt-1 max-w-2xl text-sm text-gray-500">
						Publikasikan informasi siaran pers, artikel edukasi bahaya narkoba, atau materi sosialisasi kampus.
					</p>
				</div>

				<form onSubmit={handleSubmit}>
					<div className="grid grid-cols-1 items-start gap-5 lg:grid-cols-[minmax(0,1fr)_300px]">
						<section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6">
							<div className="flex items-center justify-between gap-3">
								<label htmlFor="judul-artikel" className="text-sm font-semibold text-slate-700">
									Judul Artikel <span className="text-rose-500">*</span>
								</label>
								<span className="text-xs text-slate-500">{judul.length} / 150 Karakter</span>
							</div>
							<input
								id="judul-artikel"
								name="judul"
								type="text"
								required
								maxLength={150}
								value={judul}
								aria-invalid={Boolean(fieldErrors.judul)}
								aria-describedby={fieldErrors.judul ? 'judul-error' : undefined}
								onChange={(event) => {
									setJudul(event.target.value);
									setFieldErrors((current) => ({ ...current, judul: undefined }));
								}}
								placeholder="Isi judul artikel"
								className="mt-2 w-full rounded-xl border border-slate-200 px-4 py-3 text-sm font-medium text-slate-700 outline-none transition placeholder:text-slate-400 focus:border-sky-500 focus:ring-4 focus:ring-sky-100"
							/>
							{fieldErrors.judul?.[0] && <p id="judul-error" role="alert" className="mt-1 text-xs text-rose-600">{fieldErrors.judul[0]}</p>}

							<label htmlFor="kategori-artikel" className="mt-5 block text-sm font-semibold text-slate-700">
								Kategori Konten <span className="text-rose-500">*</span>
							</label>
							<select
								id="kategori-artikel"
								name="id_category"
								required
								value={idCategory}
								aria-invalid={Boolean(fieldErrors.id_category)}
								aria-describedby={fieldErrors.id_category ? 'kategori-error' : undefined}
								onChange={(event) => {
									setIdCategory(event.target.value);
									setFieldErrors((current) => ({ ...current, id_category: undefined }));
								}}
								className="mt-2 w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-sky-500 focus:ring-4 focus:ring-sky-100"
							>
								<option value="">== Pilih Kategori ==</option>
								{categories.map((category) => (
									<option key={category.id_category} value={category.id_category}>
										{category.nama_kategori}
									</option>
								))}
							</select>
							{fieldErrors.id_category?.[0] && <p id="kategori-error" role="alert" className="mt-1 text-xs text-rose-600">{fieldErrors.id_category[0]}</p>}

							<label id="isi-artikel-label" className="mt-5 block text-sm font-semibold text-slate-700">
								Isi Konten Artikel <span className="text-rose-500">*</span>
							</label>
							<div className="mt-2 overflow-hidden rounded-xl border border-slate-200">
								<div className="flex flex-wrap items-center gap-1 border-b border-slate-200 bg-blue-50 px-2 py-2 text-slate-600" role="toolbar" aria-label="Pemformatan isi artikel">
									{toolbarButtons.map((button) => (
										<EditorToolbarButton
											key={button.title}
											label={button.label}
											title={button.title}
											active={Boolean(button.active)}
											disabled={!editor}
											onClick={button.onClick}
										/>
									))}
									<button
										type="button"
										title="Urungkan"
										aria-label="Urungkan"
										disabled={!editor?.can().undo()}
										onMouseDown={(event) => event.preventDefault()}
										onClick={() => editor?.chain().focus().undo().run()}
										className="ml-auto flex h-8 items-center justify-center rounded px-2 text-sm hover:bg-white disabled:opacity-50"
									>
										↶
									</button>
									<button
										type="button"
										title="Ulangi"
										aria-label="Ulangi"
										disabled={!editor?.can().redo()}
										onMouseDown={(event) => event.preventDefault()}
										onClick={() => editor?.chain().focus().redo().run()}
										className="flex h-8 items-center justify-center rounded px-2 text-sm hover:bg-white disabled:opacity-50"
									>
										↷
									</button>
								</div>
								{isLinkPanelOpen && (
									<form onSubmit={handleLinkSubmit} className="flex flex-wrap items-end gap-2 border-b border-slate-200 bg-slate-50 p-3">
										<label htmlFor="tautan-artikel" className="min-w-48 flex-1 text-xs font-semibold text-slate-700">
											URL tautan
											<input
												id="tautan-artikel"
												type="text"
												value={linkHref}
												onChange={(event) => {
													setLinkHref(event.target.value);
													setLinkError('');
												}}
												placeholder="https://contoh.com"
												autoFocus
												className="mt-1 block w-full rounded-md border border-slate-200 bg-white px-3 py-2 text-sm font-normal outline-none focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
											/>
										</label>
										<button type="submit" className="rounded-md bg-[#0B3C65] px-3 py-2 text-xs font-semibold text-white hover:bg-[#0A2E4D]">
											Terapkan
										</button>
										{editor?.isActive('link') && (
											<button
												type="button"
												onClick={() => {
													editor.chain().focus().extendMarkRange('link').unsetLink().run();
													setIsLinkPanelOpen(false);
												}}
												className="rounded-md border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-100"
											>
												Hapus tautan
											</button>
										)}
										<button
											type="button"
											onClick={() => setIsLinkPanelOpen(false)}
											className="rounded-md border border-slate-200 bg-white px-3 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-100"
										>
											Batal
										</button>
										{linkError && <p role="alert" className="basis-full text-xs text-rose-600">{linkError}</p>}
									</form>
								)}
								<div
									aria-invalid={Boolean(fieldErrors.deskripsi)}
									aria-describedby={fieldErrors.deskripsi ? 'konten-error' : undefined}
									className="min-h-64 w-full px-4 py-3 text-sm leading-6 text-slate-700 outline-none [&_h1]:my-3 [&_h1]:text-3xl [&_h1]:font-bold [&_h2]:my-3 [&_h2]:text-2xl [&_h2]:font-semibold [&_p]:min-h-6 [&_strong]:font-bold [&_ul]:list-disc [&_ul]:pl-6 [&_ol]:list-decimal [&_ol]:pl-6 [&_blockquote]:my-3 [&_blockquote]:border-l-4 [&_blockquote]:border-slate-300 [&_blockquote]:pl-3 [&_code]:rounded [&_code]:bg-slate-100 [&_code]:px-1 [&_pre]:overflow-x-auto [&_pre]:rounded [&_pre]:bg-slate-900 [&_pre]:p-3 [&_pre]:text-white [&_a]:text-sky-700 [&_a]:underline [&_hr]:my-4 [&_hr]:border-slate-300"
								>
									<EditorContent editor={editor} />
								</div>
							</div>
							{fieldErrors.deskripsi?.[0] && <p id="konten-error" role="alert" className="mt-1 text-xs text-rose-600">{fieldErrors.deskripsi[0]}</p>}
						</section>

						<aside className="space-y-5">
							<section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
								<label htmlFor="thumbnail-artikel" className="flex items-center justify-between text-sm font-semibold text-[#0B3C65]">
									Thumbnail {!isEditing && <span className="text-rose-500">*</span>}
								</label>
								<label
									htmlFor="thumbnail-artikel"
									className="mt-3 flex min-h-32 cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed border-sky-300 bg-slate-50 px-4 py-4 text-center transition hover:bg-sky-50"
								>
									<span className="mb-2 flex h-10 w-10 items-center justify-center rounded-full bg-sky-100 text-lg text-sky-700">
										<Icon name="cloud-arrow-up" />
									</span>
									{isEditing && article?.image && !thumbnail && (
										<img
											src={article.image}
											alt={`Thumbnail ${article.judul}`}
											crossOrigin="use-credentials"
											className="mb-2 max-h-24 rounded-md object-contain"
										/>
									)}
									<span className="text-xs font-semibold text-[#0B3C65]">
										{thumbnail?.name ?? (isEditing ? 'Ganti thumbnail (opsional)' : 'Tarik berkas ke sini, atau telusuri')}
									</span>
									{isEditing && article?.image && !thumbnail && (
										<span className="mt-1 text-[11px] text-slate-500">Thumbnail saat ini sudah tersedia</span>
									)}
									<span className="mt-1 text-[11px] leading-4 text-slate-500">Format: JPG, PNG, atau WEBP<br />(Maks. 5MB, rasio ideal 16:9)</span>
								</label>
								<input
									id="thumbnail-artikel"
									name="thumbnail"
									type="file"
									required={!isEditing}
									accept="image/jpeg,image/png,image/webp"
									onChange={(event) => {
										setThumbnail(event.target.files?.[0] ?? null);
										setFieldErrors((current) => ({ ...current, thumbnail: undefined }));
									}}
									className="sr-only"
								/>
								{fieldErrors.thumbnail?.[0] && <p role="alert" className="mt-2 text-xs text-rose-600">{fieldErrors.thumbnail[0]}</p>}
							</section>

							{canSetVisibility && (
								<>
									<fieldset className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
										<h1 className="px-1 text-sm font-semibold mb-5 text-[#0B3C65]">Visibilitas</h1>
										<div className="mt-2 space-y-2">
											{[
												{ value: 'publik', title: 'Publik (Semua Civitas & Terbuka)', description: 'Dapat diakses oleh publik luas dan indeks mesin pencari.' },
												{ value: 'privasi', title: 'Privasi', description: 'Memerlukan autentikasi akun POLINELA untuk membaca.' },
											].map((option) => (
												<label key={option.value} className="flex cursor-pointer gap-3 rounded-xl border border-slate-200 p-3">
													<input
														type="radio"
														name="visibility"
														value={option.value}
														checked={visibility === option.value}
														onChange={(event) => {
															setVisibility(event.target.value);
															setFieldErrors((current) => ({ ...current, visibility: undefined }));
														}}
														className="mt-0.5 accent-[#0B3C65]"
													/>
													<span>
														<span className="block text-xs font-semibold text-slate-700">{option.title}</span>
														<span className="mt-1 block text-[11px] leading-4 text-slate-500">{option.description}</span>
													</span>
												</label>
											))}
										</div>
									</fieldset>
									{fieldErrors.visibility?.[0] && <p role="alert" className="text-xs text-rose-600">{fieldErrors.visibility[0]}</p>}
								</>
							)}
						</aside>
					</div>

					<div className="mt-5 flex flex-col-reverse justify-end gap-3 border-t border-slate-200 pt-4 sm:flex-row">
						<Link
							to="/dashboard/artikel"
							className="rounded-xl border border-slate-200 px-5 py-3 text-center text-sm font-medium text-slate-700 transition hover:bg-slate-50"
						>
							Batal
						</Link>
						<button
							type="submit"
							disabled={isSaving}
							className="rounded-xl bg-[#0B3C65] px-5 py-3 text-sm font-semibold text-white transition hover:bg-[#0A2E4D] disabled:cursor-not-allowed disabled:opacity-60"
						>
							{isSaving ? 'Menyimpan...' : isEditing ? 'Simpan Perubahan' : 'Simpan Artikel'}
						</button>
					</div>
				</form>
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
