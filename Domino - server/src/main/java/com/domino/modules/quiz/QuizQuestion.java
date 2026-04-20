package com.domino.modules.quiz;

public class QuizQuestion {
    private Long id;
    private String questionType; // phonetic_select, word_select, pronunciation_match
    private String word;
    private String ukPhonetic;
    private String usPhonetic;
    private String correctAnswer;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private int difficulty; // 1-3 (easy, medium, hard)
    private int pointsReward;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getUkPhonetic() { return ukPhonetic; }
    public void setUkPhonetic(String ukPhonetic) { this.ukPhonetic = ukPhonetic; }

    public String getUsPhonetic() { return usPhonetic; }
    public void setUsPhonetic(String usPhonetic) { this.usPhonetic = usPhonetic; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }

    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }

    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }

    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public int getPointsReward() { return pointsReward; }
    public void setPointsReward(int pointsReward) { this.pointsReward = pointsReward; }
}
