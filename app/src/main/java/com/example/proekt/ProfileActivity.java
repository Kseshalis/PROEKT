package com.example.proekt;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView totalGamesTextView;
    private TextView totalCorrectTextView;
    private TextView totalWrongTextView;
    private TextView bestScoreTextView;
    private TextView bestLevelTextView;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initUI();
        loadStatistics();
    }

    private void initUI() {
        totalGamesTextView = findViewById(R.id.totalGamesTextView);
        totalCorrectTextView = findViewById(R.id.totalCorrectTextView);
        totalWrongTextView = findViewById(R.id.totalWrongTextView);
        bestScoreTextView = findViewById(R.id.bestScoreTextView);
        bestLevelTextView = findViewById(R.id.bestLevelTextView);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());
    }

    private void loadStatistics() {
        SharedPreferences prefs = getSharedPreferences("MathTrainerStats", MODE_PRIVATE);

        int totalGames = prefs.getInt("totalGames", 0);
        int totalCorrect = prefs.getInt("totalCorrect", 0);
        int totalWrong = prefs.getInt("totalWrong", 0);
        int bestScore = prefs.getInt("bestScore", 0);
        int bestLevel = prefs.getInt("bestLevel", 0);

        totalGamesTextView.setText("Всего игр: " + totalGames);
        totalCorrectTextView.setText("Правильных ответов: " + totalCorrect);
        totalWrongTextView.setText("Неправильных ответов: " + totalWrong);
        bestScoreTextView.setText("Рекордный счет: " + bestScore);
        bestLevelTextView.setText("Максимальный уровень: " + bestLevel);

        // Процент правильных ответов
        int totalAnswers = totalCorrect + totalWrong;
        if (totalAnswers > 0) {
            int percent = (totalCorrect * 100) / totalAnswers;
            TextView percentTextView = findViewById(R.id.percentTextView);
            percentTextView.setText("Точность: " + percent + "%");
        }
    }
}