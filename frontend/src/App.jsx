import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext.jsx';
import ProtectedRoute from './components/common/ProtectedRoute.jsx';
import Beranda from './pages/landing/Beranda.jsx';
import Edukasi from './pages/landing/Edukasi/Edukasi.jsx';
import ArtikelDetail from './pages/landing/Edukasi/ArtikelDetail.jsx';
import Lapor from './pages/landing/Lapor/Lapor.jsx';
import Login from './pages/landing/login/Login.jsx';
import Register from './pages/landing/Register.jsx';
import Tentang from './pages/landing/Tentang.jsx';
import Dashboard from './pages/dashboard/Dashboard.jsx';
import LaporanMasuk from './pages/dashboard/laporan_masuk/LaporanMasuk.jsx';
import DetailLaporanMasuk from './pages/dashboard/laporan_masuk/DetailLaporanMasuk.jsx';
import KelolaKategori from './pages/dashboard/kelola_kategori/KelolaKategori.jsx';
import KelolaPengguna from './pages/dashboard/kelola_pengguna/KelolaPengguna.jsx';
import FormPengguna from './pages/dashboard/kelola_pengguna/FormPengguna.jsx';
import KelolaArtikel from './pages/dashboard/kelola_artikel/KelolaArtikel.jsx';
import FormKategori from './pages/dashboard/kelola_kategori/FormKategori.jsx';
const FormArtikel = lazy(() => import('./pages/dashboard/kelola_artikel/FormArtikel.jsx'));
import Rekapitulasi from './pages/dashboard/rekapitulasi/Rekapitulasi.jsx';
import Profil from './pages/dashboard/Profil.jsx';
import Status from './pages/dashboard/Status.jsx';
import SurveyKepuasan from './pages/dashboard/survei/SurveyKepuasan.jsx';
import DetailSurveyKepuasan from './pages/dashboard/survei/DetailSurveyKepuasan.jsx';
import UbahPassword from './pages/dashboard/UbahPassword.jsx';
import LupaPassword from './pages/landing/login/LupaPassword.jsx';
import VerifikasiOtp from './pages/landing/login/VerifikasiOtp.jsx';
import PasswordBaru from './pages/landing/login/PasswordBaru.jsx';

const ALL_ROLES = ['superadmin', 'petugas', 'pelapor'];
const ADMIN_AND_STAFF = ['superadmin', 'petugas'];
const SUPERADMIN = ['superadmin'];
const REPORTER = ['pelapor'];

function protect(element, allowedRoles = ALL_ROLES) {
  return <ProtectedRoute allowedRoles={allowedRoles}>{element}</ProtectedRoute>;
}

function protectLazy(element, allowedRoles) {
  return (
    <Suspense fallback={<p className="p-5 text-sm text-slate-600" role="status">Memuat formulir...</p>}>
      {protect(element, allowedRoles)}
    </Suspense>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Beranda />} />
          <Route path="/edukasi" element={<Edukasi />} />
          <Route path="/edukasi/artikel/:id" element={<ArtikelDetail />} />
          <Route path="/lapor" element={protect(<Lapor />)} />
          <Route path="/login" element={<Login />} />
          <Route path="/lupa-password" element={<LupaPassword />} />
          <Route path="/verifikasi-otp" element={<VerifikasiOtp />} />
          <Route path="/password-baru" element={<PasswordBaru />} />
          <Route path="/register" element={<Register />} />
          <Route path="/tentang" element={<Tentang />} />

          <Route path="/dashboard" element={protect(<Dashboard />, ALL_ROLES)} />
          <Route path="/dashboard/profil" element={protect(<Profil />)} />
          <Route path="/dashboard/ubah-password" element={protect(<UbahPassword />)} />
          <Route path="/dashboard/status" element={protect(<Status />, REPORTER)} />
          <Route path="/dashboard/survey" element={protect(<SurveyKepuasan />, ALL_ROLES)} />
          <Route path="/dashboard/survey/:ticketId" element={protect(<DetailSurveyKepuasan />, ALL_ROLES)} />
          <Route path="/dashboard/laporan" element={protect(<LaporanMasuk />, ADMIN_AND_STAFF)} />
          <Route path="/dashboard/laporan/:ticketId" element={protect(<DetailLaporanMasuk />, ADMIN_AND_STAFF)} />
          <Route path="/dashboard/rekapitulasi" element={protect(<Rekapitulasi />, ADMIN_AND_STAFF)} />
          <Route path="/dashboard/kategori" element={protect(<KelolaKategori />, SUPERADMIN)} />
          <Route path="/dashboard/kategori/tambah" element={protect(<FormKategori />, SUPERADMIN)} />
          <Route path="/dashboard/kategori/:id/edit" element={protect(<FormKategori mode="edit" />, SUPERADMIN)} />
          <Route path="/dashboard/pengguna" element={protect(<KelolaPengguna />, SUPERADMIN)} />
          <Route path="/dashboard/pengguna/tambah" element={protect(<FormPengguna mode="create" />, SUPERADMIN)} />
          <Route path="/dashboard/pengguna/:id/edit" element={protect(<FormPengguna mode="edit" />, SUPERADMIN)} />
          <Route path="/dashboard/artikel" element={protect(<KelolaArtikel />, ADMIN_AND_STAFF)} />
          <Route path="/dashboard/artikel/tambah" element={protectLazy(<FormArtikel />, ADMIN_AND_STAFF)} />
          <Route path="/dashboard/artikel/:id/edit" element={protectLazy(<FormArtikel mode="edit" />, ADMIN_AND_STAFF)} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
