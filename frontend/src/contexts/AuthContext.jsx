import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { getCurrentUser, logout as logoutRequest } from '../services/authService.js';
import { AuthContext } from './authContext.js';

export function AuthProvider({ children }) {
	const [user, setUser] = useState(null);
	const [isLoading, setIsLoading] = useState(true);
	const [authError, setAuthError] = useState(null);
	const authRequestId = useRef(0);

	const refreshUser = useCallback(async () => {
		const requestId = ++authRequestId.current;
		setIsLoading(true);
		setAuthError(null);

		try {
			const response = await getCurrentUser();
			if (authRequestId.current === requestId) {
				setUser(response.user);
			}
		} catch (error) {
			if (authRequestId.current !== requestId) {
				return;
			}

			if (error.response?.status === 401) {
				setUser(null);
			} else {
				setAuthError(error);
			}
		} finally {
			if (authRequestId.current === requestId) {
				setIsLoading(false);
			}
		}
	}, []);

	useEffect(() => {
		let isActive = true;
		const requestId = ++authRequestId.current;

		function handleUnauthorized() {
			authRequestId.current += 1;
			setUser(null);
			setAuthError(null);
			setIsLoading(false);
		}

		window.addEventListener('auth:unauthorized', handleUnauthorized);
		getCurrentUser()
			.then((response) => {
				if (isActive && authRequestId.current === requestId) {
					setUser(response.user);
				}
			})
			.catch((error) => {
				if (!isActive || authRequestId.current !== requestId) {
					return;
				}

				if (error.response?.status === 401) {
					setUser(null);
				} else {
					setAuthError(error);
				}
			})
			.finally(() => {
				if (isActive && authRequestId.current === requestId) {
					setIsLoading(false);
				}
			});

		return () => {
			isActive = false;
			if (authRequestId.current === requestId) {
				authRequestId.current += 1;
			}
			window.removeEventListener('auth:unauthorized', handleUnauthorized);
		};
	}, []);

	const logout = useCallback(async () => {
		const requestId = ++authRequestId.current;

		try {
			await logoutRequest();
			if (authRequestId.current === requestId) {
				setUser(null);
				setAuthError(null);
			}
		} finally {
			if (authRequestId.current === requestId) {
				setIsLoading(false);
			}
		}
	}, []);

	const setAuthenticatedUser = useCallback((authenticatedUser) => {
		authRequestId.current += 1;
		setUser(authenticatedUser);
		setAuthError(null);
		setIsLoading(false);
	}, []);

	const value = useMemo(() => ({
		user,
		isLoading,
		authError,
		refreshUser,
		setAuthenticatedUser,
		logout,
	}), [user, isLoading, authError, refreshUser, setAuthenticatedUser, logout]);

	return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
