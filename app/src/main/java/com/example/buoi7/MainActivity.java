package com.example.buoi7;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private Button btnStartRace;
    private TextView tvResult, tvScore;
    private RelativeLayout raceTrack;
    private ImageView[] animals;
    private String[] animalNames = {"Cat", "Dog", "Mouse"};
    private int[] animalDrawables = {
            R.drawable.cat,    // Thêm file cat.png trong res/drawable
            R.drawable.dog,    // Thêm file dog.png trong res/drawable
            R.drawable.mouse   // Thêm file mouse.png trong res/drawable
    };

    private boolean isRacing = false;
    private Random random = new Random();
    private Handler handler = new Handler();
    private int finishedAnimals = 0;
    private int firstPlace = -1; // DI CHUYỂN firstPlace ra thành biến instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupRaceTrack();
        setupButtonListener();
    }

    private void initializeViews() {
        btnStartRace = findViewById(R.id.grossingButton);
        tvResult = findViewById(R.id.resultText);
        tvScore = findViewById(R.id.numberDisplay);
        raceTrack = findViewById(R.id.raceTrack);
    }

    private void setupRaceTrack() {
        animals = new ImageView[3];
        int[] verticalPositions = {100, 200, 300};

        for (int i = 0; i < animals.length; i++) {
            animals[i] = new ImageView(this);

            // Sử dụng icon động vật nếu có, nếu không dùng icon mặc định
            try {
                animals[i].setImageResource(animalDrawables[i]);
            } catch (Exception e) {
                animals[i].setImageResource(android.R.drawable.star_big_on);
            }

            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(80, 80);
            params.leftMargin = 20;
            params.topMargin = verticalPositions[i];

            animals[i].setLayoutParams(params);
            animals[i].setTag(animalNames[i]);
            raceTrack.addView(animals[i]);
        }
    }

    private void setupButtonListener() {
        btnStartRace.setOnClickListener(v -> {
            if (!isRacing) {
                startNewRace();
            }
        });
    }

    private void startNewRace() {
        isRacing = true;
        finishedAnimals = 0;
        firstPlace = -1; // RESET firstPlace
        btnStartRace.setEnabled(false);
        btnStartRace.setText("RACING...");
        tvResult.setText("Đang đua...");
        tvResult.setTextColor(getResources().getColor(android.R.color.holo_green_light));

        resetAnimalsPosition();

        boolean[] hasFinished = new boolean[3];

        for (int i = 0; i < animals.length; i++) {
            startAnimalRace(i, hasFinished); // CHỈ TRUYỀN hasFinished
        }

        // Dự phòng: đảm bảo cuộc đua kết thúc sau 7 giây
        handler.postDelayed(this::endRace, 7000);
    }

    private void resetAnimalsPosition() {
        for (ImageView animal : animals) {
            animal.setX(20);
            animal.setScaleX(1.0f);
            animal.setScaleY(1.0f);
        }
    }

    private void startAnimalRace(int animalIndex, boolean[] hasFinished) {
        ImageView animal = animals[animalIndex];
        int raceDuration = 2000 + random.nextInt(3000); // 2-5 giây

        ValueAnimator raceAnimation = ValueAnimator.ofFloat(20, raceTrack.getWidth() - 120);
        raceAnimation.setDuration(raceDuration);

        raceAnimation.addUpdateListener(animation -> {
            if (!isRacing) {
                raceAnimation.cancel();
                return;
            }

            float currentPosition = (float) animation.getAnimatedValue();
            animal.setX(currentPosition);

            // Kiểm tra về đích
            if (currentPosition >= raceTrack.getWidth() - 140 && !hasFinished[animalIndex]) {
                hasFinished[animalIndex] = true;
                finishedAnimals++;

                // SỬA LỖI: Sử dụng biến instance firstPlace thay vì truyền tham số
                if (firstPlace == -1) {
                    firstPlace = animalIndex;
                    declareWinner(firstPlace);
                }

                if (finishedAnimals == animals.length) {
                    endRace();
                }
            }
        });

        // Bắt đầu đua với độ trễ ngẫu nhiên
        int startDelay = random.nextInt(800);
        handler.postDelayed(raceAnimation::start, startDelay);
    }

    private void declareWinner(int winnerIndex) {
        String winnerName = animalNames[winnerIndex];
        tvResult.setText(winnerName + " THẮNG! 🏆");
        tvResult.setTextColor(getResources().getColor(android.R.color.holo_orange_light));

        // Hiệu ứng cho con thú chiến thắng
        animals[winnerIndex].animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(800)
                .start();

        updateScoreBoard();
    }

    private void updateScoreBoard() {
        int score1 = 75 + random.nextInt(25);  // 75-99
        int score2 = 80 + random.nextInt(25);  // 80-104
        int score3 = 85 + random.nextInt(20);  // 85-104

        String newScore = score1 + " " + score2 + " " + score3;
        tvScore.setText(newScore);
    }

    private void endRace() {
        if (!isRacing) return;

        isRacing = false;
        btnStartRace.setEnabled(true);
        btnStartRace.setText("CHẠY LẠI");

        if (!tvResult.getText().toString().contains("THẮNG")) {
            tvResult.setText("Đã kết thúc! Nhấn CHẠY LẠI");
            tvResult.setTextColor(getResources().getColor(android.R.color.holo_green_light));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}