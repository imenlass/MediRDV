package com.example.medirdv;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnLogin).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        findViewById(R.id.btnRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        long savedId = SessionManager.getUserId(this);
        if (savedId > 0) {
            SupabaseClient.getUserById(savedId, new SupabaseClient.Callback<User>() {
                @Override
                public void onSuccess(User user) {
                    Intent i = new Intent(MainActivity.this, HomeActivity.class);
                    i.putExtra("user_id", user.id);
                    i.putExtra("user_name", user.nom);
                    i.putExtra("user_email", user.email);
                    i.putExtra("user_role", user.role);
                    startActivity(i);
                    finish();
                }

                @Override
                public void onError(String message) {
                    SessionManager.clear(MainActivity.this);
                }
            });
        }
    }
}
