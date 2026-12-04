import { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Logo from '../../../assets/logo_sipanela.svg';
import Icon from '../../../components/common/Icon.jsx';
import Toast from '../../../components/common/Toast.jsx';
import { requestPasswordReset, verifyPasswordResetOtp } from '../../../services/authService.js';

export default function VerifikasiOtp() {
    const OTP_LENGTH = 6;
    const location = useLocation();
    const navigate = useNavigate();
    const [otp, setOtp] = useState(Array(OTP_LENGTH).fill(''));
    const [secondsLeft, setSecondsLeft] = useState(59);
    const [error, setError] = useState('');
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [toast, setToast] = useState(() => location.state?.toast ?? null);
    const inputRefs = useRef([]);

    const email = location.state?.email || '';
    const maskedEmail = email.includes('@')
        ? `${email.charAt(0)}***@${email.split('@')[1]}`
        : email;

    useEffect(() => {
        if (secondsLeft <= 0) return undefined;

        const timer = window.setInterval(() => {
            setSecondsLeft((current) => current - 1);
        }, 1000);

        return () => window.clearInterval(timer);
    }, [secondsLeft]);

    useEffect(() => {
        inputRefs.current[0]?.focus();
        if (!email) navigate('/lupa-password', { replace: true });
    }, [email, navigate]);

    function updateOtp(index, value) {
        const digit = value.replace(/\D/g, '').slice(-1);
        setOtp((current) => {
            const next = [...current];
            next[index] = digit;
            return next;
        });
        setError('');

        if (digit && index < OTP_LENGTH - 1) {
            inputRefs.current[index + 1]?.focus();
        }
    }

    function handleKeyDown(index, event) {
        if (event.key === 'Backspace' && !otp[index] && index > 0) {
            inputRefs.current[index - 1]?.focus();
        }

        if (event.key === 'ArrowLeft' && index > 0) {
            inputRefs.current[index - 1]?.focus();
        }

        if (event.key === 'ArrowRight' && index < OTP_LENGTH - 1) {
            inputRefs.current[index + 1]?.focus();
        }
    }

    function handlePaste(event) {
        event.preventDefault();
        const digits = event.clipboardData
            .getData('text')
            .replace(/\D/g, '')
            .slice(0, OTP_LENGTH);

        if (!digits) return;

        setOtp((current) => {
            const next = [...current];
            digits.split('').forEach((digit, index) => {
                next[index] = digit;
            });
            return next;
        });
        inputRefs.current[Math.min(digits.length, OTP_LENGTH) - 1]?.focus();
    }

    async function handleSubmit(event) {
        event.preventDefault();

        if (otp.some((digit) => !digit)) {
            setError('Masukkan seluruh 6 digit kode OTP.');
            return;
        }

        setError('');
        setIsSubmitting(true);

        try {
            const response = await verifyPasswordResetOtp(email, otp.join(''));
            navigate('/password-baru', {
                state: {
                    email,
                    resetToken: response.reset_token,
                },
            });
        } catch (requestError) {
            setToast({
                type: 'error',
                title: 'Verifikasi OTP Gagal',
                message: requestError.response?.data?.message || 'Kode OTP tidak valid atau sudah kedaluwarsa.',
            });
        } finally {
            setIsSubmitting(false);
        }
    }

    async function resendOtp() {
        try {
            await requestPasswordReset(email);
            setOtp(Array(OTP_LENGTH).fill(''));
            setSecondsLeft(59);
            setError('');
            setToast({
                type: 'success',
                title: 'Kode Verifikasi Dikirim',
                message: 'Kode OTP baru berhasil dikirim ke email Anda.',
            });
            inputRefs.current[0]?.focus();
        } catch (requestError) {
            setToast({
                type: 'error',
                title: 'Gagal Mengirim Ulang',
                message: requestError.response?.data?.message || 'Kode OTP gagal dikirim ulang.',
            });
        }
    }

    const minutes = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
    const seconds = String(secondsLeft % 60).padStart(2, '0');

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

            <section className="relative z-10 w-full max-w-120 rounded-[19px] border border-white/90 bg-white/75 p-8 text-center shadow-[0_14px_38px_rgba(15,35,53,0.10)] backdrop-blur-xl">
                <h1 className="text-[25px] leading-tight font-extrabold tracking-tight text-[#0B3C65] sm:text-[26px]">
                    Verifikasi OTP
                </h1>
                <p className="mx-auto mt-2 max-w-75 text-[11px] leading-4.5 text-[#667188] sm:text-[12px]">
                    Masukkan 6 digit kode keamanan yang telah dikirimkan ke email<br className="hidden sm:block" /> resmi Anda
                </p>
                <p className="mt-1 text-[12px] font-bold text-[#0B3C65] sm:text-[13px]">
                    {maskedEmail}
                </p>

                <form className="mt-10" noValidate onSubmit={handleSubmit}>
                    <div className="mx-auto grid max-w-95 grid-cols-6 gap-2.5 sm:gap-3" onPaste={handlePaste}>
                        {otp.map((digit, index) => (
                            <input
                                key={index}
                                ref={(element) => {
                                    inputRefs.current[index] = element;
                                }}
                                type="text"
                                inputMode="numeric"
                                maxLength={1}
                                value={digit}
                                onChange={(event) => updateOtp(index, event.target.value)}
                                onKeyDown={(event) => handleKeyDown(index, event)}
                                aria-label={`Digit OTP ${index + 1}`}
                                className="h-12.5 w-full rounded-[10px] border border-[#E3E8EE] bg-white/90 text-center text-lg font-bold text-[#0B3C65] shadow-[0_5px_12px_rgba(30,46,61,0.04)] outline-none transition-all focus:border-[#0D416A] focus:ring-2 focus:ring-[#0D416A]/10"
                            />
                        ))}
                    </div>

                    {error && (
                        <p className="mt-2 text-[11px] text-red-600" role="alert">
                            {error}
                        </p>
                    )}

                    <div className="mt-4 flex h-5 items-center justify-center gap-1.5 text-[11px] text-[#667188]">
                        {secondsLeft > 0 ? (
                            <>
                                <Icon name="clock" className="h-3.5 w-3.5" />
                                <span>Kirim ulang kode dalam</span>
                                <strong className="font-bold text-[#0B3C65]">{minutes}:{seconds}</strong>
                            </>
                        ) : (
                            <button
                                type="button"
                                onClick={resendOtp}
                                className="font-semibold text-[#0B3C65] hover:underline"
                            >
                                Kirim ulang kode
                            </button>
                        )}
                    </div>

                    <button
                        type="submit"
                        disabled={isSubmitting}
                        className="mt-8 h-12.25 w-full rounded-full bg-[#0B3C65] text-sm font-bold text-white transition-colors hover:bg-[#0D416A] disabled:cursor-not-allowed disabled:opacity-70"
                    >
                        {isSubmitting ? 'Memverifikasi...' : 'Verifikasi'}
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