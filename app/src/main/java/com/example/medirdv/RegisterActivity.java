package com.example.medirdv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class RegisterActivity extends AppCompatActivity {
    private String selectedRole = SupabaseClient.ROLE_MEDECIN;
    private View cardMedecin;
    private View cardSecretaire;

    private View seg1, seg2, seg3, seg4;
    private TextView tvStrengthLabel;
    private ImageView reqLengthIcon, reqUpperIcon, reqLowerIcon, reqDigitIcon, reqSymbolIcon;
    private TextView reqLengthText, reqUpperText, reqLowerText, reqDigitText, reqSymbolText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        cardMedecin = findViewById(R.id.cardMedecin);
        cardSecretaire = findViewById(R.id.cardSecretaire);
        refreshRoleSelection();

        cardMedecin.setOnClickListener(v -> {
            selectedRole = SupabaseClient.ROLE_MEDECIN;
            refreshRoleSelection();
        });
        cardSecretaire.setOnClickListener(v -> {
            selectedRole = SupabaseClient.ROLE_SECRETAIRE;
            refreshRoleSelection();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.linkLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        EditText etNom = findViewById(R.id.etNom);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirm = findViewById(R.id.etConfirm);
        ImageView btnTogglePassword = findViewById(R.id.btnTogglePassword);
        ImageView btnToggleConfirm = findViewById(R.id.btnToggleConfirm);
        TextView tvError = findViewById(R.id.tvError);
        View btnRegister = findViewById(R.id.btnRegister);

        seg1 = findViewById(R.id.strengthSeg1);
        seg2 = findViewById(R.id.strengthSeg2);
        seg3 = findViewById(R.id.strengthSeg3);
        seg4 = findViewById(R.id.strengthSeg4);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);
        reqLengthIcon = findViewById(R.id.reqLengthIcon);
        reqUpperIcon = findViewById(R.id.reqUpperIcon);
        reqLowerIcon = findViewById(R.id.reqLowerIcon);
        reqDigitIcon = findViewById(R.id.reqDigitIcon);
        reqSymbolIcon = findViewById(R.id.reqSymbolIcon);
        reqLengthText = findViewById(R.id.reqLengthText);
        reqUpperText = findViewById(R.id.reqUpperText);
        reqLowerText = findViewById(R.id.reqLowerText);
        reqDigitText = findViewById(R.id.reqDigitText);
        reqSymbolText = findViewById(R.id.reqSymbolText);

        updateStrengthUi(PasswordStrength.evaluate(""));
        etPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                updateStrengthUi(PasswordStrength.evaluate(s.toString()));
            }
        });

        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility(etPassword, btnTogglePassword));
        btnToggleConfirm.setOnClickListener(v -> togglePasswordVisibility(etConfirm, btnToggleConfirm));

        btnRegister.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (nom.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError(tvError, "Veuillez remplir tous les champs.");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError(tvError, "Email invalide.");
                return;
            }
            PasswordStrength ps = PasswordStrength.evaluate(password);
            if (!ps.isValid()) {
                showError(tvError, "Mot de passe trop faible. Respectez toutes les conditions ci-dessus.");
                return;
            }
            if (!password.equals(confirm)) {
                showError(tvError, "Les mots de passe ne correspondent pas.");
                return;
            }

            btnRegister.setEnabled(false);
            SupabaseClient.register(nom, email, password, selectedRole, new SupabaseClient.Callback<User>() {
                @Override
                public void onSuccess(User user) {
                    btnRegister.setEnabled(true);
                    tvError.setVisibility(View.GONE);
                    SessionManager.save(RegisterActivity.this, user.id);
                    Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
                    i.putExtra("user_id", user.id);
                    i.putExtra("user_name", user.nom);
                    i.putExtra("user_email", user.email);
                    i.putExtra("user_role", user.role);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    finish();
                }

                @Override
                public void onError(String message) {
                    btnRegister.setEnabled(true);
                    showError(tvError, message);
                }
            });
        });
    }

    private void refreshRoleSelection() {
        cardMedecin.setSelected(SupabaseClient.ROLE_MEDECIN.equals(selectedRole));
        cardSecretaire.setSelected(SupabaseClient.ROLE_SECRETAIRE.equals(selectedRole));
    }

    private void showError(TextView tv, String msg) {
        tv.setText(msg);
        tv.setVisibility(View.VISIBLE);
    }

    private void togglePasswordVisibility(EditText et, ImageView btn) {
        if (et.getTransformationMethod() == null) {
            et.setTransformationMethod(PasswordTransformationMethod.getInstance());
            btn.setImageResource(R.drawable.ic_visibility_off);
        } else {
            et.setTransformationMethod(null);
            btn.setImageResource(R.drawable.ic_visibility);
        }
        et.setSelection(et.getText().length());
    }

    private void updateStrengthUi(PasswordStrength ps) {
        int filled;
        int colorRes;
        String label;
        switch (ps.level) {
            case PasswordStrength.LEVEL_WEAK:
                filled = 1; colorRes = R.drawable.bg_strength_segment_weak;
                label = "Faible"; break;
            case PasswordStrength.LEVEL_FAIR:
                filled = 2; colorRes = R.drawable.bg_strength_segment_fair;
                label = "Moyen"; break;
            case PasswordStrength.LEVEL_GOOD:
                filled = 3; colorRes = R.drawable.bg_strength_segment_good;
                label = "Bon"; break;
            case PasswordStrength.LEVEL_STRONG:
                filled = 4; colorRes = R.drawable.bg_strength_segment_strong;
                label = "Fort"; break;
            default:
                filled = 0; colorRes = 0;
                label = "Sécurité du mot de passe"; break;
        }
        paintSegment(seg1, filled >= 1 ? colorRes : 0);
        paintSegment(seg2, filled >= 2 ? colorRes : 0);
        paintSegment(seg3, filled >= 3 ? colorRes : 0);
        paintSegment(seg4, filled >= 4 ? colorRes : 0);

        tvStrengthLabel.setText(label);
        int textColor;
        switch (ps.level) {
            case PasswordStrength.LEVEL_WEAK:   textColor = R.color.medi_strength_weak; break;
            case PasswordStrength.LEVEL_FAIR:   textColor = R.color.medi_strength_fair; break;
            case PasswordStrength.LEVEL_GOOD:   textColor = R.color.medi_strength_good; break;
            case PasswordStrength.LEVEL_STRONG: textColor = R.color.medi_strength_strong; break;
            default:                            textColor = R.color.medi_text_secondary; break;
        }
        tvStrengthLabel.setTextColor(ContextCompat.getColor(this, textColor));

        applyRequirement(reqLengthIcon, reqLengthText, ps.hasMinLength);
        applyRequirement(reqUpperIcon,  reqUpperText,  ps.hasUpperCase);
        applyRequirement(reqLowerIcon,  reqLowerText,  ps.hasLowerCase);
        applyRequirement(reqDigitIcon,  reqDigitText,  ps.hasDigit);
        applyRequirement(reqSymbolIcon, reqSymbolText, ps.hasSymbol);
    }

    private void paintSegment(View v, int drawableRes) {
        if (drawableRes == 0) {
            v.setBackgroundResource(R.drawable.bg_strength_segment_track);
        } else {
            v.setBackgroundResource(drawableRes);
        }
    }

    private void applyRequirement(ImageView icon, TextView text, boolean satisfied) {
        if (satisfied) {
            icon.setImageResource(R.drawable.ic_check_circle);
            text.setTextColor(ContextCompat.getColor(this, R.color.medi_strength_strong));
        } else {
            icon.setImageResource(R.drawable.ic_circle_outline);
            text.setTextColor(ContextCompat.getColor(this, R.color.medi_check_inactive));
        }
    }
}
