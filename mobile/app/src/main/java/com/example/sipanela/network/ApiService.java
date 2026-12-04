package com.example.sipanela.network;

import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.ArticleModels;
import com.example.sipanela.network.model.LoginData;
import com.example.sipanela.network.model.LoginRequest;
import com.example.sipanela.network.model.NotificationModels;
import com.example.sipanela.network.model.PasswordModels;
import com.example.sipanela.network.model.RegisterRequest;
import com.example.sipanela.network.model.ReportCategoriesData;
import com.example.sipanela.network.model.ReportModels;
import com.example.sipanela.network.model.SurveyModels;
import com.example.sipanela.network.model.UserData;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    @POST("register")
    Call<ApiResponse<UserData>> register(@Body RegisterRequest request);

    @POST("mobile/login")
    Call<ApiResponse<LoginData>> mobileLogin(@Body LoginRequest request);

    @POST("mobile/logout")
    Call<ApiResponse<Object>> mobileLogout();

    @GET("user")
    Call<ApiResponse<UserData>> getUser();

    @POST("change-password")
    Call<ApiResponse<Object>> changePassword(@Body PasswordModels.ChangePasswordRequest request);

    @POST("forgot-password")
    Call<ApiResponse<Object>> forgotPassword(@Body PasswordModels.ForgotPasswordRequest request);

    @POST("verify-password-reset-otp")
    Call<ApiResponse<PasswordModels.VerifyOtpData>> verifyPasswordResetOtp(@Body PasswordModels.VerifyOtpRequest request);

    @POST("reset-password")
    Call<ApiResponse<Object>> resetPassword(@Body PasswordModels.ResetPasswordRequest request);

    @GET("report-categories")
    Call<ApiResponse<ReportCategoriesData>> getReportCategories();

    @Multipart
    @POST("reports")
    Call<ApiResponse<ReportModels.CreateReportData>> createReport(
            @Part("category") RequestBody category,
            @Part("description") RequestBody description,
            @Part("dateTime") RequestBody dateTime,
            @Part("zone") RequestBody zone,
            @Part("specificLocation") RequestBody specificLocation,
            @Part MultipartBody.Part attachment
    );

    @GET("my-reports")
    Call<ApiResponse<ReportModels.MyReportsData>> getMyReports();

    @GET("surveys")
    Call<ApiResponse<SurveyModels.SurveysData>> getSurveys();

    @GET("surveys/{reportId}")
    Call<ApiResponse<SurveyModels.SurveyDetailData>> getSurveyDetail(@Path("reportId") int reportId);

    @POST("surveys/{reportId}")
    Call<ApiResponse<SurveyModels.SurveyDetailData>> submitSurvey(
            @Path("reportId") int reportId,
            @Body SurveyModels.SubmitSurveyRequest request
    );

    @GET("notifications")
    Call<ApiResponse<NotificationModels.NotificationsData>> getNotifications();

    @PATCH("notifications/read")
    Call<ApiResponse<Object>> markNotificationsAsRead();

    @GET("public/articles")
    Call<ApiResponse<ArticleModels.ArticlesData>> getPublicArticles();

    @GET("public/articles/{article}")
    Call<ApiResponse<ArticleModels.ArticleDetailData>> getPublicArticleDetail(@Path("article") int articleId);
}
