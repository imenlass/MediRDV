package com.example.medirdv;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_TODAY = 1;
    private static final int FILTER_DATE = 2;

    private String userRole;
    private boolean isMedecin;
    private LinearLayout listContainer;
    private TextView tvCount;
    private TextView tvTotal;
    private TextView tvToday;
    private TextView chipAll;
    private TextView chipToday;
    private TextView chipDate;
    private View filterPill;
    private TextView tvFilterLabel;

    private int filterMode = FILTER_ALL;
    private String customDate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Intent intent = getIntent();
        userRole = intent.getStringExtra("user_role");
        String userName = intent.getStringExtra("user_name");
        String userEmail = intent.getStringExtra("user_email");
        isMedecin = SupabaseClient.ROLE_MEDECIN.equals(userRole);

        ((TextView) findViewById(R.id.tvRole)).setText(isMedecin ? "Medecin" : "Secretaire");
        ((TextView) findViewById(R.id.tvHello)).setText(
                isMedecin ? "Bonjour Dr. " + userName : "Bonjour " + userName);
        ((TextView) findViewById(R.id.tvEmail)).setText(userEmail);

        listContainer = findViewById(R.id.listContainer);
        tvCount = findViewById(R.id.tvCount);
        tvTotal = findViewById(R.id.tvTotal);
        tvToday = findViewById(R.id.tvToday);
        chipAll = findViewById(R.id.chipAll);
        chipToday = findViewById(R.id.chipToday);
        chipDate = findViewById(R.id.chipDate);
        filterPill = findViewById(R.id.filterPill);
        tvFilterLabel = findViewById(R.id.tvFilterLabel);

        chipAll.setOnClickListener(v -> setFilter(FILTER_ALL, null));
        chipToday.setOnClickListener(v -> setFilter(FILTER_TODAY, null));
        chipDate.setOnClickListener(v -> openDatePicker());
        filterPill.setOnClickListener(v -> setFilter(FILTER_ALL, null));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (!isMedecin) {
            fab.setVisibility(View.VISIBLE);
            fab.setOnClickListener(v -> {
                Intent i = new Intent(this, RdvFormActivity.class);
                i.putExtra("mode", "CREATE");
                i.putExtra("user_role", userRole);
                startActivity(i);
            });
        } else {
            fab.setVisibility(View.GONE);
        }

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            SessionManager.clear(this);
            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void setFilter(int mode, String date) {
        filterMode = mode;
        customDate = date;
        refresh();
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, y, m, d) -> {
                    String picked = String.format(Locale.FRANCE, "%02d/%02d/%04d", d, m + 1, y);
                    setFilter(FILTER_DATE, picked);
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private String todayString() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.FRANCE, "%02d/%02d/%04d",
                c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
    }

    private void refresh() {
        String today = todayString();

        SupabaseClient.countTotal(new SupabaseClient.Callback<Integer>() {
            @Override public void onSuccess(Integer n) { tvTotal.setText(String.valueOf(n)); }
            @Override public void onError(String m) { tvTotal.setText("0"); }
        });
        SupabaseClient.countByDate(today, new SupabaseClient.Callback<Integer>() {
            @Override public void onSuccess(Integer n) { tvToday.setText(String.valueOf(n)); }
            @Override public void onError(String m) { tvToday.setText("0"); }
        });

        chipAll.setSelected(filterMode == FILTER_ALL);
        chipToday.setSelected(filterMode == FILTER_TODAY);
        chipDate.setSelected(filterMode == FILTER_DATE);
        refreshChipColors();

        SupabaseClient.Callback<List<Rdv>> listCb = new SupabaseClient.Callback<List<Rdv>>() {
            @Override
            public void onSuccess(List<Rdv> rdvs) {
                tvCount.setText(rdvs.size() + (rdvs.size() > 1 ? " resultats" : " resultat"));
                renderList(rdvs);
            }

            @Override
            public void onError(String message) {
                tvCount.setText("0 resultat");
                listContainer.removeAllViews();
                TextView err = new TextView(HomeActivity.this);
                err.setText("Erreur : " + message);
                err.setGravity(Gravity.CENTER);
                err.setTextColor(getResources().getColor(R.color.medi_error));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(24);
                listContainer.addView(err, lp);
            }
        };

        switch (filterMode) {
            case FILTER_TODAY:
                filterPill.setVisibility(View.VISIBLE);
                tvFilterLabel.setText("Aujourd'hui * " + today);
                SupabaseClient.listRdvsByDate(today, listCb);
                break;
            case FILTER_DATE:
                filterPill.setVisibility(View.VISIBLE);
                tvFilterLabel.setText("Date * " + customDate);
                SupabaseClient.listRdvsByDate(customDate, listCb);
                break;
            default:
                filterPill.setVisibility(View.GONE);
                SupabaseClient.listRdvs(listCb);
                break;
        }
    }

    private void refreshChipColors() {
        int white = getResources().getColor(R.color.white);
        int dark = getResources().getColor(R.color.medi_text_primary);
        chipAll.setTextColor(chipAll.isSelected() ? white : dark);
        chipToday.setTextColor(chipToday.isSelected() ? white : dark);
        chipDate.setTextColor(chipDate.isSelected() ? white : dark);
    }

    private void renderList(List<Rdv> rdvs) {
        listContainer.removeAllViews();

        if (rdvs.isEmpty()) {
            TextView empty = new TextView(this);
            String message;
            if (filterMode != FILTER_ALL) {
                message = "Aucun rendez-vous pour ce filtre.";
            } else if (!isMedecin) {
                message = "Aucun rendez-vous.\nAppuyez sur + pour en creer un.";
            } else {
                message = "Aucun rendez-vous pour l'instant.";
            }
            empty.setText(message);
            empty.setGravity(Gravity.CENTER);
            empty.setTextColor(getResources().getColor(R.color.medi_text_secondary));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(40);
            lp.bottomMargin = dp(40);
            listContainer.addView(empty, lp);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (final Rdv rdv : rdvs) {
            View item = inflater.inflate(R.layout.item_rdv, listContainer, false);
            ((TextView) item.findViewById(R.id.tvTime)).setText(rdv.time);
            ((TextView) item.findViewById(R.id.tvDate)).setText(rdv.date);
            ((TextView) item.findViewById(R.id.tvPatient)).setText(rdv.patient);
            ((TextView) item.findViewById(R.id.tvMotif)).setText(rdv.motif);

            ImageView btnDelete = item.findViewById(R.id.btnDelete);

            item.setOnClickListener(v -> {
                Intent i = new Intent(this, RdvFormActivity.class);
                i.putExtra("mode", "EDIT");
                i.putExtra("rdv_id", rdv.id);
                i.putExtra("user_role", userRole);
                startActivity(i);
            });

            if (isMedecin) {
                btnDelete.setVisibility(View.GONE);
            } else {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> confirmDelete(rdv));
            }
            listContainer.addView(item);
        }
    }

    private void confirmDelete(Rdv rdv) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ce RDV ?")
                .setMessage(rdv.patient + " - " + rdv.date + " a " + rdv.time)
                .setPositiveButton("Supprimer", (d, w) ->
                        SupabaseClient.deleteRdv(rdv.id, new SupabaseClient.Callback<Boolean>() {
                            @Override public void onSuccess(Boolean ok) { refresh(); }
                            @Override public void onError(String m) {
                                new AlertDialog.Builder(HomeActivity.this)
                                        .setTitle("Erreur")
                                        .setMessage(m)
                                        .setPositiveButton("OK", null)
                                        .show();
                            }
                        }))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private int dp(int d) {
        return (int) (d * getResources().getDisplayMetrics().density);
    }
}
