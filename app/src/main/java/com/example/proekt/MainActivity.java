package com.example.proekt;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView questionTextView;
    private TextView timerTextView;
    private TextView scoreTextView;
    private TextView levelTextView;
    private TextView correctAnswerTextView;
    private EditText answerEditText;
    private Button submitButton;
    private Button trueButton;
    private Button falseButton;
    private Button nextLevelButton;
    private Button restartButton;
    private LinearLayout answerButtonsLayout;
    private LinearLayout numberInputLayout;
    private LinearLayout fruitImagesLayout;

    private CountDownTimer countDownTimer;
    private final Random random = new Random();
    private Question currentQuestion;
    private int currentLevel = 1;
    private int score = 0;
    private int wrongAnswersCount = 0;
    private int correctAnswersCount = 0;
    private static final int TIME_FOR_QUESTION = 15000;
    private boolean isWaitingForNextLevel = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        initUI();
        startNewGame();
    }

    private void initUI() {
        questionTextView = findViewById(R.id.questionTextView);
        timerTextView = findViewById(R.id.timerTextView);
        scoreTextView = findViewById(R.id.scoreTextView);
        levelTextView = findViewById(R.id.levelTextView);
        correctAnswerTextView = findViewById(R.id.correctAnswerTextView);
        answerEditText = findViewById(R.id.answerEditText);
        submitButton = findViewById(R.id.submitButton);
        trueButton = findViewById(R.id.trueButton);
        falseButton = findViewById(R.id.falseButton);
        nextLevelButton = findViewById(R.id.nextLevelButton);
        restartButton = findViewById(R.id.restartButton);
        answerButtonsLayout = findViewById(R.id.answerButtonsLayout);
        numberInputLayout = findViewById(R.id.numberInputLayout);
        fruitImagesLayout = findViewById(R.id.fruitImagesLayout);

        submitButton.setOnClickListener(v -> checkNumericAnswer());
        trueButton.setOnClickListener(v -> checkBooleanAnswer(true));
        falseButton.setOnClickListener(v -> checkBooleanAnswer(false));
        nextLevelButton.setOnClickListener(v -> nextLevel());
        restartButton.setOnClickListener(v -> startNewGame());
    }

    private void startNewGame() {
        currentLevel = 1;
        score = 0;
        wrongAnswersCount = 0;
        correctAnswersCount = 0;
        isWaitingForNextLevel = false;
        nextLevelButton.setVisibility(View.GONE);
        restartButton.setVisibility(View.GONE);
        updateUI();
        showNextQuestion();
    }

    private void updateUI() {
        levelTextView.setText("Уровень: " + currentLevel);
        scoreTextView.setText("Очки: " + score);
    }

    private void showNextQuestion() {
        if (isWaitingForNextLevel) return;

        cancelTimer();
        correctAnswerTextView.setVisibility(View.GONE);
        answerEditText.setText("");

        if (currentLevel <= 2) {
            generateSimpleQuestionForKids();
        } else if (currentLevel <= 4) {
            generateNumberQuestion();
        } else {
            if (random.nextBoolean()) {
                generateComplexQuestion();
            } else {
                generateBooleanExpression();
            }
        }

        startTimer();
    }

    // Метод для самых маленьких детей: один тип фруктов со знаками +
    private void generateSimpleQuestionForKids() {
        int fruitCount = random.nextInt(4) + 2; // от 2 до 5 фруктов

        String[] fruits = {"🍎", "🍐", "🍊", "🍌", "🍒"};
        String fruit = fruits[random.nextInt(fruits.length)];

        int answer = fruitCount;

        StringBuilder questionBuilder = new StringBuilder();
        for (int i = 0; i < fruitCount; i++) {
            if (i > 0) {
                questionBuilder.append(" + ");
            }
            questionBuilder.append(fruit);
        }
        questionBuilder.append(" = ?");

        String questionText = questionBuilder.toString();
        currentQuestion = new Question(questionText, answer, Question.Type.NUMERIC);
        questionTextView.setText(questionText);

        numberInputLayout.setVisibility(View.VISIBLE);
        answerButtonsLayout.setVisibility(View.GONE);
        fruitImagesLayout.setVisibility(View.VISIBLE);
    }

    private void generateNumberQuestion() {
        int num1, num2, answer;
        String operator;

        if (currentLevel >= 3 && random.nextBoolean()) {
            num1 = random.nextInt(5) + 1;
            num2 = random.nextInt(5) + 1;
            answer = num1 * num2;
            operator = "×";
        } else {
            if (random.nextBoolean()) {
                num1 = random.nextInt(20) + 1;
                num2 = random.nextInt(20) + 1;
                answer = num1 + num2;
                operator = "+";
            } else {
                num1 = random.nextInt(20) + 10;
                num2 = random.nextInt(num1);
                answer = num1 - num2;
                operator = "-";
            }
        }

        String questionText = num1 + " " + operator + " " + num2 + " = ?";
        currentQuestion = new Question(questionText, answer, Question.Type.NUMERIC);
        questionTextView.setText(questionText);

        numberInputLayout.setVisibility(View.VISIBLE);
        answerButtonsLayout.setVisibility(View.GONE);
        fruitImagesLayout.setVisibility(View.GONE);
    }

    // ИСПРАВЛЕННЫЙ метод для сложных выражений с правильным приоритетом операций
    private void generateComplexQuestion() {
        int num1 = random.nextInt(10) + 1;
        int num2 = random.nextInt(10) + 1;
        int num3 = random.nextInt(10) + 1;

        String[] operators = {"+", "-", "×"};
        String op1 = operators[random.nextInt(operators.length)];
        String op2 = operators[random.nextInt(operators.length)];

        int answer;

        // Вычисляем с учётом приоритета: умножение (×) выполняется первым
        // Проверяем, есть ли умножение на второй позиции (num2 × num3)
        if (op2.equals("×")) {
            int multResult = num2 * num3;
            if (op1.equals("+")) {
                answer = num1 + multResult;
            } else if (op1.equals("-")) {
                answer = num1 - multResult;
            } else {
                // op1 = "×" - теоретически может быть, но тогда × × - упростим
                answer = num1 * multResult;
            }
        }
        // Если умножение на первой позиции (num1 × num2)
        else if (op1.equals("×")) {
            int multResult = num1 * num2;
            if (op2.equals("+")) {
                answer = multResult + num3;
            } else if (op2.equals("-")) {
                answer = multResult - num3;
            } else {
                answer = multResult;
            }
        }
        // Если нет умножения - просто вычисляем последовательно
        else {
            int temp;
            if (op1.equals("+")) {
                temp = num1 + num2;
            } else { // op1 = "-"
                temp = num1 - num2;
            }

            if (op2.equals("+")) {
                answer = temp + num3;
            } else { // op2 = "-"
                answer = temp - num3;
            }
        }

        String questionText = num1 + " " + op1 + " " + num2 + " " + op2 + " " + num3 + " = ?";
        currentQuestion = new Question(questionText, answer, Question.Type.NUMERIC);
        questionTextView.setText(questionText);

        numberInputLayout.setVisibility(View.VISIBLE);
        answerButtonsLayout.setVisibility(View.GONE);
        fruitImagesLayout.setVisibility(View.GONE);
    }

    private void generateBooleanExpression() {
        int num1 = random.nextInt(20) + 1;
        int num2 = random.nextInt(20) + 1;
        int num3 = random.nextInt(30) + 1;

        String[] operators = {"+", "-", "×"};
        String operator = operators[random.nextInt(operators.length)];

        int leftResult;
        if (operator.equals("+")) {
            leftResult = num1 + num2;
        } else if (operator.equals("-")) {
            leftResult = num1 - num2;
        } else {
            leftResult = num1 * num2;
        }

        String[] comparisons = {"<", ">", "="};
        String comparison = comparisons[random.nextInt(comparisons.length)];

        boolean isTrue;
        if (comparison.equals("<")) {
            isTrue = leftResult < num3;
        } else if (comparison.equals(">")) {
            isTrue = leftResult > num3;
        } else {
            isTrue = leftResult == num3;
        }

        String questionText = num1 + " " + operator + " " + num2 + " " + comparison + " " + num3 + " ?";
        currentQuestion = new Question(questionText, isTrue ? 1 : 0, Question.Type.BOOLEAN);
        questionTextView.setText(questionText);

        numberInputLayout.setVisibility(View.GONE);
        answerButtonsLayout.setVisibility(View.VISIBLE);
        fruitImagesLayout.setVisibility(View.GONE);
    }

    private void checkNumericAnswer() {
        if (isWaitingForNextLevel) return;

        String input = answerEditText.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Введи ответ!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int userAnswer = Integer.parseInt(input);
            if (userAnswer == currentQuestion.getAnswer()) {
                onCorrectAnswer();
            } else {
                onWrongAnswer();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Введи число!", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkBooleanAnswer(boolean userAnswer) {
        if (isWaitingForNextLevel) return;

        boolean isCorrect = (userAnswer && currentQuestion.getAnswer() == 1) ||
                (!userAnswer && currentQuestion.getAnswer() == 0);

        if (isCorrect) {
            onCorrectAnswer();
        } else {
            onWrongAnswer();
        }
    }

    private void onCorrectAnswer() {
        cancelTimer();
        score += 10 * currentLevel;
        correctAnswersCount++;
        scoreTextView.setText("Очки: " + score);

        Toast.makeText(this, "Правильно! ✅", Toast.LENGTH_SHORT).show();

        if (score >= currentLevel * 50) {
            if (currentLevel < 10) {
                isWaitingForNextLevel = true;
                correctAnswerTextView.setText("🎉 Уровень пройден! Нажми 'Следующий уровень' 🎉");
                correctAnswerTextView.setVisibility(View.VISIBLE);
                nextLevelButton.setVisibility(View.VISIBLE);
                return;
            } else {
                Toast.makeText(this, "🏆 ПОБЕДА! Ты прошел игру! 🏆", Toast.LENGTH_LONG).show();
                endGame(true);
                return;
            }
        }

        showNextQuestion();
    }

    private void onWrongAnswer() {
        cancelTimer();
        wrongAnswersCount++;

        correctAnswerTextView.setText("❌ Ошибка! Правильный ответ: " + currentQuestion.getAnswer());
        correctAnswerTextView.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Неверно! Осталось ошибок: " + (3 - wrongAnswersCount) + "/3", Toast.LENGTH_SHORT).show();

        if (wrongAnswersCount >= 3) {
            endGame(false);
            return;
        }

        questionTextView.postDelayed(() -> {
            if (!isWaitingForNextLevel) {
                showNextQuestion();
            }
        }, 2000);
    }

    private void endGame(boolean isWin) {
        cancelTimer();
        isWaitingForNextLevel = true;
        saveStatistics();

        if (isWin) {
            correctAnswerTextView.setText("🏆 ПОБЕДА! Счет: " + score + " 🏆");
        } else {
            correctAnswerTextView.setText("💀 ИГРА ОКОНЧЕНА! Счет: " + score + " 💀");
        }
        correctAnswerTextView.setVisibility(View.VISIBLE);
        restartButton.setVisibility(View.VISIBLE);
    }

    private void saveStatistics() {
        SharedPreferences prefs = getSharedPreferences("MathTrainerStats", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        int totalGames = prefs.getInt("totalGames", 0) + 1;
        int totalCorrect = prefs.getInt("totalCorrect", 0) + correctAnswersCount;
        int totalWrong = prefs.getInt("totalWrong", 0) + wrongAnswersCount;
        int bestScore = prefs.getInt("bestScore", 0);
        int bestLevel = prefs.getInt("bestLevel", 0);

        if (score > bestScore) {
            bestScore = score;
        }
        if (currentLevel > bestLevel) {
            bestLevel = currentLevel;
        }

        editor.putInt("totalGames", totalGames);
        editor.putInt("totalCorrect", totalCorrect);
        editor.putInt("totalWrong", totalWrong);
        editor.putInt("bestScore", bestScore);
        editor.putInt("bestLevel", bestLevel);
        editor.apply();
    }

    private void nextLevel() {
        currentLevel++;
        wrongAnswersCount = 0;
        isWaitingForNextLevel = false;
        nextLevelButton.setVisibility(View.GONE);
        updateUI();
        showNextQuestion();
    }

    private void startTimer() {
        cancelTimer();
        countDownTimer = new CountDownTimer(TIME_FOR_QUESTION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                timerTextView.setText("⏱️ " + seconds + " сек");
                if (seconds <= 5) {
                    timerTextView.setTextColor(0xFFD32F2F);
                } else {
                    timerTextView.setTextColor(0xFF000000);
                }
            }

            @Override
            public void onFinish() {
                timerTextView.setText("⏱️ 0 сек");
                timerTextView.setTextColor(0xFFD32F2F);
                onWrongAnswer();
            }
        }.start();
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }
}