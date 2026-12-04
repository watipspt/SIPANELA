package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public final class PasswordModels {

    private PasswordModels() {
    }

    public static class ForgotPasswordRequest {
        @SerializedName("email")
        private final String email;

        public ForgotPasswordRequest(String email) {
            this.email = email;
        }
    }

    public static class VerifyOtpRequest {
        @SerializedName("email")
        private final String email;

        @SerializedName("otp")
        private final String otp;

        public VerifyOtpRequest(String email, String otp) {
            this.email = email;
            this.otp = otp;
        }
    }

    public static class VerifyOtpData {
        @SerializedName("reset_token")
        private String resetToken;

        public String getResetToken() {
            return resetToken;
        }
    }

    public static class ResetPasswordRequest {
        @SerializedName("reset_token")
        private final String resetToken;

        @SerializedName("password")
        private final String password;

        @SerializedName("password_confirmation")
        private final String passwordConfirmation;

        public ResetPasswordRequest(String resetToken, String password, String passwordConfirmation) {
            this.resetToken = resetToken;
            this.password = password;
            this.passwordConfirmation = passwordConfirmation;
        }
    }

    public static class ChangePasswordRequest {
        @SerializedName("current_password")
        private final String currentPassword;

        @SerializedName("password")
        private final String password;

        @SerializedName("password_confirmation")
        private final String passwordConfirmation;

        public ChangePasswordRequest(String currentPassword, String password, String passwordConfirmation) {
            this.currentPassword = currentPassword;
            this.password = password;
            this.passwordConfirmation = passwordConfirmation;
        }
    }
}
