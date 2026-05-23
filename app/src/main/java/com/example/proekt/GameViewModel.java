package com.example.proekt;

public class GameViewModel {
    private int currentLevel;
    private int score;
    private int wrongAnswersCount;

    public GameViewModel() {
        this.currentLevel = 1;
        this.score = 0;
        this.wrongAnswersCount = 0;
    }

    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public void addScore(int points) { this.score += points; }
    public int getWrongAnswersCount() { return wrongAnswersCount; }
    public void setWrongAnswersCount(int wrongAnswersCount) { this.wrongAnswersCount = wrongAnswersCount; }
    public void incrementWrongAnswers() { this.wrongAnswersCount++; }
    public void reset() {
        this.currentLevel = 1;
        this.score = 0;
        this.wrongAnswersCount = 0;
    }
}