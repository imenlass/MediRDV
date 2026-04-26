package com.example.medirdv;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class RdvFormActivity extends AppCompatActivity {
    private long rdvId = -1;
    private boolean editMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rdv_form);

        editMode = "EDIT".equals(getIntent().getStringExtra("mode"));
        rdvId = getIntent().getLongExtra("rdv_id", -1);
        boolean lockPatient = editMode &&
                SupabaseClient.ROLE_MEDECIN.equals(getIntent().getStringExtra("user_role"));

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvSubtitle = findViewById(R.id.tvSubtitle);
        ImageView ivBadge = findViewById(R.id.ivBadge);
        View infoBanner = findViewById(R.id.infoBanner);
        View patientInputBox = findViewById(R.id.patientInputBox);
        View patientReadCard = findViewById(R.id.patientReadCard);
        TextView tvPatientName = findViewById(R.id.tvPatientName);
        EditText etPatient = findViewById(R.id.etPatient);
        EditText etDate = findViewById(R.id.etDate);
        EditText etTime = findViewById(R.id.etTime);
        EditText etMotif = findViewById(R.id.etMotif);
        TextView tvError = findViewById(R.id.tvError);
        View btnSave = findViewById(R.id.btnSave);

        if (editMode) {
            tvTitle.setText("Modifier le RDV");
            tvSubtitle.setText("Reprogrammer ou mettre a jour");
            ivBadge.setImageResource(R.drawable.ic_edit);
            infoBanner.setVisibility(View.VISIBLE);

            SupabaseClient.getRdv(rdvId, new SupabaseClient.Callback<Rdv>() {
                @Override
                public void onSuccess(Rdv r) {
                    tvPatientName.setText(r.patient);
                    etPatient.setText(r.patient);
                    etDate.setText(r.date);
                    etTime.setText(r.time);
                    etMotif.setText(r.motif);
                }

                @Override
                public void onError(String message) {
                    tvError.setText(message);
                    tvError.setVisibility(View.VISIBLE);
                }
            });

            if (lockPatient) {
                patientInputBox.setVisibility(View.GONE);
                patientReadCard.setVisibility(View.VISIBLE);
            } else {
                patientInputBox.setVisibility(View.VISIBLE);
                patientReadCard.setVisibility(View.GONE);
            }
        } else {
            tvTitle.setText("Nouveau RDV");
            tvSubtitle.setText("Planifier un nouveau rendez-vous");
            ivBadge.setImageResource(R.drawable.ic_add_green);
            infoBanner.setVisibility(View.GONE);
            patientInputBox.setVisibility(View.VISIBLE);
            patientReadCard.setVisibility(View.GONE);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        etDate.setOnClickListener(v -> showDatePicker(etDate));
        etTime.setOnClickListener(v -> showTimePicker(etTime));

        btnSave.setOnClickListener(v -> {
            String patient = etPatient.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            String motif = etMotif.getText().toString().trim();
            if (patient.isEmpty() || date.isEmpty() || time.isEmpty() || motif.isEmpty()) {
                tvError.setText("Tous les champs sont obligatoires.");
                tvError.setVisibility(View.VISIBLE);
                return;
            }

            btnSave.setEnabled(false);
            SupabaseClient.Callback<?> onDone = new SupabaseClient.Callback<Object>() {
                @Override
                public void onSuccess(Object data) {
                    btnSave.setEnabled(true);
                    finish();
                }

                @Override
                public void onError(String message) {
                    btnSave.setEnabled(true);
                    tvError.setText(message);
                    tvError.setVisibility(View.VISIBLE);
                }
            };
            if (editMode) {
                SupabaseClient.updateRdv(rdvId, patient, date, time, motif,
                        new SupabaseClient.Callback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { btnSave.setEnabled(true); finish(); }
                            @Override public void onError(String m) {
                                btnSave.setEnabled(true);
                                tvError.setText(m);
                                tvError.setVisibility(View.VISIBLE);
                            }
                        });
            } else {
                SupabaseClient.createRdv(patient, date, time, motif,
                        new SupabaseClient.Callback<Long>() {
                            @Override public void onSuccess(Long id) { btnSave.setEnabled(true); finish(); }
                            @Override public void onError(String m) {
                                btnSave.setEnabled(true);
                                tvError.setText(m);
                                tvError.setVisibility(View.VISIBLE);
                            }
                        });
            }
        });
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, y, m, d) -> target.setText(
                        String.format(Locale.FRANCE, "%02d/%02d/%04d", d, m + 1, y)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showTimePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this,
                (view, h, min) -> target.setText(
                        String.format(Locale.FRANCE, "%02d:%02d", h, min)),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
        ).show();
    }
}
