package com.example.sipanela;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.ReportCategoriesData;
import com.example.sipanela.network.model.ReportModels;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateReportActivity extends AppCompatActivity {

    private ImageView btnBack;
    private int currentStep = 1;

    // Stepper Views
    private FrameLayout step1IconContainer, step2IconContainer, step3IconContainer;
    private TextView tvStep1Number, tvStep2Number, tvStep3Number, tvStep1Label, tvStep2Label, tvStep3Label;
    private ImageView ivStep1Check, ivStep2Check, ivStep3Check;

    // Step 1 Views
    private LinearLayout layoutFormStep1, layoutBottomStep1;
    private Spinner spinnerCategory;
    private EditText etEventTime, etChronology;
    private TextView tvCharCount;
    private LinearLayout btnUploadEvidence;
    private MaterialButton btnNextStep1;

    // Step 2 Views
    private LinearLayout layoutFormStep2, layoutBottomStep2;
    private Spinner spinnerBuilding;
    private EditText etLandmark;
    private MaterialButton btnNextStep2, btnPrevStep2;

    // Step 3 Views
    private LinearLayout layoutFormStep3, layoutBottomStep3;
    private CheckBox cbStatement1, cbStatement2;
    private TextView tvStatement1, tvStatement2;
    private MaterialButton btnSubmitReport, btnPrevStep3;

    // Step 4 Views
    private LinearLayout layoutFormStep4, layoutBottomStep4;
    private TextView tvSuccessSubtitle, tvLogTimestamp, tvNextStepItem1;
    private MaterialButton btnTrackStatus, btnCreateNewReport;

    private Uri selectedEvidenceUri = null;
    private String selectedEventDateTimeIso = null;
    private ActivityResultLauncher<String> evidencePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_report);

        evidencePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                this::handleSelectedEvidence
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupSpinners();
        setupListeners();
        setupBackPressed();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);

        // Stepper
        step1IconContainer = findViewById(R.id.step1IconContainer);
        step2IconContainer = findViewById(R.id.step2IconContainer);
        step3IconContainer = findViewById(R.id.step3IconContainer);
        tvStep1Number = findViewById(R.id.tvStep1Number);
        tvStep2Number = findViewById(R.id.tvStep2Number);
        tvStep3Number = findViewById(R.id.tvStep3Number);
        tvStep1Label = findViewById(R.id.tvStep1Label);
        tvStep2Label = findViewById(R.id.tvStep2Label);
        tvStep3Label = findViewById(R.id.tvStep3Label);
        ivStep1Check = findViewById(R.id.ivStep1Check);
        ivStep2Check = findViewById(R.id.ivStep2Check);
        ivStep3Check = findViewById(R.id.ivStep3Check);

        // Step 1
        layoutFormStep1 = findViewById(R.id.layoutFormStep1);
        layoutBottomStep1 = findViewById(R.id.layoutBottomStep1);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etEventTime = findViewById(R.id.etEventTime);
        etChronology = findViewById(R.id.etChronology);
        tvCharCount = findViewById(R.id.tvCharCount);
        btnUploadEvidence = findViewById(R.id.btnUploadEvidence);
        btnNextStep1 = findViewById(R.id.btnNextStep1);

        // Step 2
        layoutFormStep2 = findViewById(R.id.layoutFormStep2);
        layoutBottomStep2 = findViewById(R.id.layoutBottomStep2);
        spinnerBuilding = findViewById(R.id.spinnerBuilding);
        etLandmark = findViewById(R.id.etLandmark);
        btnNextStep2 = findViewById(R.id.btnNextStep2);
        btnPrevStep2 = findViewById(R.id.btnPrevStep2);

        // Step 3
        layoutFormStep3 = findViewById(R.id.layoutFormStep3);
        layoutBottomStep3 = findViewById(R.id.layoutBottomStep3);
        cbStatement1 = findViewById(R.id.cbStatement1);
        cbStatement2 = findViewById(R.id.cbStatement2);
        tvStatement1 = findViewById(R.id.tvStatement1);
        tvStatement2 = findViewById(R.id.tvStatement2);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);
        btnPrevStep3 = findViewById(R.id.btnPrevStep3);

        if (tvStatement1 != null) {
            tvStatement1.setText(Html.fromHtml(getString(R.string.report_statement_1), Html.FROM_HTML_MODE_LEGACY));
        }

        // Step 4
        layoutFormStep4 = findViewById(R.id.layoutFormStep4);
        layoutBottomStep4 = findViewById(R.id.layoutBottomStep4);
        tvSuccessSubtitle = findViewById(R.id.tvSuccessSubtitle);
        tvLogTimestamp = findViewById(R.id.tvLogTimestamp);
        tvNextStepItem1 = findViewById(R.id.tvNextStepItem1);
        btnTrackStatus = findViewById(R.id.btnTrackStatus);
        btnCreateNewReport = findViewById(R.id.btnCreateNewReport);

        if (tvSuccessSubtitle != null) {
            tvSuccessSubtitle.setText(Html.fromHtml(getString(R.string.report_success_subtitle), Html.FROM_HTML_MODE_LEGACY));
        }

        if (tvNextStepItem1 != null) {
            tvNextStepItem1.setText(Html.fromHtml(getString(R.string.report_next_steps_item1), Html.FROM_HTML_MODE_LEGACY));
        }
    }

    private void setupSpinners() {
        // Category Spinner
        String[] categories = new String[]{
                "-- Pilih Kategori Pelanggaran --",
                "Pengedaran Narkotika",
                "Penyalahgunaan Narkotika",
                "Minuman Keras",
                "Lainnya"
        };
        setupCustomSpinner(spinnerCategory, categories);
        loadCategoriesFromApi();

        // Building Spinner
        String[] buildings = new String[]{
                "Pilih salah satu zona/gedung kampus POLINELA...",
                "Gedung GSG POLINELA",
                "Gedung Direktorat",
                "Gedung Kuliah Bersama",
                "Perpustakaan",
                "Laboratorium",
                "Area Parkir",
                "Lapangan / Ruang Terbuka",
                "Area lainnya"
        };
        setupCustomSpinner(spinnerBuilding, buildings);
    }

    private void setupCustomSpinner(Spinner spinner, String[] items) {
        if (spinner == null) return;

        spinner.setPopupBackgroundResource(R.drawable.bg_spinner_popup);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                R.layout.item_spinner_selected,
                items
        ) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setBackgroundColor(Color.WHITE);
                if (position == 0) {
                    tv.setTextColor(Color.parseColor("#94A3B8"));
                } else {
                    tv.setTextColor(Color.parseColor("#0C355A"));
                }
                return view;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    tv.setTextColor(Color.parseColor("#94A3B8"));
                } else {
                    tv.setTextColor(Color.parseColor("#0C355A"));
                }
                return view;
            }
        };

        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinner.setAdapter(adapter);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> handleBackNavigation());
        }

        if (etEventTime != null) {
            etEventTime.setOnClickListener(v -> showDateTimePicker());
        }

        if (etChronology != null && tvCharCount != null) {
            etChronology.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    int length = s != null ? s.length() : 0;
                    tvCharCount.setText(length + " / 2000 Karakter");
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (btnUploadEvidence != null) {
            btnUploadEvidence.setOnClickListener(v -> evidencePickerLauncher.launch("image/*"));
        }

        if (btnNextStep1 != null) {
            btnNextStep1.setOnClickListener(v -> {
                if (validateStep1()) {
                    switchToStep(2);
                }
            });
        }

        if (btnNextStep2 != null) {
            btnNextStep2.setOnClickListener(v -> {
                if (validateStep2()) {
                    switchToStep(3);
                }
            });
        }

        if (btnPrevStep2 != null) {
            btnPrevStep2.setOnClickListener(v -> switchToStep(1));
        }

        if (btnPrevStep3 != null) {
            btnPrevStep3.setOnClickListener(v -> switchToStep(2));
        }

        if (btnSubmitReport != null) {
            btnSubmitReport.setOnClickListener(v -> submitReport());
        }

        if (btnTrackStatus != null) {
            btnTrackStatus.setOnClickListener(v -> {
                Intent intent = new Intent(CreateReportActivity.this, StatusActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (btnCreateNewReport != null) {
            btnCreateNewReport.setOnClickListener(v -> resetFormToStep1());
        }
    }

    private void submitReport() {
        if (cbStatement1 != null && !cbStatement1.isChecked()) {
            Toast.makeText(this, "Silakan centang persetujuan pertama", Toast.LENGTH_SHORT).show();
            return;
        }
        if (cbStatement2 != null && !cbStatement2.isChecked()) {
            Toast.makeText(this, "Silakan centang persetujuan kedua", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = spinnerCategory != null && spinnerCategory.getSelectedItem() != null
                ? spinnerCategory.getSelectedItem().toString().trim()
                : "";
        String description = etChronology != null ? etChronology.getText().toString().trim() : "";
        String zone = spinnerBuilding != null && spinnerBuilding.getSelectedItem() != null
                ? spinnerBuilding.getSelectedItem().toString().trim()
                : "";
        String specificLocation = etLandmark != null ? etLandmark.getText().toString().trim() : "";
        String dateTime = selectedEventDateTimeIso != null ? selectedEventDateTimeIso : "";

        if (specificLocation.length() > 150) {
            Toast.makeText(this, "Detail patokan maksimal 150 karakter", Toast.LENGTH_SHORT).show();
            return;
        }
        if (description.length() > 2000) {
            Toast.makeText(this, "Kronologi kejadian maksimal 2000 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        MultipartBody.Part attachmentPart = null;
        if (selectedEvidenceUri != null) {
            try {
                attachmentPart = ApiUtils.createImagePart(this, selectedEvidenceUri, "attachment");
            } catch (IOException e) {
                Toast.makeText(this, e.getMessage() != null ? e.getMessage() : "Gagal memproses foto bukti", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (btnSubmitReport != null) {
            btnSubmitReport.setEnabled(false);
        }

        ApiClient.getApiService(this).createReport(
                ApiUtils.textPart(category),
                ApiUtils.textPart(description),
                ApiUtils.textPart(dateTime),
                ApiUtils.textPart(zone),
                ApiUtils.textPart(specificLocation),
                attachmentPart
        ).enqueue(new Callback<ApiResponse<ReportModels.CreateReportData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ReportModels.CreateReportData>> call,
                    @NonNull Response<ApiResponse<ReportModels.CreateReportData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSubmitReport != null) btnSubmitReport.setEnabled(true);

                ApiResponse<ReportModels.CreateReportData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()) {
                    if (tvLogTimestamp != null) {
                        String serverTime = body.getData() != null && body.getData().getReport() != null
                                ? body.getData().getReport().getTanggalLaporan()
                                : null;
                        if (serverTime != null && !serverTime.trim().isEmpty()) {
                            tvLogTimestamp.setText(ApiUtils.formatIndonesianDateTime(serverTime));
                        } else {
                            Calendar c = Calendar.getInstance();
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", new Locale("id", "ID"));
                            tvLogTimestamp.setText(sdf.format(c.getTime()));
                        }
                    }
                    switchToStep(4);
                } else if (response.code() == 401) {
                    new SessionManager(CreateReportActivity.this).clearSession();
                    Toast.makeText(CreateReportActivity.this, "Sesi Anda telah berakhir. Silakan masuk kembali.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CreateReportActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(CreateReportActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ReportModels.CreateReportData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSubmitReport != null) btnSubmitReport.setEnabled(true);
                Toast.makeText(CreateReportActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCategoriesFromApi() {
        ApiClient.getApiService(this).getReportCategories().enqueue(new Callback<ApiResponse<ReportCategoriesData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ReportCategoriesData>> call,
                    @NonNull Response<ApiResponse<ReportCategoriesData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<ReportCategoriesData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()
                        && body.getData() != null && body.getData().getCategories() != null
                        && !body.getData().getCategories().isEmpty()) {
                    List<String> items = new ArrayList<>();
                    items.add("-- Pilih Kategori Pelanggaran --");
                    items.addAll(body.getData().getCategories());
                    setupCustomSpinner(spinnerCategory, items.toArray(new String[0]));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ReportCategoriesData>> call, @NonNull Throwable t) {
                // Gunakan fallback kategori yang sudah dimuat
            }
        });
    }

    private void handleSelectedEvidence(Uri uri) {
        if (uri == null) {
            return;
        }
        String mimeType = getContentResolver().getType(uri);
        if (mimeType == null || (!mimeType.equals("image/jpeg") && !mimeType.equals("image/png") && !mimeType.equals("image/jpg"))) {
            Toast.makeText(this, "Format foto harus JPG atau PNG", Toast.LENGTH_SHORT).show();
            return;
        }
        long size = ApiUtils.queryFileSize(this, uri);
        if (size > ApiUtils.MAX_ATTACHMENT_BYTES) {
            Toast.makeText(this, "Ukuran foto maksimal 10 MB", Toast.LENGTH_SHORT).show();
            return;
        }
        selectedEvidenceUri = uri;
        String fileName = ApiUtils.queryFileName(this, uri);
        Toast.makeText(this, "Foto bukti dipilih: " + (fileName != null ? fileName : "gambar"), Toast.LENGTH_SHORT).show();
    }

    private void resetFormToStep1() {
        selectedEvidenceUri = null;
        selectedEventDateTimeIso = null;
        if (spinnerCategory != null) spinnerCategory.setSelection(0);
        if (etEventTime != null) etEventTime.setText("");
        if (etChronology != null) etChronology.setText("");
        if (spinnerBuilding != null) spinnerBuilding.setSelection(0);
        if (etLandmark != null) etLandmark.setText("");
        if (cbStatement1 != null) cbStatement1.setChecked(true);
        if (cbStatement2 != null) cbStatement2.setChecked(true);
        switchToStep(1);
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    private void handleBackNavigation() {
        if (currentStep == 4) {
            finish();
        } else if (currentStep == 3) {
            switchToStep(2);
        } else if (currentStep == 2) {
            switchToStep(1);
        } else {
            finish();
        }
    }

    private void switchToStep(int step) {
        currentStep = step;
        if (step == 1) {
            layoutFormStep1.setVisibility(View.VISIBLE);
            layoutFormStep2.setVisibility(View.GONE);
            layoutFormStep3.setVisibility(View.GONE);
            layoutFormStep4.setVisibility(View.GONE);
            layoutBottomStep1.setVisibility(View.VISIBLE);
            layoutBottomStep2.setVisibility(View.GONE);
            layoutBottomStep3.setVisibility(View.GONE);
            layoutBottomStep4.setVisibility(View.GONE);

            // Stepper Step 1 Active
            step1IconContainer.setBackgroundResource(R.drawable.bg_circle_step_active);
            tvStep1Number.setVisibility(View.VISIBLE);
            tvStep1Number.setTextColor(Color.WHITE);
            ivStep1Check.setVisibility(View.GONE);
            tvStep1Label.setTextColor(Color.parseColor("#0C355A"));

            // Stepper Step 2 Inactive
            step2IconContainer.setBackgroundResource(R.drawable.bg_circle_step_inactive);
            tvStep2Number.setVisibility(View.VISIBLE);
            tvStep2Number.setTextColor(Color.parseColor("#94A3B8"));
            ivStep2Check.setVisibility(View.GONE);
            tvStep2Label.setTextColor(Color.parseColor("#94A3B8"));

            // Stepper Step 3 Inactive
            step3IconContainer.setBackgroundResource(R.drawable.bg_circle_step_inactive);
            tvStep3Number.setVisibility(View.VISIBLE);
            tvStep3Number.setTextColor(Color.parseColor("#94A3B8"));
            if (ivStep3Check != null) ivStep3Check.setVisibility(View.GONE);
            tvStep3Label.setTextColor(Color.parseColor("#94A3B8"));
        } else if (step == 2) {
            layoutFormStep1.setVisibility(View.GONE);
            layoutFormStep2.setVisibility(View.VISIBLE);
            layoutFormStep3.setVisibility(View.GONE);
            layoutFormStep4.setVisibility(View.GONE);
            layoutBottomStep1.setVisibility(View.GONE);
            layoutBottomStep2.setVisibility(View.VISIBLE);
            layoutBottomStep3.setVisibility(View.GONE);
            layoutBottomStep4.setVisibility(View.GONE);

            // Stepper Step 1 Completed
            step1IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep1Number.setVisibility(View.GONE);
            ivStep1Check.setVisibility(View.VISIBLE);
            tvStep1Label.setTextColor(Color.parseColor("#10B981"));

            // Stepper Step 2 Active
            step2IconContainer.setBackgroundResource(R.drawable.bg_circle_step_active);
            tvStep2Number.setVisibility(View.VISIBLE);
            ivStep2Check.setVisibility(View.GONE);
            tvStep2Number.setTextColor(Color.WHITE);
            tvStep2Label.setTextColor(Color.parseColor("#0C355A"));

            // Stepper Step 3 Inactive
            step3IconContainer.setBackgroundResource(R.drawable.bg_circle_step_inactive);
            tvStep3Number.setVisibility(View.VISIBLE);
            tvStep3Number.setTextColor(Color.parseColor("#94A3B8"));
            if (ivStep3Check != null) ivStep3Check.setVisibility(View.GONE);
            tvStep3Label.setTextColor(Color.parseColor("#94A3B8"));
        } else if (step == 3) {
            layoutFormStep1.setVisibility(View.GONE);
            layoutFormStep2.setVisibility(View.GONE);
            layoutFormStep3.setVisibility(View.VISIBLE);
            layoutFormStep4.setVisibility(View.GONE);
            layoutBottomStep1.setVisibility(View.GONE);
            layoutBottomStep2.setVisibility(View.GONE);
            layoutBottomStep3.setVisibility(View.VISIBLE);
            layoutBottomStep4.setVisibility(View.GONE);

            // Stepper Step 1 Completed
            step1IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep1Number.setVisibility(View.GONE);
            ivStep1Check.setVisibility(View.VISIBLE);
            tvStep1Label.setTextColor(Color.parseColor("#10B981"));

            // Stepper Step 2 Completed
            step2IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep2Number.setVisibility(View.GONE);
            ivStep2Check.setVisibility(View.VISIBLE);
            tvStep2Label.setTextColor(Color.parseColor("#10B981"));

            // Stepper Step 3 Active
            step3IconContainer.setBackgroundResource(R.drawable.bg_circle_step_active);
            tvStep3Number.setVisibility(View.VISIBLE);
            tvStep3Number.setTextColor(Color.WHITE);
            if (ivStep3Check != null) ivStep3Check.setVisibility(View.GONE);
            tvStep3Label.setTextColor(Color.parseColor("#0C355A"));
        } else if (step == 4) {
            layoutFormStep1.setVisibility(View.GONE);
            layoutFormStep2.setVisibility(View.GONE);
            layoutFormStep3.setVisibility(View.GONE);
            layoutFormStep4.setVisibility(View.VISIBLE);
            layoutBottomStep1.setVisibility(View.GONE);
            layoutBottomStep2.setVisibility(View.GONE);
            layoutBottomStep3.setVisibility(View.GONE);
            layoutBottomStep4.setVisibility(View.VISIBLE);

            // Stepper Step 1 Completed
            step1IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep1Number.setVisibility(View.GONE);
            ivStep1Check.setVisibility(View.VISIBLE);
            tvStep1Label.setTextColor(Color.parseColor("#10B981"));

            // Stepper Step 2 Completed
            step2IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep2Number.setVisibility(View.GONE);
            ivStep2Check.setVisibility(View.VISIBLE);
            tvStep2Label.setTextColor(Color.parseColor("#10B981"));

            // Stepper Step 3 Completed
            step3IconContainer.setBackgroundResource(R.drawable.bg_circle_step_completed);
            tvStep3Number.setVisibility(View.GONE);
            if (ivStep3Check != null) ivStep3Check.setVisibility(View.VISIBLE);
            tvStep3Label.setTextColor(Color.parseColor("#10B981"));
        }
    }

    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (timeView, selectedHour, selectedMinute) -> {
                selectedEventDateTimeIso = String.format(Locale.US, "%04d-%02d-%02dT%02d:%02d:00",
                        selectedYear, selectedMonth + 1, selectedDay, selectedHour, selectedMinute);
                String formatted = String.format(Locale.getDefault(), "%02d/%02d/%04d, %02d:%02d",
                        selectedDay, selectedMonth + 1, selectedYear, selectedHour, selectedMinute);
                etEventTime.setText(formatted);
            }, hour, minute, true);
            timePickerDialog.show();
        }, year, month, day);

        datePickerDialog.show();
    }

    private boolean validateStep1() {
        if (spinnerCategory != null && spinnerCategory.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih kategori jenis pelanggaran", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (etEventTime != null && etEventTime.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Silakan pilih waktu kejadian", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (etChronology != null && etChronology.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Silakan isi kronologi kejadian", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private boolean validateStep2() {
        if (spinnerBuilding != null && spinnerBuilding.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih gedung/zona kampus POLINELA", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (etLandmark != null) {
            String text = etLandmark.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Silakan isi detail patokan spesifik", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (text.length() < 10) {
                Toast.makeText(this, "Detail patokan minimal 10 karakter", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        return true;
    }
}
