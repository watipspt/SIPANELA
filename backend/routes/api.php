<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\ArtikelController;
use App\Http\Controllers\Api\KategoriArtikelController;
use App\Http\Controllers\Api\ReportController;
use App\Http\Controllers\Api\SurveyController;
use App\Http\Controllers\Api\UserManagementController;
use Illuminate\Support\Facades\Route;

Route::middleware('throttle:6,1')->group(function () {
    Route::post('/register', [AuthController::class, 'register']);
    Route::post('/login', [AuthController::class, 'login']);
    Route::post('/mobile/login', [AuthController::class, 'mobileLogin']);
    Route::post('/forgot-password', [AuthController::class, 'forgotPassword']);
    Route::post('/verify-password-reset-otp', [AuthController::class, 'verifyPasswordResetOtp']);
    Route::post('/reset-password', [AuthController::class, 'resetPassword']);
});

Route::get('/public/articles', [ArtikelController::class, 'publicIndex']);
Route::get('/public/articles/{article}/image', [ArtikelController::class, 'publicImage'])->whereNumber('article');
Route::get('/public/articles/{article}', [ArtikelController::class, 'publicShow'])->whereNumber('article');
Route::get('/report-categories', [ReportController::class, 'categories']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::post('/mobile/logout', [AuthController::class, 'mobileLogout']);
    Route::get('/user', [AuthController::class, 'user']);
    Route::post('/change-password', [AuthController::class, 'changePassword']);
    Route::get('/notifications', [ReportController::class, 'notifications']);
    Route::patch('/notifications/read', [ReportController::class, 'markNotificationsAsRead']);
    Route::get('/reports', [ReportController::class, 'index']);
    Route::get('/reports/assignees', [ReportController::class, 'assignees']);
    Route::get('/reports/evidence/{evidence}', [ReportController::class, 'showEvidence'])->whereNumber('evidence');
    Route::get('/reports/{report}', [ReportController::class, 'show'])->whereNumber('report');
    Route::patch('/reports/{report}', [ReportController::class, 'update'])->whereNumber('report');
    Route::get('/my-reports', [ReportController::class, 'myLatestReport']);
    Route::get('/my-reports/evidence/{evidence}', [ReportController::class, 'showEvidence'])
        ->whereNumber('evidence')
        ->name('reports.evidence');
    Route::post('/reports', [ReportController::class, 'store']);
    Route::get('/surveys', [SurveyController::class, 'index']);
    Route::get('/surveys/{reportId}', [SurveyController::class, 'show'])->whereNumber('reportId');
    Route::post('/surveys/{reportId}', [SurveyController::class, 'store'])->whereNumber('reportId');

    Route::get('/categories', [KategoriArtikelController::class, 'index']);
    Route::post('/categories', [KategoriArtikelController::class, 'store']);
    Route::get('/categories/{category}', [KategoriArtikelController::class, 'show'])->whereNumber('category');
    Route::put('/categories/{category}', [KategoriArtikelController::class, 'update'])->whereNumber('category');
    Route::delete('/categories/{category}', [KategoriArtikelController::class, 'destroy'])->whereNumber('category');

    Route::get('/articles', [ArtikelController::class, 'index']);
    Route::get('/articles/{article}/image', [ArtikelController::class, 'image'])->whereNumber('article');
    Route::post('/articles', [ArtikelController::class, 'store']);
    Route::get('/articles/{article}', [ArtikelController::class, 'show'])->whereNumber('article');
    Route::put('/articles/{article}', [ArtikelController::class, 'update'])->whereNumber('article');
    Route::delete('/articles/{article}', [ArtikelController::class, 'destroy'])->whereNumber('article');

    Route::get('/users', [UserManagementController::class, 'index']);
    Route::post('/users', [UserManagementController::class, 'store']);
    Route::get('/users/{user}', [UserManagementController::class, 'show'])->whereNumber('user');
    Route::put('/users/{user}', [UserManagementController::class, 'update'])->whereNumber('user');
    Route::delete('/users/{user}', [UserManagementController::class, 'destroy'])->whereNumber('user');
});
