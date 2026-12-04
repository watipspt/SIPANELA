import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Logo from '../../../assets/logo_sipanela.svg';
import Icon from '../../../components/common/Icon.jsx';
import Toast from '../../../components/common/Toast.jsx';
import { requestPasswordReset } from '../../../services/authService.js';

export default function LupaPassword() {
    const [email, setEmail] = useState('');
    const [error, setError] = useState('');
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [toast, setToast] = useState(null);
    const navigate = useNavigate();

    async function handleSubmit(event) {
        event.preventDefault();

        const normalizedEmail = email.trim();
        if (!normalizedEmail) {
            setToast({ type: 'error', title: 'Gagal Mengirim Kode', message: 'Email wajib diisi.' });
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedEmail)) {
            setToast({ type: 'error', title: 'Gagal Mengirim Kode', message: 'Format email tidak valid.' });
            return;
        }

        setError('');
        setIsSubmitting(true);
        try {
            await requestPasswordReset(normalizedEmail);
            navigate('/verifikasi-otp', {
                state: {
                    email: normalizedEmail,
                    toast: {
                        type: 'success',
                        title: 'Kode verifikasi dikirim',
                        message: 'Kode verifikasi berhasil dikirim ke email Anda.',
                    },
                },
            });
        } catch (requestError) {
            setToast({
                type: 'error',
                title: 'Gagal Mengirim Kode',
                message: requestError.response?.data?.message || 'Kode OTP gagal dikirim. Silakan coba lagi.',
            });
        } finally {
            setIsSubmitting(false);
        }
    }

    return (
        <>
        <main className="relative flex min-h-screen items-center justify-center overflow-hidden bg-[#F8FAFB] px-6 py-24 font-['Poppins'] text-[#111827]">
            <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_100%_0%,rgba(56,137,190,0.58),transparent_24%),radial-gradient(ellipse_at_0%_100%,rgba(226,194,126,0.72),transparent_28%),linear-gradient(135deg,#eef2f3_0%,#fafafa_55%,#ffffff_100%)]" />
            <div className="absolute inset-0 bg-white/40 backdrop-blur-[1px]" />

            <Link
                to="/"
                className="absolute left-6 top-6 z-10 flex items-center gap-2.5 sm:left-16 sm:top-7"
                aria-label="Kembali ke beranda"
            >
                <img src={Logo} alt="Logo SIPANELA" className="h-9 w-9" />
                <span className="text-[11px] font-semibold text-[#17212B] sm:text-xs">
                    Politeknik Negeri Lampung
                </span>
            </Link>

            <section className="relative z-10 w-full max-w-120 rounded-[19px] border border-white/90 bg-white/75 p-8 shadow-[0_14px_38px_rgba(15,35,53,0.10)] backdrop-blur-xl">
                <Link
                    to="/login"
                    className="mb-5 flex items-center gap-2 text-[12px] font-medium text-[#1D2B3A] transition-colors hover:text-[#0D416A]"
                >
                    <Icon name="arrow-left-outline" className="h-4 w-4 text-[#0B3C65]" />
                    <span>Kembali ke login</span>
                </Link>

                <h1 className="text-[25px] leading-tight font-extrabold tracking-tight text-[#0B3C65] sm:text-[26px]">
                    Lupa Password
                </h1>
                <p className="mt-2 text-[11px] leading-4.5 text-[#667188] sm:text-[12px]">
                    Masukkan email yang sudah Anda daftarkan. Kami akan mengirimkan kode verifikasi OTP untuk menyetel ulang kata sandi akun sistem anti narkoba Anda.
                </p>

                <form className="mt-5" noValidate onSubmit={handleSubmit}>
                    <label htmlFor="email" className="mb-2 block text-[14px] font-medium text-[#20242A]">
                        Email Terdaftar <span className="text-[#D12F2F]">*</span>
                    </label>
                    <div
                        className={`flex h-12.25 items-center rounded-full border bg-white/85 px-4 transition-shadow focus-within:ring-2 ${
                            error
                                ? 'border-red-500 focus-within:ring-red-500/10'
                                : 'border-[#D5DDE7] focus-within:border-[#7CB6D2] focus-within:ring-[#0B3C65]/10'
                        }`}
                    >
                        <input
                            id="email"
                            name="email"
                            type="email"
                            value={email}
                            onChange={(event) => {
                                setEmail(event.target.value);
                                if (error) setError('');
                            }}
                            autoComplete="email"
                            required
                            placeholder="nama@polinela.ac.id"
                            aria-invalid={Boolean(error)}
                            aria-describedby={error ? 'email-error' : undefined}
                            className="min-w-0 flex-1 bg-transparent text-[12px] text-[#20242A] outline-none placeholder:text-[#A7ADBA]"
                        />
                        <Icon name="mail" className="h-4.5 w-4.5 shrink-0 text-[#9AA6B7]" />
                    </div>
                    {error && (
                        <p id="email-error" className="mt-1.5 text-[11px] text-red-600">
                            {error}
                        </p>
                    )}
                    <button
                        type="submit"
                        disabled={isSubmitting}
                        className="mt-4 h-12.25 w-full rounded-full bg-[#0B3C65] text-sm font-bold text-white transition-colors hover:bg-[#0D416A] disabled:cursor-not-allowed disabled:opacity-70"
                    >
                        {isSubmitting ? 'Mengirim...' : 'Kirim Kode'}
                    </button>
                </form>
            </section>
        </main>
        <Toast
            isOpen={Boolean(toast)}
            type={toast?.type}
            title={toast?.title}
            message={toast?.message}
            onClose={() => setToast(null)}
        />
        </>
    );
}
