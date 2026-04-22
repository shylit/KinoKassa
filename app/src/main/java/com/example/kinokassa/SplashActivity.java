package com.example.kinokassa;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class SplashActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Устанавливаем XML-макет
        setContentView(R.layout.activity_splash);

        // Ждём 2 секунды и переходим на LoginActivity
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish(); // закрыть SplashActivity
        }, 2000);
    }
}
