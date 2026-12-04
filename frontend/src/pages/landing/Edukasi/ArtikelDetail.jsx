import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import DOMPurify from 'dompurify';
import Footer from '../../../components/common/Footer.jsx';
import Navbar from '../../../components/common/Navbar.jsx';
import Icon from '../../../components/common/Icon.jsx';
import { getEducationArticle } from '../../../services/berandaService.js';

function formatArticleDate(date) {
    if (!date) return '';
    const timestamp = Date.parse(date);
    if (!Number.isFinite(timestamp)) return '';

    return new Intl.DateTimeFormat('id-ID', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
    }).format(timestamp);
}

export default function ArtikelDetail() {
    const { id } = useParams();
    const [article, setArticle] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [loadError, setLoadError] = useState('');

    useEffect(() => {
        let isActive = true;
        setIsLoading(true);
        setLoadError('');
        setArticle(null);

        getEducationArticle(id)
            .then((item) => {
                if (isActive) setArticle(item);
            })
            .catch((error) => {
                if (!isActive) return;
                setLoadError(
                    error.response?.status === 404
                        ? 'Artikel tidak ditemukan atau belum dipublikasikan.'
                        : error.response?.data?.message || 'Gagal memuat detail artikel.',
                );
            })
            .finally(() => {
                if (isActive) setIsLoading(false);
            });

        return () => {
            isActive = false;
        };
    }, [id]);

    return (
        <div className="flex min-h-screen flex-col bg-[#F1F6FA] text-[#102B49]">
            <Navbar activePage="Edukasi" />

            <main className="w-full flex-1 px-6 pb-12 pt-7 sm:px-8 sm:pt-9">
                <article className="mx-auto max-w-3xl">
                    <Link
                        to="/edukasi"
                        className="inline-flex items-center gap-2 text-xs font-medium text-[#42566C] transition-colors hover:text-[#0878B8]"
                    >
                        <Icon name="chevron-left" className="h-3 w-3" />
                        Kembali ke Beranda Edukasi
                    </Link>

                    {isLoading ? (
                        <p role="status" className="mt-7 rounded-xl bg-white p-5 text-sm text-slate-600">
                            Memuat artikel...
                        </p>
                    ) : loadError ? (
                        <p role="alert" className="mt-7 rounded-xl border border-rose-100 bg-white p-5 text-sm text-rose-700">
                            {loadError}
                        </p>
                    ) : article ? (
                        <>
                            <header className="mt-7">
                                <h1 className="mt-2 text-2xl font-bold leading-[1.15] tracking-tight text-[#111827] sm:text-[30px]">
                                    {article.title}
                                </h1>

                                <div className="mt-3 flex flex-wrap items-center gap-x-3 gap-y-2 text-[11px] text-[#718096]">
                                    <span className="inline-flex items-center gap-1.5 font-medium text-[#26384B]">
                                        <span className="flex h-5 w-5 items-center justify-center rounded-full bg-[#0B3C65] text-[9px] font-semibold text-white">
                                            {article.publisher?.slice(0, 1).toUpperCase() || 'S'}
                                        </span>
                                        {article.publisher || 'SIPANELA'}
                                    </span>
                                    <span aria-hidden="true" className="text-[#A7B3C0]">•</span>
                                    <span className="text-xs font-semibold tracking-wide text-[#0878B8]">
                                        {article.category}
                                    </span>
                                    <span aria-hidden="true" className="text-[#A7B3C0]">•</span>
                                    <span>{formatArticleDate(article.date)}</span>
                                    <span aria-hidden="true" className="text-[#A7B3C0]">•</span>
                                    <span>{article.readTime}</span>
                                </div>
                            </header>

                            <img
                                src={article.image}
                                alt={article.imageAlt}
                                crossOrigin="use-credentials"
                                className="mt-4 aspect-16/10 w-full rounded-lg object-cover shadow-sm"
                            />

                            <div
                                className="mt-5 whitespace-pre-line text-[13px] leading-[1.75] text-[#42566C] [&_h1]:mb-3 [&_h1]:mt-5 [&_h1]:text-3xl [&_h1]:font-bold [&_h2]:mb-3 [&_h2]:mt-4 [&_h2]:text-2xl [&_h2]:font-semibold [&_p]:mb-3 [&_strong]:font-bold [&_ul]:list-disc [&_ul]:pl-6 [&_ol]:list-decimal [&_ol]:pl-6 [&_blockquote]:my-3 [&_blockquote]:border-l-4 [&_blockquote]:border-slate-300 [&_blockquote]:pl-3 [&_code]:rounded [&_code]:bg-slate-100 [&_code]:px-1 [&_pre]:overflow-x-auto [&_pre]:rounded [&_pre]:bg-slate-900 [&_pre]:p-3 [&_pre]:text-white [&_a]:text-sky-700 [&_a]:underline [&_hr]:my-4 [&_hr]:border-slate-300"
                                dangerouslySetInnerHTML={{ __html: DOMPurify.sanitize(article.description) }}
                            >
                            </div>
                        </>
                    ) : null}
                </article>
            </main>

            <Footer />
        </div>
    );
}
