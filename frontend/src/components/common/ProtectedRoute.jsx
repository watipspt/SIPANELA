import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../contexts/authContext.js';

const ROLE_HOME = {
	superadmin: '/dashboard',
	petugas: '/dashboard',
	pelapor: '/dashboard/status',
};

export default function ProtectedRoute({ allowedRoles, children }) {
	const { user, isLoading, authError, refreshUser } = useAuth();
	const location = useLocation();

	if (isLoading) {
		return <div className="flex min-h-screen items-center justify-center">Memeriksa sesi...</div>;
	}

	if (authError) {
		return (
			<div className="flex min-h-screen flex-col items-center justify-center gap-3">
				<p role="alert">Sesi gagal diperiksa. Periksa koneksi lalu coba lagi.</p>
				<button type="button" onClick={refreshUser} className="text-[#0B3C65] underline">
					Coba lagi
				</button>
			</div>
		);
	}

	if (!user) {
		return <Navigate to="/login" state={{ from: location }} replace />;
	}

	if (allowedRoles && !allowedRoles.includes(user.role)) {
		return <Navigate to={ROLE_HOME[user.role] || '/'} replace />;
	}

	return children;
}
