package com.example.proekt;

public class Question {
    public enum Type {
        NUMERIC, BOOLEAN
    }

    private String text;
    private int answer;
    private Type type;

    public Question(String text, int answer, Type type) {
        this.text = text;
        this.answer = answer;
        this.type = type;
    }

    public String getText() { return text; }
    public int getAnswer() { return answer; }
    public Type getType() { return type; }
}