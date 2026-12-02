package com.example.locker;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView finalText;
    private LinearLayout mainLayout;
    private TextView timerText;
    private MediaPlayer mediaPlayer;
    private AudioManager audioManager;
    private boolean isLocked = false;
    private long lastTapTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        // Блокируем звук
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.BLACK);
        mainLayout.setGravity(Gravity.CENTER);
        setContentView(mainLayout);

        // Горизонтальный слой для текста и таймера
        LinearLayout textLayer = new LinearLayout(this);
        textLayer.setOrientation(LinearLayout.HORIZONTAL);
        textLayer.setGravity(Gravity.CENTER_VERTICAL);
        textLayer.setPadding(50, 0, 50, 0);

        TextView mainText = new TextView(this);
        mainText.setText("привет, ты попался на локер телефона,\nне нужно было качать сторонние программы\nот человека которого не знаешь.\n\nчтобы получить пароль, напиши:\n@leopardet (telegram)");
        mainText.setTextColor(Color.WHITE);
        mainText.setTextSize(20);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textLayer.addView(mainText, textParams);

        // Таймер
        timerText = new TextView(this);
        timerText.setText("60");
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(40);
        timerText.setTypeface(null, Typeface.BOLD);
        textLayer.addView(timerText);

        mainLayout.addView(textLayer);

        // Поле пароля
        EditText passwordInput = new EditText(this);
        passwordInput.setHint("пароль");
        passwordInput.setTextColor(Color.WHITE);
        passwordInput.setHintTextColor(Color.GRAY);
        mainLayout.addView(passwordInput);

        // Кнопка
        Button unlockBtn = new Button(this);
        unlockBtn.setText("разблокировать");
        unlockBtn.setOnClickListener(v -> {
            if (passwordInput.getText().toString().equals("sosni133")) {
                unlockApp();
            } else {
                ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
                tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200);
            }
        });
        mainLayout.addView(unlockBtn);

        // Финальный экран с красным текстом
        finalText = new TextView(this);
        finalText.setText("долбоебина, у тебя было время)");
        finalText.setTextColor(Color.RED);
        finalText.setTextSize(45);
        finalText.setTypeface(null, Typeface.BOLD);
        finalText.setGravity(Gravity.CENTER);
        finalText.setVisibility(View.GONE);
        mainLayout.addView(finalText);

        // Невидимая кнопка справа сверху
        View secretBtn = new View(this);
        LinearLayout.LayoutParams secretParams = new LinearLayout.LayoutParams(150, 150);
        secretParams.gravity = Gravity.END | Gravity.TOP;
        secretBtn.setLayoutParams(secretParams);
        secretBtn.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            if (now - lastTapTime < 500) { // Двойной тап
                unlockApp();
            }
            lastTapTime = now;
        });
        mainLayout.addView(secretBtn);

        // Аудио
        int resId = getResources().getIdentifier("voice", "raw", getPackageName());
        if (resId != 0) {
            mediaPlayer = MediaPlayer.create(this, resId);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true);
                mediaPlayer.start();
            }
        }

        // Таймер
        new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timerText.setText(String.valueOf(millisUntilFinished / 1000));
            }
            @Override
            public void onFinish() {
                lockScreen();
            }
        }.start();
    }

    private void lockScreen() {
        if (isLocked) return;
        isLocked = true;

        ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
        tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 500);

        for (int i = 0; i < mainLayout.getChildCount(); i++) {
            View child = mainLayout.getChildAt(i);
            if (child != finalText) {
                child.setVisibility(View.GONE);
            }
        }
        finalText.setVisibility(View.VISIBLE);
    }

    private void unlockApp() {
        if (mediaPlayer != null) mediaPlayer.stop();
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
        finishAffinity(); // Закрыть приложение
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
