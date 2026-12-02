package com.example.locker;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.net.URL;

public class MainActivity extends Activity {

    private TextView finalText;
    private LinearLayout mainLayout;
    private TextView timerText;
    private MediaPlayer mediaPlayer;
    private AudioManager audioManager;
    private boolean isLocked = false;
    private long lastTapTime = 0;
    private ToneGenerator toneGenerator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);

        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setBackgroundColor(Color.BLACK); // Временный фон
        setContentView(mainLayout);

        // Загружаем картинку с травой из интернета
        String imageUrl = "https://i.pinimg.com/originals/c8/4a/5b/c84a5b15a0c8b8a1a0b4a1b2c3d4e5f6.jpg"; // Ссылка на картинку
        new AsyncTask<String, Void, Drawable>() {
            @Override
            protected Drawable doInBackground(String... params) {
                try {
                    InputStream is = (InputStream) new URL(params[0]).getContent();
                    return Drawable.createFromStream(is, "src");
                } catch (Exception e) {
                    return null;
                }
            }
            @Override
            protected void onPostExecute(Drawable result) {
                if (result != null) {
                    mainLayout.setBackground(result);
                }
            }
        }.execute(imageUrl);

        // Прозрачная панель
        LinearLayout textLayer = new LinearLayout(this);
        textLayer.setOrientation(LinearLayout.HORIZONTAL);
        textLayer.setGravity(Gravity.CENTER_VERTICAL);
        textLayer.setPadding(50, 50, 50, 50);

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x88000000); // Полупрозрачный черный (50% прозрачности)
        gd.setCornerRadius(30);
        textLayer.setBackground(gd);

        TextView mainText = new TextView(this);
        mainText.setText("привет, ты попался на локер телефона,\nне нужно было качать сторонние программы\nот человека которого не знаешь.\n\nчтобы получить пароль, напиши:\n@leopardet (telegram)");
        mainText.setTextColor(Color.WHITE);
        mainText.setTextSize(20);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textLayer.addView(mainText, textParams);

        timerText = new TextView(this);
        timerText.setText("86400");
        timerText.setTextColor(Color.WHITE);
        timerText.setTextSize(40);
        timerText.setTypeface(null, Typeface.BOLD);
        textLayer.addView(timerText);

        mainLayout.addView(textLayer);

        // Поле ввода
        EditText passwordInput = new EditText(this);
        passwordInput.setHint("пароль");
        passwordInput.setTextColor(Color.WHITE);
        passwordInput.setHintTextColor(Color.GRAY);
        passwordInput.setBackground(gd);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inputParams.setMargins(50, 20, 50, 20);
        mainLayout.addView(passwordInput, inputParams);

        // Кнопка
        Button unlockBtn = new Button(this);
        unlockBtn.setText("разблокировать");
        unlockBtn.setTextColor(Color.WHITE);
        unlockBtn.setBackground(gd);
        unlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (passwordInput.getText().toString().equals("sosni133")) {
                    unlockApp();
                } else {
                    playSiren();
                }
            }
        });
        mainLayout.addView(unlockBtn);

        finalText = new TextView(this);
        finalText.setText("долбоебина, у тебя было время)");
        finalText.setTextColor(Color.RED);
        finalText.setTextSize(45);
        finalText.setTypeface(null, Typeface.BOLD);
        finalText.setGravity(Gravity.CENTER);
        finalText.setVisibility(View.GONE);
        mainLayout.addView(finalText);

        // Невидимая кнопка
        View secretBtn = new View(this);
        LinearLayout.LayoutParams secretParams = new LinearLayout.LayoutParams(150, 150);
        secretParams.gravity = Gravity.END | Gravity.TOP;
        secretBtn.setLayoutParams(secretParams);
        secretBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (now - lastTapTime < 500) {
                    unlockApp();
                }
                lastTapTime = now;
            }
        });
        mainLayout.addView(secretBtn);

        // Фоновый звук
        int resId = getResources().getIdentifier("voice", "raw", getPackageName());
        if (resId != 0) {
            mediaPlayer = MediaPlayer.create(this, resId);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true);
                mediaPlayer.start();
            }
        }

        // Писк при запуске
        playSiren();

        // Таймер на 24 часа
        new CountDownTimer(86400000, 1000) {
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

    private void playSiren() {
        try {
            if (toneGenerator != null) {
                toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void lockScreen() {
        if (isLocked) return;
        isLocked = true;
        playSiren();

        for (int i = 0; i < mainLayout.getChildCount(); i++) {
            View child = mainLayout.getChildAt(i);
            if (child != finalText) {
                child.setVisibility(View.GONE);
            }
        }
        finalText.setVisibility(View.VISIBLE);
    }

    private void unlockApp() {
        if (toneGenerator != null) toneGenerator.release();
        if (mediaPlayer != null) mediaPlayer.stop();
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
        finishAffinity();
    }

    @Override
    public void onBackPressed() {
        playSiren();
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
