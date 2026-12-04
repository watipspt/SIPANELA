import { useState, useRef, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getNotifications, markNotificationsAsRead } from '../../services/notificationService.js';
import Icon from './Icon';
import Toast from './Toast';
import Modal from './Modal.jsx';
import { useAuth } from '../../contexts/authContext.js';

export default function DashboardNavbar() {
    const [isOpen, setIsOpen] = useState(false);
    const [isNotifOpen, setIsNotifOpen] = useState(false);
    const [toast, setToast] = useState(null);
    const [isLogoutModalOpen, setIsLogoutModalOpen] = useState(false);
    const [isLoggingOut, setIsLoggingOut] = useState(false);
    const [notifications, setNotifications] = useState([]);
    const [unreadCount, setUnreadCount] = useState(0);
    const dropdownRef = useRef(null);
    const notifRef = useRef(null);
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const displayName = user?.name || 'Pengguna';
    const initials = displayName
        .split(/\s+/)
        .filter(Boolean)
        .slice(0, 2)
        .map((part) => part[0])
        .join('')
        .toUpperCase();

    useEffect(() => {
        let cancelled = false;

        getNotifications()
            .then((data) => {
                if (!cancelled) {
                    setNotifications(data.notifications || []);
                    setUnreadCount(data.unread_count || 0);
                }
            })
            .catch(() => {
                if (!cancelled) setNotifications([]);
            });

        return () => { cancelled = true; };
    }, [user?.id_users]);

    function handleToggleNotifications() {
        const nextOpen = !isNotifOpen;
        setIsNotifOpen(nextOpen);

        if (nextOpen) {
            getNotifications()
                .then((data) => {
                    setNotifications(data.notifications || []);
                    setUnreadCount(data.unread_count || 0);
                })
                .catch(() => {});
        }
    }

    async function handleMarkNotificationsAsRead() {
        await markNotificationsAsRead();
        setNotifications((items) => items.map((item) => ({ ...item, status_baca: true })));
        setUnreadCount(0);
    }

    async function handleLogout() {
        setToast(null);

        try {
            setIsLoggingOut(true);
            await logout();
            setIsLogoutModalOpen(false);
            navigate('/login', { replace: true });
        } catch (error) {
            setIsLogoutModalOpen(false);
            setToast({
                type: 'error',
                title: 'Logout gagal',
                message: error.response?.data?.message || 'Silakan coba lagi.',
            });
        } finally {
            setIsLoggingOut(false);
        }
    }

    // Menutup jika pengguna mengklik di luar area
    useEffect(() => {
        function handleClickOutside(event) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
                setIsOpen(false);
            }

            if (notifRef.current && !notifRef.current.contains(event.target)) {
                setIsNotifOpen(false);
            }
        }
        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, []);

    return (
        <>
        <header className="bg-white border-b border-gray-100 h-20 px-8 flex items-center justify-end w-full fixed sm:sticky top-0 z-30">
            <div className="flex items-center space-x-4">

                <div className="relative" ref={notifRef}>
                    {/* Notification Button */}
                    <button onClick={handleToggleNotifications} className="relative p-2.5 rounded-full border border-gray-200 text-gray-600 hover:bg-gray-50 transition-colors">
                        <Icon name="bell-outline" className="w-5 h-5" />
                        {unreadCount > 0 && (
                            <span className="absolute top-1.5 right-1.5 min-w-4 h-4 px-1 bg-rose-500 rounded-full text-white text-[10px] font-bold flex items-center justify-center border-2 border-white">
                                {unreadCount}
                            </span>
                        )}
                    </button>

                    {/* Pop-up Notification Dropdown */}
                    {isNotifOpen && (
                        <div className="absolute -right-33 sm:right-0 mt-3 w-95 sm:w-105 bg-white rounded-2xl shadow-2xl border border-gray-100 p-5 z-50 text-left">
                            {/* Header Pemberitahuan */}
                            <div className="flex items-center justify-between pb-3 border-b border-gray-100">
                                <div className="flex items-center space-x-2">
                                    <div className="p-1.5 bg-blue-50 text-[#0B3C65] rounded-lg">
                                        <Icon name="bell-outline" className="w-5 h-5" />
                                    </div>
                                    <div>
                                        <h3 className="text-base font-bold text-gray-900 leading-tight">Pemberitahuan</h3>
                                        <p className="text-xs text-gray-500 mt-0.5">
                                            {unreadCount > 0
                                                ? `${unreadCount} notifikasi belum dibaca`
                                                : 'Semua notifikasi sudah dibaca'}
                                        </p>
                                    </div>
                                </div>
                                <button
                                    onClick={handleMarkNotificationsAsRead}
                                    disabled={unreadCount === 0}
                                    className="text-xs font-semibold text-[#0B3C65] hover:underline disabled:text-gray-300 disabled:no-underline"
                                >
                                    Tandai Dibaca
                                </button>
                            </div>

                            {/* Notification List Items */}
                            <div className="space-y-3 max-h-90 overflow-y-auto pr-1 pt-3">
                                {notifications.length === 0 && (
                                    <p className="py-8 text-center text-xs text-gray-400">
                                        Belum ada notifikasi untuk Anda.
                                    </p>
                                )}

                                {notifications.map((notification) => (
                                    <div
                                        key={notification.id_notifikasi}
                                        className={`p-3.5 rounded-xl border relative ${
                                            notification.status_baca
                                                ? 'bg-gray-50/60 border-gray-100'
                                                : 'bg-blue-50/30 border-blue-100/50'
                                        }`}
                                    >
                                        <div className="flex items-center justify-between">
                                            <h4 className="text-xs font-bold text-gray-900">
                                                {notification.judul}
                                            </h4>
                                            <div className="flex items-center space-x-2 shrink-0">
                                                <span className="text-[11px] text-gray-400">
                                                    {formatRelativeTime(notification.tanggal)}
                                                </span>
                                                {!notification.status_baca && (
                                                    <span className="w-2 h-2 bg-blue-600 rounded-full"></span>
                                                )}
                                            </div>
                                        </div>
                                        <p className="text-[11px] text-gray-500 mt-1 leading-relaxed">
                                            {notification.pesan}
                                        </p>
                                    </div>
                                ))}
                            </div>

                            {/* Footer Dropdown */}
                            <div className="flex items-center justify-between pt-3 mt-3 border-t border-gray-100 text-[11px] text-gray-400">
                                <span>Notifikasi disimpan selama 30 hari</span>
                            </div>
                        </div>
                    )}
                </div>

                {/* Admin Profile Dropdown Container */}
                <div className="relative" ref={dropdownRef}>
                    <button
                        onClick={() => setIsOpen(!isOpen)}
                        className="flex items-center space-x-3 pl-4 border-l border-gray-200 focus:outline-none hover:bg-gray-100 py-2 transition-colors rounded-lg"
                    >
                        <div className="w-10 h-10 rounded-full bg-[#0B3C65] text-white flex items-center justify-center font-bold text-sm shadow-sm">
                            {initials}
                        </div>
                        <div className="hidden sm:block text-left">
                            <p className="text-sm font-bold text-gray-800 leading-none">{displayName}</p>
                            <p className="text-xs text-gray-400 mt-1">{user?.jabatan}</p>
                        </div>
                        <Icon name="chevron-down" className={`w-4 h-4 text-gray-400 ml-1 transition-transform duration-200 ${isOpen ? 'rotate-180' : ''}`} />
                    </button>

                    {/* Pop-up Dropdown Menu */}
                    {isOpen && (
                        <div className="absolute right-0 mt-3 w-72 bg-white rounded-2xl shadow-xl border border-gray-100 p-5 z-50">
                            {/* Profile Info Header */}
                            <div className="flex items-center space-x-3 pb-4 border-b border-gray-100">
                                <div className="w-12 h-12 rounded-xl bg-[#0B3C65] text-white flex items-center justify-center font-bold text-base shrink-0">
                                    {initials}
                                </div>
                                <div className="text-left overflow-hidden">
                                    <h4 className="text-base font-bold text-[#0B3C65] leading-tight truncate">
                                        {displayName}
                                    </h4>
                                    <p className="text-xs text-gray-400 mt-0.5 truncate">
                                        {user?.jabatan}
                                    </p>
                                </div>
                            </div>

                            {/* Menu Items */}
                            <div className="pt-2">
                                <Link
                                    to="/dashboard/profil"
                                    onClick={() => setIsOpen(false)}
                                    className="flex items-center space-x-3 py-3 px-2 text-[#0B3C65] font-semibold text-sm hover:bg-gray-50 rounded-lg transition-colors border-b border-gray-100"
                                >
                                    <Icon name="user" className="w-4 h-4 text-[#0B3C65]" />
                                    <span>Lihat Profil</span>
                                </Link>
                                <Link
                                    to="/dashboard/ubah-password"
                                    onClick={() => setIsOpen(false)}
                                    className="flex items-center space-x-3 py-3 px-2 text-[#0B3C65] font-semibold text-sm hover:bg-gray-50 rounded-lg transition-colors border-b border-gray-100"
                                >
                                    <Icon name="lock-keyhole" className="w-4 h-4 text-[#0B3C65]" />
                                    <span>Ubah Password</span>
                                </Link>

                                <button
                                    onClick={() => setIsLogoutModalOpen(true)}
                                    className="w-full flex items-center justify-between py-3 px-2 text-rose-500 font-semibold text-sm hover:bg-rose-50/50 rounded-lg transition-colors mt-1"
                                >
                                    <div className="flex items-center space-x-3">
                                        <Icon name="log-out" className="w-4 h-4 text-rose-400" />
                                        <span>Keluar / Logout</span>
                                    </div>
                                    <Icon name="chevron-right" className="w-4 h-4 text-rose-400" />
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
        </header>
        <Toast
            isOpen={Boolean(toast)}
            type={toast?.type}
            title={toast?.title}
            message={toast?.message}
            onClose={() => setToast(null)}
        />
        <Modal
            isOpen={isLogoutModalOpen}
            title="Konfirmasi Keluar Sesi"
            message="Sesi terenkripsi Anda akan diakhiri dan Anda perlu memasukkan kredensial kembali untuk mengakses sistem SIPANELA."
            icon="log-out"
            isLoading={isLoggingOut}
            onConfirm={handleLogout}
            onClose={() => setIsLogoutModalOpen(false)}
        />
        </>
    );
}

function formatRelativeTime(value) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return '';

    const diffMinutes = Math.floor((Date.now() - date.getTime()) / 60000);
    if (diffMinutes < 1) return 'Baru saja';
    if (diffMinutes < 60) return `${diffMinutes} menit yang lalu`;

    const diffHours = Math.floor(diffMinutes / 60);
    if (diffHours < 24) return `${diffHours} jam yang lalu`;

    const diffDays = Math.floor(diffHours / 24);
    if (diffDays < 30) return `${diffDays} hari yang lalu`;

    return date.toLocaleDateString('id-ID', { day: 'numeric', month: 'short', year: 'numeric' });
}