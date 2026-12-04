import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Logo from '../../../assets/logo_sipanela.svg';
import Icon from '../../../components/common/Icon.jsx';
import Toast from '../../../components/common/Toast.jsx';
import { resetPassword } from '../../../services/authService.js';

export default function PasswordBaru() {
    const [password, setPassword] = useState('');
    const [confirmation, setConfirmation] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmation, setShowConfirmation] = useState(false);
    const [toast, setToast] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const location = useLocation();
    const navigate = useNavigate();
    const resetToken = location.state?.resetToken;

    async function handleSubmit(event) {
        event.preventDefault();

        if (!password || !confirmation) {
            setToast({ type: 'error', title: 'Gagal Menyimpan Password', message: 'Masukkan password baru dan konfirmasinya.' });
            return;
        }

        if (password.length < 8) {
            setToast({ type: 'error', title: 'Gagal Menyimpan Password', message: 'Password baru minimal 8 karakter.' });
            return;
        }

        if (password !== confirmation) {
            setToast({ type: 'error', title: 'Gagal Menyimpan Password', message: 'Konfirmasi password tidak sama.' });
            return;
        }

        if (!resetToken) {
            setToast({ type: 'error', title: 'Sesi Reset Tidak Valid', message: 'Silakan ulangi proses lupa password.' });
            return;
        }

        setIsSubmitting(true);

        try {
            await resetPassword(resetToken, password, confirmation);
            navigate('/login', {
                state: {
                    toast: {
                        type: 'success',
                        title: 'Password Berhasil Diubah',
                        message: 'Silakan login menggunakan password baru.',
                    },
                },
            });
        } catch (requestError) {
            setToast({
                type: 'error',
                title: 'Gagal Menyimpan Password',
                message: requestError.response?.data?.message || 'Password baru gagal disimpan.',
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

            <section className="relative z-10 w-full max-w-120 rounded-[20px] border border-white/90 bg-white/75 p-8 shadow-[0_14px_38px_rgba(15,35,53,0.10)] backdrop-blur-xl">
                <div className="text-center">
                    <h1 className="text-[24px] leading-tight font-extrabold tracking-tight text-[#0B3C65] sm:text-[25px]">
                        Password Baru
                    </h1>
                    <p className="mx-auto mt-2 max-w-78 text-[11px] leading-4.5 text-[#667188] sm:text-[12px]">
                        Kata sandi baru Anda harus memiliki minimal 8 karakter dan kombinasi huruf serta angka.
                    </p>
                </div>

                <form className="mt-7" noValidate onSubmit={handleSubmit}>
                    <label htmlFor="password-baru" className="mb-2 block text-[14px] font-medium text-[#20242A]">
                        Masukkan Password Baru
                    </label>
                    <div className="flex h-12.25 items-center rounded-full border border-[#E2E7ED] bg-white/90 px-5 shadow-[0_4px_12px_rgba(30,46,61,0.03)] focus-within:border-[#7CB6D2] focus-within:ring-2 focus-within:ring-[#0B3C65]/10">
                        <input
                            id="password-baru"
                            name="password"
                            type={showPassword ? 'text' : 'password'}
                            value={password}
                            onChange={(event) => setPassword(event.target.value)}
                            autoComplete="new-password"
                            required
                            placeholder="Contoh : AdminP4GN#2025"
                            className="min-w-0 flex-1 bg-transparent text-[12px] text-[#20242A] outline-none placeholder:text-[#A7ADBA]"
                        />
                        <button
                            type="button"
                            onClick={() => setShowPassword((visible) => !visible)}
                            className="ml-2 shrink-0 text-[#8792A1] hover:text-[#0B3C65]"
                            aria-label={showPassword ? 'Sembunyikan password baru' : 'Tampilkan password baru'}
                        >
                            {showPassword ? (
                                <Icon name="eye-slash-outline" className="h-4.5 w-4.5" />
                            ) : (
                                <Icon name="eye-outline" className="h-4.5 w-4.5" />
                            )}
                        </button>
                    </div>

                    <label htmlFor="konfirmasi-password" className="mb-2 mt-4 block text-[14px] font-medium text-[#20242A]">
                        Konfirmasi Password Baru
                    </label>
                    <div className="flex h-12.25 items-center rounded-full border border-[#E2E7ED] bg-white/90 px-5 shadow-[0_4px_12px_rgba(30,46,61,0.03)] focus-within:border-[#7CB6D2] focus-within:ring-2 focus-within:ring-[#0B3C65]/10">
                        <input
                            id="konfirmasi-password"
                            name="confirmation"
                            type={showConfirmation ? 'text' : 'password'}
                            value={confirmation}
                            onChange={(event) => setConfirmation(event.target.value)}
                            autoComplete="new-password"
                            required
                            placeholder="Contoh : AdminP4GN#2025"
                            className="min-w-0 flex-1 bg-transparent text-[12px] text-[#20242A] outline-none placeholder:text-[#A7ADBA]"
                        />
                        <button
                            type="button"
                            onClick={() => setShowConfirmation((visible) => !visible)}
                            className="ml-2 shrink-0 text-[#8792A1] hover:text-[#0B3C65]"
                            aria-label={showConfirmation ? 'Sembunyikan konfirmasi password' : 'Tampilkan konfirmasi password'}
                        >
                            {showConfirmation ? (
                                <Icon name="eye-slash-outline" className="h-4.5 w-4.5" />
                            ) : (
                                <Icon name="eye-outline" className="h-4.5 w-4.5" />
                            )}
                        </button>
                    </div>

                    <button
                        type="submit"
                        disabled={isSubmitting}
                        className="mt-7 h-12.25 w-full rounded-full bg-[#0B3C65] text-sm font-bold text-white shadow-[0_8px_16px_rgba(11,60,101,0.12)] transition-colors hover:bg-[#0D416A] disabled:cursor-not-allowed disabled:opacity-70"
                    >
                        {isSubmitting ? 'Menyimpan...' : 'Simpan Password Baru'}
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